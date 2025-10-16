package com.jd.newnethp.diag.front.center.script.screen.sse._179;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;

/**
 * 医生开屏欢迎语介绍逻辑
 */
public class DoctorServiceOpeningWelcomeMessageBizVega extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorServiceOpeningWelcomeMessageBizVega.run binding={}", JsonUtil.toJSONString(binding));

        StreamEventSourceListener listener =  (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);

//        Map<String,Object>  resultMap = new HashMap<>();
//        resultMap.put("eventType","sseRequest");
//        resultMap.put("immediately",false);
//        resultMap.put("content","医生你的擅长和简介是什么");
//        Map<String,Object>  eventParam = new HashMap<>();
//        Map<String,Object>  customBiz = new HashMap<>();
//        eventParam.put("customBiz",customBiz);
//        customBiz.put("bizCode","doctorProfileText");
//
//        resultMap.put("eventParam",eventParam);
//        listener.onCallBackEvent(resultMap);

        return null;
    }
}
