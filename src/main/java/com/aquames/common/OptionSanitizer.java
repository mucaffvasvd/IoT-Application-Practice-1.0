package com.aquames.common;

import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.equipment.entity.EqmEquipment;

/**
 * 下拉选项字段裁剪工具：选项接口仅返回表单展示与关联所需字段，
 * 去除手机号、身份证/卡号、入职日期、备注、审计人等不必要数据，降低低权限账号的数据暴露面。
 */
public final class OptionSanitizer {

    private OptionSanitizer() {
    }

    public static void employee(BasEmployee e) {
        if (e == null) {
            return;
        }
        e.setGender(null);
        e.setCardNo(null);
        e.setPhone(null);
        e.setHireDate(null);
        clearAudit(e);
    }

    public static void equipment(EqmEquipment e) {
        if (e == null) {
            return;
        }
        e.setOrgId(null);
        e.setPurchaseDate(null);
        e.setRemark(null);
        clearAudit(e);
    }

    public static void organization(BasOrganization o) {
        if (o == null) {
            return;
        }
        o.setLeader(null);
        o.setPhone(null);
        o.setAncestors(null);
        clearAudit(o);
    }

    public static void material(BasMaterial m) {
        if (m == null) {
            return;
        }
        m.setRemark(null);
        clearAudit(m);
    }

    private static void clearAudit(BaseEntity e) {
        e.setCreateBy(null);
        e.setCreateTime(null);
        e.setUpdateBy(null);
        e.setUpdateTime(null);
    }
}
