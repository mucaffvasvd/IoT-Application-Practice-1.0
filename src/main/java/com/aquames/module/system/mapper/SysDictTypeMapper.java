package com.aquames.module.system.mapper;

import com.aquames.module.system.dto.DictTypeQueryDTO;
import com.aquames.module.system.entity.SysDictType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 字典类型表 sys_dict_type 数据访问。
 */
@Mapper
public interface SysDictTypeMapper {

    List<SysDictType> selectTypeList(DictTypeQueryDTO query);

    SysDictType selectTypeById(@Param("dictId") Long dictId);

    SysDictType selectTypeByCode(@Param("dictType") String dictType);

    int insertType(SysDictType type);

    int updateType(SysDictType type);

    int deleteTypeById(@Param("dictId") Long dictId);

    int countByType(@Param("dictType") String dictType, @Param("excludeId") Long excludeId);
}
