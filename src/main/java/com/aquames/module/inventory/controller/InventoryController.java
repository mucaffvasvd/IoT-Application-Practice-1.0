package com.aquames.module.inventory.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.inventory.dto.BatchAdjustDTO;
import com.aquames.module.inventory.dto.BatchCreateDTO;
import com.aquames.module.inventory.dto.BatchQueryDTO;
import com.aquames.module.inventory.dto.TransactionQueryDTO;
import com.aquames.module.inventory.service.InventoryService;
import com.aquames.module.inventory.vo.InvBatchVO;
import com.aquames.module.inventory.vo.InvTransactionVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 库存控制器：页面 /inventory/batch、/inventory/transaction，接口 /api/inventory/*。
 */
@Controller
public class InventoryController {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /* ---------------- 库存批次 ---------------- */

    @GetMapping("/inventory/batch")
    @RequiresPerm("inv:batch:query")
    public String batchPage(Model model) {
        model.addAttribute("pageTitle", "库存批次");
        return "inventory/batch/list";
    }

    @GetMapping("/api/inventory/batch/page")
    @RequiresPerm("inv:batch:query")
    @ResponseBody
    public Result<PageResult<InvBatchVO>> batchPageData(BatchQueryDTO query) {
        return Result.success(inventoryService.pageBatches(query));
    }

    @GetMapping("/api/inventory/batch/{batchId}")
    @RequiresPerm("inv:batch:query")
    @ResponseBody
    public Result<InvBatchVO> batchDetail(@PathVariable("batchId") Long batchId) {
        return Result.success(inventoryService.getBatch(batchId));
    }

    @PostMapping("/api/inventory/batch/add")
    @RequiresPerm("inv:batch:add")
    @OperLog(title = "库存批次-入库登记", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> batchAdd(@Valid @RequestBody BatchCreateDTO dto) {
        inventoryService.createInbound(dto);
        return Result.success();
    }

    @PostMapping("/api/inventory/batch/adjust")
    @RequiresPerm("inv:batch:edit")
    @OperLog(title = "库存批次-库存调整", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> batchAdjust(@Valid @RequestBody BatchAdjustDTO dto) {
        inventoryService.adjustBatch(dto);
        return Result.success();
    }

    /* ---------------- 库存流水 ---------------- */

    @GetMapping("/inventory/transaction")
    @RequiresPerm("inv:transaction:list")
    public String transactionPage(Model model) {
        model.addAttribute("pageTitle", "库存流水");
        return "inventory/transaction/list";
    }

    @GetMapping("/api/inventory/transaction/page")
    @RequiresPerm("inv:transaction:list")
    @ResponseBody
    public Result<PageResult<InvTransactionVO>> transactionPageData(TransactionQueryDTO query) {
        return Result.success(inventoryService.pageTransactions(query));
    }

    @GetMapping("/inventory/transaction/export")
    @RequiresPerm("inv:transaction:export")
    public void export(TransactionQueryDTO query, HttpServletResponse response) throws Exception {
        List<InvTransactionVO> list = inventoryService.listTransactionsForExport(query);
        String fileName = "inv_transaction_" + FILE_TIME_FORMATTER.format(LocalDateTime.now()) + ".csv";
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        // UTF-8 BOM，保证 Excel 直接打开中文不乱码
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));
        writer.println(csvRow("流水号", "批次号", "物料编码", "物料名称", "业务类型", "业务单号",
                "变动数量", "变动后结存", "计量单位", "变动时间", "操作人", "备注"));
        for (InvTransactionVO t : list) {
            writer.println(csvRow(
                    t.getTransNo(),
                    t.getBatchNo(),
                    t.getMaterialCode(),
                    t.getMaterialName(),
                    bizTypeText(t.getBizType()),
                    t.getBizNo(),
                    decimalText(t.getQtyChange()),
                    decimalText(t.getQtyBalance()),
                    t.getMaterialUnit(),
                    t.getTransTime() == null ? "" : DATETIME_FORMATTER.format(t.getTransTime()),
                    t.getOperatorName(),
                    t.getRemark()));
        }
        writer.flush();
    }

    private String bizTypeText(Integer type) {
        if (type == null) {
            return "未知";
        }
        switch (type) {
            case 1:
                return "采购入库";
            case 2:
                return "工单出库";
            case 3:
                return "退料入库";
            case 4:
                return "库存调整";
            default:
                return "未知";
        }
    }

    private String decimalText(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private String csvRow(String... cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(csvCell(cells[i]));
        }
        return sb.toString();
    }

    private String csvCell(String value) {
        if (value == null) {
            return "";
        }
        if (value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}