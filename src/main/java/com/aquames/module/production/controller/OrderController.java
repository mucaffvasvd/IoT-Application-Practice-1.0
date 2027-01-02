package com.aquames.module.production.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.production.dto.OrderQueryDTO;
import com.aquames.module.production.dto.OrderSaveDTO;
import com.aquames.module.production.service.OrderService;
import com.aquames.module.production.vo.OrderImportResultVO;
import com.aquames.module.production.vo.OrderVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * 生产管理控制器一：模拟订单（/production/order）。
 */
@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/production/order")
    @RequiresPerm("prod:order:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "模拟订单");
        return "production/order/list";
    }

    @GetMapping("/api/production/order/page")
    @RequiresPerm("prod:order:list")
    @ResponseBody
    public Result<PageResult<OrderVO>> pageData(OrderQueryDTO query) {
        return Result.success(orderService.page(query));
    }

    @GetMapping("/api/production/order/options")
    @RequiresAnyPerm({"prod:order:list", "prod:order:add", "prod:order:edit",
            "prod:wo:list", "prod:wo:add", "prod:wo:edit"})
    @ResponseBody
    public Result<List<OrderVO>> options() {
        return Result.success(orderService.options());
    }

    @GetMapping("/api/production/order/{orderId}")
    @RequiresPerm("prod:order:list")
    @ResponseBody
    public Result<OrderVO> detail(@PathVariable("orderId") Long orderId) {
        return Result.success(orderService.getById(orderId));
    }

    @PostMapping("/api/production/order/add")
    @RequiresPerm("prod:order:add")
    @OperLog(title = "模拟订单", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody OrderSaveDTO dto) {
        orderService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/production/order/edit")
    @RequiresPerm("prod:order:edit")
    @OperLog(title = "模拟订单", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody OrderSaveDTO dto) {
        orderService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/production/order/delete")
    @RequiresPerm("prod:order:delete")
    @OperLog(title = "模拟订单-取消", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("orderId") Long orderId) {
        orderService.cancel(orderId);
        return Result.success();
    }

    @PostMapping("/api/production/order/import")
    @RequiresPerm("prod:order:import")
    @OperLog(title = "模拟订单-导入", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<OrderImportResultVO> importOrders(@RequestParam("file") MultipartFile file) {
        return Result.success(orderService.importOrders(file));
    }
}
