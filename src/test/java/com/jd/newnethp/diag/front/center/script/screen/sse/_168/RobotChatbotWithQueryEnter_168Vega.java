package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lijinzhao6
 * @description: AI小微携带query词进入
 * @date 2025/4/21 11:29
 */
public class RobotChatbotWithQueryEnter_168Vega extends SingletonScript {

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;
    @Autowired
    private DuccUtil duccUtil;
    private String query;

    private static final String defaultTrackAskWords = "[{\"key\":\"筛选条件\",\"value\":[\"新款\",\"经典款\",\"热销爆款\",\"极致性价比\"]}]";
    private static final String defaultAddInformation = "[{\"key\":\"款式选择\",\"value\":[\"热销爆品\",\"新款\",\"经典款\",]},{\"key\":\"价格区间\",\"value\":[\"极致性价比\",\"价格适中\",\"追求高端\"]}]";
    private static final Map<String, Integer> Single_Multi_Map = new HashMap<>();

    //1.单选 2.多选 3.图片
    static {
        Single_Multi_Map.put("价格区间", 1);
        Single_Multi_Map.put("款式选择", 2);
    }


    @Override
    public Object run(Binding binding) {

        //取参数
        logger.info("RobotChatbotWithQueryEnter_168Vega -> run,binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("screenItemInfo");
        if (Objects.isNull(param)) {
            logger.error("RobotChatbotWithQueryEnter_168Vega screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
        //场景值
        String bizCode = binding.getVariable(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY).toString();
        //搜索词
        String queryWord = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), "query");
        if (StringUtil.isBlank(queryWord)) {
            return null;
        }
        try {
            query = URLDecoder.decode(queryWord, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            logger.error("RobotChatbotWithQueryEnter_168Vega queryWord is error", e);
        }

        //试金石分流
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName("JDHNethpPatient_76282");
        pageABTestDTO.setPin(screenItemInfo.getPin());
        pageABTestDTO.setBoolDefaultValue(false);
        logger.info("RobotChatbotWithQueryEnter_168Vega setPageConfig | abtest param:{}", JsonUtil.toJSONString(pageABTestDTO));
        PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("RobotChatbotWithQueryEnter_168Vega setPageConfig | abtest result:{}", JsonUtil.toJSONString(digitalHumanFlag));

        //false是方案A，true是方案B
        if (digitalHumanFlag.getRunning() && digitalHumanFlag.getGrayscaleResultBool()) {
            sendRecommendSkuCard(screenItemInfo);
        } else {
            sendAdditionalInformationCard(screenItemInfo);
        }

        return null;
    }


    private void sendMessage(ScreenItemInfo screenItemInfo, String text, List<JSONObject> attachments) {
        //发送消息
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", text);
        jsonObject.put("streamChatId", UUID.randomUUID().toString());
        jsonObject.put("isEvaluation", false);
        jsonObject.put("screenChatSort", 1);
        jsonObject.put("attachment", attachments);
        jsonObject.put("isError", false);
        jsonObject.put("msgSource", "sse");
        jsonObject.put("isfinish", true);
        jsonObject.put("textMarkdown", true);

        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }


    private void sendAdditionalInformationCard(ScreenItemInfo screenItemInfo) {

        final String queryAddInformation = getQueryAddInformation(query);
        //构造卡片
        final JSONObject jsonObject1 = buildAdditionInformationAttachment(queryAddInformation);
        String text = "您好，我是AI医生小微。马上为您找到最合适的「[" + query + "](#)」，可以告诉我您想买哪一种吗？";
        //发送消息
        sendMessage(screenItemInfo, text, Collections.singletonList(jsonObject1));

    }


    private String getQueryAddInformation(String query) {
        if (StringUtil.isBlank(query)) {
            return null;
        }
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_additional_info_168", "");

        String info;
        try {
            final JSONObject jsonObject = JSONObject.parseObject(config, JSONObject.class);

            info = jsonObject.getString(query);

            if (StringUtil.isBlank(info)) {
                //调用山河
                info = getInfoFromShanHe(538L, "696A6203D9C293434C7B8025A9529CBC");
            }

            if (StringUtil.isBlank(info)) {
                info = defaultAddInformation;
            }
        } catch (Throwable throwable) {
            logger.error("RobotChatbotWithQueryEnter_168Vega -> getQueryAddInformation | throwable", throwable);
            info = defaultAddInformation;
        }

        return info;
    }

    private List<String> getQueryTraceAskWords(String query) {
        if (StringUtil.isBlank(query)) {
            return null;
        }
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_query_ask_words_168", "");

        List<String> words;

        final JSONObject jsonObject = JSONObject.parseObject(config, JSONObject.class);
        try {
            String info = jsonObject.getString(query);

            if (StringUtil.isBlank(info)) {
                //调用山河
                info = getInfoFromShanHe(539L, "2069759AFAD2C6B5D33F23D1D4EC4472");
            }

            if (StringUtil.isBlank(info)) {
                info = defaultTrackAskWords;
            }

            final String object = JSON.parseArray(info, String.class).get(0);
            final JSONObject jsonObject1 = JSON.parseObject(object, JSONObject.class);
            words = JSON.parseArray(jsonObject1.getString("value"), String.class);
        } catch (Throwable throwable) {
            logger.error("RobotChatbotWithQueryEnter_168Vega -> getQueryTraceAskWords | error", throwable);
            words = Arrays.asList("新款", "经典款", "热销爆款", "极致性价比");
        }

        return words;
    }

    private String getInfoFromShanHe(Long appId, String token) {
        ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
        completionsRequest.setAppId(appId);
        completionsRequest.setAppToken(token);
        completionsRequest.setQuery(query);
        ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
        if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
            if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                String content = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                if (StringUtil.isNotEmpty(content)) {
                    content = content.replace("```", "").replace("json", "").replace("\n", "").replace(" ", "");
                    logger.info("RobotChatbotWithQueryEnter_168Vega -> getInfoFromShanHe | content:{}", content);
                    return content;
                }
            }
        }
        return null;
    }


    private JSONObject buildAdditionInformationAttachment(String llm_result) {
        List<JSONObject> array;
        try {
            array = JSON.parseArray(llm_result, JSONObject.class);
        } catch (Throwable throwable) {
            logger.error("RobotChatbotWithQueryEnter_168Vega -> buildAdditionInformationCard | throwable", throwable);
            array = JSON.parseArray(defaultAddInformation, JSONObject.class);
        }

        JSONObject jsonObject1 = buildChat(array);

        JSONObject attachment = new JSONObject();

        attachment.put("code", "addMoreInfoCard");
        attachment.put("nativeId", "00010208");
        attachment.put("data", jsonObject1);
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "skuConsult");
        bizData.put("node", "addInformation");
        bizData.put("queryWord", query);
        attachment.put("customBiz", JsonUtil.toJSONString(bizData));
        attachment.put("position", "list");
        attachment.put("lastEnd", true);
        logger.info("RobotChatbotWithQueryEnter_168Vega -> buildAdditionInformationCard | jsonObject1:{}", jsonObject1.toJSONString());
        return attachment;
    }

    private JSONObject buildChat(List<JSONObject> array) {
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010208");
        resultAddChat.put("templateData", buildTemplateData(array));
        resultAddChat.put("textMarkdown", true);
        return resultAddChat;
    }

    private Object buildTemplateData(List<JSONObject> array) {
        Map templateData = new HashMap();
        List<Object> content = new ArrayList<>();
        JSONObject imgObj = null;

        for (JSONObject jsonObject : array) {
            final String key = jsonObject.getString("key");
            final JSONArray value = jsonObject.getJSONArray("value");

            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("title", key);

            JSONObject jsonObjectC1 = new JSONObject();
            jsonObjectC1.put("type", Single_Multi_Map.getOrDefault(key, 2));
            jsonObject1.put("content", jsonObjectC1);
            if (Single_Multi_Map.get(key) == 3) {
                imgObj = jsonObject1;
            } else {
                List<JSONObject> val = new ArrayList<>();
                final List<String> strings = JSON.parseArray(JSON.toJSONString(value), String.class);
                for (String string : strings) {
                    final JSONObject jsonObject2 = new JSONObject();
                    jsonObject2.put("t", string);
                    if (Objects.equals("都没有", string)) {
                        jsonObject2.put("ex", true);
                    }
                    val.add(jsonObject2);
                }
                jsonObjectC1.put("values", val);
                content.add(jsonObject1);
            }
        }
        if (Objects.nonNull(imgObj)) content.add(imgObj);
        Map header = new HashMap();
        header.put("title", "信息补充");
//        header.put("subTitle", "补充更多关于“[" + query + "]”的诉求，帮您挑选适合您的商品");
        templateData.put(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode(), 2);
        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }


    private void sendRecommendSkuCard(ScreenItemInfo screenItemInfo) {

        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_query_recommendSku_168", "");
        final JSONObject jsonObject = JSON.parseObject(config, JSONObject.class);
        List<String> skuIds;
        final String skuIdStr = jsonObject.getString(query);
        logger.info("RobotChatbotWithQueryEnter_168Vega -> sendRecommendSkuCard | configSkuIds:{}", skuIdStr);

        if (StringUtil.isBlank(skuIdStr)) {
            skuIds = getMainSearchSku(screenItemInfo);
        } else {
            skuIds = Stream.of(skuIdStr.split(",")).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(skuIds)) {
                skuIds = getMainSearchSku(screenItemInfo);
            } else if (skuIds.size() < 3) {
                List<String> skuIds2 = getMainSearchSku(screenItemInfo);
                fillList(skuIds, skuIds2);
            }
        }
        JSONObject jsonObject1 = new JSONObject();
        if (CollectionUtil.isNotEmpty(skuIds) && skuIds.size() >= 3) {
            //构造卡片
            jsonObject1 = executeSkuIdListSkuCard(screenItemInfo, skuIds, Collections.singletonList(query));
        }
        //构造猜你追问词
        final JSONObject jsonObject2 = buildGuessAskWordAttachment(getQueryTraceAskWords(query), screenItemInfo);

        String text = "我为您精心挑选了以下几款“[" + query + "](#)”呀。您也可以说说您的想法，我会为您推荐更多健康好物~";
        //发送消息
        sendMessage(screenItemInfo, text, Arrays.asList(jsonObject1, jsonObject2));
    }

    public void fillList(List<String> configList, List<String> mainSku) {
        for (String item : mainSku) {
            if (configList.size() >= 3) {
                break;
            }
            if (!configList.contains(item)) {
                configList.add(item);
            }
        }
    }

    private List<String> getMainSearchSku(ScreenItemInfo screenItemInfo) {
        List<String> stringList;
        Map<String, Object> faasParam = Maps.newHashMap();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("product_names", Collections.singletonList(query));
        faasParam.put("param", jsonObject);
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");
        Map resultMap = fassExecuteService.executeFaasScript(faasParam);
        final List<Long> skuIdList = (List<Long>) resultMap.get("skuIdList");
        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }
        stringList = skuIdList.stream().map(String::valueOf).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(stringList) || stringList.size() < 3) {
            return null;
        }
        if (stringList.size() > 3) {
            stringList = stringList.subList(0, 3);
        }
        return stringList;
    }

    private JSONObject executeSkuIdListSkuCard(ScreenItemInfo screenItemInfo, List<String> skuIdList, List<String> productNames) {

        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }

        if (skuIdList.size() > 3) {
            skuIdList = skuIdList.subList(0, 3);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("product_names", productNames);
        faasParam2.put("skuIdList", skuIdList);
        faasParam2.put("screenItemInfo", screenItemInfo);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId", "00010201");
        return jsonObject1;
    }


    private JSONObject buildGuessAskWordAttachment(List<String> words, ScreenItemInfo screenItemInfo) {

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("screenItemInfo", screenItemInfo);
        faasParam2.put("words", words);
        faasParam2.put("query", query);
        final Map map = fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("BuildGuessAskWordAttachment"));
        if (Objects.isNull(map) || MapUtils.isEmpty(map)) {
            return null;
        }
        JSONObject attachment = new JSONObject();
        attachment.put("data", map);
        attachment.put("position", "suffix");
        attachment.put("code", "GuessAskWordsCard");
        attachment.put("lastEnd", true);
        return attachment;
    }


}
