package com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.impl;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.AbstractChatBotProcessStrategy;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @ClassName ChatBotCompletionsDataProcessStrategyImpl
 * @Author gaoyanguo3
 * @Description
 * @Date 13:58 2025/4/14
 **/
@Component(value = "completionsDataChatBotProcessStrategy")
@Slf4j
public class ChatBotCompletionsDataProcessStrategyImpl extends AbstractChatBotProcessStrategy {


    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private VegaService vegaService;


    @Override
    protected void checkParam(ProcessContext processContext) {

    }

    @Override
    protected ScreenItemInfo getScreenItemInfo(ProcessContext context) {

        ScreenItemInfo templateItemInfo = context.getTemplateItemInfo();

        return null;
    }


    @SneakyThrows
    @Override
    protected void doProcess(ProcessContext context) {


    }






    @Override
    protected void writeCacheAndSessionContext(ProcessContext context) {

    }

    @Override
    protected void handlerHighLightWords(ProcessContext context) {


    }

    @Override
    protected void handlerWriteDongDong(ProcessContext context) {


    }

    @Override
    protected void handlerResponseEndData(ProcessContext context) {

    }

    @Override
    protected void handlerCustomPostProcess(ProcessContext context) {

    }
}
