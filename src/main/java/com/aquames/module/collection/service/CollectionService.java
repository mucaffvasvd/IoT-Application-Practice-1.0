package com.aquames.module.collection.service;

import com.aquames.common.PageResult;
import com.aquames.module.collection.dto.CollectRecordAddDTO;
import com.aquames.module.collection.dto.CollectRecordQueryDTO;
import com.aquames.module.collection.vo.CollectPollResultVO;
import com.aquames.module.collection.vo.CollectRecordVO;
import com.aquames.module.collection.vo.CollectReplayResultVO;
import com.aquames.module.collection.vo.CollectionConfigVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 数据采集服务：采集记录查询、手工补录、CSV 回放、Modbus 轮询与配置视图。
 */
public interface CollectionService {

    PageResult<CollectRecordVO> pageRecords(CollectRecordQueryDTO query);

    /** 手工补录采集记录（来源固定 3 手工补录、状态 0 正常），返回记录ID */
    Long addManual(CollectRecordAddDTO dto);

    /** CSV 回放（来源固定 2 CSV 回放） */
    CollectReplayResultVO replayCsv(MultipartFile file);

    /** 采集配置与运行状态视图 */
    CollectionConfigVO getConfig();

    /** 立即对配置中的 Modbus 从站执行一次轮询（同时供定时任务调用） */
    CollectPollResultVO pollOnce();
}
