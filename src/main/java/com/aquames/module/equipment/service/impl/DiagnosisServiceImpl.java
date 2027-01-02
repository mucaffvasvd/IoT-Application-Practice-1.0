package com.aquames.module.equipment.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Result;
import com.aquames.module.equipment.dto.DiagnosisRequestDTO;
import com.aquames.module.equipment.entity.EqmEquipment;
import com.aquames.module.equipment.mapper.EquipmentMapper;
import com.aquames.module.equipment.mapper.FaultReportMapper;
import com.aquames.module.equipment.service.DiagnosisService;
import com.aquames.module.equipment.vo.DiagnosisResultVO;
import com.aquames.module.equipment.vo.FaultVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 故障诊断服务实现：
 * 1. 根据故障描述关键词与设备类型匹配内置诊断规则库，输出风险等级、可能原因、排查步骤、建议备件与安全提示；
 * 2. 关联查询同一设备最近 5 条历史故障，供现场人员参考处置经验；
 * 3. 规则结果仅作为现场排查辅助，最终处置仍由维修人员在维修单中确认。
 */
@Service
public class DiagnosisServiceImpl implements DiagnosisService {

    private final EquipmentMapper equipmentMapper;
    private final FaultReportMapper faultMapper;
    private final List<Rule> rules;

    public DiagnosisServiceImpl(EquipmentMapper equipmentMapper, FaultReportMapper faultMapper) {
        this.equipmentMapper = equipmentMapper;
        this.faultMapper = faultMapper;
        this.rules = buildRules();
    }

    @Override
    public DiagnosisResultVO analyze(DiagnosisRequestDTO dto) {
        EqmEquipment equipment = equipmentMapper.selectById(dto.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "设备不存在");
        }
        String desc = dto.getFaultDesc() == null ? "" : dto.getFaultDesc().trim();
        int severity = dto.getSeverity() == null ? 1 : dto.getSeverity();

        Rule matched = null;
        int bestScore = 0;
        for (Rule rule : rules) {
            int score = rule.score(desc, equipment.getEquipmentType());
            if (score > bestScore) {
                bestScore = score;
                matched = rule;
            }
        }
        if (matched == null) {
            matched = fallbackRule(equipment.getEquipmentType());
        }

        DiagnosisResultVO vo = new DiagnosisResultVO();
        vo.setEquipmentId(equipment.getEquipmentId());
        vo.setEquipmentCode(equipment.getEquipmentCode());
        vo.setEquipmentName(equipment.getEquipmentName());
        vo.setEquipmentType(equipment.getEquipmentType());
        vo.setEquipmentStatus(equipment.getStatus());
        vo.setSeverity(severity);
        vo.setMatchedRule(matched.name);
        vo.setPossibleCauses(new ArrayList<>(matched.causes));
        vo.setCheckSteps(new ArrayList<>(matched.steps));
        vo.setSuggestedParts(new ArrayList<>(matched.parts));
        vo.setSafetyTips(new ArrayList<>(matched.safetyTips));
        vo.setRiskLevel(resolveRisk(desc, severity));
        vo.setDiagnosisTime(LocalDateTime.now().withNano(0));
        List<FaultVO> cases = faultMapper.selectRecentByEquipment(equipment.getEquipmentId(), 5);
        vo.setSimilarCases(cases == null ? new ArrayList<>() : cases);
        vo.setSummary("根据设备「" + equipment.getEquipmentCode() + " " + equipment.getEquipmentName()
                + "」（" + equipment.getEquipmentType() + "）与故障描述，系统命中诊断规则「" + matched.name
                + "」，初步评估风险等级为「" + vo.getRiskLevel() + "」。建议按排查步骤逐项确认后再更换备件。");
        return vo;
    }

    private String resolveRisk(String desc, int severity) {
        for (String kw : highRiskKeywords) {
            if (desc.contains(kw)) {
                return "高";
            }
        }
        if (severity >= 3) {
            return "高";
        }
        if (severity == 2 || desc.contains("无法开机") || desc.contains("停机") || desc.contains("冒")) {
            return "中";
        }
        return "低";
    }

    private static final List<String> highRiskKeywords = Arrays.asList(
            "冒烟", "焦味", "漏电", "触电", "起火", "着火", "火花", "异常高温", "烫手");

    private Rule fallbackRule(String equipmentType) {
        for (Rule rule : rules) {
            if ("默认".equals(rule.name)) {
                return rule;
            }
        }
        return new Rule("通用排查", "通用", Collections.<String>emptyList(),
                Arrays.asList("供电或线路松动", "设备长时间运行后死机", "环境温湿度/粉尘影响", "设备老化或部件磨损"),
                Arrays.asList("检查电源指示灯与供电线路是否正常", "记录故障代码或现象后重启设备，观察是否复现",
                        "检查设备与工站/服务器的网络或串口连接", "查看同设备历史故障与近期保养记录",
                        "仍无法定位时，联系设备厂家并提供设备编码与故障现象"),
                Arrays.asList("电源适配器", "数据线/网线"),
                Arrays.asList("排查前先切断设备电源，禁止带电插拔接线", "更换部件前拍照记录原始接线位置"));
    }

    private List<Rule> buildRules() {
        List<Rule> list = new ArrayList<>();
        list.add(new Rule("电子秤称重异常",
                "电子秤",
                Arrays.asList("称重", "漂移", "不准", "归零", "空秤", "砝码", "重量", "跳变", "数值"),
                Arrays.asList("秤台有异物、积水或未水平放置导致零点偏移", "称重传感器过载/老化或限位螺栓顶死",
                        "传感器接线松动、受潮或标定参数漂移", "称重仪表电源不稳或接地不良"),
                Arrays.asList("清空秤台并擦拭干净，确认秤台水平、限位螺栓留有间隙，重新执行归零",
                        "用标准砝码进行多点校准，记录空秤与满载读数偏差",
                        "断电后检查传感器接线端子是否松动、受潮或破损，恢复后复测",
                        "若校准无效且读数持续漂移，更换称重传感器并重新标定",
                        "复测 3 次以上并填写维修报告"),
                Arrays.asList("称重传感器", "称重仪表连接线", "秤台限位件"),
                Arrays.asList("禁止带电插拔称重传感器线缆，避免损坏仪表", "校准需使用在有效期内的标准砝码")));
        list.add(new Rule("PAD 触摸屏无响应",
                "PAD",
                Arrays.asList("触摸", "无响应", "黑屏", "死机", "卡顿", "无法录入", "屏幕", "花屏", "开不了机"),
                Arrays.asList("设备电量耗尽或电源适配器接触不良", "系统运行卡死、存储空间不足或应用无响应",
                        "触摸屏排线松动/屏幕总成损坏", "外接 USB/串口设备占用或驱动异常"),
                Arrays.asList("检查电量与电源适配器指示，使用原装适配器充电 10 分钟后尝试开机",
                        "长按电源键 10 秒强制重启，观察是否能进入系统",
                        "拔除外接设备后重启，确认触摸与录入是否恢复",
                        "检查屏幕是否有裂纹、进水或排线松动，必要时更换触摸屏总成",
                        "备份数据后恢复出厂或重装应用，仍异常则报修"),
                Arrays.asList("电源适配器", "PAD 触摸屏总成", "USB 数据线"),
                Arrays.asList("强制重启前先保存已录入的检验/报工数据", "禁止在潮湿环境插拔电源")));
        list.add(new Rule("条码打印机打印异常",
                "条码打印机",
                Arrays.asList("打印", "卡纸", "色带", "碳带", "标签", "条码不清", "走纸", "缺纸", "打印头"),
                Arrays.asList("色带/碳带耗尽、装反或与标签不匹配", "打印头有胶渍、灰尘或磨损",
                        "标签纸安装偏移、纸卷卡纸或走纸传感器脏污", "打印温度/浓度参数设置不当"),
                Arrays.asList("检查标签纸与色带余量，确认安装路径与正反面正确",
                        "断电后用无水酒精清洁打印头和胶辊，待干燥后装回",
                        "清理走纸通道和传感器灰尘，重新校准纸张定位",
                        "调整打印浓度/速度后试打一张，检查条码清晰度与尺寸",
                        "仍无法走纸时检查驱动与接口线缆"),
                Arrays.asList("色带/碳带", "标签纸", "打印头", "USB 数据线"),
                Arrays.asList("清洁打印头必须在断电冷却后进行，防止烫伤", "禁止用硬物刮擦打印头")));
        list.add(new Rule("读卡器刷卡无反应",
                "读卡器",
                Arrays.asList("读卡", "刷卡", "感应", "卡片", "工牌", "读不到", "无法识别"),
                Arrays.asList("读卡器 USB/串口线松动或供电不足", "读卡器驱动/采集服务未启动或端口被占用",
                        "卡片消磁、损坏或类型不匹配", "读卡器天线接触不良或安装距离过远"),
                Arrays.asList("检查读卡器指示灯状态，重新插拔 USB/串口线并确认供电",
                        "在设备管理中查看采集日志是否有刷卡上报，确认采集服务运行正常",
                        "使用备用工牌测试，排除卡片损坏或消磁",
                        "清洁读卡器感应区，确认卡片贴近读卡区 3cm 内",
                        "更换读卡器交叉验证，确认是否为硬件故障"),
                Arrays.asList("USB 数据线", "读卡器", "工牌卡片"),
                Arrays.asList("插拔串口线前先停止采集服务，避免端口锁死")));
        list.add(new Rule("扫码枪无法扫码",
                "扫码枪",
                Arrays.asList("扫码", "扫描", "扫不出", "识别不了", "条码", "扫码枪"),
                Arrays.asList("扫码枪未对焦、距离过远或处于连续扫描模式卡死",
                        "标签条码破损、反光或打印对比度不足", "USB 线松动/供电不足或接口模式不匹配",
                        "扫码枪配置被误改或驱动异常"),
                Arrays.asList("重启扫码枪并恢复默认配置，确认蜂鸣提示正常",
                        "调整扫码距离（10-30cm）与角度，用清晰条码测试",
                        "重新插拔 USB 线并更换接口，确认系统识别为键盘/HID 模式",
                        "清洁扫描窗口，检查标签打印质量",
                        "交叉测试仍失败时更换扫码枪"),
                Arrays.asList("扫码枪数据线", "扫码枪"),
                Arrays.asList("禁止用尖锐物刮擦扫描窗口", "恢复出厂配置前记录当前接口模式")));
        list.add(new Rule("网络/数据采集通信异常",
                "通用",
                Arrays.asList("通信", "网络", "掉线", "离线", "上传", "采集失败", "连接不上", "超时", "无数据"),
                Arrays.asList("网线/交换机端口松动或 Wi-Fi 信号弱", "设备 IP/端口配置变更或与服务器不在同一网段",
                        "采集网关/服务进程异常退出", "防火墙策略拦截或设备断电离线"),
                Arrays.asList("检查设备电源与网络指示灯，确认网线两端插紧",
                        "在设备上 ping 服务器 IP，确认网络连通性",
                        "核对设备 IP、端口与采集配置是否一致",
                        "重启采集服务并查看采集日志/最近上报时间",
                        "检查服务器防火墙端口放行情况"),
                Arrays.asList("网线", "交换机/路由器", "采集网关电源"),
                Arrays.asList("改动网络配置前记录原 IP/端口", "禁止私自将设备接入未知网络")));
        list.add(new Rule("设备供电/无法开机",
                "通用",
                Arrays.asList("无法开机", "不开机", "没电", "充电", "电源", "断电", "指示灯不亮"),
                Arrays.asList("电源适配器/电源线损坏或插头接触不良", "设备电池耗尽或电池老化",
                        "设备电源开关/保险管异常", "供电插座无电或空开跳闸"),
                Arrays.asList("检查供电插座与空开状态，更换已知正常的插座测试",
                        "检查电源适配器指示与接头，必要时用万用表测量输出电压",
                        "更换同规格电源适配器/充电 15 分钟后尝试开机",
                        "检查设备电源开关与保险管，仍无法开机再报修"),
                Arrays.asList("电源适配器", "电源线", "电池"),
                Arrays.asList("测量电压前确认万用表档位，防止短路", "禁止使用非原装大功率适配器")));
        list.add(new Rule("设备过热/电气安全隐患",
                "通用",
                Arrays.asList("冒烟", "焦味", "漏电", "触电", "起火", "着火", "火花", "过热", "烫手", "异常高温"),
                Arrays.asList("散热孔堵塞、风扇停转或环境温度过高", "电源模块/线缆老化短路",
                        "设备长期超负荷运行或内部积尘", "接地不良导致漏电"),
                Arrays.asList("立即切断设备电源并悬挂停电检修标识，禁止继续通电",
                        "疏散周边人员，若已起火先使用干粉灭火器并上报安全负责人",
                        "检查散热孔/风扇是否积尘堵转，清理后再通电观察",
                        "检查电源线与接地线是否破损、发热变色，必要时更换电源模块",
                        "排除隐患后空载试运行 10 分钟，确认温升正常再恢复生产"),
                Arrays.asList("电源模块", "散热风扇", "电源线"),
                Arrays.asList("严禁带电拆机或用水扑救电气火灾", "存在焦味/冒烟时不得直接重新上电")));
        list.add(new Rule("默认",
                "通用",
                Collections.<String>emptyList(),
                Arrays.asList("供电或线路松动", "设备长时间运行后死机", "环境温湿度/粉尘影响", "设备老化或部件磨损"),
                Arrays.asList("确认设备电源与指示灯状态，检查接线是否松动",
                        "记录故障现象/故障代码，重启后观察是否复现",
                        "检查设备与工站/服务器的连接及采集数据是否正常",
                        "查看同设备历史故障与保养记录，判断是否为重复故障",
                        "仍无法定位时联系设备厂家，并提供设备编码与故障现象"),
                Arrays.asList("电源适配器", "数据线/网线"),
                Arrays.asList("排查前先切断设备电源，禁止带电插拔接线", "更换部件前拍照记录原始接线位置")));
        return list;
    }

    private static class Rule {
        private final String name;
        private final String equipmentType;
        private final List<String> keywords;
        private final List<String> causes;
        private final List<String> steps;
        private final List<String> parts;
        private final List<String> safetyTips;

        private Rule(String name, String equipmentType, List<String> keywords, List<String> causes,
                     List<String> steps, List<String> parts, List<String> safetyTips) {
            this.name = name;
            this.equipmentType = equipmentType;
            this.keywords = keywords;
            this.causes = causes;
            this.steps = steps;
            this.parts = parts;
            this.safetyTips = safetyTips;
        }

        private int score(String desc, String actualType) {
            if ("默认".equals(name)) {
                return 0;
            }
            int score = 0;
            for (String kw : keywords) {
                if (desc.contains(kw)) {
                    score += 2;
                }
            }
            if (score > 0 && actualType != null && actualType.equals(equipmentType)) {
                score += 1;
            }
            return score;
        }
    }
}
