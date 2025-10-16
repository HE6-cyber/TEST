package com.jd.newnethp.diag.front.center.script.screen.sse._168.biz;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.MainSearchProduct;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 168固定文本回复
 * @date 2025/8/26 17:50
 */
public class RobotMatchTextReply_168Vega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);

        ChatbotStreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
        }

        //匹配进行定制模型回复
        JSONObject customJsonData = JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
        final JSONObject customBiz = customJsonData.getJSONObject("customBiz");
        logger.info("RobotMatchTextReply_168Vega -> run | customJsonData:{}", customJsonData.toJSONString());
        logger.info("RobotMatchTextReply_168Vega -> run | bizData:{}", customBiz.toJSONString());
        if (Objects.nonNull(customBiz) && customBiz.containsKey("bizCode")) {
            final String string = customBiz.getString("bizCode");
            final String shanheBizCode = customBiz.getString("shanheBizCode");
            final String routerCode = customBiz.getString("routerCode");
            if (StringUtil.isNotBlank(shanheBizCode) && StringUtil.isNotBlank(routerCode)) {
                Map<String, Object> param = new HashMap<>();
                param.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
                return vegaService.executeScript("RobotMatchLlmReply_168Vega", param);
            }
        }


        boolean isSkuDetail = false;
        String bizCode = HttpUtil.getParamFromUrl(listener.getScreenItemInfo().getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        if (Objects.equals(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode(), bizCode)) {
            isSkuDetail = true;
        }


        //获取 用户输入,如果是固定话术的话,走发送查找优惠券逻辑
        String content = listener.getParam().getQuery().getContent();


//        JSONObject mockData = new JSONObject();
//        mockData.put("replyText", "根据您提供的信息，手部皮肤瘙痒，并伴有皮肤干燥、鳞屑，持续1-2周，这可能是**湿疹**导致的，也不能排除**接触性皮炎**的可能。");
//
//        List<JSONObject> asks = new ArrayList<>();
//        JSONObject ask = new JSONObject();
//        ask.put("question", "湿疹怎么治？");
//        ask.put("subcommand", "问诊咨询-症状");
//        ask.put("intent", "pro");
//        asks.add(ask);
//
//        mockData.put("guessTraceAsk", asks);
//        mockData.put("productNames", Arrays.asList("蛋白粉"));


        String cacheStr = null;
//        String cacheStr = JSON.toJSONString(mockData);

        //判断是否有固定猜你想问回复
        if (isSkuDetail) {
            String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(listener.getScreenItemInfo().getScreenRecordId().toString(), listener.getScreenItemInfo().getPin());
            String lastSkuId = jimRedisService.get(skuRedisKey);
            if (StringUtil.isNotBlank(lastSkuId)) {
                final String redisKey = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(listener.getScreenItemInfo().getScreenItemId(), lastSkuId, content);
                final String string = jimRedisAiRobotService.get(redisKey);
                if (StringUtil.isNotBlank(string)) {
                    cacheStr = string;
                }
            }
        } else {
            final String redisKey = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(listener.getScreenItemInfo().getScreenItemId(), content);
            final String string = jimRedisAiRobotService.get(redisKey);
            if (StringUtil.isNotBlank(string)) {
                cacheStr = string;
            }
        }
        if (StringUtil.isBlank(cacheStr)) {
            resultMap.put("isFinish", false);
            return resultMap;
        }

        final JSONObject jsonObject = JSON.parseObject(cacheStr, JSONObject.class);
        final String replyText = jsonObject.getString("replyText");
        listener.onLLmTextEvent(replyText);

        //构造商卡
        final String productName = jsonObject.getString("productNames");
        if (StringUtil.isNotBlank(productName)) {
            JSONObject skuCard = executeProductNamesSkuCard(listener, listener.getScreenItemInfo(), JSON.parseArray(productName, String.class));
            if (Objects.nonNull(skuCard)) {
                listener.onAttachmentEvent(Collections.singletonList(skuCard));
            }
        }

        //构造猜你追问
        final JSONArray jsonArray = jsonObject.getJSONArray("guessTraceAsk");
        if (CollectionUtil.isNotEmpty(jsonArray)) {
            final JSONObject builtGuessTraceAsk = buildGuessTraceAsk(jsonArray);
            listener.onAttachmentEvent(Collections.singletonList(builtGuessTraceAsk));
        }



        //构造发送图片
        final JSONArray imageList = jsonObject.getJSONArray("imageList");
        if (CollectionUtil.isNotEmpty(imageList)) {
            final JSONObject buildImageCard = buildImageCard(imageList);
            listener.onAttachmentEvent(Collections.singletonList(buildImageCard));
        }


        resultMap.put("isFinish", true);
        return resultMap;
    }


    private JSONObject executeProductNamesSkuCard(ChatbotStreamEventSourceListener listener, ScreenItemInfo screenItemInfo, List<String> productNames) {

        if (CollectionUtil.isEmpty(productNames)) {
            return null;
        }
        List<String> stringList;
        Map<String, Object> faasParam = Maps.newHashMap();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("product_names", productNames);
        faasParam.put("param", jsonObject);
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put("chatbotSseListener", listener);
        faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSku_168Vega");
        Map resultMap = fassExecuteService.executeFaasScript(faasParam);
        final List<Long> skuIdList = (List<Long>) resultMap.get("skuIdList");
        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }

        final List<MainSearchProduct> skuProductList = (List<MainSearchProduct>) resultMap.get("skuProductList");
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega -> executeProductNamesSkuCard | skuProductList:{}", JsonUtil.toJSONString(skuProductList));

        stringList = skuIdList.stream().map(String::valueOf).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(stringList) || stringList.size() < 3) {
            return null;
        }
        if (stringList.size() > 3) {
            stringList = stringList.subList(0, 3);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("product_names", productNames);
        faasParam2.put("skuIdList", stringList);
        faasParam2.put("screenItemInfo", screenItemInfo);
        faasParam2.put("skuProductList", skuProductList);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId", "00010201");

        return jsonObject1;
    }

    private JSONObject buildImageCard(JSONArray imageUrlSet) {
        List<JSONObject> mediaContentList = new ArrayList<>();
        JSONObject mediaContent = new JSONObject();
        mediaContent.put("text", "使用方法");
        mediaContent.put("imageUrl", imageUrlSet);
        mediaContent.put("type", "image");
        mediaContentList.add(mediaContent);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("title", "相关图片");
//        jsonObject.put("productid", skuId);
        jsonObject.put("list",mediaContentList);


        JSONObject cardJson = new JSONObject();
        cardJson.put("data", jsonObject);
        cardJson.put("position", "list");
        cardJson.put("code", "00010271");
        cardJson.put("nativeId", "00010271");

        return cardJson;
    }

    private JSONObject buildGuessTraceAsk(JSONArray jsonArray) {
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (Object ques : jsonArray) {
            JSONObject que = (JSONObject) ques;

            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", que.getString("question"));

            JSONObject intent = new JSONObject();
            intent.put("subcommand", que.getString("subcommand"));
            intent.put("intent", que.getString("intent"));

            quesObj.put("customBiz", JsonUtil.toJSONString(intent));
            quesObj.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/314318/36/17722/683/6878ca95Fc4087ad0/9511b7941cce22e4.png");
            traceQues.add(quesObj);
        }
        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "您还可以这样问");
        dataObj.put("list", traceQues);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "guessTrackAsk");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }

}
