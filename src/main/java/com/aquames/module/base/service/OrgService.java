package com.aquames.module.base.service;

import com.aquames.module.base.dto.OrgQueryDTO;
import com.aquames.module.base.dto.OrgSaveDTO;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.vo.OrgTreeVO;

import java.util.List;

/**
 * 组织资源服务。
 */
public interface OrgService {

    /** 组织树：按条件筛选命中节点并保留其祖先路径；无条件时返回全量树 */
    List<OrgTreeVO> tree(OrgQueryDTO query);

    /** 下拉选项：全部组织按顺序返回 */
    List<BasOrganization> options();

    BasOrganization getById(Long orgId);

    void add(OrgSaveDTO dto);

    void update(OrgSaveDTO dto);

    void delete(Long orgId);
}