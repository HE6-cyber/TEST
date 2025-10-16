package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotUserHealthyRecordPatientSelectBizVega
 * @Author gaoyanguo3
 * @Description
 * @Date 20:36 2025/4/27
 **/
public class RobotUserHealthyRecordPatientSelectBizVega extends SingletonScript {
    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotUserHealthyRecordPatientSelectBizVega.binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        try {
            //listener
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("RobotUserHealthyRecordPatientSelectBizVega.binding listener为空");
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
            // 强制将详细问诊流程弄成无效
            detailedQaInfoCache.setDetailedAaStatus("-1");
            detailedQaInfoCache.setUserStopScene("patientSelect");
            robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,detailedQaInfoCache);
            logger.error("RobotUserHealthyRecordPatientSelectBizVega.run 详细问诊状态更新成功");
            // 取消问诊单
            Map<String,Object>  faasMap = new HashMap<>();
            faasMap.put("screenItemInfo",screenItemInfo);
            faasMap.put("chatBotDetailQaInfo",detailedQaInfoCache);
            faasMap.put("listener",listener);
            Object object = vegaService.executeScript("RobotChatbotHandlerCancelDiagBusinessVega", faasMap);
            logger.info("RobotUserHealthyRecordPatientSelectBizVega.binding run object={}",JsonUtil.toJSONString(object));

            return resultMap;

        }catch (Throwable ex){
            logger.error("RobotUserHealthyRecordPatientSelectBizVega run ex",ex);
            return resultMap;
        }
    }

}
