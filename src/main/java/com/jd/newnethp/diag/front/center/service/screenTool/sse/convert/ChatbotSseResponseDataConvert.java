package com.jd.newnethp.diag.front.center.service.screenTool.sse.convert;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotSseApiResponseData;

import java.util.Objects;

public class ChatbotSseResponseDataConvert {

    /**
     * 构建数据
     * @param text
     * @param attachment
     * @param responseType
     * @param isEnd
     * @return
     */
    private static ChatbotSseApiResponseData getChatbotSseApiResponseData(String text, Object attachment, String responseType, boolean isEnd,String streamChatId,
                                                                   String traceId,Long screenScreenId,String sid,String code,String msg){
        ChatbotSseApiResponseData responseData =new ChatbotSseApiResponseData();
        responseData.setResponseType(responseType);
        responseData.setText(text);
        responseData.setAttachment(attachment);
        responseData.setStreamChatId(streamChatId);
        responseData.setIsEnd(isEnd);
        responseData.setCode(code);
        responseData.setMsg(msg);
        responseData.setSuccess(true);
        if (!Objects.equals(BusinessErrorCode.SUCCESS.getCode(),code)){
            responseData.setSuccess(false);
        }
        responseData.setLogId(traceId);
        responseData.setScreenRecordId(screenScreenId);
        responseData.setSid(sid);
        return responseData;
    }


    public static ChatbotSseApiResponseData getSuccessChatbotSseApiResponseData(String text, Object attachment, String responseType, boolean isEnd,String streamChatId,
                                                                                String traceId,Long screenScreenId,String sid){
        return getChatbotSseApiResponseData(text,attachment,responseType,isEnd,streamChatId,traceId,screenScreenId,sid,BusinessErrorCode.SUCCESS.getCode(),BusinessErrorCode.SUCCESS.getDescription());
    }



    public static ChatbotSseApiResponseData getErrorChatbotSseApiResponseData(String text,String streamChatId,
                                                                                String traceId,Long screenScreenId,String sid,String msg){
        return getChatbotSseApiResponseData(text,null,"text",true,streamChatId,traceId,screenScreenId,sid,BusinessErrorCode.UNKNOWN_ERROR.getCode(),msg);
    }


    public static ChatbotSseApiResponseData getErrorSseApiResponseData(String text,String streamChatId,
                                                                              String traceId,Long screenScreenId,String sid,String msg,boolean isEnd){
        return getChatbotSseApiResponseData(text,null,"text",isEnd,streamChatId,traceId,screenScreenId,sid,BusinessErrorCode.UNKNOWN_ERROR.getCode(),msg);
    }

}
