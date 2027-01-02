package com.aquames.module.statistics.controller;

import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.statistics.service.StatisticsService;
import com.aquames.module.statistics.service.TraceCodeService;
import com.aquames.module.statistics.vo.BatchTraceVO;
import com.aquames.module.statistics.vo.TraceCodeVO;
import com.aquames.module.statistics.vo.WorkOrderTraceVO;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.UriUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 质量追溯控制器（菜单 9500）：按工单追溯、按批次追溯与成品溯源码生成。
 */
@Controller
public class TraceController {

    private final StatisticsService statisticsService;
    private final TraceCodeService traceCodeService;

    public TraceController(StatisticsService statisticsService, TraceCodeService traceCodeService) {
        this.statisticsService = statisticsService;
        this.traceCodeService = traceCodeService;
    }

    @GetMapping("/statistics/trace")
    @RequiresPerm("stat:trace:query")
    public String page() {
        return "statistics/trace/list";
    }

    @GetMapping("/api/statistics/trace")
    @ResponseBody
    @RequiresPerm("stat:trace:query")
    public Result<WorkOrderTraceVO> traceWorkOrder(@RequestParam(value = "woNo", required = false) String woNo) {
        return Result.success(statisticsService.traceWorkOrder(woNo));
    }

    @GetMapping("/api/statistics/trace/batch")
    @ResponseBody
    @RequiresPerm("stat:trace:query")
    public Result<BatchTraceVO> traceBatch(@RequestParam(value = "batchNo", required = false) String batchNo) {
        return Result.success(statisticsService.traceBatch(batchNo));
    }

    /**
     * 生成成品溯源码：返回签名 token、公开追溯链接与二维码图片地址。
     */
    @GetMapping("/api/statistics/trace-code")
    @ResponseBody
    @RequiresPerm("stat:trace:query")
    public Result<TraceCodeVO> traceCode(@RequestParam("woNo") String woNo, HttpServletRequest request) {
        WorkOrderTraceVO trace = statisticsService.traceWorkOrder(woNo);
        String token = traceCodeService.createToken(trace.getWoNo());
        String traceUrl = traceCodeService.buildPublicUrl(request, token);
        String encoded = UriUtils.encodeQueryParam(trace.getWoNo(), StandardCharsets.UTF_8);
        TraceCodeVO vo = new TraceCodeVO();
        vo.setWoNo(trace.getWoNo());
        vo.setProductName(trace.getProductName());
        vo.setToken(token);
        vo.setTraceUrl(traceUrl);
        vo.setQrUrl("/api/statistics/trace-code/qr?woNo=" + encoded);
        vo.setQrDownloadUrl("/api/statistics/trace-code/qr?woNo=" + encoded + "&download=true");
        return Result.success(vo);
    }

    /**
     * 下载/预览溯源码二维码（PNG，内部追溯页使用，受 stat:trace:query 权限保护）。
     */
    @GetMapping("/api/statistics/trace-code/qr")
    @RequiresPerm("stat:trace:query")
    public void traceCodeQr(@RequestParam("woNo") String woNo,
                            @RequestParam(value = "download", required = false, defaultValue = "false") boolean download,
                            HttpServletRequest request, HttpServletResponse response) throws IOException {
        WorkOrderTraceVO trace = statisticsService.traceWorkOrder(woNo);
        String token = traceCodeService.createToken(trace.getWoNo());
        String traceUrl = traceCodeService.buildPublicUrl(request, token);
        byte[] png = traceCodeService.createQrPng(traceUrl, 480);
        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store");
        if (download) {
            String safeNo = trace.getWoNo().replaceAll("[^A-Za-z0-9_-]", "_");
            response.setHeader("Content-Disposition", "attachment; filename=\"trace-" + safeNo + ".png\"");
        }
        response.setContentLength(png.length);
        response.getOutputStream().write(png);
    }
}
