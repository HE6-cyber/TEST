package com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.enums.ChatbotSseResponseEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotCompletionsResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotSseApiResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.convert.ChatbotCompletionsResponseDataConvert;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.AbstractChatBotProcessStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateStrategyFactory;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName ChatBotQiWeiProcessStrategyImpl
 * @Author gaoyanguo3
 * @Description
 * @Date 13:58 2025/4/14
 **/
@Component(value = "qiWeiChatBotProcessStrategy")
@Slf4j
public class ChatBotQiWeiProcessStrategyImpl extends AbstractChatBotProcessStrategy {


    @Autowired
    private RobotCreateStrategyFactory robotCreateStrategyFactory;


    @Override
    protected void checkParam(ProcessContext processContext) {
        log.info("ChatBotQiWeiProcessStrategyImpl.checkParam==>start ");
        ChatbotStreamRequestParam param = processContext.getRequestParam();
        if (StringUtil.isBlank(param.getRouterCode())){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isBlank(param.getUnionId())){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isBlank(param.getGroupId())){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }

    @Override
    protected ScreenItemInfo getScreenItemInfo(ProcessContext context) {
        log.info("ChatBotQiWeiProcessStrategyImpl.getScreenItemInfo==>start ");
        String  userPin  = context.getUserPin();
        String  unionId  = context.getRequestParam().getUnionId();
        String  groupId  = context.getRequestParam().getGroupId();
        if (StringUtil.isBlank(userPin)){
            userPin = unionId;
        }
        ScreenItemInfo templateItemInfo = context.getTemplateItemInfo();

        templateItemInfo.setPin(userPin);
        templateItemInfo.setGroupId(groupId);
        templateItemInfo.setUnionId(unionId);
        templateItemInfo.setSid(context.getRequestParam().getSid());
        templateItemInfo.setCreateNewRecord(context.getRequestParam().getCreateNewRecord());
        String configName = null;
        final Set<String> stringSet = templateItemInfo.getScreenDetailsExt().keySet();
        for (String key : stringSet) {
            if (key.startsWith("getScreen_strategy")) {
                configName = key;
                break;
            }
        }
        log.info("ChatBotQiWeiProcessStrategyImpl.getScreenItemInfo configName={}",configName);
        if (StringUtil.isBlank(configName)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        final RobotCreateServiceStrategy strategy = robotCreateStrategyFactory.getStrategyByName(configName);
        strategy.createService(templateItemInfo);
        log.info("ChatBotQiWeiProcessStrategyImpl.getScreenItemInfo->after={}", JsonUtil.toJSONString(templateItemInfo));

        ChatbotStreamRequestParam param = context.getRequestParam();
        param.setScreenRecordId(templateItemInfo.getScreenRecordId());

        return templateItemInfo;
    }


    @SneakyThrows
    @Override
    protected void doProcess(ProcessContext context) {
        long startTime = context.getStartTime();
        ScreenItemInfo templateItemInfo = context.getTemplateItemInfo();
        Map sseConfig = templateItemInfo.getSseConfig();
        String streamChatId = context.getStreamChatId();
        StreamEventSourceListener listener = context.getListener();
        Integer sseTimeout = (Integer) sseConfig.getOrDefault("sseTimeout",120000);
        Integer pullDataTimeout = (Integer) sseConfig.getOrDefault("pullDataTimeout",60000);
        Map<String,Object>  monitorMap = ChatBotMonitorContextHolder.getMonitorInfo();
        while (true){
            // 3.1、处理超时
            long currentTime = System.currentTimeMillis();
            boolean isTimeOut= currentTime-startTime>sseTimeout;
            if (isTimeOut){
                log.error("ChatBotQiWeiProcessStrategyImpl.doProcess  isTimeOut 超时自动结束 streamChatId={}",streamChatId);
                break;
            }
            // 3.2、获取数据
            Object result =listener.getData(pullDataTimeout, TimeUnit.MILLISECONDS);
            if (Objects.isNull(result)){
                log.error("ChatBotQiWeiProcessStrategyImpl.doProcess  listener.getData 超时未收到数据 streamChatId={}",streamChatId);
                context.setError(true);
                monitorMap.put("errorMsg","超时没有获取到响应数据");
                break;
            }
            ChatbotSseApiResponseData data = (ChatbotSseApiResponseData) result;
            if (Objects.equals(data.getSuccess(),false)){
                context.setSseHaveError(true);
                context.setError(true);
            }
            // 3.3、如果已经结束，则跳出循环
            if (data.getIsEnd()){
                log.info("ChatBotStreamingProcessStrategyImpl.doProcess data.isEnd() 结束 streamChatId={}",streamChatId);
                // 响应end
                context.setEndData(data);
                break;
            }
            handlerAttachmentList(data,context );
            handlerIntentAttachmentList(data,context);
            if (Objects.equals(data.getResponseType(), ChatbotSseResponseEnum.TEXT.getType())){
                String text = data.getText();
                if (StringUtil.isNotEmpty(text)){
                    context.appendText(text);
                }
            }
        }

    }






    @Override
    protected void writeCacheAndSessionContext(ProcessContext context) {
        log.info("ChatBotQiWeiProcessStrategyImpl.writeCache 不支持写缓存");
    }

    @Override
    protected void handlerHighLightWords(ProcessContext context) {
        log.info("ChatBotQiWeiProcessStrategyImpl.handlerHighLightWords 不支持高亮");

    }

    @Override
    protected void handlerWriteDongDong(ProcessContext context) {
        log.info("ChatBotQiWeiProcessStrategyImpl.handlerWriteDongDong 不支持写咚咚");

    }

    /**
     *  {
     *     "streamChatId": "xxxx",
     *     "userPin": "xxx",
     *     "unionId": "xxx",
     *     "screenItemId": "xxx",
     *     "text": "你好",
     *     "success":true,
     *     "sid": "xxx",
     *     "groupId": "xxx",
     *     "attachmentList": [
     *
     *     ],
     *     "intentAttachmentList": [
     *
     *     ]
     * }
     * @param context
     */
    @Override
    protected void handlerResponseEndData(ProcessContext context) {
        boolean isError = context.isError();
        log.info("ChatBotQiWeiProcessStrategyImpl.handlerResponseEndData isError={}",isError);
        HttpServletResponse response = context.getResponse();
        ChatbotCompletionsResponseData responseData = ChatbotCompletionsResponseDataConvert.buildCompletionsResponseData(context);
        log.info("ChatBotQiWeiProcessStrategyImpl.handlerResponseEndData responseData={}",JsonUtil.toJSONString(responseData));
        if (isError){
            handlerCompletionsResponse(BusinessErrorCode.UNKNOWN_ERROR.getCode(), context.getDefaultErrMsg(),responseData,response);
        }else {
            handlerCompletionsResponse(BusinessErrorCode.SUCCESS.getCode(), "ok",responseData,response);
        }
    }

    @Override
    protected void handlerCustomPostProcess(ProcessContext context) {

    }
}
