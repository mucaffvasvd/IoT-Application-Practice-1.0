package com.aquames.module.collection.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.collection.dto.CollectRecordAddDTO;
import com.aquames.module.collection.dto.CollectRecordQueryDTO;
import com.aquames.module.collection.service.CollectionService;
import com.aquames.module.collection.vo.CollectPollResultVO;
import com.aquames.module.collection.vo.CollectRecordVO;
import com.aquames.module.collection.vo.CollectReplayResultVO;
import com.aquames.module.collection.vo.CollectionConfigVO;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

/**
 * 数据采集控制器：采集记录页面/接口（补录、CSV 回放、查询）与采集配置页面/接口。
 */
@Controller
public class CollectionController {

    private final CollectionService collectionService;

    public CollectionController(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    /* ---------------- 采集记录页面 ---------------- */

    @GetMapping("/collection/record")
    @RequiresPerm("col:record:list")
    public String recordPage() {
        return "collection/record/list";
    }

    @GetMapping("/api/collection/record/page")
    @ResponseBody
    @RequiresPerm("col:record:list")
    public Result<PageResult<CollectRecordVO>> page(CollectRecordQueryDTO query) {
        return Result.success(collectionService.pageRecords(query));
    }

    @PostMapping("/api/collection/record/add")
    @ResponseBody
    @RequiresPerm("col:record:add")
    @OperLog(title = "采集记录-手工补录", businessType = Constants.LOG_BIZ_ADD)
    public Result<Long> addManual(@Valid @RequestBody CollectRecordAddDTO dto) {
        return Result.success(collectionService.addManual(dto));
    }

    @PostMapping("/api/collection/record/replay")
    @ResponseBody
    @RequiresPerm("col:record:replay")
    @OperLog(title = "采集记录-CSV回放", businessType = Constants.LOG_BIZ_ADD)
    public Result<CollectReplayResultVO> replay(@RequestParam("file") MultipartFile file) {
        return Result.success(collectionService.replayCsv(file));
    }

    /* ---------------- 采集配置页面 ---------------- */

    @GetMapping("/collection/config")
    @RequiresPerm("col:config:list")
    public String configPage() {
        return "collection/config/list";
    }

    @GetMapping("/api/collection/config")
    @ResponseBody
    @RequiresPerm("col:config:list")
    public Result<CollectionConfigVO> config() {
        return Result.success(collectionService.getConfig());
    }

    /**
     * 手工触发一次 Modbus 轮询（页面仅授权 col:config:list 角色可见，不单独新增按钮权限点；
     * 页面提示“立即轮询”复用配置查看权限）。
     */
    @PostMapping("/api/collection/config/poll-once")
    @ResponseBody
    @RequiresPerm("col:config:list")
    @OperLog(title = "采集配置-立即轮询", businessType = Constants.LOG_BIZ_OTHER)
    public Result<CollectPollResultVO> pollOnce() {
        return Result.success(collectionService.pollOnce());
    }
}
