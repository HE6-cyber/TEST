package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBody;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyChatInfo;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/26 13:06
 */
@Component("NPSAskSmsSendRule")
public class NPSAskSmsSendRule extends AbstractSendMsgRule{
    private final Logger logger = LoggerFactory.getLogger(getClass());
    /**
     *  患者
     */
    public static final String PATIENT = "jd.dyf";
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {

        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("NPSAskSmsSendRule#executing -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return false;
        }
        DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
        if (diagInfoTransferDTO == null) {
            logger.error("NPSAskSmsSendRule#executing -> 上下文中不存在问诊单信息，NPSLastTenMinutesSendRule校验不通过，不发送此规则短信");
            return false;
        }

        String sid = StringUtil.hasBlank(diagInfoTransferDTO.getSid()) ? diagInfoTransferDTO.getGid():diagInfoTransferDTO.getSid();
        List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryHistoryMessageList(diagInfoTransferDTO.getUserPin(), sid, diagInfoTransferDTO.getTenantType());
        if(CollectionUtil.isEmpty(chatMessages)){
            logger.info("NPSAskSmsSendRule#executings,chatMessages is null");
            return false;
        }


        ChatMessage chatMessage = null;
        for(int i=chatMessages.size();i>0;i--){
            chatMessage=chatMessages.get(i-1);

            String sendFrom = chatMessage.getBody().getChatinfo().getSendFrom();
            if("server".equals(sendFrom)){
                continue;
            }
            if("jd.doctor".equals(chatMessage.getFrom().getApp())){
                logger.info("NPSAskSmsSendRule#executings,last message is doctor");
                return false;
            }
            break;
        }

        if(chatMessage == null){
            logger.info("NPSAskSmsSendRule#executings,no message");
            return false;

        }

        logger.info("NPSAskSmsSendRule#executings,chatMessage={}",JsonUtil.toJSONString(chatMessage));
        String fromApp = chatMessage.getFrom().getApp();
        if(!PATIENT.equals(fromApp)){
            logger.info("NPSAskSmsSendRule#executings,message not from patient");
            return false;
        }
        ChatMessageBody body = chatMessage.getBody();
        if(body == null){
            logger.info("NPSAskSmsSendRule#executings,body is null");
            return false;
        }
        ChatMessageBodyChatInfo chatinfo = body.getChatinfo();
        if(chatinfo == null){
            logger.info("NPSAskSmsSendRule#executings,chatinfo is null");
            return false;
        }

        String customJsonData = chatinfo.getCustomJsonData();
        if(StringUtil.hasBlank(customJsonData)){
            logger.info("NPSAskSmsSendRule#executings,chatinfo is null");
            return false;
        }

        JSONObject customJsonDataObject = JsonUtil.parseObject(customJsonData);
        Boolean isAsk = customJsonDataObject.getBoolean("isAsk");

        if(isAsk != null && isAsk){
            logger.info("NPSAskSmsSendRule#executings,return true");
            return true;
        }
        return false;
    }
}
