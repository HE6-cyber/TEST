package com.jd.newnethp.diag.front.center.service.patient.enhancing;

import com.alibaba.fastjson.JSONArray;

import java.util.Map;

/**
 * 问诊提效服务
 *
 * @author yinqikuo
 * @date 2020-11-05 10:42
 */
public interface DiagEnhancingService {
    /**
     * 提醒医生接诊
     *
     * @param userPin
     * @param diagId
     * @return
     */
    Boolean remindReception(String userPin, Long diagId);

    /**
     * 提醒医生回复
     *
     * @param userPin
     * @param diagId
     * @return
     */
    Boolean remindReply(String userPin, Long diagId);

    /**
     * 获取去问诊服务卡
     * @return
     */
    JSONArray getRecommendedCard(String userPin);
}
