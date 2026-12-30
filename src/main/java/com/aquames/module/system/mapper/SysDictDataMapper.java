package com.aquames.module.system.mapper;

import com.aquames.module.system.dto.DictDataQueryDTO;
import com.aquames.module.system.entity.SysDictData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 字典数据表 sys_dict_data 数据访问。
 */
@Mapper
public interface SysDictDataMapper {

    List<SysDictData> selectDataList(DictDataQueryDTO query);

    SysDictData selectDataById(@Param("dictCode") Long dictCode);

    /** 某字典类型下启用状态的字典数据（按 dict_sort, dict_code 升序） */
    List<SysDictData> selectEnabledByType(@Param("dictType") String dictType);

    int insertData(SysDictData data);

    int updateData(SysDictData data);

    int deleteDataById(@Param("dictCode") Long dictCode);

    int countByType(@Param("dictType") String dictType);

    int countByTypeAndValue(@Param("dictType") String dictType, @Param("dictValue") String dictValue,
                            @Param("excludeCode") Long excludeCode);
}
