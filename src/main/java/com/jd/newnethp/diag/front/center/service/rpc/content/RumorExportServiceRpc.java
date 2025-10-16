package com.jd.newnethp.diag.front.center.service.rpc.content;


import com.jd.cmp.soa.ugc.dto.RumorAnsweredDTO;
import com.jd.cmp.soa.ugc.dto.RumorDTO;
import com.jd.cmp.soa.ugc.dto.RumorStatisticsDTO;
import com.jd.cmp.soa.ugc.param.RumorParam;

public interface RumorExportServiceRpc {

    /**
     * 查询辟谣题目
     * @param rumorParam
     * @return
     */
    RumorDTO getUnAnswerRumor(RumorParam rumorParam);

    /**
     * 查询辟谣信息
     * @param rumorId
     * @return
     */
    RumorDTO queryRumor(Long rumorId);

    /**
     * 辟谣答题
     * @param rumorAnsweredRpcDTO
     * @return
     */
    RumorAnsweredDTO saveRumorAnswerReturnDetail(RumorAnsweredDTO rumorAnsweredRpcDTO);

    /**
     * 查询辟谣统计信息
     * @param channelId
     * @param rumorId
     * @return
     */
    RumorStatisticsDTO queryStatistics(Integer channelId, Long rumorId);

}
