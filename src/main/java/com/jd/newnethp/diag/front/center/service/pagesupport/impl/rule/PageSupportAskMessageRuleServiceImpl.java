package com.jd.newnethp.diag.front.center.service.pagesupport.impl.rule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportComponentRule;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBody;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyChatInfo;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 追问消息弹框按钮
 *
 * @author zhaobaolin1
 * @date 2022-03-01 8:29 PM
 **/
@Slf4j
@Service("pageSupportAskMessageRule")
public class PageSupportAskMessageRuleServiceImpl implements PageSupportComponentRule {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportAskMessageRuleServiceImpl.class);

    /**
     *  患者
     */
    public static final String PATIENT = "jd.dyf";

    @Override
    public boolean check(PageSupportContext pageSupportContext, String componentId) {
        List<ChatMessage> chatMessages = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_HISTORY_MESSAGE, List.class);
        if(CollectionUtil.isEmpty(chatMessages)){
            logger.info("ButtonListServiceImpl-->isAskMessage,false");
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
                logger.info("ButtonListServiceImpl-->isAskMessage,last message is doctor");
                return false;
            }
            break;
        }

        if(chatMessage == null){
            logger.info("ButtonListServiceImpl-->isAskMessage,no message");
            return false;
        }

        logger.info("ButtonListServiceImpl-->isAskMessage,chatMessage={}",JsonUtil.toJSONString(chatMessage));
        String fromApp = chatMessage.getFrom().getApp();
        if(!PATIENT.equals(fromApp)){
            logger.info("ButtonListServiceImpl-->isAskMessage,message not from patient");
            return false;
        }
        ChatMessageBody body = chatMessage.getBody();
        if(body == null){
            logger.info("ButtonListServiceImpl-->isAskMessage,body is null");
            return false;
        }
        ChatMessageBodyChatInfo chatinfo = body.getChatinfo();
        if(chatinfo == null){
            logger.info("ButtonListServiceImpl-->isAskMessage,chatinfo is null");
            return false;
        }

        String customJsonData = chatinfo.getCustomJsonData();
        if(StringUtil.hasBlank(customJsonData)){
            logger.info("ButtonListServiceImpl-->isAskMessage,chatinfo is null");
            return true;
        }

        JSONObject customJsonDataObject = JsonUtil.parseObject(customJsonData);
        Boolean isAsk = customJsonDataObject.getBoolean("isAsk");
        logger.info("ButtonListServiceImpl-->isAskMessage,isAsk={}",isAsk);
        if(isAsk != null && isAsk){
            return false;
        }

        return true;
    }
}