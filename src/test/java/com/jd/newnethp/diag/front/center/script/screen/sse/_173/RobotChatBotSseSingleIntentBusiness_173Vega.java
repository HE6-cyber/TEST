package com.jd.newnethp.diag.front.center.script.screen.sse._173;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 173- 首意图业务逻辑处理
 */
public class RobotChatBotSseSingleIntentBusiness_173Vega extends SingletonScript {

    private final BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    private static final Map<String, List<String>> intentActionCodeMap = new HashMap<>();

    static {

    }

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        String screenRecordId = null;
        String screenItemId = null;
        String userPin = null;
        String streamChatId = null;
        List<ChatModelStreamingResponse.Attachment> attachment = new ArrayList<>();
        Map<String, Object> chatKeyWords = new HashMap<>();
        List<JSONObject> resList = new ArrayList<>();
        try {
            logger.info("RobotChatBotSseSingleIntentBusiness_173Vega.run binding={}", JsonUtil.toJSONString(binding));
            resultMap.put("success", false);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            if (!binding.hasVariable("attachment")) {
                logger.error("RobotChatBotSseSingleIntentBusiness_173Vega attachment is null");
                return resultMap;
            }
            screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            userPin = listener.getScreenItemInfo().getPin();
            streamChatId = listener.getStreamChatId();
            attachment = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachment");
            logger.info("RobotChatBotSseSingleIntentBusiness_173Vega attachment ==>{}", JsonUtil.toJSONString(attachment));
            if (CollectionUtil.isEmpty(attachment)) {
                return resultMap;
            }

            // 获取意图
            ChatModelStreamingResponse.Attachment attachment0 = attachment.get(0);

            List<BusinessAttachment> intentAttachmentList = getIntentAttachmentList(attachment0, chatKeyWords);
            if (!CollectionUtils.isEmpty(chatKeyWords)) {
                listener.putVariable("singleIntentChatKeyWords", chatKeyWords);
            }
            logger.info("RobotChatBotSseSingleIntentBusiness_173Vega intentAttachmentList ==>{}", JsonUtil.toJSONString(intentAttachmentList));
            logger.info("RobotChatBotSseSingleIntentBusiness_173Vega chatKeyWords ==>{}", JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(intentAttachmentList)) {
                return resultMap;
            }
            for (BusinessAttachment businessAttachment : intentAttachmentList) {
                // 处理逻辑
                try {
                    handlerIntentAttachmentBusiness(listener, businessAttachment, chatKeyWords, resList);
                } catch (Throwable ex) {
                    logger.error("RobotChatBotSseSingleIntentBusiness_173Vega handlerBusiness", ex);
                }
            }

            resultMap.put("success", true);
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatBotSseSingleIntentBusiness_173Vega ex", ex);
            return resultMap;
        } finally {
            Map<String, Object> monitorParams = new HashMap<>();
            monitorParams.put("result", resList);
            monitorParams.put("attachmentList", attachment);
            monitorParams.put("chatKeyWords", chatKeyWords);
            monitorParams.put("streamChatId", streamChatId);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("RobotChatBotSseSingleIntentBusiness_173Vega.run")
                    .businessData(monitorParams)
                    .orderId(screenRecordId)
                    .diagId(screenItemId)
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(userPin)
                    .businessQuota("模型首意图逻辑处理返回").level("1").build());
        }
    }


    private void handlerIntentAttachmentBusiness(ChatbotStreamEventSourceListener listener, BusinessAttachment businessAttachment, Map<String, Object> chatKeyWords, List<JSONObject> resList) {
        String actionCode = businessAttachment.getActionCode();
        String streamChatId = listener.getStreamChatId();
        logger.info("RobotChatBotSseSingleIntentBusiness_173Vega.handlerIntentAttachmentBusiness==>streamChatId={},actionCode={}", streamChatId, actionCode);
    }


    private List<BusinessAttachment> getIntentAttachmentList(ChatModelStreamingResponse.Attachment attachment, Map<String, Object> chatKeyWords) {
        if (StringUtil.isBlank(attachment.getContent())) {
            return new ArrayList<>();
        }
        if (!Objects.equals("single_intent", attachment.getType())) {
            return new ArrayList<>();
        }
        JSONObject jsonObject = (JSONObject) JSON.parseArray(attachment.getContent()).get(0);
        extractedKeywords(chatKeyWords, jsonObject);
        final JSONArray intentArray = jsonObject.getJSONArray("intent");
        if (CollectionUtil.isEmpty(intentArray)) {
            return null;
        }
        String intent = (String) intentArray.get(0);
        chatKeyWords.put("intent_key", intent);
        String subcommand = jsonObject.getString("subcommand");
        chatKeyWords.put("subcommand_key", subcommand);
        String newIntentAttachment = intent + "_" + subcommand;

        List<String> actionCodes = intentActionCodeMap.getOrDefault(newIntentAttachment, new ArrayList<>());
        if (CollectionUtils.isEmpty(actionCodes)) {
            actionCodes = intentActionCodeMap.getOrDefault(intent, new ArrayList<>());
        }
        if (CollectionUtil.isEmpty(actionCodes)) {
            return new ArrayList<>();
        }
        List<BusinessAttachment> attachmentList = new ArrayList<>();
        for (String actionCode : actionCodes) {
            BusinessAttachment businessAttachment = new BusinessAttachment();
            businessAttachment.setType(attachment.getType());
            businessAttachment.setNewIntentWithCommand(newIntentAttachment);
            businessAttachment.setIntent(intent);
            businessAttachment.setSubcommand(subcommand);
            businessAttachment.setActionCode(actionCode);
            businessAttachment.setContent(attachment.getContent());
            attachmentList.add(businessAttachment);
        }
        return attachmentList;
    }


    private void extractedKeywords(Map<String, Object> chatKeyWords, JSONObject jsonObject) {
        if (Objects.isNull(jsonObject)) {
            return;
        }
        // 问诊记录Id
        if (jsonObject.containsKey("patient_id")) {
            final JSONArray patient_ids = jsonObject.getJSONArray("patient_id");
            if (CollectionUtil.isNotEmpty(patient_ids)) {
                chatKeyWords.put("patient_id", patient_ids);
                chatKeyWords.put("patientId", patient_ids.get(0));
            }
        }
        // 详细问诊状态
        if (jsonObject.containsKey("detailed_qa_status")) {
            final JSONArray jsonArray = jsonObject.getJSONArray("detailed_qa_status");
            if (CollectionUtil.isNotEmpty(jsonArray)) {
                chatKeyWords.put("detailed_qa_status", jsonArray.get(0));
            }
        }
    }


}
