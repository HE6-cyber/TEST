package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 发送咚咚消息脚本
 *
 * @author tanghao113
 * @date 2025-05-14 21:33
 */
public class FrontFassPersonalNutritionPlanSendDongDongMsgVega extends SingletonScript {
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolService screenToolService;

    private static final String defaultAddInformation = "[{\"options\":[{\"op\":\"孩子\",\"relatedOps\":[\"无要求\",\"长高\",\"护眼\",\"智力发育\",\"增强免疫\"]},{\"op\":\"成年女性\",\"relatedOps\":[\"无要求\",\"增强免疫\",\"美容养颜\",\"滋补气血\",\"安神助眠\"]},{\"op\":\"成年男性\",\"relatedOps\":[\"无要求\",\"增强免疫\",\"护肝\",\"雄风养元\",\"安神助眠\"]},{\"op\":\"老年人\",\"relatedOps\":[\"无要求\",\"骨骼健康\",\"心血管\",\"调理胃肠\",\"补脑\",\"安神助眠\"]},{\"op\":\"孕产\",\"relatedOps\":[\"无要求\",\"孕早营养\",\"孕中营养\",\"孕晚营养\",\"产后恢复\"]}],\"listTitle\":\"年龄群体\",\"relatedList\":\"健康需求\"},{\"options\":[\"无要求\",\"长高\",\"护眼\",\"智力发育\",\"增强免疫\",\"美容养颜\",\"滋补气血\",\"安神助眠\",\"护肝\",\"雄风养元\",\"骨骼健康\",\"心血管\",\"调理胃肠\",\"补脑\",\"孕早营养\",\"孕中营养\",\"孕晚营养\",\"产后恢复\"],\"listTitle\":\"健康需求\"}]";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassPersonalNutritionPlanSendDongDongMsgVega-> run，binding:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        if (!binding.hasVariable("pin")) {
            logger.error("FrontFassPersonalNutritionPlanSendDongDongMsgVega pin is null");
            throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
        }
        if (!binding.hasVariable("screenRecordId")) {
            return resultMap;
        }
        String pin = (String) binding.getVariable("pin");
        String screenRecordId = (String) binding.getVariable("screenRecordId");
        if (StringUtil.isBlank(screenRecordId)) {
            logger.error("FrontFassPersonalNutritionPlanSendDongDongMsgVega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String itemCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(pin, screenRecordId);
        String cacheItemJson = jimRedisService.get(itemCacheKey);
        if (StringUtil.isEmpty(cacheItemJson)) {
            logger.error("FrontFassPersonalNutritionPlanSendDongDongMsgVega item cache is null,key:{}", itemCacheKey);
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
        logger.info("FrontFassPersonalNutritionPlanSendDongDongMsgVega screenItemInfo:{}", JsonUtil.toJSONString(screenItemInfo));
        Long pid = screenItemInfo.getPid();
        PatientBaseInfoDTO patientBaseInfoDTO = null;
        if (Objects.nonNull(pid)) {
            patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(pin, pid);
        }
        logger.info("FrontFassPersonalNutritionPlanSendDongDongMsgVega pid:{} patientBaseInfoDTO:{}", pid, JsonUtil.toJSONString(patientBaseInfoDTO));
        ScreenRecordSessionParam recordSessionParam = new ScreenRecordSessionParam();
        recordSessionParam.setScreenRecordId(Long.parseLong(screenRecordId));
        recordSessionParam.setUserPin(pin);
        recordSessionParam.setScreenItemId(screenItemInfo.getScreenItemId());
        recordSessionParam.setChatBotPin(screenItemInfo.getChatBotPin());
        screenToolService.startRecordSession(recordSessionParam);
        if (Objects.isNull(patientBaseInfoDTO)) {
            String content = "作为您的私人营养师，我将为您提供贴合个人需求的营养补充建议，帮助改善身体健康。马上开始为您提供私人营养定制方案，请问您的性别、年龄、健康需求是？";
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("msgType", "text");
            jsonObject.put("text", content);
            jsonObject.put("isEvaluation", false);
            jsonObject.put("isfinish", true);
            jsonObject.put("isError", false);
            jsonObject.put("streamChatId", UuidUtils.getUUID());
            jsonObject.put("screenChatSort", 1);

            List<JSONObject> cardData = JSON.parseArray(defaultAddInformation, JSONObject.class);
            Map templateData = new HashMap();
            Map header = new HashMap();
            header.put("title", "领取私人定制营养方案");
            header.put("subTitle", "百万用户推荐并送出五星好评");
            templateData.put("header", header);
            templateData.put("content", cardData);

            JSONObject trackData = new JSONObject();
            trackData.put("function_name", "营养定制方案");

            JSONObject attachmentResult = new JSONObject();
            attachmentResult.put("code", "00010208");
            attachmentResult.put("data", templateData);
            Map<String, Object> bizData2 = new HashMap<>();
            bizData2.put("bizCode", "personalNutritionPlan");
            bizData2.put("node", "2");
            bizData2.put("cardType", "customCard");
            bizData2.put("cardSelectedFlag", true);
            attachmentResult.put("customBiz", bizData2);
            attachmentResult.put("position", "suffix");
            attachmentResult.put("trackData", trackData);
            attachmentResult.put("lastEnd", true);

            jsonObject.put("attachment", Collections.singletonList(attachmentResult));

            DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
            logger.info("FrontFassPersonalNutritionPlanSendDongDongMsgVega-> run，send dongdong card,pin:{},screenRecordId:{},dongDongMsgChannelDTO:{}", pin, screenRecordId, JsonUtil.toJSONString(dongDongMsgChannelDTO));
            Boolean result = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
            resultMap.put("msgStatus", result);
        } else {
            Integer sex = patientBaseInfoDTO.getSex();
            String content = "作为您的私人营养师，我将为您提供贴合个人需求的营养补充建议，帮助改善身体健康。看到您已关联健康档案“" + patientBaseInfoDTO.getPatientNameMask() + " " + patientBaseInfoDTO.getAge() + " " + (sex.equals(1) ? "男" : "女") + "”，马上开始为您提供私人营养定制方案~";
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("msgType", "text");
            jsonObject.put("text", content);
            jsonObject.put("isEvaluation", false);
            jsonObject.put("isfinish", true);
            jsonObject.put("streamChatId", UuidUtils.getUUID());
            jsonObject.put("isError", false);
            jsonObject.put("screenChatSort", 1);

            ChatbotStreamQueryParam queryParam = new ChatbotStreamQueryParam();
            queryParam.setContent("定制方案");
            queryParam.setType("text");
            JSONObject customJson = new JSONObject();
            JSONObject bizData = new JSONObject();
            bizData.put("node", "1");
            bizData.put("bizCode", "personalNutritionPlan");
            bizData.put("patientId", patientBaseInfoDTO.getPatientId());
            customJson.put("customBiz", bizData);
            queryParam.setCustomJsonData(JsonUtil.toJSONString(customJson));
            jsonObject.put("streamQuery", queryParam);
            DongDongMsgChannelDTO keywordMsg = screenItemInfo.buildTextMessage(jsonObject);
            Boolean result = messageCenterService.sendDongDongMsg(keywordMsg);
            logger.info("FrontFassPersonalNutritionPlanSendDongDongMsgVega, keywordMsg:{}", JsonUtil.toJSONString(keywordMsg));
            resultMap.put("msg1Status", result);
        }

        return resultMap;
    }
}
