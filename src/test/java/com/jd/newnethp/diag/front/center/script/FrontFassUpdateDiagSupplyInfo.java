package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.callable.FrontRunable;
import com.jd.newnethp.diag.front.center.service.message.AIIMPageExportRpc;
import com.jd.newnethp.diag.front.center.service.message.MessagePlatFormExportRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagInfoChangeExportRpc;
import com.jd.newnethp.diag.message.platform.trigger.dto.RequestMessage;
import com.jd.newnethp.diag.message.platform.trigger.dto.ResponseMessage;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.in.diag.export.impage.dto.AIPreDiagCollectionNodesDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.DiagSupplyInfoParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.SupplyInfoParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 患者IM页待接诊AI病情收集
 *
 * 回答线下医院就诊经历：
 * 否：{"scriptScene":"UpdateDiagSupplyInfo","supplyType":"visitRecord","diagId":"224972479088155","diseaseDesc":"未线下就诊"}
 * 是：{"scriptScene":"UpdateDiagSupplyInfo","supplyType":"visitRecord","diagId":"224982485393650","diseaseDesc":"医院医院就诊测试测试回答","picInfoList":[],"videoFileKey":[]}
 * 回答用药情况：
 * 否：{"scriptScene":"UpdateDiagSupplyInfo","supplyType":"drugRecord","diagId":"224972479088155","diseaseDesc":"未用药"}
 * 是：{"scriptScene":"UpdateDiagSupplyInfo","supplyType":"drugRecord","diagId":"224982485393650","diseaseDesc":"用药用药测试测试123123123","picInfoList":[],"videoFileKey":[]}
 *
 * UpdateDiagSupplyInfo
 */
public class FrontFassUpdateDiagSupplyInfo extends SingletonScript {

    @Autowired
    private TradeDiagInfoChangeExportRpc tradeDiagInfoChangeExportRpc;

    @Autowired
    private MessageFrameUtil messageFrameUtil;

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Resource
    private ImQueryExportRpc imQueryExportRpc;

    @Resource
    private AIIMPageExportRpc aIimPageExportRpc;

    @Resource
    private MessagePlatFormExportRpc messagePlatFormExportRpc;

    @Autowired
    private ThreadPoolTaskExecutor msgLogThreadPoolTaskExecutor;

    @Override
    public Object run(Binding binding){
        Map variables = binding.getVariables();
        logger.info("FrontFassUpdateDiagSupplyInfo->run,variables={}", JsonUtil.toJSONString(variables));
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(variables));
        if(param.getLong("diagId") == null || StringUtil.isBlank(param.getString("supplyType")) || StringUtil.isBlank(param.getString("diseaseDesc"))){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        //更新交易中心患者资料
        DiagSupplyInfoParam diagSupplyInfoParam = new DiagSupplyInfoParam();
        diagSupplyInfoParam.setUserPin(param.getString("pin"));
        diagSupplyInfoParam.setUpdateType("visitDrugRecord");
        diagSupplyInfoParam.setDiagId(param.getLong("diagId"));
        List<SupplyInfoParam> supplyInfoList = new ArrayList<>();
        SupplyInfoParam supplyInfoParam = new SupplyInfoParam();
        supplyInfoParam.setSupplyType(param.getString("supplyType"));
        Map<String, Object> supplyInfoMap = new HashMap<>();
        if("visitRecord".equals(param.getString("supplyType"))){
            supplyInfoMap.put("title", "线下就诊");
        }
        if("drugRecord".equals(param.getString("supplyType"))){
            supplyInfoMap.put("title", "用药情况");
        }
        supplyInfoMap.put("diseaseDesc", param.getString("diseaseDesc"));
        JSONArray picInfoList = param.getJSONArray("picInfoList");
        supplyInfoMap.put("picInfo", picInfoList);
        supplyInfoMap.put("videoFileKey", param.getJSONArray("videoFileKey"));
        String supplyInfo = JsonUtil.toJSONString(supplyInfoMap);
        supplyInfoParam.setSupplyInfo(supplyInfo);
        supplyInfoList.add(supplyInfoParam);
        diagSupplyInfoParam.setSupplyInfoList(supplyInfoList);
        Boolean result = tradeDiagInfoChangeExportRpc.updateDiagSupplyInfo(diagSupplyInfoParam);

        //判断诊前AI问题收集流程，如果是智能算法流程，下一题有消息控制
        if ("aiPreDiag".equals(param.getString("source"))){
            aiSendMessageIm(param);
        } else {
            //非AI收集待接诊问题流程，发送咚咚消息
            //只在老流程中使用：调用算法答题结果；并发送补充资料事件-为了发送下一题
            sendMessageIm(param);
        }

        Map scriptResult = new HashMap();
        scriptResult.put("result", result);
        return scriptResult;
    }

    private void aiSendMessageIm(JSONObject param){
        RequestMessage requestMessage = new RequestMessage();
        requestMessage.setModuleId("2403");
        requestMessage.setTriggerName("AI诊前信息收集事件");
        requestMessage.setTriggerPoint("固定问答第一题答案");

        if("visitRecord".equals(param.getString("supplyType"))){
            if ("1".equals(param.getString("btnType"))){
                requestMessage.setTriggerPoint("算法问答答案是文本");
            }
            if ("2".equals(param.getString("btnType"))){
                requestMessage.setTriggerPoint("算法问答第一题答案否");
            }
        }
        if("drugRecord".equals(param.getString("supplyType"))){
            if ("1".equals(param.getString("btnType"))){
                requestMessage.setTriggerPoint("算法问答答案是文本");
            }
            if ("2".equals(param.getString("btnType"))){
                requestMessage.setTriggerPoint("算法问答第二题答案否");
            }
        }

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("diagId", param.getLong("diagId"));
        Map AIQuestionMsgInfo = new HashMap();
        AIQuestionMsgInfo.putAll(JsonUtil.parseObject(param.getString("changeJson"),Map.class));
        AIQuestionMsgInfo.put("sid",param.getString("sid"));
        AIQuestionMsgInfo.put("mid",param.getString("mid"));
        AIQuestionMsgInfo.put("app",param.getString("midApp"));
        AIQuestionMsgInfo.put("clientType","gw");
        AIQuestionMsgInfo.put("pin",param.getString("midPin"));
        AIQuestionMsgInfo.put("content",param.getString("diseaseDesc"));

        paramMap.put("AIQuestionMsgInfo", AIQuestionMsgInfo);
        requestMessage.setParam(paramMap);

        msgLogThreadPoolTaskExecutor.execute(FrontRunable.get(() -> messagePlatFormExportRpc.sendMessage(requestMessage)));

        JSONArray picInfoList = param.getJSONArray("picInfoList");
        if(CollectionUtil.isNotEmpty(picInfoList)){
            for (Object picInfoObj : picInfoList) {
                RequestMessage requestMessagePic = new RequestMessage();
                BeanUtil.copyProperties(requestMessage, requestMessagePic);
                requestMessagePic.setTriggerPoint("算法问答答案是图片");
                paramMap.put("diagId", param.getLong("diagId"));
                Map AIQuestionImgInfo = new HashMap();
                AIQuestionImgInfo.putAll(JsonUtil.parseObject(param.getString("changeJson"),Map.class));
                AIQuestionImgInfo.put("sid",param.getString("sid"));
                AIQuestionImgInfo.put("mid",param.getString("mid"));
                AIQuestionImgInfo.put("app",param.getString("midApp"));
                AIQuestionImgInfo.put("clientType","gw");
                AIQuestionImgInfo.put("pin",param.getString("midPin"));
                AIQuestionImgInfo.put("content",param.getString("diseaseDesc"));
                AIQuestionImgInfo.put("imageInfo",JsonUtil.parseObject(JsonUtil.toJSONString(picInfoObj), Map.class));
                paramMap.put("AIQuestionMsgInfo", AIQuestionImgInfo);
                requestMessagePic.setParam(paramMap);
                msgLogThreadPoolTaskExecutor.execute(FrontRunable.get(() -> messagePlatFormExportRpc.sendMessage(requestMessagePic)));
            }
        }

        //更新咚咚消息标记
        SessionMidParam updateMsgParam = new SessionMidParam();
        updateMsgParam.setSid(param.getString("sid"));
        updateMsgParam.setMid(param.getString("mid"));
        updateMsgParam.setApp(param.getString("midApp"));
        updateMsgParam.setClientType("gw");
        updateMsgParam.setPin(param.getString("midPin"));
        updateMsgParam.setChangeJson("{\"AIQuestionMsgInfo\":{\"status\":1}}");
        updateMsgParam.setTimeStamp(System.currentTimeMillis());
        Boolean updateDdResult = imQueryExportRpc.updateMergeChangeSessionByMid(updateMsgParam);

        //更新消息答题状态
        AIPreDiagCollectionNodesDTO aiParam = new AIPreDiagCollectionNodesDTO();
        aiParam.setDiagId(param.getLong("diagId"));
        aiParam.setUserPin(param.getString("pin"));
        aiParam.setExtendData(param.getString("changeJson") == null ? null : JsonUtil.parseObject(param.getString("changeJson"), Map.class));
        msgLogThreadPoolTaskExecutor.execute(FrontRunable.get(() -> aIimPageExportRpc.aiPreDiagCollectionProcess(aiParam)));
        logger.info("FrontFassUpdateDiagSupplyInfo -> aiSendMessageIm, updateDdResult={}", updateDdResult);
    }

    //老流程使用
    private void sendMessageIm(JSONObject param){
        if(StringUtil.isNotBlank(param.getString("diseaseDesc"))){
            Map<String, Object> contextMap = new HashMap<>();
            contextMap.put("diagId", param.getLong("diagId"));
            contextMap.put("supplyDiseaseDesc", param.getString("diseaseDesc"));
            contextMap.put("type", 2);
            sendMessage(contextMap);
        }
        JSONArray picInfoList = param.getJSONArray("picInfoList");
        if(CollectionUtil.isNotEmpty(picInfoList)){
            for (Object picInfoObj : picInfoList) {
                Map<String, Object> contextMap = new HashMap<>();
                contextMap.put("diagId", param.getLong("diagId"));
                contextMap.put("type", 3);
                contextMap.putAll(JsonUtil.parseObject(JsonUtil.toJSONString(picInfoObj)));
                sendMessage(contextMap);
            }
        }

        DiagInfoDTO diagInfo = diagDetailInfoRpc.queryDiagInfoByDiagId(param.getString("pin"), param.getLong("diagId"));
        JSONObject inferBody = new JSONObject();
        inferBody.put("patPin", diagInfo.getUserPin());
        inferBody.put("docPin", StringUtil.isNotBlank(diagInfo.getReceptionDoctorPin()) ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin());
        inferBody.put("docId", diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId());
        inferBody.put("firstDepartId", diagInfo.getFirstDepartmentCode());
        inferBody.put("secondDepartId", diagInfo.getSecondDepartmentCode());
        inferBody.put("mainSuit", diagInfo.getDiseaseDesc());
        inferBody.put("type", "target");
        JSONObject inferParam = new JSONObject();
        inferParam.put("chainName","questions.prune");
        inferParam.put("scene","medicalInfo");
        inferParam.put("body", inferBody);
        JSONObject inferResult = algorithmServiceRpc.inferByJsonStringT(inferParam.toJSONString());
        if(inferResult != null && CollectionUtil.isNotEmpty(inferResult.getJSONArray("questionIds"))){
            JSONArray questionIds = inferResult.getJSONArray("questionIds");
            String supplyType = param.getString("supplyType");
            //当填写的是用药时表明已经是最后一步了，所以直接发送消息。当用户填的是线下就诊情况时，并且ai那边返回的不需要填写用药情况时也要发送消息
            if("drugRecord".equals(supplyType) || ("visitRecord".equals(supplyType) && !questionIds.contains(1))) {
                Map<String, Object> contextMap = new HashMap<>();
                contextMap.put("diagId", param.getLong("diagId"));
                contextMap.put("type", 1);
                //发送补充资料信息
                sendMessage(contextMap);
            }
            //当用户填写的是线下就诊情况时，还要求用户继续填写用药情况时，需要推送一个引导语 "请填写您的用药情况"
            if("visitRecord".equals(supplyType) && questionIds.contains(1)){
                Map<String, Object> contextMap = new HashMap<>();
                contextMap.put("diagId", param.getLong("diagId"));
                contextMap.put("type", 4);
                //发送补充资料信息
                sendMessage(contextMap);
            }

        }


    }

    /**
     * 发送咚咚卡片消息，诊中发消息
     *
     * 下一题的信息在这里发送，定向问诊待接诊优化需求改成，由消息控制发送的写一题内容，涉及算法和ai的选择
     *
     * 消息配置内容：ducc-患者前台-消息触达，front_msg_im_disease_button
     */
    private void sendMessage(Map<String, Object> contextMap){
        try {
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent(MessageConstants.DISEASE_SUPPLEMENT_DESC);
            sendMessageData.setEventType(MessageConstants.BUTTON_SEND_DISEASE_SUPPLEMENT_DESC);
            sendMessageData.setParam(contextMap);
            logger.info("FrontFassUpdateDiagSupplyInfo->sendMessage, sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("FrontFassUpdateDiagSupplyInfo->sendMessage, sendResult={}", JsonUtil.toJSONString(sendResult));
        } catch (Exception e) {
            logger.error("FrontFassUpdateDiagSupplyInfo->sendMessage, error", e);
        }
    }
}
