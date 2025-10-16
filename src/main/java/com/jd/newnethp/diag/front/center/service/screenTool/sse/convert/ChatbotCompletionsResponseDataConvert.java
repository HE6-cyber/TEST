package com.jd.newnethp.diag.front.center.service.screenTool.sse.convert;

import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotCompletionsResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ProcessContext;

import java.util.List;

public class ChatbotCompletionsResponseDataConvert {


    public static  ChatbotCompletionsResponseData  buildCompletionsResponseData(ProcessContext context){
        String finalAllLLmText = context.getFinalText();
        List<Object> attachments = context.getAttachments();
        ChatbotCompletionsResponseData responseData =new ChatbotCompletionsResponseData();
        boolean isError = context.isError();
        responseData.setSuccess(!isError);
        responseData.setText(finalAllLLmText);
        responseData.setLogId(context.getTraceId());
        responseData.setAttachmentList(attachments);
        responseData.setScreenRecordId(context.getScreenItemInfo().getScreenRecordId());
        responseData.setSid(context.getScreenItemInfo().getSid());
        responseData.setGroupId(context.getRequestParam().getGroupId());
        responseData.setUnionId(context.getRequestParam().getUnionId());
        responseData.setScreenItemId(context.getScreenItemId());
        responseData.setStreamChatId(context.getStreamChatId());
        responseData.setIntentAttachmentList(context.getIntentAttachmentList());
        return responseData;
    }

}
