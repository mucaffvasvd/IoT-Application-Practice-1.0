package com.aquames.module.system.controller;

import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.system.dto.LogQueryDTO;
import com.aquames.module.system.entity.SysOperLog;
import com.aquames.module.system.service.OperLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 操作日志控制器：页面 /system/log，接口 /api/system/log/*，导出 /system/log/export。
 */
@Controller
public class LogController {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OperLogService operLogService;

    public LogController(OperLogService operLogService) {
        this.operLogService = operLogService;
    }

    @GetMapping("/system/log")
    @RequiresPerm("system:log:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "操作日志");
        return "system/log/list";
    }

    @GetMapping("/api/system/log/page")
    @RequiresPerm("system:log:list")
    @ResponseBody
    public Result<PageResult<SysOperLog>> pageData(LogQueryDTO query) {
        return Result.success(operLogService.pageLogs(query));
    }

    @GetMapping("/system/log/export")
    @RequiresPerm("system:log:export")
    public void export(LogQueryDTO query, HttpServletResponse response) throws Exception {
        List<SysOperLog> list = operLogService.listForExport(query);
        String fileName = "oper_log_" + FILE_TIME_FORMATTER.format(LocalDateTime.now()) + ".csv";
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        // UTF-8 BOM，保证 Excel 直接打开中文不乱码
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));
        writer.println(csvRow("日志ID", "模块标题", "业务类型", "操作人", "操作部门", "请求方式", "请求地址",
                "操作IP", "操作状态", "耗时(ms)", "操作时间", "错误信息"));
        for (SysOperLog log : list) {
            writer.println(csvRow(
                    log.getOperId() == null ? "" : String.valueOf(log.getOperId()),
                    log.getTitle(),
                    businessTypeText(log.getBusinessType()),
                    log.getOperName(),
                    log.getDeptName(),
                    log.getRequestMethod(),
                    log.getOperUrl(),
                    log.getOperIp(),
                    log.getStatus() != null && log.getStatus() == 0 ? "成功" : "失败",
                    log.getCostTime() == null ? "" : String.valueOf(log.getCostTime()),
                    log.getOperTime() == null ? "" : DATETIME_FORMATTER.format(log.getOperTime()),
                    log.getErrorMsg()));
        }
        writer.flush();
    }

    private String businessTypeText(Integer type) {
        if (type == null) {
            return "其它";
        }
        switch (type) {
            case 1:
                return "新增";
            case 2:
                return "修改";
            case 3:
                return "删除";
            case 4:
                return "授权";
            case 5:
                return "出库";
            default:
                return "其它";
        }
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
