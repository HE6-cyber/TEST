package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.base.ChatMessageUser;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonBody;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatInfo;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import org.springframework.beans.BeanUtils;

import java.util.Objects;

public class ChatbotCommonChatMessageBuildUtil {

    public static CommonChatMessage  buildCommonChatMessage(ChatbotStreamRequestParam param){
        CommonChatMessage commonChatMessage = new CommonChatMessage();
        commonChatMessage.setMid(param.getMid());
        ChatMessageUser from = new ChatMessageUser();
        from.setPin(param.getUserPin());
        from.setClientType("m");
        from.setApp("jd.dyf");
        commonChatMessage.setFrom(from);

        ChatMessageUser to =new ChatMessageUser();
        to.setApp("jd.doctor");
        commonChatMessage.setTo(to);
        commonChatMessage.setType("chat_message");
        ChatbotStreamQueryParam query = param.getQuery();
        CommonBody body = new CommonBody();
        body.setType(query.getType());
        body.setRender("user");
        body.setMid(param.getMid());
        body.setUrl(query.getUrl());
        body.setContent(query.getContent());
        if(Objects.equals(query.getType(),"template2")){
            body.setContent(query.getContent());
        }
        CommonChatInfo chatInfo =new CommonChatInfo();
        chatInfo.setAddressBook("9");
        chatInfo.setCustomJsonData(query.getCustomJsonData());
        chatInfo.setDiagId(String.valueOf(param.getScreenRecordId()));
        chatInfo.setSid(param.getSid());
        body.setChatinfo(chatInfo);
        CommonChatInfo commonParam =new CommonChatInfo();
        BeanUtils.copyProperties(chatInfo,commonParam);
        body.setParam(commonParam);
        commonChatMessage.setBody(body);
        return commonChatMessage;
    }
}
