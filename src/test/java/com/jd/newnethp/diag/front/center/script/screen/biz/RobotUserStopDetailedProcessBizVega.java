package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotUserStopDetailedProcessBizVega
 * @Author gaoyanguo3
 * @Description 用户停止详细问诊
 * @Date 16:12 2025/4/25
 **/
public class RobotUserStopDetailedProcessBizVega extends SingletonScript {
    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotUserStopDetailedProcessBizVega.binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        try {
            //listener
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("obotUserStopDetailedProcessBizVega.binding listener为空");
                return resultMap;
            }
            StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            String userPin = screenItemInfo.getPin();
            Long screenRecordId = screenItemInfo.getScreenRecordId();
            ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
            if (Objects.isNull(detailedQaInfoCache)){
                return resultMap;
            }
            detailedQaInfoCache.setDetailedAaStatus("stop");
            detailedQaInfoCache.setUserStopScene("userStop");
            robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,detailedQaInfoCache);
            logger.error("RobotUserStopDetailedProcessBizVega.run 详细问诊状态更新成功");
            return resultMap;
        }catch (Throwable ex){
            logger.error("RobotUserStopDetailedProcessBizVega.run ex",ex);
            return resultMap;
        }

    }
}
