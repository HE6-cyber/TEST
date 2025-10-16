package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.AiChatMemoryServiceClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmMessageDto;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl.QueryCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotAsyncTimeoutExecutorUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.AddChatMessageParamDTO;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @author hejiajun34
 * @description: 170智能药师携带query词进入
 * @date 2025/8/22
 */
public class RobotPharmacistWithQueryOpenScreenCard_170Vega extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private JimRedisService jimRedisService;
    @Resource
    private JdhChatLlmService jdhChatLlmService;
    @Autowired
    private ChatbotAsyncTimeoutExecutorUtils chatbotAsyncTimeoutExecutorUtils;
    @Autowired
    private QueryCreateServiceStrategy queryCreateServiceStrategy;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private AiChatMemoryServiceClientRpc aiChatMemoryServiceClientRpc;

    private static final String query_format = "您好，我正在浏览“%s”相关药品。";

    @Override
    public Object run(Binding binding) {

        //取参数
        logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega -> run,binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("screenItemInfo");
        if (Objects.isNull(param)) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
        // 确保同一词不新建记录
        try {
            queryCreateServiceStrategy.createService(screenItemInfo);
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 使用QueryCreateServiceStrategy处理完成，screenRecordId: {}",
                    screenItemInfo.getScreenRecordId());
        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega QueryCreateServiceStrategy处理失败", e);
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        //场景值
        String bizCode = binding.getVariable(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY).toString();
        //搜索词
        String queryWord = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), "query");
        if (StringUtil.isBlank(queryWord)) {
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega queryWord is blank, return null");
            return null;
        }

        String query = null;
        try {
            query = URLDecoder.decode(queryWord, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega queryWord is error", e);
        }

        // 检查是否是新建的记录，只有新建记录才推送商卡和热门问题
        boolean isNewRecord = screenItemInfo.getExtInfo().containsKey("isNewRecord")
                && Boolean.TRUE.equals(screenItemInfo.getExtInfo().get("isNewRecord"));

        if (isNewRecord) {
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 新建记录，推送商卡和热门问题");
            try {
                // 添加query作为首轮对话
                addQueryMsgToChat(screenItemInfo, query);

                // 咨询商品卡片
                sendConsultationProductCard(screenItemInfo, query);

                // 热门问题
                sendHotQuestions(screenItemInfo, query);

            } catch (Exception e) {
                logger.error("RobotPharmacistWithQueryEnter_170Vega send messages error", e);
            }
        } else {
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 使用已有记录，不推送商卡和热门问题");
        }

        return null;
    }


    private void sendConsultationProductCard(ScreenItemInfo screenItemInfo, String query) {
        try {
            // 获取SKU列表
            List<String> skuList = getMainSearchSku(screenItemInfo, query);
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega skuList: {}", JSON.toJSONString(skuList));
            if (CollectionUtil.isEmpty(skuList)) {
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 主搜未返回SKU，不展示商品卡片");
                return;
            }

            int skuCount = skuList.size();

            // 少于3个就不返回数据给前端
            if (skuCount < 3) {
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega SKU数量少于3个，不返回数据给前端，实际数量: {}", skuCount);
                return;
            }

            // 确保最多10个SKU
            List<String> finalSkuList = skuList.size() > 10 ? skuList.subList(0, 10) : skuList;

            // 构建商品卡片
            String displayQuery = formatQueryForDisplay(query);
            List<String> productNames = Arrays.asList(displayQuery); // 用于显示的产品名称

            // 构建商品卡片的业务数据，包含标题信息和titleTextList
            JSONObject bizData = new JSONObject();

            // 构建titleTextList，按照前端要求的格式
            List<JSONObject> titleTextList = new ArrayList<>();


            // 添加高亮的药品名称
            JSONObject highlightedText = new JSONObject();
            highlightedText.put("text", displayQuery);
            highlightedText.put("color", "#02B176");
            titleTextList.add(highlightedText);


            // 添加普通文本
            JSONObject normalText = new JSONObject();
            normalText.put("text", "相关药品推荐");
            titleTextList.add(normalText);

            bizData.put("titleTextList", titleTextList);
            bizData.put("title", displayQuery+"相关药品推荐");

            JSONObject productCard = executeSkuIdListSkuCard(screenItemInfo, finalSkuList, productNames, bizData);
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega productCard内容: {}", JSON.toJSONString(productCard));

            if (productCard != null) {
                // 大于等于3个就把数据返回给前端
                // 发送商品卡片消息
                sendMessage(screenItemInfo, "", Arrays.asList(productCard));
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 发送商品卡片成功，SKU数量: {}", finalSkuList.size());
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega finalSkuList详细内容: {}", finalSkuList);
            } else {
                logger.warn("RobotPharmacistWithQueryOpenScreenCard_170Vega 构建商品卡片失败，兜底不展示");
            }

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega sendConsultationProductCard error", e);
        }
    }


    private String formatQueryForDisplay(String query) {
        if (StringUtil.isEmpty(query)) {
            return "";
        }

        if (query.length() <= 7) {
            return query;
        }

        return query.substring(0, 7) + "...";
    }

    private void sendHotQuestions(ScreenItemInfo screenItemInfo, String query) {
        try {
            // 构建缓存key：基于用户pin+query的组合
            String cacheKey = buildHotQuestionsCacheKey(query, screenItemInfo.getPin());

            // 先尝试从缓存获取热门问题
            List<String> cachedQuestions = getCachedHotQuestions(cacheKey);
            if (CollectionUtil.isNotEmpty(cachedQuestions)) {
                // 缓存的热门问题也只返回最多3个
                List<String> limitedCachedQuestions = cachedQuestions.size() > 3 ?
                        cachedQuestions.subList(0, 3) : cachedQuestions;
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 使用缓存的热门问题，pin: {}, query: {}, count: {}",
                        screenItemInfo.getPin(), query, limitedCachedQuestions.size());
                sendHotQuestionsMessage(screenItemInfo, limitedCachedQuestions, query);
                return;
            }

            // 缓存未命中，异步调用算法接口生成热门问题
            generateHotQuestionsAsync(screenItemInfo, cacheKey, query);

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega sendHotQuestions error", e);
        }
    }

    /**
     * 构建热门问题缓存key
     */
    private String buildHotQuestionsCacheKey(String query, String pin) {
        return String.format("hot_questions:pharmacist:%s:%s",
                StringUtil.isNotBlank(query) ? query.hashCode() : "empty",
                StringUtil.isNotBlank(pin) ? pin : "anonymous");
    }

    /**
     * 异步生成热门问题
     * 兜底：超时就不展示，但后台仍生产
     */
    private void generateHotQuestionsAsync(ScreenItemInfo screenItemInfo, String cacheKey, String query) {
        chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeoutFuture(() -> {
                    // 避免重复生成
                    List<String> existingQuestions = getCachedHotQuestions(cacheKey);
                    if (CollectionUtil.isNotEmpty(existingQuestions)) {
                        logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 热门问题已存在，无需重复生成: cacheKey={}", cacheKey);
                        return existingQuestions;
                    }

                    // 调用算法接口getAiGuessAskResult
                    return callAiGuessAskResult(screenItemInfo, query);
                })
                // 异常处理
                .exceptionally(throwable -> {
                    logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega 异步生成热门问题失败: pin={}, query={}",
                            screenItemInfo.getPin(), query, throwable);
                    return Collections.emptyList();
                })
                // 结果处理
                .thenAccept(hotQuestions -> {
                    try {
                        if (CollectionUtil.isNotEmpty(hotQuestions)) {
                            // 缓存热门问题，设置过期时间为24小时，供同用户同query复用
                            cacheHotQuestions(cacheKey, hotQuestions, 86400);

                            // 发送热门问题消息
                            sendHotQuestionsMessage(screenItemInfo, hotQuestions, query);

                            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 异步生成热门问题成功，pin: {}, query: {}, size: {}",
                                    screenItemInfo.getPin(), query, hotQuestions.size());
                        } else {
                            // 缓存空结果，防止缓存穿透
                            cacheHotQuestions(cacheKey, Collections.emptyList(), 300);
                            logger.warn("RobotPharmacistWithQueryOpenScreenCard_170Vega 算法接口未返回热门问题，pin: {}, query: {}",
                                    screenItemInfo.getPin(), query);
                        }
                    } catch (Exception e) {
                        logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega 处理异步结果失败: pin={}, query={}",
                                screenItemInfo.getPin(), query, e);
                    }
                });
    }

    /**
     * 调用算法接口getAiGuessAskResult获取热门问题
     */
    private List<String> callAiGuessAskResult(ScreenItemInfo screenItemInfo, String query) {
        try {
            // 获取相关的SKU列表作为上下文
            List<String> contextSkuList = getMainSearchSku(screenItemInfo, query);
            if (CollectionUtil.isEmpty(contextSkuList)) {
                // 如果没有SKU，使用空列表
                contextSkuList = Collections.emptyList();
            }

            // 调用算法接口
            String pin = screenItemInfo.getPin();
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if(StringUtil.isNotBlank(config)){
                Map<String,String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if(StringUtil.isBlank(sceneCode)){
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Integer timeoutSecond = 3000; // 3秒超时，兜底：超时就不展示，但后台仍生产

            // 只传递contextSkuList的第一个元素
            List<String> singleSkuList = CollectionUtil.isEmpty(contextSkuList) ?
                    Collections.emptyList() : Collections.singletonList(contextSkuList.get(0));

            // 打印传递的第一个SKU
            if (!CollectionUtil.isEmpty(contextSkuList)) {
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 传递的第一个SKU: {}", contextSkuList.get(0));
            } else {
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega contextSkuList为空");
            }

            long startTime = System.currentTimeMillis();
            List<String> hotQuestions = jdhChatLlmService.getAiGuessAskResult(pin, sceneCode, singleSkuList, timeoutSecond);
            long endTime = System.currentTimeMillis();
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega getAiGuessAskResult接口调用耗时: {}毫秒", (endTime - startTime));

            if (CollectionUtil.isNotEmpty(hotQuestions)) {
                // 最多返回3个热门问题
                return hotQuestions.size() > 3 ? hotQuestions.subList(0, 3) : hotQuestions;
            }

            logger.warn("RobotPharmacistWithQueryOpenScreenCard_170Vega callAiGuessAskResult 接口返回空结果，query: {}", query);
            return Collections.emptyList();

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega callAiGuessAskResult error, query: " + query, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取缓存的热门问题
     */
    private List<String> getCachedHotQuestions(String cacheKey) {
        logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega getCachedHotQuestions start: cacheKey={}", cacheKey);
        try {
            String cachedData = jimRedisService.get(cacheKey);
            if (StringUtil.isNotBlank(cachedData)) {
                List<String> questions = JSON.parseArray(cachedData, String.class);
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega getCachedHotQuestions cache hit: cacheKey={}, questionsCount={}, questions={}",
                        cacheKey, questions.size(), questions);
                return questions;
            } else {
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega getCachedHotQuestions cache miss: cacheKey={}, cachedData is blank", cacheKey);
            }
        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega getCachedHotQuestions error: cacheKey={}", cacheKey, e);
        }
        logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega getCachedHotQuestions return empty list: cacheKey={}", cacheKey);
        return Collections.emptyList();
    }

    /**
     * 缓存热门问题
     */
    private void cacheHotQuestions(String cacheKey, List<String> questions, int expireSeconds) {
        try {
            String jsonData = JSON.toJSONString(questions);
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega cacheHotQuestions - cacheKey: {}, questions: {}, expireSeconds: {}",
                    cacheKey, questions, expireSeconds);
            jimRedisService.setEx(cacheKey, jsonData, expireSeconds, TimeUnit.SECONDS);
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega cacheHotQuestions success - cached data: {}", jsonData);

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega cacheHotQuestions error", e);
        }
    }

    /**
     * 发送热门问题消息
     */
    private void sendHotQuestionsMessage(ScreenItemInfo screenItemInfo, List<String> questions,String query) {
        try {
            List<JSONObject> attachments =new ArrayList<>();

            if (CollectionUtil.isNotEmpty(questions)) {
                List<JSONObject> questionsList = new ArrayList<>();
                for (String question : questions) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("text", question);
                    jsonObject.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/260485/10/24509/2727/67be8d51F7e5b43fe/175b43841f31b32b.png");
                    questionsList.add(jsonObject);
                }


                // 构建猜你想问卡片
                JSONObject hotQuestionsCard = new JSONObject();
                hotQuestionsCard.put("code", "guessTrackAsk");
                hotQuestionsCard.put("position", "suffix");
                hotQuestionsCard.put("nativeId", "00010209");

                JSONObject cardData = new JSONObject();
                cardData.put("title", "您可能关注以下问题");
                cardData.put("list", questionsList);
                cardData.put("query",query);


                hotQuestionsCard.put("data", cardData);
                hotQuestionsCard.put("lastEnd", true);
                attachments.add(hotQuestionsCard);
            }


            String text = "您好！我是药师小方，随时为您提供专业药品咨询。请问您有什么问题需要咨询？";

            // 发送消息
            sendMessage(screenItemInfo, text, attachments);

            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega 发送热门问题成功，questions count: {}", questions.size());

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega sendHotQuestionsMessage error", e);
        }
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


    private List<String> getMainSearchSku(ScreenItemInfo screenItemInfo, String query) {
        try {
            // 先进行抽词处理，提取药品词或疾病词
            List<String> extractedWords = extractMedicalWords(query);

            // 如果抽词失败或没有提取到有效词汇，使用原始query
            List<String> productNames = CollectionUtil.isNotEmpty(extractedWords) ? extractedWords : Collections.singletonList(query);

            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega -> getMainSearchSku | original query: {}, extracted words: {}",
                    query, extractedWords);

            Map<String, Object> faasParam = Maps.newHashMap();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("product_names", productNames);

            // 如果有pin，拼上pin字段
            String userPin = screenItemInfo.getPin();
            if (StringUtil.isNotEmpty(userPin)) {
                jsonObject.put("pin", userPin);
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega -> getMainSearchSku | using pin recall with pin:{}", userPin);
            }

            faasParam.put("param", jsonObject);
            faasParam.put("screenItemInfo", screenItemInfo);
            faasParam.put("query", query);
            faasParam.put("returnCount",10);
            faasParam.put("filterHaveShow", false);
            faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");

            Map resultMap = fassExecuteService.executeFaasScript(faasParam);
            final List<Long> skuIdList = (List<Long>) resultMap.get("skuIdList");

            if (CollectionUtil.isEmpty(skuIdList)) {
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega -> getMainSearchSku | no search results");
                return null;
            }

            List<String> finalSkuList = skuIdList.stream()
                    .map(String::valueOf)
                    .limit(10) // 最多返回10个
                    .collect(Collectors.toList());

            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega -> getMainSearchSku | final size:{}, skus:{}",
                    finalSkuList.size(), finalSkuList);

            // 至少需要3个商品才返回
            if (finalSkuList.size() < 3) {
                logger.warn("RobotPharmacistWithQueryOpenScreenCard_170Vega -> getMainSearchSku | insufficient skus, returning null");
                return null;
            }

            return finalSkuList;

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega -> getMainSearchSku | exception:", e);
            return null;
        }
    }

    private JSONObject executeSkuIdListSkuCard(ScreenItemInfo screenItemInfo, List<String> skuIdList, List<String> productNames, JSONObject bizData) {

        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }

        // 支持最多10个药品
        if (skuIdList.size() > 10) {
            skuIdList = skuIdList.subList(0, 10);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("product_names", productNames);
        faasParam2.put("skuIdList", skuIdList);
        faasParam2.put("screenItemInfo", screenItemInfo);
        faasParam2.put("returnCount",10);

        // 传入bizData参数，用于设置商品卡片标题和高亮信息
        if (bizData != null) {
            faasParam2.put("bizData", bizData);
        }

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId", "00010201");
        jsonObject1.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
        return jsonObject1;
    }

    /**
     * 使用算法接口提取医疗相关词汇（药品词或疾病词）
     * @param query 原始查询词
     * @return 提取到的医疗词汇列表
     */
    private List<String> extractMedicalWords(String query) {
        try {
            if (StringUtil.isBlank(query)) {
                logger.warn("RobotPharmacistWithQueryOpenScreenCard_170Vega extractMedicalWords query is blank");
                return Collections.emptyList();
            }

            // 调用算法接口进行实体词抽取
            List<String> inputs = Collections.singletonList(query);
            Integer timeoutMilliSec = 2000; // 2秒超时

            Map<String, List<String>> nerResult = jdhChatLlmService.getNerWords(inputs, timeoutMilliSec);
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega extractMedicalWords nerResult: {}, query: {}", nerResult, query);



            if (nerResult == null || nerResult.isEmpty()) {
                logger.warn("RobotPharmacistWithQueryOpenScreenCard_170Vega extractMedicalWords getNerWords返回空结果, query: {}", query);
                return Collections.emptyList();
            }

            // 提取药品词和疾病词
            List<String> extractedWords = new ArrayList<>();

            // NER结果的key是原始查询文本，value是提取出的实体词列表
            for (Map.Entry<String, List<String>> entry : nerResult.entrySet()) {
                List<String> entities = entry.getValue();
                if (CollectionUtil.isNotEmpty(entities)) {
                    extractedWords.addAll(entities);
                    logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega extractMedicalWords 从查询文本 '{}' 提取到实体词: {}",
                            entry.getKey(), entities);
                }
            }

            // 去重并限制数量
            List<String> finalWords = extractedWords.stream()
                    .distinct()
                    .limit(5) // 最多保留5个词
                    .collect(Collectors.toList());

            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega extractMedicalWords 原始query: {}, 提取结果: {}",
                    query, finalWords);

            return finalWords;

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega extractMedicalWords error, query: " + query, e);
            return Collections.emptyList();
        }
    }

    /**
     * 添加query作为首轮对话
     */
    private void addQueryMsgToChat(ScreenItemInfo screenItemInfo, String query) {
        try {
            if (StringUtil.isBlank(query)) {
                logger.warn("RobotPharmacistWithQueryOpenScreenCard_170Vega addQueryMsgToChat query is blank");
                return;
            }

            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega addQueryMsgToChat start, query: {}", query);

            // 获取ScreenRecord信息
            ScreenRecordParam param = new ScreenRecordParam();
            param.setScreenRecordId(screenItemInfo.getScreenRecordId());
            param.setUserPin(screenItemInfo.getPin());
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
            if (screenRecord == null || StringUtil.isBlank(screenRecord.getExtInfo())) {
                logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega addQueryMsgToChat screenRecord is null");
                return;
            }

            // 构建JdhChatLlmBaseReqDto
            JdhChatLlmBaseReqDto chatLlmBaseReqDto = buildJdhChatLlmBaseReqDto(screenItemInfo, query, screenRecord);
            if (chatLlmBaseReqDto != null) {
                // 调用算法对话接口添加首轮对话
                jdhChatLlmService.addChatMessages(chatLlmBaseReqDto);
                logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega addQueryMsgToChat success, query: {}", query);
            }
            if(supportNewFlow(screenItemInfo.getScreenItemId())){
                addChatMemory(screenItemInfo.getPin(),query,screenRecord,screenItemInfo);
            }

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega addQueryMsgToChat error, query: " + query, e);
        }
    }

    /**
     * 构建JdhChatLlmBaseReqDto对象
     * 参考Robot4SkuDetailEnterVega的buildJdhChatLlmBaseReqDto方法
     */
    private JdhChatLlmBaseReqDto buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, String query, ScreenRecordDTO screenRecord) {
        try {
            String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenRecord.getExtInfo(), "chatCode");
            if (StringUtil.isEmpty(chatCode)) {
                logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega buildJdhChatLlmBaseReqDto chatCode is empty");
                return null;
            }

            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                if (sceneMap != null) {
                    sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
                }
            }
            if (StringUtil.isBlank(sceneCode)) {
                logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega buildJdhChatLlmBaseReqDto sceneCode is empty");
                return null;
            }

            JdhChatLlmBaseReqDto reqDto = new JdhChatLlmBaseReqDto();
            reqDto.setPin(screenItemInfo.getPin());
            reqDto.setScene_code(sceneCode);
            reqDto.setChat_code(chatCode);
            reqDto.setKeep_first_round(true);

            // 添加用户query作为首轮对话
            reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, String.format(query_format,query)));
//            // 默认回复："好的，请问您想要针对这个问题咨询什么呢？"
            reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.assistant, "好的，请问您有什么问题需要咨询？"));

            return reqDto;

        } catch (Exception e) {
            logger.error("RobotPharmacistWithQueryOpenScreenCard_170Vega buildJdhChatLlmBaseReqDto error", e);
            return null;
        }
    }



    private void addChatMemory(String userPin, String skuName, ScreenRecordDTO screenRecord, ScreenItemInfo screenItemInfo){
        String aiMemoryId = ScreenRecordUtil.getStringValueFromExtInfo(screenRecord.getExtInfo(), "aiMemoryId");
        if(StringUtil.isEmpty(aiMemoryId)){
            return;
        }
        AddChatMessageParamDTO params =new AddChatMessageParamDTO();
        params.setMemoryId(aiMemoryId);
        params.setPin(userPin);
        params.setTenantId("JD8888");
        params.setBusinessScene(RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);


        Map<String,String> extraMessage =new HashMap<>();
        extraMessage.put("chatMsgType","firstRound");
        String extraMsg = JsonUtil.toJSONString(extraMessage);

        List<ChatMessageDTO> chatMessages =new ArrayList<>();
        ChatMessageDTO userMessages = new ChatMessageDTO();
        userMessages.setRole("user");
        userMessages.setContent(String.format(query_format,skuName));
        userMessages.setExtraMessage(extraMsg);

        chatMessages.add(userMessages);
        ChatMessageDTO assistantMessages =new ChatMessageDTO() ;
        assistantMessages.setRole("assistant");
        assistantMessages.setContent("好的，请问您有什么问题需要咨询？");
        assistantMessages.setExtraMessage(extraMsg);
        chatMessages.add(assistantMessages);

        params.setChatMessages(chatMessages);
        aiChatMemoryServiceClientRpc.addChatMessages(params);
    }


    private  boolean  supportNewFlow(Long screenItemId){
        DuccUtil  duccUtil = SpringContextHolder.getBean(DuccUtil.class);
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_item_new_flow_gray_config");
        if (StringUtil.isBlank(config)){
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega.supportNewFlow config为空");
            return false;
        }
        Map<String, Map<String,String>> configMap = JsonUtil.parseObject(config, Map.class);
        String screenItemIdStr = String.valueOf(screenItemId);
        Map<String, String> shuntMap = configMap.get(screenItemIdStr);
        if (MapUtil.isEmpty(shuntMap)){
            logger.info("RobotPharmacistWithQueryOpenScreenCard_170Vega.supportNewFlow itemId={}暂不支持新流程编排",screenItemIdStr);
            return false;
        }
        String open = shuntMap.getOrDefault("open", "false");
        if (Objects.equals(open, "false")){
            return false;
        }
        return true;
    }
}


