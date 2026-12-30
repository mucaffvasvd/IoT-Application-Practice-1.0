package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.system.dto.DictDataQueryDTO;
import com.aquames.module.system.dto.DictDataSaveDTO;
import com.aquames.module.system.dto.DictTypeQueryDTO;
import com.aquames.module.system.dto.DictTypeSaveDTO;
import com.aquames.module.system.entity.SysDictData;
import com.aquames.module.system.entity.SysDictType;
import com.aquames.module.system.mapper.SysDictDataMapper;
import com.aquames.module.system.mapper.SysDictTypeMapper;
import com.aquames.module.system.service.DictService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 数据字典服务实现。
 */
@Service
public class DictServiceImpl implements DictService {

    private final SysDictTypeMapper typeMapper;
    private final SysDictDataMapper dataMapper;

    public DictServiceImpl(SysDictTypeMapper typeMapper, SysDictDataMapper dataMapper) {
        this.typeMapper = typeMapper;
        this.dataMapper = dataMapper;
    }

    @Override
    public PageResult<SysDictType> pageTypes(DictTypeQueryDTO query) {
        query.setDictName(trimToNull(query.getDictName()));
        query.setDictType(trimToNull(query.getDictType()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<SysDictType> list = typeMapper.selectTypeList(query);
        PageInfo<SysDictType> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public void addType(DictTypeSaveDTO dto) {
        String dictType = dto.getDictType().trim();
        if (typeMapper.countByType(dictType, null) > 0) {
            throw new BusinessException("字典类型编码已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        SysDictType type = new SysDictType();
        type.setDictName(dto.getDictName().trim());
        type.setDictType(dictType);
        type.setStatus(dto.getStatus() == null ? Constants.STATUS_NORMAL : dto.getStatus());
        type.setRemark(trimToNull(dto.getRemark()));
        type.setCreateBy(operator);
        type.setCreateTime(now);
        type.setUpdateBy(operator);
        type.setUpdateTime(now);
        typeMapper.insertType(type);
    }

    @Override
    public void updateType(DictTypeSaveDTO dto) {
        if (dto.getDictId() == null) {
            throw new BusinessException("字典类型ID不能为空");
        }
        SysDictType existing = typeMapper.selectTypeById(dto.getDictId());
        if (existing == null) {
            throw new BusinessException("字典类型不存在");
        }
        if (!existing.getDictType().equals(dto.getDictType())) {
            throw new BusinessException("字典类型编码创建后不可修改");
        }
        existing.setDictName(dto.getDictName().trim());
        existing.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
        existing.setRemark(trimToNull(dto.getRemark()));
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        typeMapper.updateType(existing);
    }

    @Override
    public void deleteType(Long dictId) {
        SysDictType existing = typeMapper.selectTypeById(dictId);
        if (existing == null) {
            throw new BusinessException("字典类型不存在");
        }
        if (dataMapper.countByType(existing.getDictType()) > 0) {
            throw new BusinessException("该字典类型下存在字典数据，请先删除字典数据");
        }
        typeMapper.deleteTypeById(dictId);
    }

    @Override
    public PageResult<SysDictData> pageData(DictDataQueryDTO query) {
        query.setDictType(trimToNull(query.getDictType()));
        query.setDictLabel(trimToNull(query.getDictLabel()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<SysDictData> list = dataMapper.selectDataList(query);
        PageInfo<SysDictData> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public void addData(DictDataSaveDTO dto) {
        String dictType = dto.getDictType().trim();
        SysDictType type = typeMapper.selectTypeByCode(dictType);
        if (type == null) {
            throw new BusinessException("字典类型不存在");
        }
        String value = dto.getDictValue().trim();
        if (dataMapper.countByTypeAndValue(dictType, value, null) > 0) {
            throw new BusinessException("该字典类型下字典键值已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        SysDictData data = new SysDictData();
        data.setDictType(dictType);
        data.setDictLabel(dto.getDictLabel().trim());
        data.setDictValue(value);
        data.setDictSort(dto.getDictSort() == null ? 0 : dto.getDictSort());
        data.setCssClass(trimToNull(dto.getCssClass()));
        data.setIsDefault(trimToNull(dto.getIsDefault()) == null ? "0" : dto.getIsDefault());
        data.setStatus(dto.getStatus() == null ? Constants.STATUS_NORMAL : dto.getStatus());
        data.setRemark(trimToNull(dto.getRemark()));
        data.setCreateBy(operator);
        data.setCreateTime(now);
        data.setUpdateBy(operator);
        data.setUpdateTime(now);
        dataMapper.insertData(data);
    }

    @Override
    public void updateData(DictDataSaveDTO dto) {
        if (dto.getDictCode() == null) {
            throw new BusinessException("字典数据ID不能为空");
        }
        SysDictData existing = dataMapper.selectDataById(dto.getDictCode());
        if (existing == null) {
            throw new BusinessException("字典数据不存在");
        }
        if (dto.getDictType() != null && !existing.getDictType().equals(dto.getDictType().trim())) {
            throw new BusinessException("字典数据所属的字典类型不可修改");
        }
        String value = dto.getDictValue().trim();
        if (dataMapper.countByTypeAndValue(existing.getDictType(), value, existing.getDictCode()) > 0) {
            throw new BusinessException("该字典类型下字典键值已存在");
        }
        existing.setDictLabel(dto.getDictLabel().trim());
        existing.setDictValue(value);
        existing.setDictSort(dto.getDictSort() == null ? 0 : dto.getDictSort());
        existing.setCssClass(trimToNull(dto.getCssClass()));
        existing.setIsDefault(trimToNull(dto.getIsDefault()) == null ? "0" : dto.getIsDefault());
        existing.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
        existing.setRemark(trimToNull(dto.getRemark()));
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        dataMapper.updateData(existing);
    }

    @Override
    public void deleteData(Long dictCode) {
        SysDictData existing = dataMapper.selectDataById(dictCode);
        if (existing == null) {
            throw new BusinessException("字典数据不存在");
        }
        dataMapper.deleteDataById(dictCode);
    }

    @Override
    public List<SysDictData> listByType(String dictType) {
        if (dictType == null || dictType.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return dataMapper.selectEnabledByType(dictType.trim());
    }

    @Override
    public String getLabel(String dictType, String value) {
        if (value == null) {
            return null;
        }
        for (SysDictData data : listByType(dictType)) {
            if (value.equals(data.getDictValue())) {
                return data.getDictLabel();
            }
        }
        return value;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String s = value.trim();
        return s.isEmpty() ? null : s;
    }
}
