package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author houkaifan.1
 * @description: 大模型美瞳校验
 * @date 2025/09/11 15:18
 */

public class FrontFassMeiTongCheckVega extends SingletonScript {
    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassMeiTongCheckVega -> run | binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        logger.info("FrontFassMeiTongCheckVega -> run | listener={}", JsonUtil.toJSONString(listener));
        String url = (String) binding.getVariable("url");
        if (StringUtil.isNotBlank(url)) {
            logger.error("FrontFassMeiTongCheckVega paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            invokeMeiTongCheckModel(listener, result, url);
        } catch (Throwable e) {
            logger.error("FrontFassMeiTongCheckVega.run  ex", e);
            result.put("success", false);
        }
        return result;
    }

    void invokeMeiTongCheckModel(StreamEventSourceListener listener, Map<String, Object> result, String url) {
        final Map<String, Object> environmentInfo = getEnvironmentInfo(listener);
        ShanHeAgentStreamChatModelParam shanHeAgentStreamChatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);

        shanHeAgentStreamChatModelParam.setRouterCode("chatbot.xiaowei.skuConsult.MeiTong");
        shanHeAgentStreamChatModelParam.setBizCode("chatbot.xiaowei.skuConsult.MeiTongCheck");
        String paramQuery = shanHeAgentStreamChatModelParam.getQuery();
        if (Objects.isNull(paramQuery)){
            shanHeAgentStreamChatModelParam.setQuery("");
        }
        if (StringUtil.isNotBlank(url)) {
            List<String> separationImgList = separationImg(url);
            shanHeAgentStreamChatModelParam.setFileType("image");
            shanHeAgentStreamChatModelParam.setFileUrl(separationImgList);
        }
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, shanHeAgentStreamChatModelParam);
        logger.info("FrontFassMeiTongCheckVega -> invokeMeiTongCheckModel | llmResult={}", JsonUtil.toJSONString(llmResult));
        Boolean success = (Boolean) llmResult.getOrDefault("success", false);
        result.put("success", success);
        if (success) {
            result.put("llmResult", llmResult);
        }
        result.put("isFinish",true);
    }

    private static List<String> separationImg(String imgUrl){
        return Arrays.stream(imgUrl.split(","))
                .collect(Collectors.toList());
    }

    @NotNull
    private Map<String, Object> getEnvironmentInfo(StreamEventSourceListener listener) {
        Map<String, Object> environmentInfo = new HashMap<>();
        environmentInfo.put("shanHeApiUrl", propertyUtil.getShanHeApiDomain());
        environmentInfo.put("shanHeEnv", propertyUtil.getShanHeApiEnv());
        environmentInfo.put("shanHeAppToken", "B425472819CC8C4D58888FB6D77409AD");
        environmentInfo.put("shanHeSpaceId", 15L);
        environmentInfo.put("pin", listener.getScreenItemInfo().getPin());
        environmentInfo.put("streamChatId", listener.getStreamChatId());
        return environmentInfo;
    }

}
