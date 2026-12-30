package com.aquames.module.collection.mapper;

import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.collection.dto.CollectRecordQueryDTO;
import com.aquames.module.collection.entity.ColRecord;
import com.aquames.module.collection.vo.CollectRecordVO;
import com.aquames.module.collection.vo.CollectStatsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采集记录 Mapper。
 */
@Mapper
public interface CollectionRecordMapper {

    List<CollectRecordVO> selectRecordList(CollectRecordQueryDTO query);

    ColRecord selectById(@Param("recordId") Long recordId);

    List<BasOrganization> selectStations();

    BasOrganization selectStationById(@Param("orgId") Long orgId);

    int insert(ColRecord record);

    CollectStatsVO selectStats();
}
