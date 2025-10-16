package com.jd.newnethp.diag.front.center.service.pagesupport.impl.rule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportComponentRule;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DiagEnhanceParam;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBody;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyChatInfo;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 补偿权益按钮
 *
 * @author zhaobaolin1
 * @date 2022-03-01 8:29 PM
 **/
@Slf4j
@Service("pageSupportCompensationInterestsRule")
public class PageSupportCompensationInterestsRuleServiceImpl implements PageSupportComponentRule {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportCompensationInterestsRuleServiceImpl.class);

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private MessageFrameUtil messageFrameUtil;

    @Override
    public boolean check(PageSupportContext pageSupportContext, String componentId) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfo == null){
            logger.info("PageSupportFollowUpPackageRuleServiceImpl->check,diagInfo is null");
            return false;
        }
        List<ChatMessage> chatMessages = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_HISTORY_MESSAGE, List.class);
        if(CollectionUtil.isEmpty(chatMessages)){
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests,false");
            return false;
        }
        DiagEnhanceParam param = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_ENHANCE_PARAM, DiagEnhanceParam.class);

        ChatMessage chatMessage = null;
        for(int i=chatMessages.size();i>0;i--){
            chatMessage=chatMessages.get(i-1);
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests,chatMessage={}",JsonUtil.toJSONString(chatMessage));
            if(chatMessage == null){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,no message");
                continue;
            }

            //如果消息的时间在下单时间前  说明这条消息是前一单的消息，不用展示追问包弹窗
            Long timestamp = chatMessage.getTimestamp();
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests -> timestamp={}",timestamp);
            if(isBeforeOrderDate(timestamp,diagInfo)){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests -> messageDate before orderDate,false");
                return false;
            }

            String sendFrom = chatMessage.getBody().getChatinfo().getSendFrom();
            if("server".equals(sendFrom)){
                continue;
            }
            if("jd.doctor".equals(chatMessage.getFrom().getApp())){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,last message is doctor");
                return false;
            }

            ChatMessageBody body = chatMessage.getBody();
            if(body == null){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,body is null");
                continue;
            }

            ChatMessageBodyChatInfo chatinfo = body.getChatinfo();
            if(chatinfo == null){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,chatinfo is null");
                continue;
            }

            String customJsonData = chatinfo.getCustomJsonData();
            if(StringUtil.hasBlank(customJsonData)){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,chatinfo is null");
                continue;
            }

            JSONObject customJsonDataObject = JsonUtil.parseObject(customJsonData);
            Boolean isAsk = customJsonDataObject.getBoolean("isAsk");

            if(isAsk != null && isAsk){
                if(chatMessage.getTimestamp() == null){
                    logger.info("ButtonListServiceImpl-->isShowCompensationInterests,ask time is null");
                    return false;
                }

                //是否为日间追问的
                Date askDate=new Date(chatMessage.getTimestamp());
                String format = "HH:mm:ss";
                String nowTime = DateUtil.formatDate(askDate, format);
                try {
                    boolean isDay = TimeUtil.whetherInDefineTime(nowTime, param.getStartTime(), param.getEndTime());
                    if(!isDay){
                        //夜间追问的消息  超过11点不回才弹窗，所以需要计算到11点的剩余秒数
                        if(TimeUtil.isAfter(nowTime,param.getEndTime())){
                            //因为是23:00:00~23:59:59  随意需要计算到第二天11点的剩余秒数
                            Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(1, 11);
                            param.setIsAskTime(secondsLeftToSometimeInADay);
                        }else{
                            //因为是00:00:00~11:00:00  随意需要计算到当天11点的剩余秒数
                            Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(0, 11);
                            param.setIsAskTime(secondsLeftToSometimeInADay);
                        }
                    }
                } catch (Throwable e) {
                    logger.error("PageSupportCompensationInterestsRuleServiceImpl->check,error", e);
                    return false;
                }

                //测试用
                String enhancingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENHANCINGCONFIG, "");
                logger.info("NPSAskSmsDelyRuleImpl#executeRule--> enhancingConfig:{}", enhancingConfig);
                if (StringUtil.isNotEmpty(enhancingConfig)) {
                    JSONObject jsonObjectEnhancingConfig = JsonUtil.parseObject(enhancingConfig);
                    //为了便于测试和线上验证，添加了白名单，白名单里的医生平均接诊时间 退诊时间可以随意设置
                    String userPinValue = jsonObjectEnhancingConfig.getString(diagInfo.getUserPin() + "");
                    if (StringUtil.isNotEmpty(userPinValue)) {
                        logger.info("NPSAskSmsDelyRuleImpl#executeRule-->test pin");
                        Long isAskTimeTest = jsonObjectEnhancingConfig.getLong("isAskTimeTest");
                        param.setIsAskTime(isAskTimeTest);
                    }
                }

                //发消息
                sendMsg(diagInfo);
                Date startTimingDate = new Date(chatMessage.getTimestamp());
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_TIMEOUT_THRESHOLD, param.getIsAskTime());
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUNTDOWN + "_" + componentId, getCountdownTime(startTimingDate, param.getIsAskTime()));
                return true;
            }else{
                continue;
            }
        }
        logger.info("ButtonListServiceImpl-->isShowCompensationInterests,not show compensation interests");
        return false;
    }

    /**
     * 计算时间差
     * @param dimensionTime
     * @param compareTime
     * @return
     */
    private Long getCountdownTime(Date dimensionTime, Long compareTime){
        try {
            Long betweenDate = TimeUtil.timeDifferce(dimensionTime);
            if (compareTime > betweenDate) {
                return compareTime - betweenDate;
            } else {
                return 0L;
            }
        } catch (Exception e) {
            return 0L;
        }
    }
    /**
     * 发消息
     * @param diagInfo
     */
    private void sendMsg(DiagInfoDTO diagInfo) {
        try {
            logger.info("ButtonListServiceImp#sendMsg -> 准备发送消息, diagId={}", diagInfo.getPlatformDiagId());
            Map<String, Object> param = new HashMap<>();
            NethpDiagEventParam nethpDiagEventParam = new NethpDiagEventParam();
            nethpDiagEventParam.setDiagId(diagInfo.getPlatformDiagId());
            nethpDiagEventParam.setUserPin(diagInfo.getUserPin());

            param.put("diagEventParam", nethpDiagEventParam);
            param.put("diagId", diagInfo.getPlatformDiagId());
            param.put("userPin", diagInfo.getUserPin());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("diag");
            sendMessageData.setEventType("ASK_SMS");
            sendMessageData.setParam(param);
            logger.info("ButtonListServiceImp#sendMs -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> result = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ButtonListServiceImp#sendMs -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(result));
        } catch (Throwable t) {
            logger.error("ButtonListServiceImp#sendMs -> 消息发送失败",t);
        }
    }

    /**
     * 消息时间是否在下单前
     * @param timestamp
     * @param diagInfo
     * @return
     */
    public Boolean isBeforeOrderDate(Long timestamp,DiagInfoDTO diagInfo){
        Boolean isBeforeOrderDate = false;
        Date messageDate = new Date(timestamp);
        Date orderDate = diagInfo.getOrderTime();
        if(TimeUtil.isBefore(messageDate,orderDate)){
            isBeforeOrderDate = true;
        }
        logger.info("ButtonListServiceImpl-->isBeforeOrderDate={}",isBeforeOrderDate);
        return  isBeforeOrderDate;
    }
}