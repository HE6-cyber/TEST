package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author lijinzhao6
 * @description: 营养师入口开屏卡片脚本
 * @date 2024/11/26 20:09
 */
public class FrontFassRobotNutritionistOpenScreenCardVega extends SingletonScript {
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolService screenToolService;
    @Autowired
    private JdhChatLlmService chatLlmService;
    private static final Map<String, List<String>> guessWantQuestionsMap = new HashMap<>();

    static {
        guessWantQuestionsMap.put("default", Arrays.asList("点此拆盲盒，享优惠大礼！", "天气渐暖，预防感冒小技巧", "初夏胃肠疾病如何预防?", "如何预防花粉过敏？", "运动后如何快速补充电解质？", "如何缓解季节性鼻炎？", "夏季减肥保健品如何选？"));
        guessWantQuestionsMap.put("148", Arrays.asList("运动后如何快速补充电解质？", "提升免疫力的保健品有哪些？", "蛋白粉如何挑选？", "哪些保健品利于心血管健康？", "如何补充蛋白质？", "不同类型维生素的作用是？"));
        guessWantQuestionsMap.put("172", Arrays.asList("运动后如何快速补充电解质？", "提升免疫力的保健品有哪些？", "蛋白粉如何挑选？", "哪些保健品利于心血管健康？", "如何补充蛋白质？", "不同类型维生素的作用是？"));
    }

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotNutritionistOpenScreenCardVega -> run | binding:{}", JSON.toJSONString(binding));
        JSONObject jsonObject = null;
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        if (Objects.isNull(screenRecordIdObj)) {
            logger.error("FrontFassRobotNutritionistOpenScreenCardVega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 页面来源  开屏： openScreen   IM: im
        String sourcePage = (String) binding.getVariable("sourcePage");
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotNutritionistOpenScreenCardVega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) pinObj;
        Long recordId = (Long) screenRecordIdObj;

        final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
        final String str = jimRedisService.get(cacheKey);
        if (StringUtil.isBlank(str)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);
        //返回数据对象
        jsonObject = new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        jsonObject.put("nativeId", "00010209");
        List<JSONObject> templateData = new ArrayList<>();
        try {
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            logger.info("FrontFassRobotNutritionistOpenScreenCardVega -> run | userPin:{},chatBotPin:{},sceneCode:{},config:{}", userPin, screenItemInfo.getChatBotPin(), sceneCode, config);
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            JSONObject giftCard = buildTemplate(screenItemInfo, sceneCode);
            List<Map> nutritionalQues = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG, "robot_firstScreen_nutritionalQues", Map.class);
            JSONObject nutritionalQuesCard = getNutritionalQuesCard(nutritionalQues);
            //送礼神器卡片
            templateData.add(giftCard);
            //营养快线卡片
            templateData.add(nutritionalQuesCard);
            //猜你想问
            List<String> questions = guessQuestion(screenItemInfo, sceneCode);

            List<JSONObject> ques = new ArrayList<>();
            JSONObject que0 = new JSONObject();
            que0.put("text", "解锁“花少”同款私人定制营养方案");
            que0.put("executeVega", "PersonalNutritionPlanSendDongDongMsgVega");
            ques.add(que0);
            for (String question : questions) {
                JSONObject que = new JSONObject();
                que.put("text", question);
                ques.add(que);
                if (ques.size() >= 3) {
                    break;
                }
            }
            jsonObject.put("guessTraceAsk", ques);
        } catch (Exception e) {
            //兜底卡片
            JSONObject nutritionalQuesCard = getNutritionalQuesCard(null);
            templateData.add(nutritionalQuesCard);
            logger.error("FrontFassRobotPharmacistOpenScreenCardVega#run error", e);
            Profiler.businessAlarm("umpcustom_FrontFassRobotNutritionistOpenScreenCardVega_error", String.format("FrontFassRobotPharmacistOpenScreenCardVega error，logid:%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        jsonObject.put("templateData", templateData);
        jsonObject.put("screenChatSort", ScreenItemInfoUtil.getScreenChatSort(screenItemInfo));
        //前端基于sendToIm判断是否调用后端发送卡片接口，将卡片带入消息历史
        jsonObject.put("sendToIm", false);
        return jsonObject;
    }

    private JSONObject buildTemplate(ScreenItemInfo screenItemInfo, String sceneCode) {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("title", "营养送礼神器");
        jsonObject.put("subTitle", "营养品送礼怎么选？100%解救选择困难症");
        jsonObject.put("text", "请选择送礼对象");
        jsonObject.put("themeType", "sendGift");
        jsonObject.put("names", Arrays.asList("自己", "孕妇", "哺乳期", "孩子", "朋友", "爱侣", "长辈", "客户"));
        jsonObject.put("textTemplate", "给##送营养品");
        jsonObject.put("bizCode", "sendGift");
        jsonObject.put("round", "1");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "sendGift");
        bizData.put("round", "1");
        jsonObject.put("customBiz",bizData);
        return jsonObject;
    }

    private List<String> guessQuestion(ScreenItemInfo screenItemInfo, String sceneCode) {
        List<String> guessWantQuestions = guessWantQuestionsMap.get(screenItemInfo.getScreenItemId().toString());
        if (CollectionUtil.isEmpty(guessWantQuestions)) {
            guessWantQuestions = guessWantQuestionsMap.get("default");
        }
        List<JSONObject> configList = getBrowseHistoryConfig(screenItemInfo.getScreenItemId());
        Map<String, List<JSONObject>> skuCategoryMap = new HashMap<>();
        skuCategoryMap.put(sceneCode, configList);
        Map<String, List<String>> productIdBrowseHistory = screenToolService.getProductIdBrowseHistory(screenItemInfo.getPin(), skuCategoryMap, 10);
        List<String> skuList = new ArrayList<>();
        if (MapUtils.isNotEmpty(productIdBrowseHistory)) {
            skuList = productIdBrowseHistory.get(sceneCode);
        }
        logger.info("FrontFassRobotNutritionistOpenScreenCardVega -> skuList:{}", JSON.toJSONString(skuList));
        List<String> content = new ArrayList<>(chatLlmService.getAiGuessAskResult(screenItemInfo.getPin(), sceneCode, skuList, 700));
        logger.info("FrontFassRobotNutritionistOpenScreenCardVega -> 组装完成后content:{}", JSON.toJSONString(content));
        if (CollectionUtil.isEmpty(content)) {
            content = guessWantQuestions;
        }
        if (content.size() > 3) {
            return content.subList(0, 3);
        } else {
            return content;
        }
    }

    private List<JSONObject> getBrowseHistoryConfig(Long screenItemId) {
        List<JSONObject> configList = new ArrayList<>();
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_BrowseHistory_config_" + screenItemId, "");
        if (StringUtil.isNotBlank(config)) {
            configList = JsonUtil.parseArray(config, JSONObject.class);
        }
        return configList;
    }

    /**
     * 构造营养快线
     */
    private JSONObject getNutritionalQuesCard(List<Map> nutritionalQues) {
        if (CollectionUtil.isEmpty(nutritionalQues)) {
            nutritionalQues.add(new HashMap<String, String>() {{
                put("text", "25岁后胶原蛋白真的流失加速！");
                put("richText", "25岁后胶原蛋白真的流失加速！");
            }});
            nutritionalQues.add(new HashMap<String, String>() {{
                put("text", "怎么样缓解焦虑？");
                put("richText", "怎么样缓解焦虑？");
            }});
            nutritionalQues.add(new HashMap<String, String>() {{
                put("text", "经常失眠的人，大脑正在萎缩");
                put("richText", "经常失眠的人，大脑正在萎缩");
            }});
        }
        Collections.shuffle(nutritionalQues);
        nutritionalQues = nutritionalQues.subList(0, 3);
        JSONObject card = new JSONObject();
        card.put("items", nutritionalQues);
        card.put("themeType", "nutritional");
        card.put("title", "营养健康快线");
        card.put("subTitle", "营养知识速递，轻松掌握健康生活");
        card.put("nativeId", "00010209");
        card.put("bgImg", "https://img13.360buyimg.com/imagetools/jfs/t1/258521/25/9261/35486/677ce739F0c993c82/a87c6409eeb0d74a.png");
        return card;
    }
}
