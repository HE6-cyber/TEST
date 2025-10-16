package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.ContentParagraphDTO;
import com.jd.cmp.soa.ugc.dto.RumorDTO;
import com.jd.cmp.soa.ugc.dto.RumorStatisticsDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.cmp.soa.ugc.param.RumorParam;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.*;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.content.RumorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.marketing.MaterialConfigRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.*;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 机器人4.0猜你想问接口
 * @date 2024/4/18 14:34
 */
public class RobotGuessWantCardVega extends SingletonScript {

    /**
     * 健康大模型网关地址
     */
    private final String JDH_MODEL_GATEWAY_URL = "/biz/rest";

    /**
     * 健康大模型网关地址，仅透传场景使用
     */
    private final String JDH_AI_GATEWAY_URL = "/biz/router";

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private RumorExportServiceRpc rumorExportServiceRpc;

    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private RobotGenerateContentService robotGenerateContentService;

    @Autowired
    private MaterialConfigRpcService materialConfigRpcService;

    @Resource
    private ScreenToolClientService screenToolClientService;

    /**
     * 问疾病默认配置
     */
    private static final List<Map<String, String>> diseaseQuestions = new ArrayList<>();

    /**
     * 问药品默认配置
     */
    private static final List<Map<String, String>> drugQuestions = new ArrayList<>();

    /**
     * 问营养默认配置
     */
    private static final List<Map<String, String>> nutritionQuestions = new ArrayList<>();
    /**
     * 小帮手配置内容
     */
    private static final List<Map<String, String>> toolQuestions = new ArrayList<>();

    /**
     * 七夕卡片配置
     */
    private static final List<Map<String, String>> qiXiQuestions = new ArrayList<>();

    private static final List<Map<String, String>> kaiXueQuestions = new ArrayList<>();

    private static final List<Map<String, String>> hotSearchQuestions = new ArrayList<>();

    private static final List<Map<String, String>> zhongQiuQuestions = new ArrayList<>();


    /**
     * 配置bizCode是否出现小贴士和辟谣
     * 1出现 猜你想问、辟谣、小贴士
     * 2出现 猜你想问
     */
    private static final Map<String, Integer> bizCodeRecommendTypeMap = new HashMap<>();

    static {
        bizCodeRecommendTypeMap.put("seo", 2);
        bizCodeRecommendTypeMap.put("JDproZhongqiu", 2);
        bizCodeRecommendTypeMap.put("newuser", 2);
        bizCodeRecommendTypeMap.put("jkzaoshi", 2);
        bizCodeRecommendTypeMap.put("liuganji", 2);
        bizCodeRecommendTypeMap.put("hejiuyingchou", 2);
        bizCodeRecommendTypeMap.put("categorypage", 2);
    }

    static {
        hotSearchQuestions.add(new HashMap<String, String>() {{
            put("text", "减肥效果最好的运动是什么？");
            put("richText", "<span style=\"color:#00b4c4\">减肥效果最好</span>的运动是什么？");
        }});
        hotSearchQuestions.add(new HashMap<String, String>() {{
            put("text", "4个症状说明身体需要立刻休息");
            put("richText", "4个症状说明身体需要<span style=\"color:#00b4c4\">立刻休息</span>");
        }});
        hotSearchQuestions.add(new HashMap<String, String>() {{
            put("text", "食物相克真的存在吗？");
            put("richText", "<span style=\"color:#00b4c4\">食物相克</span>真的存在吗？");
        }});
        hotSearchQuestions.add(new HashMap<String, String>() {{
            put("text", "喝1杯奶茶，有什么健康代价？");
            put("richText", "<span style=\"color:#00b4c4\">喝1杯奶茶</span>，有什么健康代价？");
        }});
        hotSearchQuestions.add(new HashMap<String, String>() {{
            put("text", "空腹不能吃的食物！再饿也忍住");
            put("richText", "<span style=\"color:#00b4c4\">空腹</span>不能吃的食物！再饿也忍住");
        }});
        hotSearchQuestions.add(new HashMap<String, String>() {{
            put("text", "头发掉得快，原来是做错这件事");
            put("richText", "<span style=\"color:#00b4c4\">头发</span>掉得快，原来是做错这件事");
        }});
        hotSearchQuestions.add(new HashMap<String, String>() {{
            put("text", "这样洗碗，全家致癌？");
            put("richText", "<span style=\"color:#00b4c4\">这样洗碗</span>，全家致癌？");
        }});

        toolQuestions.add(new HashMap<String, String>() {{
            put("text", "症状自查：查查身体状况？");
            put("richText", "<span style=\"color:#00b4c4\">症状自查：</span>查查身体状况？");
            put("clickType", "selfCheck");
        }});
//        toolQuestions.add(new HashMap<String, String>() {{
//            put("text", "心情树洞：帮你寻找内心的答案");
//            put("richText", "<span style=\"color:#00b4c4\">心情树洞：</span>帮你寻找内心的答案 ");
//            put("clickType", "moodTreeHold");
//        }});
        toolQuestions.add(new HashMap<String, String>() {{
            put("text", "拍照提问：体检化验拍照看看？");
            put("richText", "<span style=\"color:#00b4c4\">拍照提问：</span>体检化验拍照看看？");
            put("clickType", "openPhotoAsk");
        }});
        toolQuestions.add(new HashMap<String, String>() {{
            put("text", "健康档案：健康风险有哪些？");
            put("richText", "<span style=\"color:#00b4c4\">健康档案：</span>健康风险有哪些？");
            put("clickType", "link");
            put("linkUrl", "https://laputa.healthjd.com/healthRecords/recordsInfo/healthRecordsHome?tenantUnid=8888_3_hy-patient_2_MeeiYm");
        }});

        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "司美格鲁肽怎么用？");
            put("richText", "<span style=\"color:#00b4c4\">司美格鲁肽</span>怎么用？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "米诺地尔多久见效？");
            put("richText", "<span style=\"color:#00b4c4\">米诺地尔</span>多久见效？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "发热可以吃布洛芬吗？");
            put("richText", "发热可以吃<span style=\"color:#00b4c4\">布洛芬</span>吗？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "乳酸菌素片能长期服用吗？");
            put("richText", "<span style=\"color:#00b4c4\">乳酸菌素片</span>能长期服用吗？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "阿莫西林有什么副作用？");
            put("richText", "<span style=\"color:#00b4c4\">阿莫西林</span>有什么副作用？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "玻璃酸钠滴眼液需要用多久？");
            put("richText", "<span style=\"color:#00b4c4\">玻璃酸钠滴眼液</span>需要用多久？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "阿达帕林凝胶可以治疗什么？");
            put("richText", "<span style=\"color:#00b4c4\">阿达帕林凝胶</span>可以治疗什么？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "蛋白粉怎么挑？");
            put("richText", "<span style=\"color:#00b4c4\">蛋白粉</span>怎么挑？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "益生菌对肠道健康有什么作用？");
            put("richText", "<span style=\"color:#00b4c4\">益生菌</span>对肠道健康有什么作用？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "钙片和什么一起吃效果最好？");
            put("richText", "<span style=\"color:#00b4c4\">钙片</span>和什么一起吃效果最好？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "DHA有哪些作用？");
            put("richText", "<span style=\"color:#00b4c4\">DHA</span>有哪些作用？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "护肝片什么时候吃最好？");
            put("richText", "<span style=\"color:#00b4c4\">护肝片</span>什么时候吃最好？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "叶黄素适合长期服用吗？");
            put("richText", "<span style=\"color:#00b4c4\">叶黄素</span>适合长期服用吗？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "鱼油对心脏健康有什么好处？");
            put("richText", "<span style=\"color:#00b4c4\">鱼油</span>对心脏健康有什么好处？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "褪黑素会不会有依赖性？");
            put("richText", "<span style=\"color:#00b4c4\">褪黑素</span>会不会有依赖性？");
        }});
        nutritionQuestions.add(new HashMap<String, String>() {{
            put("text", "如何选择维生素C补充剂？");
            put("richText", "如何选择<span style=\"color:#00b4c4\">维生素C补充剂</span>？");
        }});
        qiXiQuestions.add(new HashMap<String, String>() {{
            put("text", "帮我选一份七夕健康好礼");
            put("richText", "帮我选一份<span style=\"color:#00b4c4\">七夕健康好礼</span>");
        }});
        qiXiQuestions.add(new HashMap<String, String>() {{
            put("text", "送女友选什么健康好礼？");
            put("richText", "<span style=\"color:#00b4c4\">送女友</span>选什么健康好礼？");
        }});
        qiXiQuestions.add(new HashMap<String, String>() {{
            put("text", "送男友选什么健康好礼？");
            put("richText", "<span style=\"color:#00b4c4\">送男友</span>选什么健康好礼？");
        }});
        kaiXueQuestions.add(new HashMap<String, String>() {{
            put("text", "帮我选一份开学健康好物");
            put("richText", "帮我选一份<span style=\"color:#00b4c4\">开学健康好物</span>");
        }});
        kaiXueQuestions.add(new HashMap<String, String>() {{
            put("text", "学生成长补给健康好物怎么选？");
            put("richText", "学生<span style=\"color:#00b4c4\">成长补给</span>健康好物怎么选？");
        }});
        kaiXueQuestions.add(new HashMap<String, String>() {{
            put("text", "学生明目益智的健康好物怎么挑？");
            put("richText", "学生<span style=\"color:#00b4c4\">明目益智</span>健康好物怎么挑？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "一到秋天老打喷嚏是咋了？");
            put("richText", "一到秋天<span style=\"color:#00b4c4\">老打喷嚏</span>是咋了？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "秋天皮肤很干燥怎么回事？");
            put("richText", "秋天<span style=\"color:#00b4c4\">皮肤很干燥</span>怎么回事？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "天冷了关节痛是什么原因？");
            put("richText", "天冷了<span style=\"color:#00b4c4\">关节痛</span>是什么原因？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "发烧了如何明确病因？");
            put("richText", "<span style=\"color:#00b4c4\">发烧了</span>如何明确病因？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "总是头痛可能是什么病？");
            put("richText", "总是<span style=\"color:#00b4c4\">头痛</span>可能是什么病？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "容易口腔溃疡是什么原因？");
            put("richText", "容易<span style=\"color:#00b4c4\">口腔溃疡</span>是什么原因？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "经常牙龈出血怎么办？");
            put("richText", "经常<span style=\"color:#00b4c4\">牙龈出血</span>怎么办？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "总是咳嗽是什么原因？");
            put("richText", "总是<span style=\"color:#00b4c4\">咳嗽</span>是什么原因？");
        }});
        zhongQiuQuestions.add(new HashMap<String, String>() {{
            put("text", "帮我选一份中秋健康好物");
            put("richText", "帮我选一份<span style=\"color:#00b4c4\">中秋健康好物</span>");
        }});
        zhongQiuQuestions.add(new HashMap<String, String>() {{
            put("text", "送长辈健康好物怎么选？");
            put("richText", "<span style=\"color:#00b4c4\">送长辈</span>健康好物怎么选？");
        }});
        zhongQiuQuestions.add(new HashMap<String, String>() {{
            put("text", "送亲友健康好物怎么挑？");
            put("richText", "<span style=\"color:#00b4c4\">送亲友</span>健康好物怎么挑？");
        }});
    }

    /**
     * 问药品，浏览sku类目配置信息
     */
    private static final String drugQuestionsSkuCategory = "[{\"white_cid1\": [13314]}]";
    /**
     * 问营养，浏览sku类目配置信息
     */
    private static final String nutritionQuestionsSkuCategory = "[{\"white_cid1\": [27983]},{\"white_cid3\": [12178,12163]}]";

    @Override
    public Object run(Binding binding) {
        logger.info("RobotGuessWantCardVega -> binding:{}", JSON.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        try {
            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("RobotGuessWantCardVega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object screenItemIdObj = binding.getVariable("screenItemId");
            if (Objects.isNull(screenItemIdObj)) {
                logger.error("RobotGuessWantCardVega screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("RobotGuessWantCardVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            String urlParam = null;
            if (Objects.nonNull(binding.getVariable("url"))) {
                urlParam = binding.getVariable("url").toString();
            }
            Long screenItemId = (Long) screenItemIdObj;
            String pin = (String) pinObj;
            Long screenRecordId = (Long) screenRecordIdObj;
            logger.info("RobotGuessWantCardVega -> run | screenItemId:{},pin:{}", screenItemId, pin);

            ScreenRecordParam param = new ScreenRecordParam();
            param.setScreenRecordId(screenRecordId);
            param.setUserPin(pin);
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
            if (screenRecord == null) {
                logger.error("RobotGuessWantCardVega -> run | screenRecord is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            String sceneCode = null;
            final ScreenItemInfo screenItemInfo = getScreenItemInfo(screenItemId, pin);
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemId.toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            //获取用户标记
            String sessionCacheKey = ScreenItemInfo.getScreenItemSessionCacheKey(pin, screenRecord.getSid());
            String sessionCache = jimRedisService.get(sessionCacheKey);
            ScreenItemSessionCacheDto sessionCacheDto = new ScreenItemSessionCacheDto();
            if (StringUtil.isNotEmpty(sessionCache)) {
                sessionCacheDto = JsonUtil.parseObject(sessionCache, ScreenItemSessionCacheDto.class);
            }
            logger.info("RobotGuessWantCardVega -> run | pin:{},sessionCacheDto:{}", pin, JSON.toJSONString(sessionCacheDto));
            String bizCode = null;
            JSONObject jsonObject = JsonUtil.parseObject(screenRecord.getExtInfo());
            if (Objects.nonNull(jsonObject) && jsonObject.containsKey("url")) {
                String url = jsonObject.getString("url");
                if (StringUtil.isNotEmpty(url)) {
                    bizCode = HttpUtil.getParamFromUrl(url, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                }
            }
            logger.info("RobotGuessWantCardVega -> run | ExtInfo:{},bizCode:{}", screenRecord.getExtInfo(), bizCode);
            List<Map<String, Object>> questionCards = new ArrayList<>();
            Integer userTodayRecommendMaterialIndex = sessionCacheDto.getUserTodayRecommendMaterialIndex();
            if (StringUtil.isNotEmpty(urlParam)) {
                String bizFromUrl = HttpUtil.getParamFromUrl(urlParam, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                if (StringUtil.isNotEmpty(bizFromUrl)) {
                    //指定bizCode，切换为前端传入的值，否则使用检测id中存储的值
                    if (bizFromUrl.equals("newuser")) {
                        bizCode = bizFromUrl;
                    }
                } else {
                    //优先取入参url上的biz，如果入参url biz为空则为空
                    bizCode = null;
                }
            }
            logger.info("RobotGuessWantCardVega -> run | pin:{},bizCode:{}", pin, bizCode);
            switch (userTodayRecommendMaterialIndex) {
                case 1:
                case 4:
                    questionCards = getQuestionCards(pin, sceneCode, bizCode, urlParam);
                    result.put("hotCards", questionCards);
                    break;
                case 2:
                    getRumorCard(pin, questionCards, result);
                    if (CollectionUtils.isNotEmpty(questionCards)) {
                        break;
                    }
                    sessionCacheDto.increaseUserTodayRecommendMaterialIndex(bizCodeRecommendTypeMap.getOrDefault(bizCode, 1));
                case 3:
                case 5:
                    getHealthTipCard(questionCards, result, sessionCacheDto);
                    break;
            }
            sessionCacheDto.increaseUserTodayRecommendMaterialIndex(bizCodeRecommendTypeMap.getOrDefault(bizCode, 1));
            Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(1, 0);
            jimRedisService.setEx(sessionCacheKey, JsonUtil.toJSONString(sessionCacheDto), secondsLeftToSometimeInADay, TimeUnit.SECONDS);

            //如果卡片为空，展示猜你想问
            if (CollectionUtils.isEmpty(questionCards)) {
                questionCards = getQuestionCards(pin, sceneCode, bizCode, urlParam);
                result.put("hotCards", questionCards);
            }
            //二次兜底
            if (CollectionUtil.isEmpty(questionCards)) {
                questionCards.add(getAskDeaseCard(diseaseQuestions));
                result.put("hotCards", questionCards);
            }
        } catch (Exception e) {
            boolean alarm = true;
            if (e instanceof BusinessException) {
                BusinessException be = (BusinessException) e;
                if (be.getErrorCode().getCode().equals(BusinessErrorCode.ILLEGAL_ARG_ERROR.getCode()) || !be.getErrorCode().getCode().equals(AppBusinessErrorCode.PARAM_INVALID.getCode())) {
                    alarm = false;
                }
            }
            logger.error("RobotGuessWantCardVega#run error", e);
            if (alarm) {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ROBOTGUESSWANTCARDVEGA_ERROR, String.format("RobotGuessWantCardVega error，logid:%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            }
        } finally {
            if (MapUtils.isEmpty(result)) {
                result.put("hotCards", Arrays.asList(getNutritionCard()));
            }
        }
        return result;
    }


    private void getHealthTipCard(List<Map<String, Object>> questionCards, Map<String, Object> result, ScreenItemSessionCacheDto sessionCacheDto) {
        if (CollectionUtil.isNotEmpty(questionCards)) {
            return;
        }

        final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07595118"));
        if (CollectionUtils.isEmpty(advertGroupResults)) {
            return;
        }
        final AdvertGroupResult advertGroupResult = advertGroupResults.get(0);
        final List<AdvertResult> list = advertGroupResult.getList();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        final AdvertResult advertResult = list.get(0);
        final List<String> comment = advertResult.getComment();
        logger.info("RobotGuessWantCardVega -> getHealthTipCard | commentIds:{}", JSON.toJSONString(comment));
        if (CollectionUtils.isEmpty(comment)) {
            return;
        }
        final String s1 = comment.get(0);
        final List<String> contentIds = Arrays.asList(s1.split(","));

        String contentId = null;

        for (String s : contentIds) {
            s = s.trim();
            if (!sessionCacheDto.getHasExposureContentIds().contains(s)) {
                contentId = s;
                sessionCacheDto.addHasExposureContentIds(contentId);
                break;
            }
        }

        //如果为空，说明该用户所有小贴士均已推荐，return走兜底猜你想问
        if (StringUtil.isBlank(contentId)) {
            return;
        }

        ContentParam contentParam = new ContentParam();
        contentParam.setContentId(Long.parseLong(contentId));
        ContentDTO contentDTO = contentExportServiceRpc.queryContentById(contentParam);
        //如果查询内容为空，直接返回
        if (Objects.isNull(contentDTO) || !contentDTO.getContentStatus().equals(1) || CollectionUtils.isEmpty(contentDTO.getContentParagraphs())) {
            return;
        }
        //构建贴士内容放入
        Map<String, Object> card = new HashMap<>();
        card.put("title", "健康小贴士");
        card.put("contentTitle", contentDTO.getContentName());
        card.put("month", DateUtil.getMonth() + "月");
        card.put("day", DateUtil.getDay());
        card.put("weekDay", DateUtil.getWeek());
        if (StringUtil.isNotEmpty(contentDTO.getTitlePicUrl())) {
            if (contentDTO.getTitlePicUrl().contains("https")) {
                card.put("contentPic", contentDTO.getTitlePicUrl());
            } else {
                card.put("contentPic", "https://img10.360buyimg.com/imagetools/" + contentDTO.getTitlePicUrl());
            }
        } else {
            card.put("contentPic", "https://jkimg10.360buyimg.com/pop/jfs/t1/3039/38/22449/3351938/6687a5fbF5a3d256f/8a542285d9becdd4.png");
        }
        StringBuilder sb = new StringBuilder();
        for (ContentParagraphDTO contentParagraph : contentDTO.getContentParagraphs()) {
            if ("2".equals(contentParagraph.getParagraphCode())) {
                sb.append(contentParagraph.getParagraphContent());
            }
        }
        card.put("content", sb.toString());
        card.put("contentId", contentDTO.getContentId());
        card.put("nativeId", "00010213");
        //构造猜你追问
        List<String> questions = robotGenerateContentService.genContentFollowupQuestion(contentDTO);
        if (CollectionUtil.isNotEmpty(questions)) {
            card.put("guessTraceAsk", questions);
        }
        //构建算法需要的埋点上报参数
        Map<String, Object> reportInfo = new HashMap<>();
        reportInfo.put("timestamp", System.currentTimeMillis());
        reportInfo.put("senceCode", propertyUtil.getAiRecommendSceneCode());
        reportInfo.put("item_type", "tips");
        reportInfo.put("item_id", contentDTO.getContentId());
        card.put("aiReport", reportInfo);
        questionCards.add(card);
        result.put("healthTipCards", questionCards);
    }

    private void getRumorCard(String pin, List<Map<String, Object>> questionCards, Map<String, Object> result) {
        RumorParam rumorParam = new RumorParam();
        rumorParam.setUserPin(pin);
        rumorParam.setChannelId(propertyUtil.getRumorContentChannelId());
        RumorDTO unAnswerRumor = rumorExportServiceRpc.getUnAnswerRumor(rumorParam);
        if (Objects.nonNull(unAnswerRumor)) {
            RumorStatisticsDTO rumorStatisticsDTO = rumorExportServiceRpc.queryStatistics(propertyUtil.getRumorContentChannelId(), unAnswerRumor.getRumorId());
            //构造辟谣内容
            Map<String, Object> card = new HashMap<>();
            card.put("title", "每日辟谣");
            if (Objects.nonNull(rumorStatisticsDTO)) {
                card.put("rightTitle", (Objects.isNull(rumorStatisticsDTO.getAnsweredCount()) ? 0 : rumorStatisticsDTO.getAnsweredCount()) + "人参与");
            }
            card.put("rightPic", "");
            card.put("contentTitle", unAnswerRumor.getTitle());
            card.put("content", unAnswerRumor.getAnswerContent());
            card.put("nativeId", "00010211");
            card.put("answer", unAnswerRumor.getAnswer());
            card.put("contentId", unAnswerRumor.getRumorId());
            questionCards.add(card);
            result.put("rumorCards", questionCards);
        }
    }

    private List<Map<String, Object>> getQuestionCards(String pin, String sceneCode, String bizCode, String urlParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_ROBOT4GUESSWANTVEGA_GETHISTORYSKULIST);
        List<Map<String, Object>> recommendedCards = new ArrayList<>();
        Map<String, List<String>> skuHistoryMap = getUserSkuHistory(pin, urlParam);
        UmpUtil.getInstance().end(callerInfo);
        if (StringUtil.isEmpty(bizCode)) {
            recommendedCards.add(getHotSearchCard(pin, urlParam, hotSearchQuestions));
            recommendedCards.add(getAskDeaseCard(diseaseQuestions));
            getNutritionCard(pin, sceneCode, recommendedCards, skuHistoryMap);
            getDrugCard(pin, sceneCode, recommendedCards, skuHistoryMap);
            getToolCard(recommendedCards);

        } else {
            switch (bizCode) {
                case "JDproQiXi":
                    recommendedCards.add(getQiXiCard());
                    getNutritionCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    break;
                case "JDproKaixue":
                    recommendedCards.add(getKaiXueCard());
                    getNutritionCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getDrugCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getToolCard(recommendedCards);
                    break;
                case "JDproZhongqiu":
                    recommendedCards.add(getZhongQiuCard());
                    recommendedCards.add(getHotSearchCard(pin, urlParam, hotSearchQuestions));
                    getNutritionCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getDrugCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getToolCard(recommendedCards);
                    break;
                case "seo":
                case "newuser":
                    recommendedCards.add(getHotSearchCard(pin, urlParam, hotSearchQuestions));
                    recommendedCards.add(getAskDeaseCard(diseaseQuestions));
                    getNutritionCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getDrugCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getToolCard(recommendedCards);
                    break;
                case "jkzaoshi":
                    List<Map<String, String>> jkzaoshiHotQuestions = new ArrayList<>();
                    jkzaoshiHotQuestions.add(new HashMap<String, String>() {{
                        put("text", "拉肚子怎么办？");
                        put("richText", "<span style=\"color:#00b4c4\">拉肚子</span>怎么办？");
                    }});
                    jkzaoshiHotQuestions.add(new HashMap<String, String>() {{
                        put("text", "儿童感冒怎么用药？");
                        put("richText", "<span style=\"color:#00b4c4\">儿童感冒</span>怎么用药？");
                    }});
                    jkzaoshiHotQuestions.add(new HashMap<String, String>() {{
                        put("text", "怎么提升免疫力？");
                        put("richText", "怎么提升<span style=\"color:#00b4c4\">免疫力</span>？");
                    }});
                    recommendedCards.add(getHotSearchCard(pin, urlParam, jkzaoshiHotQuestions));
                    getNutritionCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getDrugCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getToolCard(recommendedCards);
                    break;
                case "liuganji":
                    List<Map<String, String>> liuganjiQuestions = new ArrayList<>();
                    liuganjiQuestions.add(new HashMap<String, String>() {{
                        put("text", "发烧了如何明确病因？");
                        put("richText", "<span style=\"color:#00b4c4\">发烧了</span>如何明确病因？");
                    }});
                    liuganjiQuestions.add(new HashMap<String, String>() {{
                        put("text", "一直咳嗽是怎么回事？");
                        put("richText", "一直<span style=\"color:#00b4c4\">咳嗽</span>是怎么回事？");
                    }});
                    liuganjiQuestions.add(new HashMap<String, String>() {{
                        put("text", "老是流鼻涕怎么办？");
                        put("richText", "老是<span style=\"color:#00b4c4\">流鼻涕</span>怎么办？");
                    }});
                    recommendedCards.add(getAskDeaseCard(liuganjiQuestions));
                    getDrugCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getToolCard(recommendedCards);
                    break;
                case "hejiuyingchou":
                    List<Map<String, String>> hejiuQuestions = new ArrayList<>();
                    hejiuQuestions.add(new HashMap<String, String>() {{
                        put("text", "喝酒前有什么防醉建议？");
                        put("richText", "喝酒前有什么<span style=\"color:#00b4c4\">防醉建议</span>？");
                    }});
                    hejiuQuestions.add(new HashMap<String, String>() {{
                        put("text", "酒后怎如何快速缓解不适？");
                        put("richText", "酒后怎如何快速<span style=\"color:#00b4c4\">缓解不适</span>？");
                    }});
                    hejiuQuestions.add(new HashMap<String, String>() {{
                        put("text", "吃什么可以解酒护肝？");
                        put("richText", "吃什么可以<span style=\"color:#00b4c4\">解酒护肝</span>？");
                    }});
                    recommendedCards.add(getHotSearchCard(pin, urlParam, hejiuQuestions));
                    getDrugCard(pin, sceneCode, recommendedCards, skuHistoryMap);
                    getToolCard(recommendedCards);
                    break;
                case "categorypage":
                    //159投放在看病买药分类页面
                    String cidFromUrl = HttpUtil.getParamFromUrl(urlParam, "cid3");
                    if (StringUtil.isEmpty(cidFromUrl)) {
                        cidFromUrl = HttpUtil.getParamFromUrl(urlParam, "cid2");
                    }
                    if (StringUtil.isEmpty(cidFromUrl)) {
                        cidFromUrl = HttpUtil.getParamFromUrl(urlParam, "cid1");
                    }
                    getSkuCard(pin, sceneCode, recommendedCards, skuHistoryMap, cidFromUrl);
                    getToolCard(recommendedCards);
                    break;
            }
        }
        return recommendedCards;
    }

    @Nullable
    private Map<String, List<String>> getUserSkuHistory(String pin, String urlParam) {
        List<JSONObject> drugSkuCategory = JsonUtil.parseArray(drugQuestionsSkuCategory, JSONObject.class);
        List<JSONObject> nutritionSkuCategory = JsonUtil.parseArray(nutritionQuestionsSkuCategory, JSONObject.class);
        int cid = 0;
        String cidListKey = null;
        String cid3FromUrl = HttpUtil.getParamFromUrl(urlParam, "cid3");
        String cid2FromUrl = HttpUtil.getParamFromUrl(urlParam, "cid2");
        String cid1FromUrl = HttpUtil.getParamFromUrl(urlParam, "cid1");
        if (StringUtil.isNotEmpty(cid3FromUrl)) {
            int cid3 = NumberUtil.toInt(cid3FromUrl);
            if (cid3 != 0) {
                cid = cid3;
                cidListKey = "white_cid3";
            }
        } else if (StringUtil.isNotEmpty(cid2FromUrl)) {
            int cid2 = NumberUtil.toInt(cid2FromUrl);
            if (cid2 != 0) {
                cid = cid2;
                cidListKey = "white_cid2";
            }
        } else if (StringUtil.isNotEmpty(cid1FromUrl)) {
            int cid1 = NumberUtil.toInt(cid1FromUrl);
            if (cid1 != 0) {
                cid = cid1;
                cidListKey = "white_cid1";
            }
        }
        Map<String, List<JSONObject>> skuCategoryMaps = new HashMap<>();
        skuCategoryMaps.put("drugQuestion", drugSkuCategory);
        skuCategoryMaps.put("nutritionQuestion", nutritionSkuCategory);
        if (cid != 0) {
            List<JSONObject> categorypageBizCatLimit = new ArrayList<>();
            JSONObject cidCatLimit = new JSONObject();
            cidCatLimit.put(cidListKey, Arrays.asList(cid));
            categorypageBizCatLimit.add(cidCatLimit);
            skuCategoryMaps.put("cidQuestion", categorypageBizCatLimit);
        }
        logger.info("RobotGuessWantCardVega --> getQuestionCards skuCategoryMaps:{}", JsonUtil.toJSONString(skuCategoryMaps));
        Map<String, List<String>> skuHistoryMap = screenToolService.getProductIdBrowseHistory(pin, skuCategoryMaps, 5);
        logger.info("RobotGuessWantCardVega --> getQuestionCards skuHistoryMap:{}", JsonUtil.toJSONString(skuHistoryMap));
        return skuHistoryMap;
    }

    /**
     * 构造小帮手
     */
    private void getToolCard(List<Map<String, Object>> recommendedCards) {
        List<Map<String, String>> toolQuestion = new ArrayList<>();
        toolQuestion.addAll(toolQuestions);
        Collections.shuffle(toolQuestion);
        toolQuestion = toolQuestion.subList(0, 3);
        if (CollectionUtil.isNotEmpty(toolQuestion)) {
            Map<String, Object> card = new HashMap<>();
            card.put("title", "探索发现");
            card.put("themeType", "other");
            card.put("subTitle", "更多小妙招，帮您快速了解健康情况");
            card.put("items", toolQuestion);
            card.put("nativeId", "00010209");
            card.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/252278/32/5338/3553/6773e6a6F0f62080b/69562eaad8af9cc0.png");
            card.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
            recommendedCards.add(card);
        }
    }

    /**
     * 构造问营养问题
     */
    private void getNutritionCard(String pin, String sceneCode, List<Map<String, Object>> recommendedCards, Map<String, List<String>> skuHistoryMap) {
        try {
            streamChatThreadPoolTaskExecutor.submit(() -> {
                List<Map> nutritionItems = getCardQuestions(pin, sceneCode, skuHistoryMap.get("nutritionQuestion"));
                if (nutritionItems.size() < 3) {
                    Collections.shuffle(nutritionQuestions);
                    nutritionItems.addAll(nutritionQuestions.subList(0, 3 - nutritionItems.size()));
                }
                if (CollectionUtil.isNotEmpty(nutritionItems)) {
                    Map<String, Object> card = new HashMap<>();
                    card.put("title", "挑挑营养");
                    card.put("themeType", "nutrition");
                    card.put("subTitle", "营养品繁杂难选，为您提供专业选购建议");
                    card.put("items", nutritionItems);
                    card.put("nativeId", "00010209");
                    card.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/254806/7/7038/3306/6773e662F1f98a87c/16638a86aa94cf4c.png");
                    card.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
                    recommendedCards.add(card);
                }
            }).get(800, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            logger.error("RobotGuessWantCardVega -> getQuestionCards nutritionQuestion error", e);
        }
    }

    /**
     * 构造问药品问题并高亮处理
     */
    private void getDrugCard(String pin, String sceneCode, List<Map<String, Object>> recommendedCards, Map<String, List<String>> skuHistoryMap) {
        try {
            streamChatThreadPoolTaskExecutor.submit(() -> {
                List<Map> drugItems = getCardQuestions(pin, sceneCode, skuHistoryMap.get("drugQuestion"));
                logger.info("RobotGuessWantCardVega --> getQuestionCards drugItems:{}", JsonUtil.toJSONString(drugItems));
                if (drugItems.size() < 3) {
                    Collections.shuffle(drugQuestions);
                    drugItems.addAll(drugQuestions.subList(0, 3 - drugItems.size()));
                }
                //取3个或者3个以内，调用ner接口，组装问题数据
                //如果不足3个，从兜底数据补充
                if (CollectionUtil.isNotEmpty(drugItems)) {
                    Map<String, Object> card = new HashMap<>();
                    card.put("title", "查查药品");
                    card.put("themeType", "drug");
                    card.put("subTitle", "药品不知道怎么吃，帮您科学合理用药");
                    card.put("items", drugItems);
                    card.put("nativeId", "00010209");
                    card.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/256619/10/7150/3535/6773e6a6F62657351/52366321974a0287.png");
                    card.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
                    recommendedCards.add(card);
                }
            }).get(800, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            logger.error("RobotGuessWantCardVega -> getQuestionCards drugQuestion error", e);
        }
    }

    @NotNull
    private List<Map> getCardQuestions(String pin, String sceneCode, List<String> skuList) {
        logger.info("RobotGuessWantCardVega -> getCardQuestions skuList:{}", JSON.toJSONString(skuList));
        List<Map> items = new ArrayList<>();
        List<String> drugQuestion = new ArrayList<>(getAiGuessAskResult(pin, sceneCode, skuList));
        if (CollectionUtil.isNotEmpty(drugQuestion)) {
            drugQuestion.sort(Comparator.comparingInt(String::length));
            if (drugQuestion.size() > 3) {
                drugQuestion = drugQuestion.subList(0, 3);
            }
            Map<String, List<String>> drugRichQuestion = getNerWords(drugQuestion);

            String richTemp = "<span style=\"color:#00b4c4\">%s</span>";
            for (String ques : drugQuestion) {
                Map quesMap = new HashMap();
                quesMap.put("text", ques);
                if (MapUtils.isNotEmpty(drugRichQuestion) && drugRichQuestion.containsKey(ques)) {
                    List<String> newWords = drugRichQuestion.get(ques);
                    if (CollectionUtil.isNotEmpty(newWords)) {
                        //超过70%不高亮
                        for (String newWord : newWords) {
                            if (ques.length() * 0.7 >= newWord.length()) {
                                String richNer = String.format(richTemp, newWord);
                                quesMap.put("richText", ques.replace(newWord, richNer));
                                break;
                            }
                        }
                    }
                }
                if (!quesMap.containsKey("richText")) {
                    quesMap.put("richText", ques);
                }
                items.add(quesMap);
            }
        }
        logger.info("RobotGuessWantCardVega -> getCardQuestions items:{}", JSON.toJSONString(items));
        return items;
    }

    private List<String> getAiGuessAskResult(String pin, String sceneCode, List<String> skuList) {
        List<String> content = new ArrayList<>();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("model", "Chatbot");
        jsonObject.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
        jsonObject.put("method", "jdh.chatbot.guess.ask");
        jsonObject.put("scene_code", sceneCode);
        JSONObject parameter = new JSONObject();
        if (CollectionUtil.isNotEmpty(skuList)) {
            List<JSONObject> sku_info_list = new ArrayList<>();
            parameter.put("sku_info_list", sku_info_list);
            for (String skuId : skuList) {
                JSONObject skuO = new JSONObject();
                skuO.put("sku_id", skuId);
                sku_info_list.add(skuO);
            }
        }
        parameter.put("pin", pin);
        jsonObject.put("parameter", parameter);
        String httpResult = sendAiRequest(propertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, jsonObject.toJSONString(), 500);
        content = extractContent(httpResult);
        logger.info("RobotGuessWantCardVega -> 算法返回content:{}", JSON.toJSONString(content));
        return content;
    }

    /**
     * 获取检测配置
     *
     * @param screenItemId
     * @return
     */
    private String getScreenConfig(Long screenItemId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
        if (StringUtil.isBlank(config)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return config;
    }

    /**
     * 获取指定检测配置信息
     *
     * @param screenItemId
     * @param userPin
     * @return
     */
    public ScreenItemInfo getScreenItemInfo(Long screenItemId, String userPin) {
        String config = getScreenConfig(screenItemId);
        ScreenItemInfo dto = JsonUtil.parseObject(config, ScreenItemInfo.class);
        dto.setPin(userPin);
        logger.info("RobotGuessWantCardVega.getScreenItemInfo,ScreenItemInfo:{}", JsonUtil.toJSONString(dto));
        return dto;
    }

    /**
     * 发起http请求，设置了1s的超时时间
     *
     * @param url
     * @param jsonStr
     * @return
     */
    private String sendAiRequest(String url, String jsonStr, int socketTimeout) {
        logger.info("RobotGuessWantCardVega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_ROBOT4GUESSWANTVEGA_GETAIGUESSASKRESULT);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(200) // 连接超时
                .setConnectionRequestTimeout(200) // 请求超时
                .setSocketTimeout(socketTimeout) // 套接字超时
                .build();
        HttpPost httpPost = new HttpPost(url);
        httpPost.setConfig(requestConfig);
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");

        // 设置参数---设置消息实体 也就是携带的数据
        StringEntity entity = new StringEntity(jsonStr, StandardCharsets.UTF_8);
        // 设置编码格式
        entity.setContentEncoding("UTF-8");
        // 发送Json格式的数据请求
        entity.setContentType("application/json");
        // 把请求消息实体塞进去
        httpPost.setEntity(entity);
        // 执行http的post请求
        CloseableHttpResponse httpResponse;
        String result = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            result = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
            if (httpResponse.getStatusLine().getStatusCode() != 200) {
                logger.warn("RobotGuessWantCardVega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("RobotGuessWantCardVega -> sendPostReq | error", e);
            e.printStackTrace();
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("RobotGuessWantCardVega -> sendPostReq | result:{}", result);
        return result;
    }

    private List<String> extractContent(String jsonResponse) {
        List<String> result = new ArrayList<>();

        try {
            // 将字符串转换为JSONObject
            JSONObject jsonObject = JSON.parseObject(jsonResponse);
            // 获取choices数组
            JSONArray choices = jsonObject.getJSONArray("choices");
            // 遍历choices数组
            for (int i = 0; i < choices.size(); i++) {
                JSONObject choice = choices.getJSONObject(i);
                JSONObject message = choice.getJSONObject("message");
                JSONArray attachments = message.getJSONArray("attachment");

                // 遍历attachments数组
                for (int j = 0; j < attachments.size(); j++) {
                    JSONObject attachment = attachments.getJSONObject(j);
                    JSONArray contentArray = attachment.getJSONArray("content");

                    // 遍历content数组，并添加到contents列表中
                    for (int k = 0; k < contentArray.size(); k++) {
                        result.add(contentArray.getString(k));
                    }
                }
            }
        } catch (Throwable throwable) {
            logger.info("RobotGuessWantCardVega -> extractContent | error,throwable", throwable);
        }
        return result;
    }

    /**
     * 构造问疾病
     */
    private Map<String, Object> getAskDeaseCard(List<Map<String, String>> diseaseQuestions) {
        List diseaseQuestion = new ArrayList<>(diseaseQuestions);
        Collections.shuffle(diseaseQuestion);
        diseaseQuestion = diseaseQuestion.subList(0, 3);
        Map<String, Object> card = new HashMap<>();
        card.put("items", diseaseQuestion);
        card.put("themeType", "symptom");
        card.put("title", "问问症状");
        card.put("subTitle", "身体不舒服，可以这样问我");
        card.put("nativeId", "00010209");
        card.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/262198/33/5508/3480/6773e6a6Fff47eae4/e87dc378fd801ed9.png");
        card.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
        return card;
    }

    private Map<String, List<String>> getNerWords(List<String> inputs) {
        Map<String, List<String>> result = new HashMap<>();
        if (CollectionUtil.isNotEmpty(inputs)) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
            jsonObject.put("method", "jdh.llm.ner");
            JSONObject parameter = new JSONObject();
            parameter.put("data", inputs);
            parameter.put("source", "string");
            parameter.put("businessId", "string");
            parameter.put("useRule", true);
            jsonObject.put("parameter", parameter);
            String httpResult = sendAiRequest(propertyUtil.getJdh_model_gateway_url() + JDH_AI_GATEWAY_URL, jsonObject.toJSONString(), 300);
            List<List<String>> lists = parseNerResponse(httpResult);
            if (CollectionUtil.isNotEmpty(lists) && lists.size() == inputs.size()) {
                for (int i = 0; i < inputs.size(); i++) {
                    result.put(inputs.get(i), lists.get(i));
                }
            }
        }
        return result;
    }

    private List<List<String>> parseNerResponse(String response) {
        List<List<String>> result = new ArrayList<>();
        try {
            JSONObject aiResObj = JsonUtil.parseObject(response);
            if (aiResObj.containsKey("code") && aiResObj.getInteger("code") == 0 && aiResObj.containsKey("data")) {
                if (Objects.nonNull(aiResObj.get("data"))) {
                    JSONArray datas = aiResObj.getJSONObject("data").getJSONArray("data");
                    if (CollectionUtil.isNotEmpty(datas)) {
                        for (int i = 0; i < datas.size(); i++) {
                            List<String> wordList = new ArrayList<>();
                            JSONArray wordsArr = datas.getJSONArray(i);
                            if (CollectionUtil.isNotEmpty(wordsArr)) {
                                for (int j = 0; j < wordsArr.size(); j++) {
                                    wordList.add(wordsArr.getJSONObject(j).getString("entityName"));
                                    JSONArray subEntitiesArray = wordsArr.getJSONObject(j).getJSONArray("subEntities");
                                    if (CollectionUtil.isNotEmpty(subEntitiesArray)) {
                                        for (int k = 0; k < subEntitiesArray.size(); k++) {
                                            wordList.add(subEntitiesArray.getJSONObject(k).getString("entityName"));
                                        }
                                    }
                                }
                            }
                            result.add(wordList);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("RobotGuessWantCardVega-->parseNerResponse error", e);
        }
        return result;
    }

    /**
     * 构造七夕卡片内容
     */
    private Map<String, Object> getQiXiCard() {
        List diseaseQuestion = new ArrayList<>(qiXiQuestions);
        Collections.shuffle(diseaseQuestion);
        diseaseQuestion = diseaseQuestion.subList(0, 3);
        Map<String, Object> card = new HashMap<>();
        card.put("items", diseaseQuestion);
        card.put("themeType", "symptom");
        card.put("title", "七夕选好礼");
        card.put("subTitle", "爱要大声说出来，帮您挑选健康好物");
        card.put("nativeId", "00010209");
        return card;
    }

    /**
     * 构造问疾病
     */
    private Map<String, Object> getNutritionCard() {
        List nutritionQuestion = new ArrayList<>(nutritionQuestions);
        Collections.shuffle(nutritionQuestion);
        nutritionQuestion = nutritionQuestion.subList(0, 3);
        Map<String, Object> card = new HashMap<>();
        card.put("title", "挑挑营养");
        card.put("themeType", "nutrition");
        card.put("subTitle", "营养品繁杂难选，为您提供专业选购建议");
        card.put("items", nutritionQuestion);
        card.put("nativeId", "00010209");
        card.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/254806/7/7038/3306/6773e662F1f98a87c/16638a86aa94cf4c.png");
        card.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
        return card;
    }

    private Map<String, Object> getKaiXueCard() {
        List diseaseQuestion = new ArrayList<>(kaiXueQuestions);
        Collections.shuffle(diseaseQuestion);
        diseaseQuestion = diseaseQuestion.subList(0, 3);
        Map<String, Object> card = new HashMap<>();
        card.put("items", diseaseQuestion);
        card.put("themeType", "symptom");
        card.put("title", "看看开学好物");
        card.put("subTitle", "活力满满 轻松开学");
        card.put("nativeId", "00010209");
        return card;
    }

    private Map<String, Object> getHotSearchCard(String pin, String urlParam, List<Map<String, String>> hotSearchQuestions) {
        List diseaseQuestion = new ArrayList<>(hotSearchQuestions);
        Collections.shuffle(diseaseQuestion);
        List questionResult = new ArrayList();
        if (StringUtil.isNotEmpty(urlParam)) {
            String bizFromUrl = HttpUtil.getParamFromUrl(urlParam, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            String popupIdFromParam = HttpUtil.getParamFromUrl(urlParam, "contentId");
            if (StringUtil.isNotEmpty(bizFromUrl) && StringUtil.isNotEmpty(popupIdFromParam)) {
                if (bizFromUrl.equals("newuser")) {
                    String screenItemId = HttpUtil.getParamFromUrl(urlParam, "screenItemId");
                    if (StringUtil.isNotEmpty(screenItemId)) {
                        UserTagNewsDTO popupCardOBJ = screenToolClientService.getPopupCardObj(pin, Long.parseLong(screenItemId), popupIdFromParam);
                        if (Objects.nonNull(popupCardOBJ) && StringUtil.isNotEmpty(popupCardOBJ.getNewsContent())) {
                            logger.info("RobotGuessWantCardVega -> getHotSearchCard | popupCardOBJ:{}", JsonUtil.toJSONString(popupCardOBJ));
                            String richText = popupCardOBJ.getNewsContent().toLowerCase();
                            String queryText = popupCardOBJ.getNewsContent().toLowerCase().replace("<span style=\"color:#00b4c4\">", "").replace("</span>", "");
                            logger.info("RobotGuessWantCardVega -> getHotSearchCard | queryText:{}", JsonUtil.toJSONString(queryText));
                            HashMap<String, String> firstQuestion = new HashMap<String, String>() {{
                                put("text", queryText);
                                put("richText", richText);
                            }};
                            questionResult.add(firstQuestion);
                            questionResult.addAll(diseaseQuestion.subList(0, 2));

                        }
                    }
                }
            }
        }
        if (CollectionUtil.isEmpty(questionResult)) {
            questionResult.addAll(diseaseQuestion.subList(0, 3));
        }
        Map<String, Object> card = new HashMap<>();
        card.put("items", questionResult);
        card.put("themeType", "symptom");
        card.put("title", "健康热搜榜");
        card.put("subTitle", "热门健康问题，原来大家都在看");
        card.put("nativeId", "00010209");
        card.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/260069/37/6127/2764/6773e6aaFcc4471e0/be63315d0fb6b1af.png");
        card.put("bgImg", "https://img13.360buyimg.com/imagetools/jfs/t1/263516/37/6113/60952/6773e6aaF357e0b28/eae50abef5ddc03e.png");
        return card;
    }

    private Map<String, Object> getZhongQiuCard() {
        List diseaseQuestion = new ArrayList<>(zhongQiuQuestions);
        Collections.shuffle(diseaseQuestion);
        diseaseQuestion = diseaseQuestion.subList(0, 3);
        Map<String, Object> card = new HashMap<>();
        card.put("items", diseaseQuestion);
        card.put("themeType", "symptom");
        card.put("title", "中秋选好礼");
        card.put("subTitle", "亲情友情人情，中秋好礼送不停");
        card.put("nativeId", "00010209");
        return card;
    }

    //看病买药分类页投放
    private void getSkuCard(String pin, String sceneCode, List<Map<String, Object>> recommendedCards, Map<String, List<String>> skuHistoryMap, String cidFromUrl) {
        logger.info("RobotGuessWantCardVega -> getSkuCard enter");
        List<Map> cidItems = new ArrayList<>();
        try {
            CompletableFuture<List<Map>> cidQuestion = CompletableFuture.supplyAsync(() ->
                    getCardQuestions(pin, sceneCode, skuHistoryMap.get("cidQuestion")), streamChatThreadPoolTaskExecutor
            );
            cidItems.addAll(cidQuestion.get(1000, TimeUnit.MILLISECONDS));
        } catch (Exception e) {
            logger.error("RobotGuessWantCardVega -> getSkuCard error", e);
        }
        logger.info("RobotGuessWantCardVega -> getSkuCard cidItems:{},cidFromUrl:{}", JsonUtil.toJSONString(cidItems), cidFromUrl);
        if (cidItems.size() < 3 && StringUtil.isNotEmpty(cidFromUrl)) {
            List<Map> cidQuestions = new ArrayList<>();
            JSONObject cidQuestionMap = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "robot_cid_indexpage_questions", JSONObject.class, null);
            logger.info("RobotGuessWantCardVega --> getSkuCard cidQuestionMap:{}", JsonUtil.toJSONString(cidQuestionMap));
            if (Objects.nonNull(cidQuestionMap) && cidQuestionMap.containsKey(cidFromUrl)) {
                cidQuestions = JsonUtil.parseArray(cidQuestionMap.getString(cidFromUrl), Map.class);
                Collections.shuffle(cidQuestions);
                cidItems.addAll(cidQuestions.subList(0, 3 - cidItems.size()));
            }
        }
        //取3个或者3个以内，调用ner接口，组装问题数据
        //如果不足3个，从兜底数据补充
        if (cidItems.size() == 3) {
            Map<String, Object> card = new HashMap<>();
            card.put("title", "商品咨询");
            card.put("themeType", "drug");
            card.put("subTitle", "健康好物怎么挑，我来帮您！");
            card.put("items", cidItems);
            card.put("nativeId", "00010209");
            card.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/256619/10/7150/3535/6773e6a6F62657351/52366321974a0287.png");
            card.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
            recommendedCards.add(card);
        }
    }
}