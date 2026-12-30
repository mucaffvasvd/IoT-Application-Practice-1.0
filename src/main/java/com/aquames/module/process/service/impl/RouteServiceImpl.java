package com.aquames.module.process.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.mapper.MaterialMapper;
import com.aquames.module.process.dto.RouteProcessQueryDTO;
import com.aquames.module.process.dto.RouteProcessSaveDTO;
import com.aquames.module.process.dto.RouteQueryDTO;
import com.aquames.module.process.dto.RouteSaveDTO;
import com.aquames.module.process.entity.PrcProcess;
import com.aquames.module.process.entity.PrcRoute;
import com.aquames.module.process.entity.PrcRouteProcess;
import com.aquames.module.process.mapper.ProcessMapper;
import com.aquames.module.process.mapper.RouteMapper;
import com.aquames.module.process.mapper.RouteProcessMapper;
import com.aquames.module.process.service.RouteService;
import com.aquames.module.process.vo.RouteProcessVO;
import com.aquames.module.process.vo.RouteVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 工艺路线与路线工序服务实现：路线状态流转与 BOM 一致（草稿/启用/停用），
 * 同一产品仅允许一条启用路线；启用状态的路线禁止修改其基本信息与路线工序。
 */
@Service
public class RouteServiceImpl implements RouteService {

    private final RouteMapper routeMapper;
    private final RouteProcessMapper routeProcessMapper;
    private final ProcessMapper processMapper;
    private final MaterialMapper materialMapper;

    public RouteServiceImpl(RouteMapper routeMapper, RouteProcessMapper routeProcessMapper,
                            ProcessMapper processMapper, MaterialMapper materialMapper) {
        this.routeMapper = routeMapper;
        this.routeProcessMapper = routeProcessMapper;
        this.processMapper = processMapper;
        this.materialMapper = materialMapper;
    }

    @Override
    public PageResult<RouteVO> page(RouteQueryDTO query) {
        query.setRouteCode(trimToNull(query.getRouteCode()));
        query.setRouteName(trimToNull(query.getRouteName()));
        query.setProductName(trimToNull(query.getProductName()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<RouteVO> list = routeMapper.selectRouteList(query);
        PageInfo<RouteVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public List<RouteVO> options(Integer status) {
        return routeMapper.selectOptions(status);
    }

    @Override
    public RouteVO getById(Long routeId) {
        RouteVO vo = routeMapper.selectRouteVoById(routeId);
        if (vo == null) {
            throw new BusinessException("工艺路线不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(RouteSaveDTO dto) {
        String routeCode = dto.getRouteCode().trim();
        String version = dto.getVersion().trim();
        requireFinishedProduct(dto.getProductId());
        if (routeMapper.countByCode(routeCode, null) > 0) {
            throw new BusinessException("路线编码已存在");
        }
        if (routeMapper.countByProductVersion(dto.getProductId(), version, null) > 0) {
            throw new BusinessException("该产品已存在相同版本号的工艺路线");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        PrcRoute route = new PrcRoute();
        route.setRouteCode(routeCode);
        route.setRouteName(dto.getRouteName().trim());
        route.setProductId(dto.getProductId());
        route.setVersion(version);
        route.setStatus(Constants.ROUTE_DRAFT);
        route.setRemark(trimToNull(dto.getRemark()));
        route.setCreateBy(operator);
        route.setCreateTime(now);
        route.setUpdateBy(operator);
        route.setUpdateTime(now);
        routeMapper.insert(route);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RouteSaveDTO dto) {
        if (dto.getRouteId() == null) {
            throw new BusinessException("工艺路线ID不能为空");
        }
        PrcRoute existing = routeMapper.selectById(dto.getRouteId());
        if (existing == null) {
            throw new BusinessException("工艺路线不存在");
        }
        if (existing.getStatus() != null && existing.getStatus() == Constants.ROUTE_ENABLED) {
            throw new BusinessException("启用状态的工艺路线不能修改，请先停用");
        }
        String routeCode = dto.getRouteCode().trim();
        String version = dto.getVersion().trim();
        requireFinishedProduct(dto.getProductId());
        if (routeMapper.countByCode(routeCode, existing.getRouteId()) > 0) {
            throw new BusinessException("路线编码已存在");
        }
        if (routeMapper.countByProductVersion(dto.getProductId(), version, existing.getRouteId()) > 0) {
            throw new BusinessException("该产品已存在相同版本号的工艺路线");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        PrcRoute route = new PrcRoute();
        route.setRouteId(existing.getRouteId());
        route.setRouteCode(routeCode);
        route.setRouteName(dto.getRouteName().trim());
        route.setProductId(dto.getProductId());
        route.setVersion(version);
        route.setStatus(existing.getStatus());
        route.setRemark(trimToNull(dto.getRemark()));
        route.setUpdateBy(operator);
        route.setUpdateTime(now);
        routeMapper.update(route);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long routeId) {
        PrcRoute existing = routeMapper.selectById(routeId);
        if (existing == null) {
            throw new BusinessException("工艺路线不存在");
        }
        if (existing.getStatus() != null && existing.getStatus() == Constants.ROUTE_ENABLED) {
            throw new BusinessException("启用状态的工艺路线不能删除，请先停用");
        }
        if (routeMapper.countWorkOrderRef(routeId) > 0) {
            throw new BusinessException("该工艺路线已被生产工单引用，不能删除");
        }
        routeProcessMapper.deleteByRouteId(routeId);
        routeMapper.deleteById(routeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long routeId, Integer status) {
        if (routeId == null) {
            throw new BusinessException("工艺路线ID不能为空");
        }
        if (status == null || (status != Constants.ROUTE_ENABLED && status != Constants.ROUTE_DISABLED)) {
            throw new BusinessException("仅支持启用或停用操作");
        }
        PrcRoute existing = routeMapper.selectById(routeId);
        if (existing == null) {
            throw new BusinessException("工艺路线不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        if (status == Constants.ROUTE_ENABLED) {
            if (existing.getStatus() != null && existing.getStatus() == Constants.ROUTE_ENABLED) {
                throw new BusinessException("该工艺路线已处于启用状态");
            }
            if (routeProcessMapper.countByRouteId(routeId) == 0) {
                throw new BusinessException("工艺路线至少需要配置一道工序才能启用");
            }
            BasMaterial product = requireFinishedProduct(existing.getProductId());
            if (product.getStatus() == null || product.getStatus() != Constants.MATERIAL_ENABLED) {
                throw new BusinessException("产品「" + product.getMaterialName() + "」已停用，不能启用该工艺路线");
            }
            if (routeProcessMapper.countDisabledProcessByRouteId(routeId) > 0) {
                throw new BusinessException("工艺路线中包含已停用的工序，不能启用");
            }
            // 同产品其他启用路线自动停用，保证同一产品仅一个启用版本
            routeMapper.disableOthers(existing.getProductId(), routeId, operator, now);
            routeMapper.updateStatus(routeId, Constants.ROUTE_ENABLED, operator, now);
        } else {
            if (existing.getStatus() == null || existing.getStatus() != Constants.ROUTE_ENABLED) {
                throw new BusinessException("只有启用状态的工艺路线才能停用");
            }
            routeMapper.updateStatus(routeId, Constants.ROUTE_DISABLED, operator, now);
        }
    }

    @Override
    public PageResult<RouteProcessVO> pageProcess(RouteProcessQueryDTO query) {
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<RouteProcessVO> list = routeProcessMapper.selectRouteProcessList(query);
        PageInfo<RouteProcessVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProcess(RouteProcessSaveDTO dto) {
        PrcRoute route = routeMapper.selectById(dto.getRouteId());
        if (route == null) {
            throw new BusinessException("工艺路线不存在");
        }
        if (route.getStatus() != null && route.getStatus() == Constants.ROUTE_ENABLED) {
            throw new BusinessException("启用状态的工艺路线不能调整工序，请先停用");
        }
        PrcProcess process = processMapper.selectById(dto.getProcessId());
        if (process == null) {
            throw new BusinessException("工序不存在");
        }
        if (process.getStatus() == null || process.getStatus() != Constants.PROCESS_ENABLED) {
            throw new BusinessException("工序「" + process.getProcessName() + "」已停用，不能加入路线");
        }
        if (routeProcessMapper.countByRouteAndSeq(dto.getRouteId(), dto.getSeqNo(), null) > 0) {
            throw new BusinessException("该路线已存在顺序号 " + dto.getSeqNo() + "，请调整顺序号");
        }
        if (routeProcessMapper.countByRouteAndProcess(dto.getRouteId(), dto.getProcessId(), null) > 0) {
            throw new BusinessException("该工序已存在于当前工艺路线中，不能重复添加");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        PrcRouteProcess rp = new PrcRouteProcess();
        rp.setRouteId(dto.getRouteId());
        rp.setProcessId(dto.getProcessId());
        rp.setSeqNo(dto.getSeqNo());
        rp.setStdHours(dto.getStdHours() == null
                ? (process.getStdHours() == null ? BigDecimal.ZERO : process.getStdHours()) : dto.getStdHours());
        rp.setMustQc(dto.getMustQc() == null
                ? (process.getIsQc() == null ? 0 : process.getIsQc()) : dto.getMustQc());
        rp.setRemark(trimToNull(dto.getRemark()));
        rp.setCreateBy(operator);
        rp.setCreateTime(now);
        rp.setUpdateBy(operator);
        rp.setUpdateTime(now);
        routeProcessMapper.insert(rp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProcess(RouteProcessSaveDTO dto) {
        if (dto.getRpId() == null) {
            throw new BusinessException("路线工序ID不能为空");
        }
        PrcRouteProcess existing = routeProcessMapper.selectById(dto.getRpId());
        if (existing == null) {
            throw new BusinessException("路线工序不存在");
        }
        if (dto.getRouteId() != null && !dto.getRouteId().equals(existing.getRouteId())) {
            throw new BusinessException("不能修改路线工序所属的工艺路线");
        }
        if (dto.getProcessId() != null && !dto.getProcessId().equals(existing.getProcessId())) {
            throw new BusinessException("不能修改路线工序对应的工序");
        }
        PrcRoute route = routeMapper.selectById(existing.getRouteId());
        if (route == null) {
            throw new BusinessException("工艺路线不存在");
        }
        if (route.getStatus() != null && route.getStatus() == Constants.ROUTE_ENABLED) {
            throw new BusinessException("启用状态的工艺路线不能调整工序，请先停用");
        }
        if (routeProcessMapper.countByRouteAndSeq(existing.getRouteId(), dto.getSeqNo(), existing.getRpId()) > 0) {
            throw new BusinessException("该路线已存在顺序号 " + dto.getSeqNo() + "，请调整顺序号");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        PrcRouteProcess rp = new PrcRouteProcess();
        rp.setRpId(existing.getRpId());
        rp.setSeqNo(dto.getSeqNo());
        rp.setStdHours(dto.getStdHours() == null ? existing.getStdHours() : dto.getStdHours());
        rp.setMustQc(dto.getMustQc() == null ? existing.getMustQc() : dto.getMustQc());
        rp.setRemark(trimToNull(dto.getRemark()));
        rp.setUpdateBy(operator);
        rp.setUpdateTime(now);
        routeProcessMapper.update(rp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProcess(Long rpId) {
        PrcRouteProcess existing = routeProcessMapper.selectById(rpId);
        if (existing == null) {
            throw new BusinessException("路线工序不存在");
        }
        PrcRoute route = routeMapper.selectById(existing.getRouteId());
        if (route == null) {
            throw new BusinessException("工艺路线不存在");
        }
        if (route.getStatus() != null && route.getStatus() == Constants.ROUTE_ENABLED) {
            throw new BusinessException("启用状态的工艺路线不能调整工序，请先停用");
        }
        routeProcessMapper.deleteById(rpId);
    }

    private BasMaterial requireFinishedProduct(Long productId) {
        if (productId == null) {
            throw new BusinessException("产品不能为空");
        }
        BasMaterial product = materialMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("产品不存在");
        }
        if (product.getMaterialType() == null || product.getMaterialType() != 1) {
            throw new BusinessException("工艺路线产品必须为成品类型物料");
        }
        return product;
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}