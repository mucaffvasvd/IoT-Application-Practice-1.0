package com.aquames.module.base.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.dto.BomItemSaveDTO;
import com.aquames.module.base.dto.BomQueryDTO;
import com.aquames.module.base.dto.BomSaveDTO;
import com.aquames.module.base.entity.BasBom;
import com.aquames.module.base.entity.BasBomItem;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.mapper.BomItemMapper;
import com.aquames.module.base.mapper.BomMapper;
import com.aquames.module.base.mapper.MaterialMapper;
import com.aquames.module.base.service.BomService;
import com.aquames.module.base.vo.BomItemVO;
import com.aquames.module.base.vo.BomVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * BOM 管理服务实现：BOM 主表与明细整体保存；启用时同产品其他启用 BOM 自动停用。
 */
@Service
public class BomServiceImpl implements BomService {

    private final BomMapper bomMapper;
    private final BomItemMapper bomItemMapper;
    private final MaterialMapper materialMapper;

    public BomServiceImpl(BomMapper bomMapper, BomItemMapper bomItemMapper, MaterialMapper materialMapper) {
        this.bomMapper = bomMapper;
        this.bomItemMapper = bomItemMapper;
        this.materialMapper = materialMapper;
    }

    @Override
    public PageResult<BomVO> page(BomQueryDTO query) {
        query.setBomCode(trimToNull(query.getBomCode()));
        query.setBomName(trimToNull(query.getBomName()));
        query.setProductName(trimToNull(query.getProductName()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<BomVO> list = bomMapper.selectBomList(query);
        PageInfo<BomVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public BomVO detail(Long bomId) {
        BomVO vo = bomMapper.selectBomVoById(bomId);
        if (vo == null) {
            throw new BusinessException("BOM 不存在");
        }
        List<BomItemVO> items = bomItemMapper.selectItemsByBomId(bomId);
        vo.setItems(items);
        vo.setItemCount(items.size());
        return vo;
    }

    @Override
    public List<BomVO> options(Long productId, Integer status) {
        return bomMapper.selectOptions(productId, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(BomSaveDTO dto) {
        String bomCode = dto.getBomCode().trim();
        String version = dto.getVersion().trim();
        validateProduct(dto.getProductId());
        if (bomMapper.countByCode(bomCode, null) > 0) {
            throw new BusinessException("BOM 编码已存在");
        }
        if (bomMapper.countByProductVersion(dto.getProductId(), version, null) > 0) {
            throw new BusinessException("该产品已存在相同版本号的 BOM");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        List<BasBomItem> items = buildItems(dto, null, operator, now);

        BasBom bom = new BasBom();
        bom.setBomCode(bomCode);
        bom.setBomName(dto.getBomName().trim());
        bom.setProductId(dto.getProductId());
        bom.setVersion(version);
        bom.setStatus(Constants.BOM_DRAFT);
        bom.setEffectiveDate(dto.getEffectiveDate());
        bom.setRemark(trimToNull(dto.getRemark()));
        bom.setCreateBy(operator);
        bom.setCreateTime(now);
        bom.setUpdateBy(operator);
        bom.setUpdateTime(now);
        bomMapper.insert(bom);

        for (BasBomItem item : items) {
            item.setBomId(bom.getBomId());
        }
        bomItemMapper.insertBatch(items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BomSaveDTO dto) {
        if (dto.getBomId() == null) {
            throw new BusinessException("BOM ID不能为空");
        }
        BasBom existing = bomMapper.selectById(dto.getBomId());
        if (existing == null) {
            throw new BusinessException("BOM 不存在");
        }
        if (existing.getStatus() != null && existing.getStatus() == Constants.BOM_ENABLED) {
            throw new BusinessException("启用状态的 BOM 不能修改，请先停用");
        }
        String bomCode = dto.getBomCode().trim();
        String version = dto.getVersion().trim();
        validateProduct(dto.getProductId());
        if (bomMapper.countByCode(bomCode, existing.getBomId()) > 0) {
            throw new BusinessException("BOM 编码已存在");
        }
        if (bomMapper.countByProductVersion(dto.getProductId(), version, existing.getBomId()) > 0) {
            throw new BusinessException("该产品已存在相同版本号的 BOM");
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        List<BasBomItem> items = buildItems(dto, existing.getBomId(), operator, now);

        BasBom bom = new BasBom();
        bom.setBomId(existing.getBomId());
        bom.setBomCode(bomCode);
        bom.setBomName(dto.getBomName().trim());
        bom.setProductId(dto.getProductId());
        bom.setVersion(version);
        bom.setStatus(existing.getStatus());
        bom.setEffectiveDate(dto.getEffectiveDate());
        bom.setRemark(trimToNull(dto.getRemark()));
        bom.setUpdateBy(operator);
        bom.setUpdateTime(now);
        bomMapper.update(bom);

        bomItemMapper.deleteByBomId(existing.getBomId());
        bomItemMapper.insertBatch(items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long bomId) {
        BasBom existing = bomMapper.selectById(bomId);
        if (existing == null) {
            throw new BusinessException("BOM 不存在");
        }
        if (existing.getStatus() != null && existing.getStatus() == Constants.BOM_ENABLED) {
            throw new BusinessException("启用状态的 BOM 不能删除，请先停用");
        }
        if (bomMapper.countWorkOrderRef(bomId) > 0) {
            throw new BusinessException("该 BOM 已被生产工单引用，不能删除");
        }
        bomItemMapper.deleteByBomId(bomId);
        bomMapper.deleteById(bomId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long bomId, Integer status) {
        if (bomId == null) {
            throw new BusinessException("BOM ID不能为空");
        }
        if (status == null || (status != Constants.BOM_ENABLED && status != Constants.BOM_DISABLED)) {
            throw new BusinessException("仅支持启用或停用操作");
        }
        BasBom existing = bomMapper.selectById(bomId);
        if (existing == null) {
            throw new BusinessException("BOM 不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        if (status == Constants.BOM_ENABLED) {
            if (existing.getStatus() != null && existing.getStatus() == Constants.BOM_ENABLED) {
                throw new BusinessException("该 BOM 已处于启用状态");
            }
            if (bomItemMapper.countByBomId(bomId) == 0) {
                throw new BusinessException("BOM 至少需要一条明细才能启用");
            }
            BasMaterial product = materialMapper.selectById(existing.getProductId());
            if (product == null) {
                throw new BusinessException("BOM 关联的产品不存在");
            }
            if (product.getStatus() == null || product.getStatus() != Constants.MATERIAL_ENABLED) {
                throw new BusinessException("产品「" + product.getMaterialName() + "」已停用，不能启用该 BOM");
            }
            // 同产品其他启用版本自动停用，保证同一产品仅一个启用 BOM
            bomMapper.disableOthers(existing.getProductId(), bomId, operator, now);
            bomMapper.updateStatus(bomId, Constants.BOM_ENABLED, operator, now);
        } else {
            if (existing.getStatus() == null || existing.getStatus() != Constants.BOM_ENABLED) {
                throw new BusinessException("只有启用状态的 BOM 才能停用");
            }
            bomMapper.updateStatus(bomId, Constants.BOM_DISABLED, operator, now);
        }
    }

    private void validateProduct(Long productId) {
        if (productId == null) {
            throw new BusinessException("BOM 产品不能为空");
        }
        BasMaterial product = materialMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("BOM 产品不存在");
        }
        if (product.getMaterialType() == null || product.getMaterialType() != 1) {
            throw new BusinessException("BOM 产品必须为成品类型物料");
        }
    }

    private List<BasBomItem> buildItems(BomSaveDTO dto, Long bomId, String operator, LocalDateTime now) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("BOM 明细至少需要一行");
        }
        List<BasBomItem> result = new ArrayList<>();
        Set<Long> materialIds = new HashSet<>();
        int index = 0;
        for (BomItemSaveDTO itemDto : dto.getItems()) {
            index++;
            if (itemDto.getMaterialId() == null) {
                throw new BusinessException("第 " + index + " 行明细物料不能为空");
            }
            if (itemDto.getMaterialId().equals(dto.getProductId())) {
                throw new BusinessException("第 " + index + " 行明细物料不能是产品自身");
            }
            if (!materialIds.add(itemDto.getMaterialId())) {
                throw new BusinessException("BOM 明细中存在重复物料（第 " + index + " 行）");
            }
            BasMaterial material = materialMapper.selectById(itemDto.getMaterialId());
            if (material == null) {
                throw new BusinessException("第 " + index + " 行明细物料不存在");
            }
            if (itemDto.getQtyPer() == null || itemDto.getQtyPer().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("第 " + index + " 行单位用量必须大于 0");
            }
            BigDecimal lossRate = itemDto.getLossRate() == null ? BigDecimal.ZERO : itemDto.getLossRate();
            if (lossRate.compareTo(BigDecimal.ZERO) < 0 || lossRate.compareTo(new BigDecimal("100")) > 0) {
                throw new BusinessException("第 " + index + " 行损耗率必须在 0~100 之间");
            }
            int seqNo = itemDto.getSeqNo() == null ? index : itemDto.getSeqNo();
            if (seqNo < 1) {
                throw new BusinessException("第 " + index + " 行投料顺序必须大于等于 1");
            }
            BasBomItem item = new BasBomItem();
            item.setBomId(bomId);
            item.setMaterialId(itemDto.getMaterialId());
            item.setQtyPer(itemDto.getQtyPer());
            item.setLossRate(lossRate);
            item.setSeqNo(seqNo);
            item.setRemark(trimToNull(itemDto.getRemark()));
            if (operator != null) {
                item.setCreateBy(operator);
                item.setCreateTime(now);
                item.setUpdateBy(operator);
                item.setUpdateTime(now);
            }
            result.add(item);
        }
        return result;
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}