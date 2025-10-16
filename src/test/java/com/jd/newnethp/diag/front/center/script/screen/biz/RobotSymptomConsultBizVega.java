package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

public class RobotSymptomConsultBizVega extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotSymptomConsultBizVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        //消息体
        if (!binding.hasVariable("chatMessage")) {
            return resultMap;
        }
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        if (!binding.hasVariable("screenItemInfo")) {
            return resultMap;
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String streamChatId = null;
        if (binding.hasVariable("streamChatId")) {
            streamChatId = binding.getVariable("streamChatId").toString();
        }
        //listener
        if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            return resultMap;
        }
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);

        JSONObject bizDataObj = RobotMsgParseUtil.parseBizDataObj(chatMessage);
        if (Objects.isNull(bizDataObj) || !bizDataObj.containsKey("node")) {
            return resultMap;
        }
        String bizNode = bizDataObj.getString("node");
        final JSONObject chatKeyWords = bizDataObj.getJSONObject("chatKeyWords");

        //选择就诊人完成，推出极速+定向医生服务卡片
        if ("patientSelect".equals(bizNode)) {
            JSONObject bizResultObj = RobotMsgParseUtil.parseBizResultObj(chatMessage);
            if (Objects.isNull(bizResultObj) || !bizResultObj.containsKey("patientId")) {
                return resultMap;
            }

            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("chatKeyWords", chatKeyWords);
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("streamChatId", streamChatId);
            checkParam.put("clickEvent", "submitOrder");
            checkParam.put("bizResultObj", bizResultObj);
            final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildRecommendDoctorAttachment"));
            JSONObject res = (JSONObject) resMap;

            if (res.containsKey("aiTriageResult")) {
                final TriageDepartmentDTO aiTriageResult = res.getObject("aiTriageResult", TriageDepartmentDTO.class);
                if (StringUtil.isBlank(aiTriageResult.getSecondDepartmentName())) {
                    listener.onLLmTextEvent("根据您的情况，为您推荐以下合适的医生服务：");
                } else {
                    listener.onLLmTextEvent(String.format("您的情况建议就诊%s，为您推荐以下合适的医生服务：", aiTriageResult.getSecondDepartmentName()));
                }
            } else {
                listener.onLLmTextEvent("根据您的情况，为您推荐以下合适的医生服务：");
            }

            listener.onAttachmentEvent(Collections.singletonList(res.getJSONObject("attachment")));

            resultMap.put("isFinish", true);
        }
        return resultMap;
    }

}
