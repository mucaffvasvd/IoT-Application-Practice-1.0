package com.aquames.module.base.mapper;

import com.aquames.module.base.entity.BasOrganization;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 组织资源表 bas_organization 数据访问。
 */
@Mapper
public interface OrgMapper {

    List<BasOrganization> selectOrgList(@Param("orgName") String orgName,
                                        @Param("orgCode") String orgCode,
                                        @Param("orgType") Integer orgType,
                                        @Param("status") Integer status);

    List<BasOrganization> selectAllOrdered();

    BasOrganization selectById(@Param("orgId") Long orgId);

    int countByCode(@Param("orgCode") String orgCode, @Param("excludeId") Long excludeId);

    int countChildren(@Param("parentId") Long parentId);

    int countByOrgType(@Param("orgType") Integer orgType);

    int insert(BasOrganization org);

    int update(BasOrganization org);

    int updateDescendantAncestors(@Param("oldPrefix") String oldPrefix,
                                  @Param("newPrefix") String newPrefix);

    int deleteById(@Param("orgId") Long orgId);

    int countUserRef(@Param("orgId") Long orgId);

    int countEmployeeRef(@Param("orgId") Long orgId);

    int countEmployeeStationRef(@Param("orgId") Long orgId);

    int countEquipmentRef(@Param("orgId") Long orgId);

    int countProcessStationRef(@Param("orgId") Long orgId);

    int countColRecordRef(@Param("orgId") Long orgId);

    int countProdStationRef(@Param("orgId") Long orgId);

    int countQmsStationRef(@Param("orgId") Long orgId);
}