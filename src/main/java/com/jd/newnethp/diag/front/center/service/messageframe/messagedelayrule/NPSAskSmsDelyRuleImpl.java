package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ButtonConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBody;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyChatInfo;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/26 13:46
 */
@Component("NPSAskSmsDelyRule")
public class NPSAskSmsDelyRuleImpl implements MessageDelayRuleService {
    private static final Logger logger = LogUtil.getLogger(NPSLastTenMinutesDelyRuleImpl.class);
    /**
     *  患者
     */
    public static final String PATIENT = "jd.dyf";
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Long result = -1L;
        //计时开始时间
        String startTime = "7:00:00";
        //计时结束时间
        String endTime = "23:00:00";
        try {
            if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
                logger.error("NPSAskSmsDelyRuleImpl#executeRule -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
            }
            Long diagId = Long.parseLong(sendMessageData.getParam().get("diagId") + "");
            DiagQueryParam param = new DiagQueryParam();
            param.setDiagId(diagId);
            DiagInfoDTO diagInfoDTO = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
            if (diagInfoDTO == null) {
                logger.error("NPSAskSmsDelyRuleImpl#executeRule -> 上下文中不存在问诊单信息，NPSLastTenMinutesSendRule校验不通过，不发送此规则短信");
                throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
            }

            String sid = StringUtil.hasBlank(diagInfoDTO.getSid()) ? diagInfoDTO.getGid():diagInfoDTO.getSid();
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryHistoryMessageList(diagInfoDTO.getUserPin(), sid, diagInfoDTO.getTenantType());
            if(CollectionUtil.isEmpty(chatMessages)){
                logger.info("NPSAskSmsDelyRuleImpl#executeRule,chatMessages is null");
                throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
            }

            String customJsonData = "";
            ChatMessage chatMessage = null;
            for(int i=chatMessages.size();i>0;i--){
                chatMessage = chatMessages.get(i-1);

                String sendFrom = chatMessage.getBody().getChatinfo().getSendFrom();
                if("server".equals(sendFrom)){
                    continue;
                }
                if("jd.doctor".equals(chatMessage.getFrom().getApp())){
                    logger.info("NPSAskSmsDelyRuleImpl#executeRule,last message is doctor");
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.TRADEDIAGINFO_UPDATE);
                }


                logger.info("NPSAskSmsDelyRuleImpl#executeRule,chatMessage={}",JsonUtil.toJSONString(chatMessage));
                String fromApp = chatMessage.getFrom().getApp();
                if(!PATIENT.equals(fromApp)){
                    logger.info("NPSAskSmsDelyRuleImpl#executeRule,message not from patient");
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.TRADEDIAGINFO_UPDATE);
                }
                ChatMessageBody body = chatMessage.getBody();
                if(body == null){
                    logger.info("NPSAskSmsDelyRuleImpl#executeRule,body is null");
                    continue;
                }
                ChatMessageBodyChatInfo chatinfo = body.getChatinfo();
                if(chatinfo == null){
                    logger.info("NPSAskSmsDelyRuleImpl#executeRule,chatinfo is null");
                    continue;
                }

                customJsonData = chatinfo.getCustomJsonData();
                if(StringUtil.hasBlank(customJsonData)){
                    logger.info("NPSAskSmsDelyRuleImpl#executeRule,chatinfo is null");
                    continue;
                }
                break;
            }

            if(StringUtil.hasBlank(customJsonData)){
                logger.info("NPSAskSmsDelyRuleImpl#executeRule,customJsonData is null");
                throw BusinessException.asBusinessException(AppBusinessErrorCode.TRADEDIAGINFO_UPDATE);
            }

            JSONObject customJsonDataObject = JsonUtil.parseObject(customJsonData);
            Boolean isAsk = customJsonDataObject.getBoolean("isAsk");

            if(isAsk != null && isAsk){
                if(chatMessage.getTimestamp() == null){
                    logger.info("NPSAskSmsDelyRuleImpl#executeRule,ask time is null");
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.TRADEDIAGINFO_UPDATE);
                }

                //是否为日间追问的
                Date askDate=new Date(chatMessage.getTimestamp());
                String format = "HH:mm:ss";
                String askTime = DateUtil.formatDate(askDate, format);

                String enhancingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENHANCINGCONFIG, "");
                logger.info("NPSAskSmsDelyRuleImpl#executeRule--> enhancingConfig:{}", enhancingConfig);
                Boolean testUser = false;
                if (StringUtil.isNotEmpty(enhancingConfig)) {
                    JSONObject jsonObjectEnhancingConfig = JsonUtil.parseObject(enhancingConfig);
                    //为了便于测试和线上验证，添加了白名单，白名单里的医生平均接诊时间 退诊时间可以随意设置
                    String userPinValue = jsonObjectEnhancingConfig.getString(diagInfoDTO.getUserPin() + "");
                    if (StringUtil.isNotEmpty(userPinValue)) {
                        testUser = true;
                        logger.info("NPSAskSmsDelyRuleImpl#executeRule-->test pin");
                        startTime = jsonObjectEnhancingConfig.getString(ButtonConstant.STARTTIMETEST);
                        endTime = jsonObjectEnhancingConfig.getString(ButtonConstant.ENDTIMETEST);
                    } else {
                        //取默认退诊时间 4小时
                        startTime = jsonObjectEnhancingConfig.getString(ButtonConstant.STARTTIME);
                        endTime = jsonObjectEnhancingConfig.getString(ButtonConstant.ENDTIME);
                    }
                }

                boolean isDay = TimeUtil.whetherInDefineTime(askTime, startTime, endTime);
                logger.info("NPSAskSmsDelyRuleImpl#executeRule,isDay={}",isDay);
                if(!isDay){
                    if(TimeUtil.isAfter(askTime,endTime)){
                        //因为是23:00:00~23:59:59 所以需要计算到第二天11点的剩余秒数
                        result = TimeUtil.getSecondsLeftToSometimeInADay(1, 11);
                        logger.info("NPSAskSmsDelyRuleImpl#executeRule,isAfter result={}",result);

                    }else{
                        //因为是00:00:00~7:00:00  随意需要计算到当天11点的剩余秒数
                        result = TimeUtil.getSecondsLeftToSometimeInADay(0, 11);
                        logger.info("NPSAskSmsDelyRuleImpl#executeRule,result={}",result);
                    }
                }else {
                    //因为是7:00:00~23:00:00 延迟4小时
                    if (StringUtil.isNotEmpty(enhancingConfig)) {
                        JSONObject jsonObjectEnhancingConfig = JsonUtil.parseObject(enhancingConfig);
                        result =jsonObjectEnhancingConfig.getLong("isAskTime");
                    }
                }
                //设置测试延迟时间
                if(testUser){
                    if (StringUtil.isNotEmpty(enhancingConfig)) {
                        JSONObject jsonObjectEnhancingConfig = JsonUtil.parseObject(enhancingConfig);
                        result =jsonObjectEnhancingConfig.getLong("isAskTimeTest");
                    }
                }
            }
        }catch (Exception e){
            logger.error("NPSAskSmsDelyRuleImpl#executeRule -> has error!", e);
        }
        logger.info("NPSAskSmsDelyRuleImpl#executeRule,result={}",result);
        return result;
    }
}
