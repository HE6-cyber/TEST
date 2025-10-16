package com.jd.newnethp.diag.front.center.script.screen.sse;

import cn.hutool.core.net.URLEncodeUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.HighlightedWordDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.nio.charset.Charset;
import java.util.*;
import java.util.regex.Pattern;

/**
 * sse 处理高亮词
 */
public class RobotChatbotSseHighLightWordsHandlerVega extends SingletonScript {

    /**
     * key代表类型 value代表要从chatKeyWords获取的词的key
     */
    private static final Map<String,String>  needHandlerHighlightedWordMap =new HashMap<>();
    static {
        needHandlerHighlightedWordMap.put("aiDepartment","departmentList");
        needHandlerHighlightedWordMap.put("aiSkuListPopup","search_drugs");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSseHighLightWordsHandlerVega.run binding={}", JsonUtil.toJSONString(binding));
        // 要高亮的文本
        String  finalText  = binding.getVariable("text").toString();
        StreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (StreamEventSourceListener) chatbotSseListener;
        }
        try {
            if (Objects.isNull(listener)){
                logger.error("RobotChatbotSseHighLightWordsHandlerVega.run listener为空");
                return finalText;
            }
            Map chatKeyWords = listener.getVariable("chatKeyWords", Map.class);
            if (Objects.isNull(chatKeyWords) || CollectionUtils.isEmpty(chatKeyWords)){
                logger.error("RobotChatbotSseHighLightWordsHandlerVega.run chatKeyWords为空");
                return finalText;
            }
            
            Map<String,List<String>>  highlightedWordMap =new HashMap<>();
            for (Map.Entry<String, String> entry : needHandlerHighlightedWordMap.entrySet()) {
                 String value = entry.getValue();
                 List<String> wordsList = (List<String>) chatKeyWords.getOrDefault(value, new ArrayList<>());
                 if (CollectionUtils.isEmpty(wordsList)){
                     continue;
                 }
                 highlightedWordMap.put(entry.getKey(),wordsList);
            }
            // 算法抽取的科室词
            if (CollectionUtils.isEmpty(highlightedWordMap)){
                logger.info("RobotChatbotSseHighLightWordsHandlerVega.run highlightedWordMap为空");
                return finalText;
            }
            String streamChatId = listener.getStreamChatId();
            List<HighlightedWordDTO> highlightedWordList = getHighlightedWordList(highlightedWordMap,  "all",streamChatId);

            String highlightWords = highlightWords(finalText, highlightedWordList);
            logger.info("RobotChatbotSseHighLightWordsHandlerVega.run highlightWords={}",highlightWords);
            return highlightWords;
        }catch (Throwable ex){
            logger.error("RobotChatbotSseHighLightWordsHandlerVega.run ex",ex);
            return finalText;
        }
    }


    private String buildHighlightedWordTag(String word,String type,String jsonParams) {
        String jsonStr ="cmd://urlEncodeParams={" + "\"type\":\"" + type + "\",\"params\":" + jsonParams + "}";
        String urlEncodeStr = URLEncodeUtil.encode(jsonStr, Charset.defaultCharset());
        logger.info("RobotChatbotSseHighLightWordsHandlerVega.run.urlEncodeStr===>{}",urlEncodeStr);
        return "[**" + word + "**]("+urlEncodeStr+")";
    }



    private List<HighlightedWordDTO>  getHighlightedWordList(Map<String,List<String>> keywordsMap,String mode,String streamChatId){
        List<HighlightedWordDTO> highlightedWords = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : keywordsMap.entrySet()) {
             String handlerType = entry.getKey();
             List<String> wordsList = entry.getValue();
             if (CollectionUtils.isEmpty(wordsList)){
                 continue;
             }
             for (String keyword : wordsList) {
                HighlightedWordDTO highlightedWordDTO = new HighlightedWordDTO();
                highlightedWordDTO.setHighlightedWord(keyword);
                highlightedWordDTO.setType(handlerType);
                highlightedWordDTO.setReplaceMode(mode);
                String jsonParams = buildJsonParams(handlerType, keyword,streamChatId);
                highlightedWordDTO.setHighlightedWordTag(buildHighlightedWordTag(keyword,handlerType,jsonParams));
                highlightedWords.add(highlightedWordDTO);
            }
        }
        return highlightedWords;
    }


    private String  buildJsonParams(String type,String word,String streamChatId){
        Map<String,Object>  mapParams =new HashMap<>();
        if (Objects.equals(type,"aiDepartment")){
            mapParams.put("departmentName",word);
            List<JSONObject> titleList = new ArrayList<>();
            JSONObject  json1 =new JSONObject();
            json1.put("text","为您找到以下");
            titleList.add(json1);
            JSONObject  json2 =new JSONObject();
            json2.put("text",word);
            json2.put("color","#00B4C4");
            titleList.add(json2);

            JSONObject  json3 =new JSONObject();
            json3.put("text","的医生");
            titleList.add(json3);
            mapParams.put("title",titleList);

            JSONObject  jsonObject =new JSONObject();
            JSONObject  keywords =new JSONObject();
            keywords.put("querySentence",word);
            jsonObject.put("keyWords",keywords);
            mapParams.put("robotUuid", streamChatId);
            mapParams.put("clickEvent", "withDiseaseDesc");
            mapParams.put("listReq",jsonObject);
        }
        if (Objects.equals(type,"aiSkuListPopup")) {
            mapParams.put("key",word);
            mapParams.put("keyName", word);
        }
        return JsonUtil.toJSONString(mapParams);
    }



    private   String highlightWords(String content, List<HighlightedWordDTO> highlightedWords) {
        // 使用HashSet避免重复高亮同一个词
        HashSet<String> highlighted = new HashSet<>();

        // 先对高亮词进行排序，确保较长的词先被处理
        highlightedWords.sort((a, b) -> b.getHighlightedWord().length() - a.getHighlightedWord().length());

        // 使用临时标记来保护已经替换过的词汇
        String tempTagPrefix = "TEMP_TAG_";
        String tempTagSuffix = "_TAG_TEMP";
        // 遍历每个高亮词
        for (HighlightedWordDTO highlightedWordDTO : highlightedWords) {
            // 如果没有要替换的内容 跳过
            String highlightedWordTag = highlightedWordDTO.getHighlightedWordTag();
            if (StringUtils.isBlank(highlightedWordTag)) {
                logger.info("RobotChatbotSseHighLightWordsHandlerVega#highlightWords highlightedWordTag is empty highlightedWordDTO = {}",JsonUtil.toJSONString(highlightedWordTag));
                continue;
            }
            String word = highlightedWordDTO.getHighlightedWord();
            // 内容中没有这个词 或者已经高亮过的词 跳过
            if (!content.contains(word) || highlighted.contains(word)) {
                logger.info("RobotChatbotSseHighLightWordsHandlerVega#highlightWords word is empty or already replace word={}",word);
                continue;
            }
            if(Objects.equals(highlightedWordDTO.getReplaceMode(),"all")) {
                content = content.replaceAll(Pattern.quote(word), tempTagPrefix + highlighted.size() + tempTagSuffix);
            } else {
                content = content.replaceFirst(Pattern.quote(word), tempTagPrefix + highlighted.size() + tempTagSuffix);
            }
            highlighted.add(word);
        }

        // 替换临时标记为实际的高亮标签
        int index = 0;
        for (HighlightedWordDTO highlightedWordDTO : highlightedWords) {
            String highlightedWordTag = highlightedWordDTO.getHighlightedWordTag();
            if (highlighted.contains(highlightedWordDTO.getHighlightedWord())) {
                content = content.replace(tempTagPrefix + index+tempTagSuffix, highlightedWordTag);
                index++;
            }
        }

        return content;
    }




}
