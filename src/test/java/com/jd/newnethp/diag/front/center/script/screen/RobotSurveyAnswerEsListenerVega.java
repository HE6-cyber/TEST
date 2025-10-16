package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.AesUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.SurveyAnswerNotifyMsg;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 处理答卷脚本
 * @date 2024/7/30 09:55
 */
public class RobotSurveyAnswerEsListenerVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private ScreenToolService screenToolService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotSurveyAnswerEsListenerVega -> run | binding:{}", JSON.toJSONString(binding));
        final boolean hasVariable = binding.hasVariable("surveyAnswerNotifyMsg");
        if (!hasVariable) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("success", true);
        final SurveyAnswerNotifyMsg surveyAnswerNotifyMsg = (SurveyAnswerNotifyMsg) binding.getVariable("surveyAnswerNotifyMsg");
        try {
            Long surveyId = 2094609L;
            if (!Objects.equals(surveyAnswerNotifyMsg.getSurveyId(), surveyId)) {
                return jsonObject;
            }
            logger.info("RobotSurveyAnswerEsListenerVega -> run | 消费到问卷ID:{}的消息:{}", surveyId, JSON.toJSONString(surveyAnswerNotifyMsg));
            final String itemId = surveyAnswerNotifyMsg.getExt1();
            String userPin = surveyAnswerNotifyMsg.getUserPin();
            final String recordId = surveyAnswerNotifyMsg.getExt3();
            final String encryptPin = surveyAnswerNotifyMsg.getExt4();
            final String encryptPin2 = surveyAnswerNotifyMsg.getExt5();
            if (Objects.equals(userPin, "(匿名)")) {
                userPin = AesUtil.decrypt(encryptPin + encryptPin2, ScreenRecordConstant.AES_KEY);
            }
            if (StringUtil.isBlank(userPin)) {
                logger.error("RobotSurveyAnswerEsListenerVega -> run | 用户pin获取失败，请检查！");
            }

            //设置用户已经填写过问卷，30天内不再推送
            final String hasFillSatisfySurveyUserRedisKey = RobotRedisKeyUtil.getHasFillSatisfySurveyUserRedisKey(itemId, userPin);
            //30 * 60 * 24分钟=30天
            jimRedisService.setEx(hasFillSatisfySurveyUserRedisKey, "1", 30 * 60 * 24, TimeUnit.MINUTES);
            logger.info("RobotSurveyAnswerEsListenerVega -> run | has set fill survey cache:{}", userPin);
            //更新消息
            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId);
            final String s = jimRedisService.get(cacheKey);
            ScreenItemInfo screenItemInfo = JSON.parseObject(s, ScreenItemInfo.class);
            updateUserLastMsg(screenItemInfo);

        } catch (Throwable throwable) {
            logger.error("RobotSurveyAnswerEsListenerVega -> run | throwable", throwable);
            Profiler.businessAlarm("UMP_CUSTOM_KEY_RobotSurveyAnswerEsListenerVega", String.format("RobotSurveyAnswerEsListenerVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), throwable.getMessage()));
        }
        return jsonObject;
    }

    private void updateUserLastMsg(ScreenItemInfo itemInfo) {
        try {
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(itemInfo.getPin());
            queryMsgParam.setSid(itemInfo.getSid());
            queryMsgParam.setStartTime(itemInfo.getStartTime().getTime());
            queryMsgParam.setEndTime(System.currentTimeMillis());
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                //last message
                ChatMessage chatMessage = chatMessages.get(0);

                final String change = chatMessage.getBody().getChange();
                if (StringUtil.isBlank(change)) {
                    return;
                }
                final JSONObject jsonObject = JSON.parseObject(change);
                if (!jsonObject.containsKey("attachmentType")) {
                    return;
                }
                jsonObject.put("attachmentType", "survey_filled");

                //更新
                screenToolService.updateChatMsg(itemInfo.getScreenRecordId(), chatMessage.getMid(), itemInfo.getPin(), jsonObject);
            }
        } catch (Exception e) {
            logger.error("RobotSurveyAnswerEsListenerVega#run updateUserLastMsg error", e);
        }
    }


}
