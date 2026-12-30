package com.aquames.module.system.service;

import com.aquames.common.PageResult;
import com.aquames.module.system.dto.DictDataQueryDTO;
import com.aquames.module.system.dto.DictDataSaveDTO;
import com.aquames.module.system.dto.DictTypeQueryDTO;
import com.aquames.module.system.dto.DictTypeSaveDTO;
import com.aquames.module.system.entity.SysDictData;
import com.aquames.module.system.entity.SysDictType;

import java.util.List;

/**
 * 数据字典服务。
 */
public interface DictService {

    PageResult<SysDictType> pageTypes(DictTypeQueryDTO query);

    void addType(DictTypeSaveDTO dto);

    void updateType(DictTypeSaveDTO dto);

    void deleteType(Long dictId);

    PageResult<SysDictData> pageData(DictDataQueryDTO query);

    void addData(DictDataSaveDTO dto);

    void updateData(DictDataSaveDTO dto);

    void deleteData(Long dictCode);

    /** 某字典类型下启用状态的字典数据（下拉选项） */
    List<SysDictData> listByType(String dictType);

    /** 将字典键值转换为标签，未找到时返回原值 */
    String getLabel(String dictType, String value);
}
