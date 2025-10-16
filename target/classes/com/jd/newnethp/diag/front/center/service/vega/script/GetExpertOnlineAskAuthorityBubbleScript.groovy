package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger

/**
 * 获取专家在线问权威放心气泡信息
 * @author liuxiaoye9
 * @date 2024-10-24 20:35
 */
class GetExpertOnlineAskAuthorityBubbleScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetExpertOnlineAskAuthorityBubbleScript.class);

    @Override
    Object run(Binding binding) {
        logger.info("GetExpertOnlineAskAuthorityBubbleScript->run,start");
        Map<String, Object> resultMap = new HashMap<>();
        // 返回问权威放心气泡
        resultMap.put("styleType", "1");
        resultMap.put("bubble", "问权威 放心");
        resultMap.put("iconUrl", "https://img11.360buyimg.com/imagetools/jfs/t1/108287/26/51383/9005/6719b4d2F9d291c1d/b1d8ec5a30d9e830.png");
        logger.info("GetExpertOnlineAskAuthorityBubbleScript->run,resultMap={}", JSONObject.toJSONString(resultMap));
        return resultMap;
    }

}
