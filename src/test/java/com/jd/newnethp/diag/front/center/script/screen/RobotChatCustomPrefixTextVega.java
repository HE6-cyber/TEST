package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmMessageDto;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;

/**
 * @author lijinzhao6
 * @description: 机器人聊天获取自定义流式回复文本拼接
 * @date 2024/9/19 16:07
 */
public class RobotChatCustomPrefixTextVega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;

    private static final String MOOD_TREE_HOLD_EXIT_CUSTOM_TEXT = "看到您想要了解其他的问题，我们就先退出树洞咯，有需要可以随时召唤我，我一直都在。\n\n";

    @Autowired
    private ScreenItemInfoCacheService screenItemInfoCacheService;

    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private JdhChatLlmService jdhChatLlmService;
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    private static final Map<Long, List<String>> itemIdTextConfigs = new HashMap<>();

    static {
        itemIdTextConfigs.put(148L, Arrays.asList("我已了解您的选品需求，结合您的购物偏好检索京东海量商品库，为您挑选最匹配的商品。\n",
                "已接收到您的需求，我正在分析并结合实时商品数据，为您甄选最匹配的商品推荐清单。\n",
                "我已开始为您定制专属推荐，根据您的需求，从海量商品库中匹配最适合您的优选好物。\n",
                "我正在结合您的需求进行智能商品匹配，从众多优质商品中精选最适合您的产品。\n",
                "嗯嗯，我了解您的商品挑选需求了，结合商品特点和偏好特征，为您定制商品推荐清单。\n",
                "已经启动个性化推荐引擎，正在结合商品特性，为您筛选最匹配的优质商品推荐。\n",
                "我明白您的需求啦，正在通过智能分析引擎，从海量商品库中为您精准匹配商品选择。\n",
                "正在为您进行全方位商品搜索，基于您的选品需求，从京东商品库中筛选最符合的精品。\n",
                "正在为您定制专属推荐方案，结合您的需求，从众多优质商品中精心挑选最适合您的产品。\n",
                "好的，我明白您的需求了，正在分析和检索，从京东海量商品库中为您精选最匹配的商品。\n"));

        itemIdTextConfigs.put(167L, Arrays.asList("我已了解您的选品需求，结合您的购物偏好检索京东海量商品库，为您挑选最匹配的商品。\n",
                "已接收到您的需求，我正在分析并结合实时商品数据，为您甄选最匹配的商品推荐清单。\n",
                "我已开始为您定制专属推荐，根据您的需求，从海量商品库中匹配最适合您的优选好物。\n",
                "我正在结合您的需求进行智能商品匹配，从众多优质商品中精选最适合您的产品。\n",
                "嗯嗯，我了解您的商品挑选需求了，结合商品特点和偏好特征，为您定制商品推荐清单。\n",
                "已经启动个性化推荐引擎，正在结合商品特性，为您筛选最匹配的优质商品推荐。\n",
                "我明白您的需求啦，正在通过智能分析引擎，从海量商品库中为您精准匹配商品选择。\n",
                "正在为您进行全方位商品搜索，基于您的选品需求，从京东商品库中筛选最符合的精品。\n",
                "正在为您定制专属推荐方案，结合您的需求，从众多优质商品中精心挑选最适合您的产品。\n",
                "好的，我明白您的需求了，正在分析和检索，从京东海量商品库中为您精选最匹配的商品。\n"));

    }

    private static final List<Long> enableItemIds = Arrays.asList(159L, 148L, 167L);

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatCustomPrefixTextVega -> run:{}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();

        if (!binding.hasVariable("streamParam")) {
            logger.error("RobotChatCustomPrefixTextVega streamParam is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ChatModelParam chatStreamParam = (ChatModelParam) binding.getVariable("streamParam");
        if (!enableItemIds.contains(chatStreamParam.getScreenItemId())) {
            return MapUtil.empty();
        }
        ChatModelStreamingResponse.Attachment attachment = null;
        if (binding.hasVariable("attachment")) {
            attachment = (ChatModelStreamingResponse.Attachment) binding.getVariable("attachment");
        } else {
            //兼容历史传入集合
            if (binding.hasVariable("attachmentItem")) {
                attachment = ((List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachmentItem")).get(0);
            }
        }
        if (Objects.isNull(attachment)) {
            logger.error("RobotChatCustomPrefixTextVega attachmentItem is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(chatStreamParam.getUserPin(), chatStreamParam.getBusinessId());
        final String string = jimRedisService.get(cacheKey);
        final ScreenItemInfo screenItemInfo = JSON.parseObject(string, ScreenItemInfo.class);
        //算法业务节点，命中导购意图调用搜索接口，营养师
        if (attachment.getType().equals("sku_recommend") && itemIdTextConfigs.containsKey(screenItemInfo.getScreenItemId())) {
            JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
            if (contentJson.containsKey("execute_source")) {
                List<String> strings = JsonUtil.parseArray(contentJson.getString("execute_source"), String.class);
                if(!strings.isEmpty() && strings.contains("nethp")) {
                    List<String> texts = itemIdTextConfigs.get(screenItemInfo.getScreenItemId());
                    Collections.shuffle(texts);
                    map.put("customText", texts.get(0));
                    return map;
                }
            }
        }
        if (attachment.getType().equals("single_intent")) {
            final String intent = ChatModelStreamingResponse.getIntent(attachment);
            if (Objects.equals(intent, "small_talk") || Objects.equals(intent, "health_edu") || Objects.equals(intent, "character")) {
                return MapUtil.empty();
            }
            if (Objects.equals(ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode(), screenItemInfo.getRobotSceneFlag()) && !Objects.equals(intent, "psychological_counseling")) {
                map.put("customText", MOOD_TREE_HOLD_EXIT_CUSTOM_TEXT);
                //清除心理标记
                screenItemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, ChatbotBizCodeEnum.JDH_CHATBOT.getCode(), "RobotChatCustomPrefixTextVega");

                streamChatThreadPoolTaskExecutor.submit(() -> {
                    //新建chatCode
                    final String newChatCode = createNewChatCode(chatStreamParam.getUserPin(), Long.valueOf(chatStreamParam.getBusinessId()), screenItemInfo);
                    //将用户消息加入到新chatCode中
                    JdhChatLlmBaseReqDto chatLlmBaseReqDto = buildJdhChatLlmBaseReqDto(screenItemInfo, (String) chatStreamParam.getMessages().get(0).getContent(), newChatCode);
                    jdhChatLlmService.addChatMessages(chatLlmBaseReqDto);
                });

                return map;
            }
        }
        return MapUtil.empty();
    }


    private Map createAiChatCode(ScreenItemInfo screenItemInfo, String sid, boolean isNewTopic) {
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get("createJDHChatFass");
        if (MapUtils.isNotEmpty(objectMap)) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("userPin", screenItemInfo.getPin());
            faasParam.put("sid", sid);
            faasParam.put("isNewTopic", isNewTopic);
            return fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        return null;
    }


    private String createNewChatCode(String userPin, Long recordId, ScreenItemInfo screenItemInfo) {
        final Map chatCodeMap = createAiChatCode(screenItemInfo, screenItemInfo.getSid(), false);
        String chatCode = null;
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(recordId);
        screenRecordParam.setUserPin(userPin);
        screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        //修改chatCode
        if (Objects.nonNull(screenRecord) && StringUtil.isNotBlank(screenRecord.getExtInfo())) {
            String extInfo = screenRecord.getExtInfo();
            JSONObject jsonObject = JSON.parseObject(extInfo);
            if (Objects.nonNull(jsonObject)) {
                chatCode = (String) chatCodeMap.get("chatCode");
                jsonObject.put("chatCode", chatCode);
                screenRecordParam.setExtInfo(jsonObject.toJSONString());
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        }
        return chatCode;
    }

    private JdhChatLlmBaseReqDto buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, String message, String chatCode) {
        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JdhChatLlmBaseReqDto reqDto = new JdhChatLlmBaseReqDto();
        reqDto.setPin(screenItemInfo.getPin());
        reqDto.setScene_code(sceneCode);
        reqDto.setChat_code(chatCode);
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, message));
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.assistant, message));
        return reqDto;
    }

}
