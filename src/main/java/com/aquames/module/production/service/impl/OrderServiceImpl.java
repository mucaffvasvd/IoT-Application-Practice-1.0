package com.aquames.module.production.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.DateUtils;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.mapper.MaterialMapper;
import com.aquames.module.production.dto.OrderQueryDTO;
import com.aquames.module.production.dto.OrderSaveDTO;
import com.aquames.module.production.entity.ProductionOrder;
import com.aquames.module.production.mapper.OrderMapper;
import com.aquames.module.production.service.OrderService;
import com.aquames.module.production.vo.OrderImportResultVO;
import com.aquames.module.production.vo.OrderVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 模拟订单服务实现：订单 CRUD、取消（状态置 4）与 CSV/JSON 导入。
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final int IMPORT_MAX_ROWS = 500;

    private static final List<String> ORDER_NO_KEYS = Arrays.asList("orderno", "order_no", "订单号", "订单编号");
    private static final List<String> PRODUCT_CODE_KEYS = Arrays.asList("productcode", "product_code", "成品编码", "产品编码", "物料编码");
    private static final List<String> QTY_KEYS = Arrays.asList("qty", "quantity", "数量", "订单数量");
    private static final List<String> DELIVERY_DATE_KEYS = Arrays.asList("deliverydate", "delivery_date", "交货日期", "交期", "交付日期");
    private static final List<String> CUSTOMER_KEYS = Arrays.asList("customername", "customer_name", "客户名称", "客户");
    private static final List<String> REMARK_KEYS = Arrays.asList("remark", "备注");

    private final OrderMapper orderMapper;
    private final MaterialMapper materialMapper;
    private final ObjectMapper objectMapper;

    public OrderServiceImpl(OrderMapper orderMapper, MaterialMapper materialMapper, ObjectMapper objectMapper) {
        this.orderMapper = orderMapper;
        this.materialMapper = materialMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public PageResult<OrderVO> page(OrderQueryDTO query) {
        query.setOrderNo(trimToNull(query.getOrderNo()));
        query.setProductName(trimToNull(query.getProductName()));
        query.setCustomerName(trimToNull(query.getCustomerName()));
        query.setStartDate(normalizeDate(query.getStartDate()));
        query.setEndDate(normalizeDate(query.getEndDate()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<OrderVO> list = orderMapper.selectOrderList(query);
        PageInfo<OrderVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public List<OrderVO> options() {
        return orderMapper.selectOptions();
    }

    @Override
    public OrderVO getById(Long orderId) {
        OrderVO vo = orderMapper.selectOrderVoById(orderId);
        if (vo == null) {
            throw new BusinessException("订单不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(OrderSaveDTO dto) {
        String orderNo = dto.getOrderNo().trim();
        validateProduct(dto.getProductId());
        if (orderMapper.countByOrderNo(orderNo, null) > 0) {
            throw new BusinessException("订单号已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        ProductionOrder order = new ProductionOrder();
        order.setOrderNo(orderNo);
        order.setProductId(dto.getProductId());
        order.setQty(normalizeQty(dto.getQty()));
        order.setDeliveryDate(dto.getDeliveryDate());
        order.setCustomerName(trimToNull(dto.getCustomerName()));
        order.setSource(Constants.ORDER_SOURCE_MANUAL);
        order.setOrderStatus(Constants.ORDER_STATUS_NEW);
        order.setRemark(trimToNull(dto.getRemark()));
        order.setCreateBy(operator);
        order.setCreateTime(now);
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("订单号已存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(OrderSaveDTO dto) {
        if (dto.getOrderId() == null) {
            throw new BusinessException("订单ID不能为空");
        }
        ProductionOrder existing = orderMapper.selectByIdForUpdate(dto.getOrderId());
        if (existing == null) {
            throw new BusinessException("订单不存在");
        }
        if (existing.getOrderStatus() == null || existing.getOrderStatus() != Constants.ORDER_STATUS_NEW) {
            throw new BusinessException("仅待下工单状态的订单可修改");
        }
        if (orderMapper.countAllWorkOrderRef(existing.getOrderId()) > 0) {
            throw new BusinessException("订单已存在工单，不能修改订单信息，请先删除工单草稿");
        }
        String orderNo = dto.getOrderNo().trim();
        validateProduct(dto.getProductId());
        if (orderMapper.countByOrderNo(orderNo, existing.getOrderId()) > 0) {
            throw new BusinessException("订单号已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        ProductionOrder order = new ProductionOrder();
        order.setOrderId(existing.getOrderId());
        order.setOrderNo(orderNo);
        order.setProductId(dto.getProductId());
        order.setQty(normalizeQty(dto.getQty()));
        order.setDeliveryDate(dto.getDeliveryDate());
        order.setCustomerName(trimToNull(dto.getCustomerName()));
        order.setRemark(trimToNull(dto.getRemark()));
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        try {
            orderMapper.update(order);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("订单号已存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId) {
        ProductionOrder existing = orderMapper.selectByIdForUpdate(orderId);
        if (existing == null) {
            throw new BusinessException("订单不存在");
        }
        if (existing.getOrderStatus() == null || existing.getOrderStatus() != Constants.ORDER_STATUS_NEW) {
            throw new BusinessException("仅待下工单状态的订单可取消");
        }
        if (orderMapper.countAllWorkOrderRef(orderId) > 0) {
            throw new BusinessException("订单已存在工单，请先删除工单草稿");
        }
        orderMapper.updateStatus(orderId, Constants.ORDER_STATUS_CANCELLED,
                SecurityUtils.getCurrentUsername(), LocalDateTime.now());
    }

    @Override
    public OrderImportResultVO importOrders(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的 CSV 或 JSON 文件");
        }
        String content;
        try {
            content = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BusinessException("读取导入文件失败");
        }
        if (!content.isEmpty() && content.charAt(0) == '\uFEFF') {
            content = content.substring(1);
        }
        if (content.trim().isEmpty()) {
            throw new BusinessException("导入文件内容为空");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        List<Map<String, String>> rows;
        int firstRowNo;
        if (filename.endsWith(".json") || (!filename.endsWith(".csv") && content.trim().startsWith("["))) {
            rows = parseJsonRows(content);
            firstRowNo = 1;
        } else {
            rows = parseCsvRows(content);
            firstRowNo = 2;
        }
        if (rows.size() > IMPORT_MAX_ROWS) {
            throw new BusinessException("单次最多导入 " + IMPORT_MAX_ROWS + " 条订单");
        }
        OrderImportResultVO result = new OrderImportResultVO();
        result.setTotal(rows.size());
        if (rows.isEmpty()) {
            return result;
        }
        Map<String, BasMaterial> productMap = new HashMap<>();
        for (BasMaterial m : materialMapper.selectOptions(Constants.MATERIAL_TYPE_FINISHED, Constants.MATERIAL_ENABLED)) {
            productMap.put(m.getMaterialCode(), m);
        }
        Set<String> seenOrderNos = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        for (int i = 0; i < rows.size(); i++) {
            int rowNo = firstRowNo + i;
            try {
                importOneRow(rows.get(i), rowNo, productMap, seenOrderNos, now, operator, result);
            } catch (BusinessException e) {
                result.getErrors().add("第 " + rowNo + " 条：" + e.getMessage());
            } catch (DuplicateKeyException e) {
                result.getErrors().add("第 " + rowNo + " 条：订单号已存在");
            }
        }
        result.setFailCount(result.getErrors().size());
        result.setSuccessCount(result.getTotal() - result.getFailCount());
        return result;
    }

    private void importOneRow(Map<String, String> row, int rowNo, Map<String, BasMaterial> productMap,
                              Set<String> seenOrderNos, LocalDateTime now, String operator,
                              OrderImportResultVO result) {
        String orderNo = value(row, ORDER_NO_KEYS);
        if (orderNo == null) {
            throw new BusinessException("订单号不能为空");
        }
        if (orderNo.length() > 32) {
            throw new BusinessException("订单号不能超过 32 个字符");
        }
        if (!seenOrderNos.add(orderNo)) {
            throw new BusinessException("订单号在文件中重复");
        }
        if (orderMapper.countByOrderNo(orderNo, null) > 0) {
            throw new BusinessException("订单号已存在");
        }
        String productCode = value(row, PRODUCT_CODE_KEYS);
        if (productCode == null) {
            throw new BusinessException("成品编码不能为空");
        }
        BasMaterial product = productMap.get(productCode);
        if (product == null) {
            throw new BusinessException("成品编码「" + productCode + "」不存在或未启用");
        }
        String qtyText = value(row, QTY_KEYS);
        if (qtyText == null) {
            throw new BusinessException("数量不能为空");
        }
        BigDecimal qty;
        try {
            qty = new BigDecimal(qtyText);
        } catch (NumberFormatException e) {
            throw new BusinessException("数量格式不正确");
        }
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("数量必须大于 0");
        }
        String dateText = value(row, DELIVERY_DATE_KEYS);
        if (dateText == null) {
            throw new BusinessException("交货日期不能为空");
        }
        LocalDate deliveryDate;
        try {
            deliveryDate = DateUtils.parseDate(dateText);
        } catch (DateTimeParseException e) {
            throw new BusinessException("交货日期格式应为 yyyy-MM-dd");
        }
        String customerName = value(row, CUSTOMER_KEYS);
        if (customerName != null && customerName.length() > 100) {
            throw new BusinessException("客户名称不能超过 100 个字符");
        }
        String remark = value(row, REMARK_KEYS);
        if (remark != null && remark.length() > 500) {
            throw new BusinessException("备注不能超过 500 个字符");
        }
        ProductionOrder order = new ProductionOrder();
        order.setOrderNo(orderNo);
        order.setProductId(product.getMaterialId());
        order.setQty(normalizeQty(qty));
        order.setDeliveryDate(deliveryDate);
        order.setCustomerName(customerName);
        order.setSource(Constants.ORDER_SOURCE_IMPORT);
        order.setOrderStatus(Constants.ORDER_STATUS_NEW);
        order.setRemark(remark);
        order.setCreateBy(operator);
        order.setCreateTime(now);
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        orderMapper.insert(order);
    }

    /** JSON 支持数组，或 {"orders": [...]} 包装对象 */
    private List<Map<String, String>> parseJsonRows(String content) {
        try {
            JsonNode root = objectMapper.readTree(content);
            JsonNode arr = root;
            if (root != null && root.isObject()) {
                arr = root.get("orders");
            }
            if (arr == null || !arr.isArray()) {
                throw new BusinessException("JSON 须为订单数组，或包含 orders 数组字段的对象");
            }
            List<Map<String, String>> rows = new ArrayList<>();
            for (JsonNode node : arr) {
                if (node == null || !node.isObject()) {
                    throw new BusinessException("JSON 订单数组的元素须为对象");
                }
                Map<String, String> row = new LinkedHashMap<>();
                putJsonField(row, node, ORDER_NO_KEYS);
                putJsonField(row, node, PRODUCT_CODE_KEYS);
                putJsonField(row, node, QTY_KEYS);
                putJsonField(row, node, DELIVERY_DATE_KEYS);
                putJsonField(row, node, CUSTOMER_KEYS);
                putJsonField(row, node, REMARK_KEYS);
                rows.add(row);
            }
            return rows;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("JSON 文件格式不正确：" + e.getMessage());
        }
    }

    private void putJsonField(Map<String, String> row, JsonNode node, List<String> aliases) {
        // JSON 字段名大小写、下划线不敏感：orderNo / order_no / OrderNo 均可匹配
        Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            String normalizedField = normalizeKey(field.getKey());
            for (String alias : aliases) {
                if (normalizeKey(alias).equals(normalizedField)) {
                    JsonNode value = field.getValue();
                    if (value == null || value.isNull()) {
                        return;
                    }
                    String text = value.asText();
                    row.put(aliases.get(0), text == null ? null : text.trim());
                    return;
                }
            }
        }
    }

    private String normalizeKey(String key) {
        if (key == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (c == '_' || c == '-' || Character.isWhitespace(c)) {
                continue;
            }
            sb.append(Character.toLowerCase(c));
        }
        return sb.toString();
    }

    private List<Map<String, String>> parseCsvRows(String content) {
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
                table.add(current);
            }
        }
        if (table.size() < 2) {
            throw new BusinessException("CSV 文件至少需要表头行与一行数据");
        }
        Map<String, String> headerMap = new LinkedHashMap<>();
        List<String> header = table.get(0);
        List<String> allAliases = new ArrayList<>();
        allAliases.addAll(ORDER_NO_KEYS);
        allAliases.addAll(PRODUCT_CODE_KEYS);
        allAliases.addAll(QTY_KEYS);
        allAliases.addAll(DELIVERY_DATE_KEYS);
        allAliases.addAll(CUSTOMER_KEYS);
        allAliases.addAll(REMARK_KEYS);
        for (int col = 0; col < header.size(); col++) {
            String h = normalizeHeader(header.get(col));
            if (allAliases.contains(h) && !headerMap.containsKey(h)) {
                headerMap.put(h, String.valueOf(col));
            }
        }
        if (!hasAnyHeader(headerMap, ORDER_NO_KEYS) || !hasAnyHeader(headerMap, PRODUCT_CODE_KEYS)
                || !hasAnyHeader(headerMap, QTY_KEYS) || !hasAnyHeader(headerMap, DELIVERY_DATE_KEYS)) {
            throw new BusinessException("CSV 表头须包含订单号、成品编码、数量、交货日期（亦支持 orderNo,productCode,qty,deliveryDate）");
        }
        List<Map<String, String>> rows = new ArrayList<>();
        for (int r = 1; r < table.size(); r++) {
            List<String> line = table.get(r);
            Map<String, String> row = new LinkedHashMap<>();
            for (String canonical : Arrays.asList("orderno", "productcode", "qty", "deliverydate", "customername", "remark")) {
                String col = findHeaderCol(headerMap, canonical);
                if (col != null) {
                    int idx = Integer.parseInt(col);
                    row.put(canonical, idx < line.size() ? line.get(idx) : "");
                }
            }
            rows.add(row);
        }
        return rows;
    }

    private boolean hasAnyHeader(Map<String, String> headerMap, List<String> aliases) {
        for (String alias : aliases) {
            if (headerMap.containsKey(alias)) {
                return true;
            }
        }
        return false;
    }

    private String findHeaderCol(Map<String, String> headerMap, String canonical) {
        List<String> aliases;
        switch (canonical) {
            case "orderno": aliases = ORDER_NO_KEYS; break;
            case "productcode": aliases = PRODUCT_CODE_KEYS; break;
            case "qty": aliases = QTY_KEYS; break;
            case "deliverydate": aliases = DELIVERY_DATE_KEYS; break;
            case "customername": aliases = CUSTOMER_KEYS; break;
            default: aliases = REMARK_KEYS; break;
        }
        for (String alias : aliases) {
            if (headerMap.containsKey(alias)) {
                return headerMap.get(alias);
            }
        }
        return null;
    }

    private String normalizeHeader(String header) {
        if (header == null) {
            return "";
        }
        return header.replace("\uFEFF", "").trim().toLowerCase().replace(" ", "");
    }

    private String value(Map<String, String> row, List<String> aliases) {
        for (String alias : aliases) {
            String v = row.get(alias);
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return null;
    }

    private void validateProduct(Long productId) {
        BasMaterial product = materialMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("产品不存在");
        }
        if (product.getMaterialType() == null || product.getMaterialType() != Constants.MATERIAL_TYPE_FINISHED) {
            throw new BusinessException("订单产品必须为成品");
        }
        if (product.getStatus() == null || product.getStatus() != Constants.MATERIAL_ENABLED) {
            throw new BusinessException("产品「" + product.getMaterialName() + "」已停用，不能下订单");
        }
    }

    private BigDecimal normalizeQty(BigDecimal qty) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("订单数量必须大于 0");
        }
        return qty.setScale(4, RoundingMode.HALF_UP);
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private static String normalizeDate(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
