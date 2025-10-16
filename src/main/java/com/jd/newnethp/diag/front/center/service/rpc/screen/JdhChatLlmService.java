package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;

import java.util.List;
import java.util.Map;

public interface JdhChatLlmService {
    boolean addChatMessages(JdhChatLlmBaseReqDto reqDto);

    /**
     * 获取猜你想问
     * @param pin
     * @param sceneCode
     * @param skuList
     * @param timeoutSecond 毫秒
     * @return
     */
    List<String> getAiGuessAskResult(String pin, String sceneCode, List<String> skuList, Integer timeoutSecond);

    /**
     * 获取算法实体词
     * @param inputs
     * @return
     */
    Map<String, List<String>> getNerWords(List<String> inputs, Integer timeoutMilliSec);

    /**
     * 添加信息到上下文
     * @param paramMap
     * @return
     */
    boolean addChatMessages(Map paramMap);
}
