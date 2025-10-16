package com.jd.newnethp.diag.front.center.service.screenTool.sse.factory;

import com.jd.newnethp.diag.front.center.service.screenTool.enums.ChatBotProcessModeServiceEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.ChatbotProcessStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 策略模式
 *
 * @author gaoyanguo3
 * @date 2021-02-21 11:24
 */
@Service
@Slf4j
public class ChatbotApiProcessStrategyFactory {


    /**
     *
     * @see
     */
    @Autowired
    private final Map<String, ChatbotProcessStrategy> PROCESS_MAP = new ConcurrentHashMap<>();



    /**
     * 返回协议的具体实现
     *
     * @return
     */
    public ChatbotProcessStrategy getService(String routerCode) {
        String serviceByCode = ChatBotProcessModeServiceEnum.getServiceByCode(routerCode);
        return PROCESS_MAP.get(serviceByCode);
    }



}
