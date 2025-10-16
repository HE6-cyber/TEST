package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.im.datacenter.api.FacilitatorDataApi;
import com.jd.im.datacenter.domain.resault.BaseReaultVO;
import com.jd.im.datacenter.domain.resault.ChatLogMessage;
import com.jd.im.datacenter.domain.resault.ChatLogResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBody;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyChatInfo;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageUser;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 接诊事件将客服聊天以转诊卡片的形式推送给医患双方
 *
 * @author zhangyafeng1
 * @date 2022-10-16 18:24
 */
@Service
public class DiagReplyKeFuTransferCardLstestSessionInit implements MessageDataInit {

    private static Logger logger = LogUtil.getLogger(DiagReplyKeFuTransferCardLstestSessionInit.class);

    @Autowired
    private FacilitatorDataApi facilitatorDataApi;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        List<ChatMessage> diagReplyFastDiagMsgLatestSession = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.error("DiagReplyKeFuTransferCardLstestSession#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            diagReplyFastDiagMsgLatestSession = prepareKeFuMsgForDiagReply(diagInfo);
        } catch (DataInitException de) {
            logger.error("DiagReplyKeFuTransferCardLstestSession#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyKeFuTransferCardLstestSession#initData -> has error", e);
        }
        logger.info("DiagReplyKeFuTransferCardLstestSession#initData -> diagReplyKeFuTransferCardMsg={}", diagReplyFastDiagMsgLatestSession);
        return diagReplyFastDiagMsgLatestSession;
    }

    public List<ChatMessage> prepareKeFuMsgForDiagReply(DiagInfoTransferDTO diagInfo) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplyKeFuTransferCardLstestSession.prepareKeFuMsgForDiagReply");
        List<ChatMessage> msgList = new ArrayList<>();
        logger.info("|DiagReplyKeFuTransferCardLstestSessionInit->prepareKeFuMsgForDiagReply|diagInfo:{}", JsonUtil.toJSONString(diagInfo));
        try {
            String businessData = diagInfo.getBusinessData();
            JSONObject jsonObject = JsonUtil.parseObject(businessData);
            String ddKeFuSid = jsonObject.getString("ddKeFuSid");
            if (StringUtil.isBlank(ddKeFuSid)) {
                return null;
            }
            // 使用cid 从咚咚datacenter获取用户和客服的聊天记录
            BaseReaultVO<List<ChatLogResult>> baseReaultVO = facilitatorDataApi.getChatLog(ddKeFuSid);
            logger.info("|DiagReplyKeFuTransferCardLstestSessionInit->prepareKeFuMsgForDiagReply|baseReaultVO:{}", JsonUtil.toJSONString(baseReaultVO));
            if (BooleanUtils.toBoolean(baseReaultVO.getIsSuccess()) && CollectionUtil.isNotEmpty(baseReaultVO.getModel())) {
                msgList = this.buildChatMessage(baseReaultVO.getModel(), diagInfo);
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DiagReplyKeFuTransferCardLstestSession#prepareKeFuMsgForDiagReply -> has error",e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("DiagReplyKeFuTransferCardLstestSession#prepareKeFuMsgForDiagReply -> msgList:{}", JsonUtil.toJSONString(msgList));
        return msgList;
    }

    private List<ChatMessage> buildChatMessage(List<ChatLogResult> chatLogResultList, DiagInfoTransferDTO diagInfo) {
        List<ChatMessage> list = new ArrayList<>();
        for (ChatLogResult chatLogResult : chatLogResultList) {
            for (ChatLogMessage chatLogMessage : chatLogResult.getChatLogMessageList()) {
                ChatMessage chatMessage = this.buildChatMessage(chatLogMessage, diagInfo);
                // 只保留图文和图片消息
                if (Objects.equals("text", chatLogMessage.getType()) || Objects.equals("image", chatLogMessage.getType())) {
                    list.add(chatMessage);
                }
            }
        }
        return list;
    }

    private ChatMessage buildChatMessage(ChatLogMessage chatLogMessage, DiagInfoTransferDTO diagInfo) {
        ChatMessageUser from = new ChatMessageUser();
        ChatMessageUser to = new ChatMessageUser();
        Integer waiterSend = chatLogMessage.getWaiterSend();
        // 自定义的消息发送方身份
        String customerSenderIdentity = null;
        if (Objects.equals(waiterSend, 0)) {
            // 顾客发消息
            from.setApp("jd.dyf").setPin(chatLogMessage.getCustomer());
            to.setPin(chatLogMessage.getWaiter());
            // 写一个身份表示：客服会话消息中的用户
            customerSenderIdentity = "kefuim_user";
        } else if (Objects.equals(waiterSend, 1)) {
            // 客服发消息，app不传
            from.setPin(chatLogMessage.getWaiter());
            to.setApp("jd.dyf").setPin(chatLogMessage.getCustomer());
            // 写一个身份表示：客服会话消息中的客服
            customerSenderIdentity = "kefuim_kefu";
        }
        ChatMessageBody body = new ChatMessageBody();
        ChatMessage chatMessage = new ChatMessage();
        Long msgTime = Objects.nonNull(chatLogMessage.getLongCreated()) ? chatLogMessage.getLongCreated() : System.currentTimeMillis();
        chatMessage.setId(UUID.randomUUID().toString())
                .setVer("4.3")
                .setTimestamp(msgTime)
                .setMid(chatLogMessage.getMid())
                .setType("duo_message")
                .setFrom(from)
                .setTo(to)
                .setBody(body);
        ChatMessageBodyChatInfo chatInfo = new ChatMessageBodyChatInfo();
        chatInfo.setPatientSex(diagInfo.getPatientSex());
        chatInfo.setCustomerSenderIdentity(customerSenderIdentity);
        body.setType(chatLogMessage.getType())
                .setContent(chatLogMessage.getContent())
                // 图片传url
                .setUrl(chatLogMessage.getImgUrl())
                .setChatinfo(chatInfo);
        return chatMessage;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYKEFUTRANSFERCARDLSTESTSESSION_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYKEFUTRANSFERCARDLSTESTSESSION_OF_MESSAGE_DATA_INIT.getKey();
    }

}