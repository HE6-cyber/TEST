package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


public class RobotChatbotSseChatPreProcessor_168Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;
    @Autowired
    private ProductQueryRpc productQueryRpc;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        try {
            logger.info("RobotChatbotSseChatPreProcessor_168Vega.run binding={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("RobotChatbotSseChatPreProcessor_168Vega.run listener为空");
                return resultMap;
            }
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) chatbotSseListener;

            JSONObject attachmentPreWords = new JSONObject();
            attachmentPreWords.put("code", "loading");
            attachmentPreWords.put("position", "process");
            Map<String, Object> wordsMap = new HashMap<>();
            wordsMap.put("text", "正在分析您的问题");
            wordsMap.put("processText", "思考");
            attachmentPreWords.put("data", wordsMap);
            listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));

            boolean isSkuDetail = false;
            String bizCode = HttpUtil.getParamFromUrl(listener.getScreenItemInfo().getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            if (Objects.equals(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode(), bizCode)) {
                isSkuDetail = true;
            }

            //获取 用户输入,如果是固定话术的话,走发送查找优惠券逻辑
            String content = listener.getParam().getQuery().getContent();
            if (isSkuDetail) {
                if (StringUtil.isNotBlank(content) && content.contains("有优惠")) {
                    listener.putVariable("bizCode", ChatbotBizCodeEnum.FIND_DISCOUNTS.getCode());
                    resultMap.put("isFinish", false);
                    return resultMap;
                }
            }

            //判断是否有固定猜你想问回复
            if (isSkuDetail) {
                String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(listener.getScreenItemInfo().getScreenRecordId().toString(), listener.getScreenItemInfo().getPin());
                String lastSkuId = jimRedisService.get(skuRedisKey);
                if (StringUtil.isNotBlank(lastSkuId)) {
                    //判断sku是否有固定回复
                    final String redisKey = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(listener.getScreenItemInfo().getScreenItemId(), lastSkuId, content);
                    final boolean exsits = jimRedisAiRobotService.exsits(redisKey);
                    if (exsits) {
                        listener.putVariable("bizCode", ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
                        resultMap.put("isFinish", false);
                    }

                    //判断三级类目是否有固定回复
                    final SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(lastSkuId);
                    if (Objects.nonNull(skuInfoDTO)) {
                        final String redisKey1 = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(listener.getScreenItemInfo().getScreenItemId(), skuInfoDTO.getCid().toString(), content);
                        final boolean exsits1 = jimRedisAiRobotService.exsits(redisKey1);
                        if (exsits1) {
                            listener.putVariable("bizCode", ChatbotBizCodeEnum.NURSE_SERVICE.getCode());
                            resultMap.put("isFinish", false);
                        }
                    }

                }
            } else {
                final String redisKey = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(listener.getScreenItemInfo().getScreenItemId(), content);
                final boolean exsits = jimRedisAiRobotService.exsits(redisKey);
                if (exsits) {
                    listener.putVariable("bizCode", ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
                    resultMap.put("isFinish", false);
                }
            }
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseChatPreProcessor_168Vega.run ex", ex);
            return resultMap;
        }

    }
}
