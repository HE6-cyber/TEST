package com.jd.newnethp.diag.front.center.service.screenTool.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.ContentParagraphDTO;
import com.jd.cmp.soa.ugc.dto.RumorDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.content.RumorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotGenerateContentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class RobotGenerateContentServiceImpl implements RobotGenerateContentService {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;

    @Autowired
    private ChatbotConfigPropertyUtil chatbotConfigPropertyUtil;

    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    @Autowired
    private RumorExportServiceRpc rumorExportServiceRpc;

    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;

    public List<String> genRumorFollowupQuestion(RumorDTO rumor) {
        if(Objects.isNull(rumor) || Objects.isNull(rumor.getRumorId())){
            return null;
        }
        String cacheKey = ChatbotCacheKeyConstants.CHATBOT_RUMOR_FOLLOWUP_QUESTION_PREFIX + rumor.getRumorId();
        String cacheValue = jimRedisService.get(cacheKey);
        if (StringUtils.isNotBlank(cacheValue)) {
            return JSON.parseArray(cacheValue, String.class);
        }
        //调用大模型生成
        CompletableFuture.runAsync(() -> {
            ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
            completionsRequest.setAppId(chatbotConfigPropertyUtil.getLlmShanheChatbotContentAppId());
            completionsRequest.setAppToken(chatbotConfigPropertyUtil.getLlmShanheChatbotContentAppToken());
            completionsRequest.setQuery(rumor.getTitle() + "\n" + rumor.getAnswerContent());
            List<String> llmData = getLlmData(completionsRequest);
            if (CollectionUtil.isNotEmpty(llmData)) {
                log.info("LlmGenerateQuestionJobExportImpl genRumorFollowupQuestion cacheKey:{},llmData:{}", cacheKey, JSON.toJSONString(llmData));
                jimRedisService.setEx(cacheKey, JsonUtil.toJSONString(llmData), 3, TimeUnit.DAYS);
            }
        }, streamChatThreadPoolTaskExecutor).exceptionally(e -> {
            log.error("LlmGenerateQuestionJobExportImpl genRumorFollowupQuestion error", e);
            return null;
        });
        return new ArrayList<>();
    }

    @Override
    public List<String> genContentFollowupQuestion(ContentDTO contentDTO) {
        if (Objects.nonNull(contentDTO) && Objects.nonNull(contentDTO.getContentId())) {
            String cacheKey = ChatbotCacheKeyConstants.CHATBOT_HealthTip_FOLLOWUP_QUESTION_PREFIX + contentDTO.getContentId();
            String cacheValue = jimRedisService.get(cacheKey);
            if (StringUtils.isNotBlank(cacheValue)) {
                return JSON.parseArray(cacheValue, String.class);
            }
            //调用大模型生成
            CompletableFuture.runAsync(() -> {
                ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
                completionsRequest.setAppId(chatbotConfigPropertyUtil.getLlmShanheChatbotContentAppId());
                completionsRequest.setAppToken(chatbotConfigPropertyUtil.getLlmShanheChatbotContentAppToken());
                StringBuilder query = new StringBuilder();
                if(CollectionUtil.isEmpty(contentDTO.getContentParagraphs()) || StringUtil.isEmpty(contentDTO.getContentName()))
                {
                    ContentParam contentParam = new ContentParam();
                    contentParam.setContentId(contentDTO.getContentId());
                    ContentDTO content = contentExportServiceRpc.queryContentById(contentParam);
                    query.append(content.getContentName());
                    query.append("\n");
                    for (ContentParagraphDTO contentParagraph : content.getContentParagraphs()) {
                        if("2".equals(contentParagraph.getParagraphCode())) {
                            query.append(contentParagraph.getParagraphContent());
                        }
                    }
                }else {
                    query.append(contentDTO.getContentName());
                    query.append("\n");
                    for (ContentParagraphDTO contentParagraph : contentDTO.getContentParagraphs()) {
                        if("2".equals(contentParagraph.getParagraphCode())) {
                            query.append(contentParagraph.getParagraphContent());
                        }
                    }
                }
                completionsRequest.setQuery(query.toString());
                List<String> llmData = getLlmData(completionsRequest);
                if (CollectionUtil.isNotEmpty(llmData)) {
                    log.info("LlmGenerateQuestionJobExportImpl genContentFollowupQuestion contentId:{},llmData:{}", contentDTO.getContentId(), JSON.toJSONString(llmData));
                    jimRedisService.set(cacheKey, JsonUtil.toJSONString(llmData));
                }
            }, streamChatThreadPoolTaskExecutor).exceptionally(e -> {
                log.error("LlmGenerateQuestionJobExportImpl genContentFollowupQuestion error", e);
                return null;
            });
        }
        return null;
    }

    private List<String> getLlmData(ShanHeLlmCompletionsRequest completionsRequest) {
        List<String> result = new ArrayList<>();
        Pattern pattern = Pattern.compile("```json\\s+(.*?)\\s+```", Pattern.DOTALL);
        try {
            ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
            if (Objects.isNull(shanHeLlmCompletionsDto) || CollectionUtil.isEmpty(shanHeLlmCompletionsDto.getChoices())) {
                log.info("OfflineLlmJsfExportServiceImpl inferQuestionsByKeyWords no result keyword:{}", completionsRequest.getQuery());
            } else {
                String msgContent = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                if (StringUtil.isNotEmpty(msgContent)) {
                    Matcher matcher = pattern.matcher(msgContent);
                    if (matcher.find()) {
                        // 提取JSON代码部分
                        msgContent = matcher.group(1);
                    }
                    JSONObject questionObj = JsonUtil.parseObject(msgContent);
                    if (questionObj.containsKey("questions")) {
                        JSONArray questions = questionObj.getJSONArray("questions");
                        for (Object question : questions) {
                            result.add(question.toString());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("OfflineLlmJsfExportServiceImpl inferQuestionsByKeyWords llmCompletionsCall exception:", e);
        }
        return result;
    }
}
