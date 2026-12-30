package com.aquames.module.collection.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.collection.adapter.ModbusMasterAdapter;
import com.aquames.module.collection.adapter.RecordParser;
import com.aquames.module.collection.config.CollectProperties;
import com.aquames.module.collection.dto.CollectRecordAddDTO;
import com.aquames.module.collection.dto.CollectRecordQueryDTO;
import com.aquames.module.collection.entity.ColRecord;
import com.aquames.module.collection.mapper.CollectionRecordMapper;
import com.aquames.module.collection.service.CollectionService;
import com.aquames.module.collection.task.CollectRuntime;
import com.aquames.module.collection.vo.CollectPollResultVO;
import com.aquames.module.collection.vo.CollectRecordVO;
import com.aquames.module.collection.vo.CollectReplayResultVO;
import com.aquames.module.collection.vo.CollectionConfigVO;
import com.aquames.module.equipment.entity.EqmEquipment;
import com.aquames.module.equipment.mapper.EquipmentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 数据采集服务实现。
 * <p>
 * 业务口径（与《设计规格说明书》3.4.36 及 README 第 6 节一致）：
 * <ol>
 *     <li>采集类型：1 卡号 / 2 重量 / 3 盘数；数据来源：1 Modbus 轮询 / 2 CSV 回放 / 3 手工补录；记录状态：0 正常 / 1 解析失败 / 2 已作废；</li>
 *     <li>station_id 必须为 org_type=6 的正常工位；设备可空，非空时须存在且未停用/报废；</li>
 *     <li>原始值解析：卡号为 16 位寄存器整数→十进制卡号；重量为 16 位寄存器整数（克）→÷1000 保留 3 位小数（kg）；盘数为 16 位寄存器整数→十进制整数（盘）；</li>
 *     <li>手工补录来源固定 3、状态固定 0；允许只填解析值（按类型校验规范化）或原始值（后台解析），两者都填时须一致；采集时间缺省当前时间、不得晚于当前时间 + 5 分钟；</li>
 *     <li>CSV 回放来源固定 2；结构校验失败的行跳过并记入 errors；仅原始值解析失败的行仍入库但 status=1 解析失败并计入 parseFailCount；</li>
 *     <li>Modbus 轮询来源固定 1，按 application-collect.yml 中 slaves 逐从站读取保持寄存器并入库；定时任务仅在 aquames.collect.enabled=true 时注册。</li>
 * </ol>
 */
@Service
public class CollectionServiceImpl implements CollectionService {

    private static final int CSV_MAX_ROWS = 1000;
    private static final int RAW_MAX_LEN = 100;
    private static final int REMARK_MAX_LEN = 500;

    /** 严格日期/时间格式：拒绝 2026-02-30 这类不存在的日期（SMART 解析会顺延为 2 月 28 日）。 */
    private static final DateTimeFormatter STRICT_DATE = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter STRICT_DATE_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    private static final List<String> STATION_KEYS = Arrays.asList(
            "station", "stationid", "stationcode", "工位", "工位id", "工位编码", "工位名称");
    private static final List<String> EQUIPMENT_KEYS = Arrays.asList(
            "equipment", "equipmentid", "equipmentcode", "设备", "设备id", "设备编码", "设备名称");
    private static final List<String> TYPE_KEYS = Arrays.asList("collecttype", "type", "采集类型");
    private static final List<String> RAW_KEYS = Arrays.asList("rawvalue", "raw", "原始值");
    private static final List<String> PARSED_KEYS = Arrays.asList("parsedvalue", "parsed", "解析值");
    private static final List<String> SLAVE_KEYS = Arrays.asList("slaveid", "slave", "从站地址", "从站");
    private static final List<String> REGISTER_KEYS = Arrays.asList("registeraddr", "register", "寄存器地址", "寄存器");
    private static final List<String> TIME_KEYS = Arrays.asList("collecttime", "time", "采集时间");
    private static final List<String> REMARK_KEYS = Arrays.asList("remark", "备注");

    private final CollectionRecordMapper recordMapper;
    private final EquipmentMapper equipmentMapper;
    private final RecordParser recordParser;
    private final ModbusMasterAdapter modbusMasterAdapter;
    private final CollectProperties properties;
    private final CollectRuntime runtime;

    public CollectionServiceImpl(CollectionRecordMapper recordMapper, EquipmentMapper equipmentMapper,
                                 RecordParser recordParser, ModbusMasterAdapter modbusMasterAdapter,
                                 CollectProperties properties, CollectRuntime runtime) {
        this.recordMapper = recordMapper;
        this.equipmentMapper = equipmentMapper;
        this.recordParser = recordParser;
        this.modbusMasterAdapter = modbusMasterAdapter;
        this.properties = properties;
        this.runtime = runtime;
    }

    @Override
    public PageResult<CollectRecordVO> pageRecords(CollectRecordQueryDTO query) {
        query.setStationKeyword(trimToNull(query.getStationKeyword()));
        query.setEquipmentKeyword(trimToNull(query.getEquipmentKeyword()));
        validateDateRange(query);
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<CollectRecordVO> list = recordMapper.selectRecordList(query);
        PageInfo<CollectRecordVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addManual(CollectRecordAddDTO dto) {
        Integer collectType = dto.getCollectType();
        if (collectType == null || (collectType != Constants.COLLECT_TYPE_CARD
                && collectType != Constants.COLLECT_TYPE_WEIGHT
                && collectType != Constants.COLLECT_TYPE_COUNT)) {
            throw new BusinessException("采集类型只能为卡号(1)、重量(2)或盘数(3)");
        }
        BasOrganization station = validateStation(dto.getStationId());
        validateEquipment(dto.getEquipmentId());
        if (dto.getSlaveId() != null && (dto.getSlaveId() < 1 || dto.getSlaveId() > 247)) {
            throw new BusinessException("从站地址必须在 1~247 之间");
        }
        if (dto.getRegisterAddr() != null && (dto.getRegisterAddr() < 0 || dto.getRegisterAddr() > 65535)) {
            throw new BusinessException("寄存器地址必须在 0~65535 之间");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime collectTime = parseCollectTime(dto.getCollectTime(), now);

        String raw = trimToNull(dto.getRawValue());
        String parsed = trimToNull(dto.getParsedValue());
        if (raw != null && raw.length() > RAW_MAX_LEN) {
            throw new BusinessException("原始值不能超过 100 个字符");
        }
        if (parsed != null && parsed.length() > RAW_MAX_LEN) {
            throw new BusinessException("解析值不能超过 100 个字符");
        }
        String remark = trimToNull(dto.getRemark());
        if (remark != null && remark.length() > REMARK_MAX_LEN) {
            throw new BusinessException("备注不能超过 500 个字符");
        }
        if (raw == null && parsed == null) {
            throw new BusinessException("原始值和解析值至少填写一项");
        }

        RecordParser.ParsedResult parsedResult;
        if (raw != null) {
            parsedResult = recordParser.parseRaw(collectType, raw);
            if (!parsedResult.isSuccess()) {
                throw new BusinessException(parsedResult.getError());
            }
            if (parsed != null) {
                RecordParser.ParsedResult check = recordParser.normalizeParsed(collectType, parsed);
                if (!check.isSuccess()) {
                    throw new BusinessException(check.getError());
                }
                if (!parsedResult.getParsedValue().equals(check.getParsedValue())) {
                    throw new BusinessException("原始值解析结果与手工解析值不一致（原始值解析为 " + parsedResult.getParsedValue() + "）");
                }
            }
        } else {
            parsedResult = recordParser.normalizeParsed(collectType, parsed);
            if (!parsedResult.isSuccess()) {
                throw new BusinessException(parsedResult.getError());
            }
        }

        String operator = SecurityUtils.getCurrentUsername();
        ColRecord record = new ColRecord();
        record.setStationId(station.getOrgId());
        record.setEquipmentId(dto.getEquipmentId());
        record.setSlaveId(dto.getSlaveId());
        record.setRegisterAddr(dto.getRegisterAddr());
        record.setCollectType(collectType);
        record.setRawValue(raw);
        record.setParsedValue(parsedResult.getParsedValue());
        record.setParsedUnit(parsedResult.getParsedUnit());
        record.setCollectTime(collectTime);
        record.setSource(Constants.COLLECT_SOURCE_MANUAL);
        record.setStatus(Constants.COLLECT_STATUS_NORMAL);
        record.setRemark(remark);
        record.setCreateBy(operator);
        record.setCreateTime(now);
        record.setUpdateBy(operator);
        record.setUpdateTime(now);
        recordMapper.insert(record);
        return record.getRecordId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CollectReplayResultVO replayCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要回放的 CSV 文件");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!filename.endsWith(".csv")) {
            throw new BusinessException("CSV 回放仅支持 .csv 文件");
        }
        String content;
        try {
            byte[] bytes = file.getBytes();
            content = new String(bytes, StandardCharsets.UTF_8);
            if (content.indexOf('\uFFFD') >= 0) {
                // 兼容 Windows Excel 另存的 GBK CSV
                content = new String(bytes, Charset.forName("GBK"));
            }
        } catch (IOException e) {
            throw new BusinessException("读取回放文件失败");
        }
        if (!content.isEmpty() && content.charAt(0) == '\uFEFF') {
            content = content.substring(1);
        }
        if (content.trim().isEmpty()) {
            throw new BusinessException("回放文件内容为空");
        }

        List<List<String>> table = parseCsvTable(content);
        Map<String, Integer> headerIndex = new LinkedHashMap<>();
        List<String> header = table.get(0);
        for (int col = 0; col < header.size(); col++) {
            String h = normalizeHeader(header.get(col));
            if (!h.isEmpty() && !headerIndex.containsKey(h)) {
                headerIndex.put(h, col);
            }
        }
        Integer stationCol = findCol(headerIndex, STATION_KEYS);
        Integer equipmentCol = findCol(headerIndex, EQUIPMENT_KEYS);
        Integer typeCol = findCol(headerIndex, TYPE_KEYS);
        Integer rawCol = findCol(headerIndex, RAW_KEYS);
        Integer parsedCol = findCol(headerIndex, PARSED_KEYS);
        Integer slaveCol = findCol(headerIndex, SLAVE_KEYS);
        Integer registerCol = findCol(headerIndex, REGISTER_KEYS);
        Integer timeCol = findCol(headerIndex, TIME_KEYS);
        Integer remarkCol = findCol(headerIndex, REMARK_KEYS);
        if (stationCol == null || typeCol == null || (rawCol == null && parsedCol == null)) {
            throw new BusinessException("CSV 表头须包含工位、采集类型、原始值（或解析值）列，"
                    + "例如 station_code,equipment_code,collect_type,raw_value,slave_id,register_addr,collect_time,remark");
        }
        int total = table.size() - 1;
        if (total > CSV_MAX_ROWS) {
            throw new BusinessException("单次最多回放 " + CSV_MAX_ROWS + " 条采集记录");
        }

        List<BasOrganization> stations = recordMapper.selectStations();
        List<EqmEquipment> equipments = equipmentMapper.selectOptions(null);
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        CollectReplayResultVO result = new CollectReplayResultVO();
        result.setTotal(total);

        for (int r = 1; r < table.size(); r++) {
            int rowNo = r + 1;
            List<String> line = table.get(r);
            try {
                String stationRef = cell(line, stationCol);
                if (stationRef == null) {
                    throw new BusinessException("工位不能为空");
                }
                BasOrganization station = resolveStation(stationRef, stations);
                if (station == null) {
                    throw new BusinessException("工位不存在：" + stationRef);
                }
                if (station.getStatus() != null && station.getStatus() != Constants.STATUS_NORMAL) {
                    throw new BusinessException("工位已停用：" + station.getOrgCode());
                }

                Long equipmentId = null;
                String eqRef = cell(line, equipmentCol);
                if (eqRef != null) {
                    EqmEquipment equipment = resolveEquipment(eqRef, equipments);
                    if (equipment == null) {
                        throw new BusinessException("设备不存在：" + eqRef);
                    }
                    checkEquipmentCollectable(equipment);
                    equipmentId = equipment.getEquipmentId();
                }

                String typeText = cell(line, typeCol);
                if (typeText == null) {
                    throw new BusinessException("采集类型不能为空");
                }
                Integer collectType = recordParser.parseTypeText(typeText);
                if (collectType == null) {
                    throw new BusinessException("采集类型只能为卡号(1)、重量(2)或盘数(3)");
                }
                Integer slaveId = parseOptionalInt(cell(line, slaveCol), 1, 247, "从站地址");
                Integer registerAddr = parseOptionalInt(cell(line, registerCol), 0, 65535, "寄存器地址");
                LocalDateTime collectTime = parseCollectTime(cell(line, timeCol), now);

                String raw = cell(line, rawCol);
                String parsed = cell(line, parsedCol);
                String remark = cell(line, remarkCol);
                if (raw != null && raw.length() > RAW_MAX_LEN) {
                    throw new BusinessException("原始值不能超过 100 个字符");
                }
                if (parsed != null && parsed.length() > RAW_MAX_LEN) {
                    throw new BusinessException("解析值不能超过 100 个字符");
                }
                if (remark != null && remark.length() > REMARK_MAX_LEN) {
                    throw new BusinessException("备注不能超过 500 个字符");
                }
                if (raw == null && parsed == null) {
                    throw new BusinessException("原始值和解析值至少填写一项");
                }

                int status;
                String parsedValue;
                String parsedUnit;
                String parseError = null;
                if (raw != null) {
                    RecordParser.ParsedResult pr = recordParser.parseRaw(collectType, raw);
                    if (pr.isSuccess()) {
                        status = Constants.COLLECT_STATUS_NORMAL;
                        parsedValue = pr.getParsedValue();
                        parsedUnit = pr.getParsedUnit();
                    } else {
                        status = Constants.COLLECT_STATUS_PARSE_FAIL;
                        parsedValue = null;
                        parsedUnit = null;
                        parseError = pr.getError();
                    }
                } else {
                    RecordParser.ParsedResult pr = recordParser.normalizeParsed(collectType, parsed);
                    if (!pr.isSuccess()) {
                        throw new BusinessException("解析值格式不正确：" + pr.getError());
                    }
                    status = Constants.COLLECT_STATUS_NORMAL;
                    parsedValue = pr.getParsedValue();
                    parsedUnit = pr.getParsedUnit();
                }

                String finalRemark = remark;
                if (parseError != null) {
                    String note = "原始值解析失败：" + parseError;
                    if (finalRemark == null) {
                        finalRemark = note;
                    } else if (finalRemark.length() + 1 + note.length() <= REMARK_MAX_LEN) {
                        finalRemark = finalRemark + "；" + note;
                    }
                }

                ColRecord record = new ColRecord();
                record.setStationId(station.getOrgId());
                record.setEquipmentId(equipmentId);
                record.setSlaveId(slaveId);
                record.setRegisterAddr(registerAddr);
                record.setCollectType(collectType);
                record.setRawValue(raw);
                record.setParsedValue(parsedValue);
                record.setParsedUnit(parsedUnit);
                record.setCollectTime(collectTime);
                record.setSource(Constants.COLLECT_SOURCE_CSV);
                record.setStatus(status);
                record.setRemark(finalRemark);
                record.setCreateBy(operator);
                record.setCreateTime(now);
                record.setUpdateBy(operator);
                record.setUpdateTime(now);
                recordMapper.insert(record);

                result.setSuccessCount(result.getSuccessCount() + 1);
                if (status == Constants.COLLECT_STATUS_NORMAL) {
                    result.setNormalCount(result.getNormalCount() + 1);
                } else {
                    result.setParseFailCount(result.getParseFailCount() + 1);
                    result.getErrors().add("第 " + rowNo + " 行：" + parseError + "，已保存为解析失败记录");
                }
            } catch (BusinessException e) {
                result.setFailCount(result.getFailCount() + 1);
                result.getErrors().add("第 " + rowNo + " 行：" + e.getMessage());
            }
        }
        return result;
    }

    @Override
    public CollectionConfigVO getConfig() {
        CollectionConfigVO vo = new CollectionConfigVO();
        vo.setEnabled(properties.isEnabled());
        vo.setPollIntervalMs(properties.getPollIntervalMs());

        CollectionConfigVO.SerialConfig sc = new CollectionConfigVO.SerialConfig();
        CollectProperties.Serial serial = properties.getSerial();
        sc.setPort(serial.getPort());
        sc.setBaudRate(serial.getBaudRate());
        sc.setDataBits(serial.getDataBits());
        sc.setStopBits(serial.getStopBits());
        sc.setParity(serial.getParity());
        vo.setSerial(sc);

        Map<Long, BasOrganization> stationMap = new HashMap<>();
        for (BasOrganization o : recordMapper.selectStations()) {
            stationMap.put(o.getOrgId(), o);
        }
        Map<Long, EqmEquipment> equipmentMap = new HashMap<>();
        for (EqmEquipment e : equipmentMapper.selectOptions(null)) {
            equipmentMap.put(e.getEquipmentId(), e);
        }
        List<CollectionConfigVO.SlaveConfig> slaveConfigs = new ArrayList<>();
        if (properties.getSlaves() != null) {
            for (CollectProperties.Slave slave : properties.getSlaves()) {
                CollectionConfigVO.SlaveConfig cfg = new CollectionConfigVO.SlaveConfig();
                cfg.setType(slave.getType());
                Integer collectType = recordParser.slaveTypeToCollectType(slave.getType());
                cfg.setTypeLabel(collectType == null ? "未知" : recordParser.typeLabel(collectType));
                cfg.setParseRule(parseRuleText(collectType));
                cfg.setSlaveId(slave.getSlaveId());
                cfg.setRegisterAddr(slave.getRegisterAddr());
                cfg.setRegisterCount(slave.getRegisterCount());
                cfg.setStationId(slave.getStationId());
                if (slave.getStationId() != null) {
                    BasOrganization station = stationMap.get(slave.getStationId());
                    if (station != null) {
                        cfg.setStationCode(station.getOrgCode());
                        cfg.setStationName(station.getOrgName());
                    }
                }
                cfg.setEquipmentId(slave.getEquipmentId());
                if (slave.getEquipmentId() != null) {
                    EqmEquipment eq = equipmentMap.get(slave.getEquipmentId());
                    if (eq != null) {
                        cfg.setEquipmentCode(eq.getEquipmentCode());
                        cfg.setEquipmentName(eq.getEquipmentName());
                    }
                }
                slaveConfigs.add(cfg);
            }
        }
        vo.setSlaves(slaveConfigs);

        CollectionConfigVO.RuntimeStatus rs = new CollectionConfigVO.RuntimeStatus();
        rs.setLastPollTime(runtime.getLastPollTime());
        rs.setLastSuccess(runtime.getLastSuccess());
        rs.setLastMessage(runtime.getLastMessage());
        rs.setLastSuccessCount(runtime.getLastSuccessCount());
        rs.setLastFailCount(runtime.getLastFailCount());
        rs.setPollCount(runtime.getPollCount());
        vo.setRuntime(rs);
        vo.setStats(recordMapper.selectStats());
        return vo;
    }

    @Override
    public synchronized CollectPollResultVO pollOnce() {
        LocalDateTime pollTime = LocalDateTime.now();
        List<CollectProperties.Slave> slaves = properties.getSlaves();
        if (slaves == null || slaves.isEmpty()) {
            String msg = "未配置 Modbus 从站，请检查 application-collect.yml";
            runtime.recordFailure(msg);
            throw new BusinessException(msg);
        }

        CollectPollResultVO result = new CollectPollResultVO();
        result.setPollTime(pollTime);
        result.setTotalSlaves(slaves.size());
        int success = 0;
        int fail = 0;
        List<String> errors = new ArrayList<>();
        String operator = SecurityUtils.getCurrentUsername();

        for (CollectProperties.Slave slave : slaves) {
            CollectPollResultVO.PollDetail detail = new CollectPollResultVO.PollDetail();
            detail.setType(slave.getType());
            Integer collectType = recordParser.slaveTypeToCollectType(slave.getType());
            detail.setTypeLabel(collectType == null ? "未知" : recordParser.typeLabel(collectType));
            detail.setSlaveId(slave.getSlaveId());
            detail.setStationId(slave.getStationId());
            detail.setEquipmentId(slave.getEquipmentId());
            try {
                if (collectType == null) {
                    throw new BusinessException("未知采集类型：" + slave.getType() + "（仅支持 card/weight/count）");
                }
                if (slave.getStationId() == null) {
                    throw new BusinessException("从站未配置关联工位 station-id");
                }
                BasOrganization station = validateStation(slave.getStationId());
                EqmEquipment equipment = validateEquipment(slave.getEquipmentId());
                String raw = modbusMasterAdapter.readHoldingRegistersAsRaw(slave);
                detail.setRawValue(raw);

                RecordParser.ParsedResult pr = recordParser.parseRaw(collectType, raw);
                ColRecord record = new ColRecord();
                record.setStationId(station.getOrgId());
                record.setEquipmentId(equipment == null ? null : equipment.getEquipmentId());
                record.setSlaveId(slave.getSlaveId());
                record.setRegisterAddr(slave.getRegisterAddr());
                record.setCollectType(collectType);
                record.setRawValue(raw);
                record.setCollectTime(pollTime);
                record.setSource(Constants.COLLECT_SOURCE_MODBUS);
                record.setCreateBy(operator);
                record.setCreateTime(pollTime);
                record.setUpdateBy(operator);
                record.setUpdateTime(pollTime);
                if (pr.isSuccess()) {
                    record.setParsedValue(pr.getParsedValue());
                    record.setParsedUnit(pr.getParsedUnit());
                    record.setStatus(Constants.COLLECT_STATUS_NORMAL);
                    record.setRemark("Modbus 轮询采集");
                } else {
                    record.setStatus(Constants.COLLECT_STATUS_PARSE_FAIL);
                    String note = "原始值解析失败：" + pr.getError();
                    record.setRemark(note.length() > REMARK_MAX_LEN ? note.substring(0, REMARK_MAX_LEN) : note);
                }
                recordMapper.insert(record);
                detail.setRecordId(record.getRecordId());
                detail.setParsedValue(record.getParsedValue());
                detail.setParsedUnit(record.getParsedUnit());
                if (pr.isSuccess()) {
                    success++;
                    detail.setSuccess(true);
                    detail.setMessage("采集成功");
                } else {
                    fail++;
                    detail.setSuccess(false);
                    detail.setMessage("解析失败：" + pr.getError());
                    errors.add("从站 " + slave.getSlaveId() + "：" + pr.getError());
                }
            } catch (BusinessException e) {
                fail++;
                detail.setSuccess(false);
                detail.setMessage(e.getMessage());
                errors.add("从站 " + slave.getSlaveId() + "：" + e.getMessage());
            } catch (Exception e) {
                fail++;
                String msg = e.getMessage() == null || e.getMessage().trim().isEmpty() ? e.getClass().getSimpleName() : e.getMessage();
                detail.setSuccess(false);
                detail.setMessage("采集异常：" + msg);
                errors.add("从站 " + slave.getSlaveId() + "：" + msg);
            }
            result.getDetails().add(detail);
        }

        result.setSuccessCount(success);
        result.setFailCount(fail);
        String summary = "成功 " + success + " 个，失败 " + fail + " 个";
        if (!errors.isEmpty()) {
            summary = summary + "：" + errors.get(0);
        }
        runtime.record(pollTime, success, fail, summary);
        return result;
    }

    private String parseRuleText(Integer collectType) {
        if (collectType == null) {
            return "未知类型（仅支持 card/weight/count）";
        }
        switch (collectType) {
            case Constants.COLLECT_TYPE_CARD:
                return "16 位寄存器整数 → 十进制卡号，无单位（0x03E9→1001）";
            case Constants.COLLECT_TYPE_WEIGHT:
                return "16 位寄存器整数（克）→ ÷1000 保留 3 位小数，单位 kg（0x092E→2.350）";
            case Constants.COLLECT_TYPE_COUNT:
                return "16 位寄存器整数 → 盘数整数，单位 盘（0x000C→12）";
            default:
                return "未知类型";
        }
    }

    private void validateDateRange(CollectRecordQueryDTO query) {
        String start = trimToNull(query.getStartDate());
        String end = trimToNull(query.getEndDate());
        LocalDate startDate = null;
        LocalDate endDate = null;
        if (start != null) {
            try {
                startDate = LocalDate.parse(start, STRICT_DATE);
            } catch (DateTimeParseException e) {
                throw new BusinessException("开始日期格式应为 yyyy-MM-dd");
            }
            query.setStartDate(start);
        } else {
            query.setStartDate(null);
        }
        if (end != null) {
            try {
                endDate = LocalDate.parse(end, STRICT_DATE);
            } catch (DateTimeParseException e) {
                throw new BusinessException("结束日期格式应为 yyyy-MM-dd");
            }
            query.setEndDate(end);
        } else {
            query.setEndDate(null);
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
    }

    private LocalDateTime parseCollectTime(String text, LocalDateTime now) {
        String s = trimToNull(text);
        if (s == null) {
            return now;
        }
        s = s.replace('T', ' ');
        if (s.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) {
            s = s + ":00";
        }
        if (!s.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
            throw new BusinessException("采集时间格式应为 yyyy-MM-dd HH:mm:ss");
        }
        LocalDateTime time;
        try {
            time = LocalDateTime.parse(s, STRICT_DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new BusinessException("采集时间格式应为 yyyy-MM-dd HH:mm:ss");
        }
        if (time.isAfter(now.plusMinutes(5))) {
            throw new BusinessException("采集时间不能晚于当前时间");
        }
        return time;
    }

    private BasOrganization validateStation(Long stationId) {
        if (stationId == null) {
            throw new BusinessException("工位不能为空");
        }
        BasOrganization org = recordMapper.selectStationById(stationId);
        if (org == null) {
            throw new BusinessException("工位不存在");
        }
        if (org.getOrgType() == null || org.getOrgType() != Constants.ORG_TYPE_WORKSTATION) {
            throw new BusinessException("所选组织不是工位（必须为第 6 级工位）");
        }
        if (org.getStatus() != null && org.getStatus() != Constants.STATUS_NORMAL) {
            throw new BusinessException("工位已停用：" + org.getOrgCode());
        }
        return org;
    }

    private EqmEquipment validateEquipment(Long equipmentId) {
        if (equipmentId == null) {
            return null;
        }
        EqmEquipment equipment = equipmentMapper.selectById(equipmentId);
        if (equipment == null) {
            throw new BusinessException("采集设备不存在");
        }
        checkEquipmentCollectable(equipment);
        return equipment;
    }

    private void checkEquipmentCollectable(EqmEquipment equipment) {
        if (equipment.getStatus() != null
                && (equipment.getStatus() == Constants.EQUIP_STATUS_DISABLED
                || equipment.getStatus() == Constants.EQUIP_STATUS_SCRAPPED)) {
            throw new BusinessException("采集设备已停用或报废，不能采集：" + equipment.getEquipmentCode());
        }
    }

    private Integer parseOptionalInt(String text, int min, int max, String label) {
        String s = trimToNull(text);
        if (s == null) {
            return null;
        }
        int value;
        try {
            value = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new BusinessException(label + "应为整数");
        }
        if (value < min || value > max) {
            throw new BusinessException(label + "必须在 " + min + "~" + max + " 之间");
        }
        return value;
    }

    private BasOrganization resolveStation(String ref, List<BasOrganization> stations) {
        String t = ref.trim();
        if (t.matches("\\d+") && t.length() <= 18) {
            long id = Long.parseLong(t);
            for (BasOrganization o : stations) {
                if (o.getOrgId() != null && o.getOrgId() == id) {
                    return o;
                }
            }
            return null;
        }
        for (BasOrganization o : stations) {
            if ((o.getOrgCode() != null && o.getOrgCode().equalsIgnoreCase(t))
                    || (o.getOrgName() != null && o.getOrgName().equals(t))) {
                return o;
            }
        }
        return null;
    }

    private EqmEquipment resolveEquipment(String ref, List<EqmEquipment> equipments) {
        String t = ref.trim();
        if (t.matches("\\d+") && t.length() <= 18) {
            long id = Long.parseLong(t);
            for (EqmEquipment e : equipments) {
                if (e.getEquipmentId() != null && e.getEquipmentId() == id) {
                    return e;
                }
            }
            return null;
        }
        for (EqmEquipment e : equipments) {
            if ((e.getEquipmentCode() != null && e.getEquipmentCode().equalsIgnoreCase(t))
                    || (e.getEquipmentName() != null && e.getEquipmentName().equals(t))) {
                return e;
            }
        }
        return null;
    }

    private String normalizeHeader(String header) {
        if (header == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String s = header.replace("\uFEFF", "").trim().toLowerCase(Locale.ROOT);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '_' || c == '-' || Character.isWhitespace(c)) {
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private Integer findCol(Map<String, Integer> headerIndex, List<String> aliases) {
        for (String alias : aliases) {
            Integer col = headerIndex.get(alias);
            if (col != null) {
                return col;
            }
        }
        return null;
    }

    private String cell(List<String> line, Integer col) {
        if (col == null || col < 0 || col >= line.size()) {
            return null;
        }
        return trimToNull(line.get(col));
    }

    private List<List<String>> parseCsvTable(String content) {
        List<List<String>> table = new ArrayList<>();
        List<String> current = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '"' && inQuotes && i + 1 < content.length() && content.charAt(i + 1) == '"') {
                sb.append('"');
                i++;
            } else if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                current.add(sb.toString().trim());
                sb.setLength(0);
            } else if ((c == '\n' || c == '\r') && !inQuotes) {
                if (c == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                    i++;
                }
                current.add(sb.toString().trim());
                sb.setLength(0);
                if (!(current.size() == 1 && current.get(0).isEmpty())) {
                    table.add(new ArrayList<>(current));
                }
                current.clear();
            } else {
                sb.append(c);
            }
        }
        if (sb.length() > 0 || !current.isEmpty()) {
            current.add(sb.toString().trim());
            if (!(current.size() == 1 && current.get(0).isEmpty())) {
                table.add(new ArrayList<>(current));
            }
        }
        if (table.size() < 2) {
            throw new BusinessException("CSV 文件至少需要表头行与一行数据");
        }
        return table;
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
