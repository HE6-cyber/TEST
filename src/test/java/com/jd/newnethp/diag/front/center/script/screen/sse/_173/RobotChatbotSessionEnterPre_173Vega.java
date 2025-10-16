package com.jd.newnethp.diag.front.center.script.screen.sse._173;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

/**
 * @author lijinzhao6
 * @description: AI宠医小牧直接进入会话场景
 * @date 2025/4/21 11:22
 */
public class RobotChatbotSessionEnterPre_173Vega extends SingletonScript {
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private FassExecuteService fassExecuteService;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSessionEnterPre_173Vega -> run | binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("param");
        if (Objects.isNull(param)) {
            logger.error("RobotChatbotSessionEnterPre_173Vega paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String url = binding.getVariable("url").toString();
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
        String bizCode = HttpUtil.getParamFromUrl(url, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);

        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        switch (Objects.requireNonNull(bizCode)) {
            case "skuDetail":
                streamChatThreadPoolTaskExecutor.submit(() -> {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                    Map<String, Object> checkParam = Maps.newHashMap();
                    checkParam.put("param", screenItemInfo);
                    checkParam.put(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY, bizCode);
                    fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotChatbotSkuDetailConsult_173Vega"));
                });
                break;
            default:
                break;
        }
        return null;
    }

}
