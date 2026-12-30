package com.aquames.module.base.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.dto.OrgQueryDTO;
import com.aquames.module.base.dto.OrgSaveDTO;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.base.service.OrgService;
import com.aquames.module.base.vo.OrgTreeVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 组织资源服务实现：维护 企业—工厂—车间—产线—工站—工位 六级树及 ancestors 路径。
 */
@Service
public class OrgServiceImpl implements OrgService {

    private final OrgMapper orgMapper;

    public OrgServiceImpl(OrgMapper orgMapper) {
        this.orgMapper = orgMapper;
    }

    @Override
    public List<OrgTreeVO> tree(OrgQueryDTO query) {
        List<BasOrganization> all = orgMapper.selectAllOrdered();
        boolean filtered = query != null && (notBlank(query.getOrgName()) || notBlank(query.getOrgCode())
                || query.getOrgType() != null || query.getStatus() != null);

        Map<Long, BasOrganization> byId = new LinkedHashMap<>();
        for (BasOrganization org : all) {
            byId.put(org.getOrgId(), org);
        }

        List<BasOrganization> nodes;
        if (!filtered) {
            nodes = all;
        } else {
            Set<Long> include = new HashSet<>();
            for (BasOrganization org : all) {
                boolean match = true;
                if (notBlank(query.getOrgName())) {
                    match = org.getOrgName() != null && org.getOrgName().contains(query.getOrgName().trim());
                }
                if (match && notBlank(query.getOrgCode())) {
                    match = org.getOrgCode() != null && org.getOrgCode().contains(query.getOrgCode().trim());
                }
                if (match && query.getOrgType() != null) {
                    match = query.getOrgType().equals(org.getOrgType());
                }
                if (match && query.getStatus() != null) {
                    match = query.getStatus().equals(org.getStatus());
                }
                if (match) {
                    include.add(org.getOrgId());
                    addAncestors(org.getAncestors(), include);
                }
            }
            nodes = new ArrayList<>();
            for (BasOrganization org : all) {
                if (include.contains(org.getOrgId())) {
                    nodes.add(org);
                }
            }
        }

        Map<Long, OrgTreeVO> voMap = new LinkedHashMap<>();
        for (BasOrganization org : nodes) {
            voMap.put(org.getOrgId(), toVO(org));
        }
        List<OrgTreeVO> roots = new ArrayList<>();
        for (BasOrganization org : nodes) {
            OrgTreeVO vo = voMap.get(org.getOrgId());
            Long parentId = org.getParentId();
            if (parentId != null && parentId != 0L && voMap.containsKey(parentId)) {
                voMap.get(parentId).getChildren().add(vo);
            } else {
                roots.add(vo);
            }
        }
        return roots;
    }

    @Override
    public List<BasOrganization> options() {
        return orgMapper.selectAllOrdered();
    }

    @Override
    public BasOrganization getById(Long orgId) {
        BasOrganization org = orgMapper.selectById(orgId);
        if (org == null) {
            throw new BusinessException("组织不存在");
        }
        return org;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(OrgSaveDTO dto) {
        String orgCode = dto.getOrgCode().trim();
        if (orgMapper.countByCode(orgCode, null) > 0) {
            throw new BusinessException("组织编码已存在");
        }
        Long parentId = dto.getParentId() == null ? 0L : dto.getParentId();
        String ancestors;
        if (parentId == 0L) {
            if (dto.getOrgType() != Constants.ORG_TYPE_ENTERPRISE) {
                throw new BusinessException("根节点必须为企业类型");
            }
            if (!orgMapper.selectOrgList(null, null, Constants.ORG_TYPE_ENTERPRISE, null).isEmpty()) {
                throw new BusinessException("已存在企业根节点，不能重复新增根节点");
            }
            ancestors = "0";
        } else {
            BasOrganization parent = orgMapper.selectById(parentId);
            if (parent == null) {
                throw new BusinessException("上级组织不存在");
            }
            int expectedType = parent.getOrgType() + 1;
            if (expectedType > Constants.ORG_TYPE_WORKSTATION) {
                throw new BusinessException("工位为末级节点，不能继续新增下级组织");
            }
            if (dto.getOrgType() != expectedType) {
                throw new BusinessException("子节点类型必须为「" + orgTypeName(expectedType)
                        + "」（上级「" + parent.getOrgName() + "」为" + orgTypeName(parent.getOrgType()) + "）");
            }
            ancestors = buildAncestors(parent.getAncestors(), parentId);
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        BasOrganization org = new BasOrganization();
        org.setParentId(parentId);
        org.setAncestors(ancestors);
        org.setOrgCode(orgCode);
        org.setOrgName(dto.getOrgName().trim());
        org.setOrgType(dto.getOrgType());
        org.setOrderNum(dto.getOrderNum() == null ? 0 : dto.getOrderNum());
        org.setLeader(trimToNull(dto.getLeader()));
        org.setPhone(trimToNull(dto.getPhone()));
        org.setStatus(dto.getStatus() == null ? Constants.STATUS_NORMAL : dto.getStatus());
        org.setCreateBy(operator);
        org.setCreateTime(now);
        org.setUpdateBy(operator);
        org.setUpdateTime(now);
        orgMapper.insert(org);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(OrgSaveDTO dto) {
        if (dto.getOrgId() == null) {
            throw new BusinessException("组织ID不能为空");
        }
        BasOrganization existing = orgMapper.selectById(dto.getOrgId());
        if (existing == null) {
            throw new BusinessException("组织不存在");
        }
        String orgCode = dto.getOrgCode().trim();
        if (orgMapper.countByCode(orgCode, existing.getOrgId()) > 0) {
            throw new BusinessException("组织编码已存在");
        }
        boolean hasChildren = orgMapper.countChildren(existing.getOrgId()) > 0;
        Long parentId = dto.getParentId() == null ? 0L : dto.getParentId();
        if (parentId.equals(existing.getOrgId())) {
            throw new BusinessException("上级组织不能选择自身");
        }
        boolean parentChanged = !parentId.equals(existing.getParentId());
        boolean typeChanged = !dto.getOrgType().equals(existing.getOrgType());
        if (hasChildren && (parentChanged || typeChanged)) {
            throw new BusinessException("存在下级组织，不能调整上级组织或修改组织类型");
        }

        String newAncestors;
        if (parentId == 0L) {
            if (dto.getOrgType() != Constants.ORG_TYPE_ENTERPRISE) {
                throw new BusinessException("根节点必须为企业类型");
            }
            final Long selfId = existing.getOrgId();
            boolean otherRootExists = orgMapper.selectOrgList(null, null, Constants.ORG_TYPE_ENTERPRISE, null)
                    .stream().anyMatch(o -> !o.getOrgId().equals(selfId));
            if (otherRootExists) {
                throw new BusinessException("已存在企业根节点，不能将其他组织调整为根节点");
            }
            newAncestors = "0";
        } else {
            BasOrganization parent = orgMapper.selectById(parentId);
            if (parent == null) {
                throw new BusinessException("上级组织不存在");
            }
            if (containsId(parent.getAncestors(), existing.getOrgId())) {
                throw new BusinessException("上级组织不能选择自身的下级组织");
            }
            int expectedType = parent.getOrgType() + 1;
            if (expectedType > Constants.ORG_TYPE_WORKSTATION) {
                throw new BusinessException("工位为末级节点，不能挂接下级组织");
            }
            if (dto.getOrgType() != expectedType) {
                throw new BusinessException("子节点类型必须为「" + orgTypeName(expectedType)
                        + "」（上级「" + parent.getOrgName() + "」为" + orgTypeName(parent.getOrgType()) + "）");
            }
            newAncestors = buildAncestors(parent.getAncestors(), parentId);
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        BasOrganization org = new BasOrganization();
        org.setOrgId(existing.getOrgId());
        org.setParentId(parentId);
        org.setAncestors(newAncestors);
        org.setOrgCode(orgCode);
        org.setOrgName(dto.getOrgName().trim());
        org.setOrgType(dto.getOrgType());
        org.setOrderNum(dto.getOrderNum() == null ? 0 : dto.getOrderNum());
        org.setLeader(trimToNull(dto.getLeader()));
        org.setPhone(trimToNull(dto.getPhone()));
        org.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
        org.setUpdateBy(operator);
        org.setUpdateTime(now);
        orgMapper.update(org);

        // 若移动了节点，则同步更新全部下级组织的祖级路径
        if (!newAncestors.equals(existing.getAncestors()) || parentChanged) {
            String oldPrefix = existing.getAncestors() + "," + existing.getOrgId();
            String newPrefix = newAncestors + "," + existing.getOrgId();
            if (!oldPrefix.equals(newPrefix)) {
                orgMapper.updateDescendantAncestors(oldPrefix, newPrefix);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long orgId) {
        BasOrganization existing = orgMapper.selectById(orgId);
        if (existing == null) {
            throw new BusinessException("组织不存在");
        }
        if (orgMapper.countChildren(orgId) > 0) {
            throw new BusinessException("存在下级组织，不能删除");
        }
        if (orgMapper.countUserRef(orgId) > 0) {
            throw new BusinessException("该组织已被系统用户引用，不能删除");
        }
        if (orgMapper.countEmployeeRef(orgId) > 0) {
            throw new BusinessException("该组织已被员工档案引用（所属组织或默认工位），不能删除");
        }
        if (orgMapper.countEmployeeStationRef(orgId) > 0) {
            throw new BusinessException("该组织已被员工工位绑定引用，不能删除");
        }
        if (orgMapper.countEquipmentRef(orgId) > 0) {
            throw new BusinessException("该组织下存在设备台账，不能删除");
        }
        if (orgMapper.countProcessStationRef(orgId) > 0) {
            throw new BusinessException("该组织已被工序工站引用，不能删除");
        }
        if (orgMapper.countColRecordRef(orgId) > 0) {
            throw new BusinessException("该组织存在采集记录，不能删除");
        }
        if (orgMapper.countProdStationRef(orgId) > 0) {
            throw new BusinessException("该组织存在生产派工/报工记录，不能删除");
        }
        if (orgMapper.countQmsStationRef(orgId) > 0) {
            throw new BusinessException("该组织存在质量违规记录，不能删除");
        }
        orgMapper.deleteById(orgId);
    }

    private static void addAncestors(String ancestors, Set<Long> include) {
        if (ancestors == null || ancestors.trim().isEmpty()) {
            return;
        }
        for (String part : ancestors.split(",")) {
            String s = part.trim();
            if (s.isEmpty() || "0".equals(s)) {
                continue;
            }
            try {
                include.add(Long.parseLong(s));
            } catch (NumberFormatException ignored) {
                // 忽略异常数据
            }
        }
    }

    private static boolean containsId(String ancestors, Long id) {
        if (ancestors == null) {
            return false;
        }
        for (String part : ancestors.split(",")) {
            if (part.trim().equals(String.valueOf(id))) {
                return true;
            }
        }
        return false;
    }

    private static String buildAncestors(String parentAncestors, Long parentId) {
        String base = parentAncestors == null || parentAncestors.trim().isEmpty() ? "0" : parentAncestors.trim();
        return base + "," + parentId;
    }

    private static String orgTypeName(Integer type) {
        if (type == null) {
            return "未知";
        }
        switch (type) {
            case 1:
                return "企业";
            case 2:
                return "工厂";
            case 3:
                return "车间";
            case 4:
                return "产线";
            case 5:
                return "工站";
            case 6:
                return "工位";
            default:
                return "未知";
        }
    }

    private static boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private static OrgTreeVO toVO(BasOrganization org) {
        OrgTreeVO vo = new OrgTreeVO();
        vo.setOrgId(org.getOrgId());
        vo.setParentId(org.getParentId());
        vo.setAncestors(org.getAncestors());
        vo.setOrgCode(org.getOrgCode());
        vo.setOrgName(org.getOrgName());
        vo.setOrgType(org.getOrgType());
        vo.setOrderNum(org.getOrderNum());
        vo.setLeader(org.getLeader());
        vo.setPhone(org.getPhone());
        vo.setStatus(org.getStatus());
        return vo;
    }
}