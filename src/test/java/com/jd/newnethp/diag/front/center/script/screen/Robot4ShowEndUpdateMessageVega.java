package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 机器人4.0ShowEnd后更新消息补充脚本
 * @date 2024/5/9 21:14
 */
public class Robot4ShowEndUpdateMessageVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("Robot4ShowEndUpdateMessageVega -> run:{}", JsonUtil.toJSONString(binding));
        JSONObject jsonObject = new JSONObject();
        try {
            Object pinObj = binding.getVariable("userPin");
            if (Objects.isNull(pinObj)) {
                logger.error("Robot4ShowEndUpdateMessageVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object streamChatIdObj = binding.getVariable("streamChatId");
            if (Objects.isNull(streamChatIdObj)) {
                logger.error("Robot4ShowEndUpdateMessageVega screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("Robot4ShowEndUpdateMessageVega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object commonChatMessageObj = binding.getVariable("commonChatMessage");
            if (Objects.isNull(commonChatMessageObj)) {
                logger.error("Robot4ShowEndUpdateMessageVega commonChatMessage is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }


            String streamChatId = (String) streamChatIdObj;
            Long screenRecordId = (Long) screenRecordIdObj;
            String pin = (String) pinObj;
            CommonChatMessage commonChatMessage = (CommonChatMessage) commonChatMessageObj;
            logger.info("Robot4ShowEndUpdateMessageVega -> run | streamChatId:{},screenRecordId:{},pin:{}", streamChatId, screenRecordId, pin);

            final String infoCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(pin, screenRecordId.toString());
            final String s = jimRedisService.get(infoCacheKey);
            final ScreenItemInfo screenItemInfo = JSON.parseObject(s, ScreenItemInfo.class);

            Object bizParam = binding.getVariable("bizParam");
            if (Objects.nonNull(bizParam)) {
                addBizCodeInfo(jsonObject, (JSONObject) bizParam);
            }

            //处理满意度调研逻辑
            processSurvey(jsonObject, screenItemInfo, bizParam, streamChatId);

            updateGuessAsk(streamChatId, jsonObject,screenRecordId);

            processRobotSceneFlag(jsonObject, commonChatMessage, screenItemInfo);
            logger.info("Robot4ShowEndUpdateMessageVega -> run | jsonObject:{}", jsonObject.toJSONString());
        } catch (Throwable throwable) {
            logger.error("Robot4ShowEndUpdateMessageVega -> run | error", throwable);
        }
        return jsonObject;
    }

    private void processRobotSceneFlag(JSONObject jsonObject, CommonChatMessage commonChatMessage, ScreenItemInfo screenItemInfo) {
        final String customJsonData = commonChatMessage.getBody().getChatinfo().getCustomJsonData();
        if (StringUtil.isBlank(customJsonData)) {
            return;
        }
        final JSONObject jsonObject1 = JSON.parseObject(customJsonData);
        if (!jsonObject1.containsKey("robotSceneFlag")) {
            return;
        }
        //非心理，返回心理退出的标记
        if (!Objects.equals(screenItemInfo.getRobotSceneFlag(), ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode())) {
            jsonObject.put("robotSceneFlag", "moodTreeHoldExit");
        }
    }

    private void processSurvey(JSONObject jsonObject, ScreenItemInfo screenItemInfo, Object bizParam, String streamChatId) {
        //判定流程ID是否发送调查
        if (!screenItemInfo.getScreenDetailsExt().containsKey("sendSurvey")) {
            return;
        }

        try {
            boolean modelResponseError = false;
            if (Objects.nonNull(bizParam)) {
                JSONObject bizParamJson = (JSONObject) bizParam;
                if (bizParamJson.containsKey("isError") && bizParamJson.getBoolean("isError")) {
                    modelResponseError = true;
                }
            }

            //判断用户轮次是否满足，发送标
            if (isSendSurvey(screenItemInfo, streamChatId, modelResponseError)) {
                jsonObject.put("attachmentType", "survey");
                //设置该用户已经发送过问卷，3天内不再发送
                jimRedisService.setEx(RobotRedisKeyUtil.getHasSendSatisfySurveyUserRedisKey(screenItemInfo), "1", 3 * 60 * 24, TimeUnit.MINUTES);
                jimRedisService.del(RobotRedisKeyUtil.getUserDialogRoundCountRedisKey(screenItemInfo));
            }
        } catch (Throwable throwable) {
            logger.error("Robot4ShowEndUpdateMessageVega -> processSurvey | throwable", throwable);
        }
    }

    private boolean isSendSurvey(ScreenItemInfo screenItemInfo, String streamChatId, boolean modelResponseError) {

        //如果用户当前流程id已经填过问卷，则30天内不推出
        if (jimRedisService.exsits(RobotRedisKeyUtil.getHasFillSatisfySurveyUserRedisKey(screenItemInfo.getScreenItemId().toString(), screenItemInfo.getPin()))) {
            logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}该用户已答过问卷，30天内不再发送", screenItemInfo.getPin());
            return false;
        }

        //如果用户已经推出过满意度卡片，3天内不再重复推送
        if (jimRedisService.exsits(RobotRedisKeyUtil.getHasSendSatisfySurveyUserRedisKey(screenItemInfo))) {
            logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}该用户已发送过问卷，3天内不再发送", screenItemInfo.getPin());
            return false;
        }

        final String countRedisKey = RobotRedisKeyUtil.getUserDialogRoundCountRedisKey(screenItemInfo);
        final String counterStr = jimRedisService.get(countRedisKey);
        logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}当前轮次：{}", screenItemInfo.getPin(), counterStr);
        if (StringUtil.isBlank(counterStr)) {
            return false;
        }

        //如果大模型回复错误，不推出
        if (modelResponseError) {
            logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}当前大模型回复错误，不推送", screenItemInfo.getPin());
            jimRedisService.decrBy(countRedisKey, 1);
            return false;
        }

        //如果该轮对话出现卡片消息，则不推出
        if (jimRedisService.exsits(RobotRedisKeyUtil.getCurrentDialogHasCardMessage(streamChatId))) {
            logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}当前消息有卡片消息，不推送", screenItemInfo.getPin());
            return false;
        }

        //如果当前消息有补充信息卡片，不推出
        String addInfoRedisKey = "additional_information_" + streamChatId;
        if (jimRedisService.exsits(addInfoRedisKey)) {
            logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}当前消息补充信息卡片，不推送", screenItemInfo.getPin());
            return false;
        }

        if (Objects.equals(screenItemInfo.getRobotSceneFlag(), ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode())) {
            logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}当前是心理树洞流程片，不推送", screenItemInfo.getPin());
            return false;
        }

        //查询最近30分钟用户对话记录
        final Integer userMessageCount = getUserLastMsg(screenItemInfo, System.currentTimeMillis() - 60 * 30 * 1000);

        final int value = Integer.parseInt(counterStr);

        //如果满足推送轮次，且用户当前是小贴士、辟谣刚进来第一句话，则不推送
        if (value >= 10 && userMessageCount == 1) {
            logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}当前消息满足轮次，但是是辟谣、小贴士页后的第一句话，不推送", screenItemInfo.getPin());
            return false;
        }

        //判断用户轮次是否满足
        if (value >= 10) {
            logger.info("Robot4ShowEndUpdateMessageVega -> isSendSurvey | pin:{}当前消息满足轮次推送满意度评价", screenItemInfo.getPin());
            return true;
        }
        return false;
    }


    private Integer getUserLastMsg(ScreenItemInfo itemInfo, Long startTime) {
        try {
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(itemInfo.getPin());
            queryMsgParam.setSid(itemInfo.getSid());
            queryMsgParam.setStartTime(startTime);
            queryMsgParam.setEndTime(System.currentTimeMillis());
            logger.info("Robot4ShowEndUpdateMessageVega->getUserLastMsg queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                final List<ChatMessage> collect = chatMessages.stream().filter(msg -> msg.getFrom().getPin().equals(itemInfo.getPin())).collect(Collectors.toList());
                logger.info("Robot4ShowEndUpdateMessageVega->getUserLastMsg | user msg size:{}", collect.size());
                return collect.size();
            }
        } catch (Exception e) {
            logger.error("Robot4ShowEndUpdateMessageVega#run getUserLastMsg error", e);
        }
        return 0;
    }


    private void addBizCodeInfo(JSONObject jsonObject, JSONObject bizParam) {
        logger.info("Robot4ShowEndUpdateMessageVega -> run | bizParam:{}", JsonUtil.toJSONString(bizParam));
        //拍照识别业务，回复失败，添加重新上传按钮
        if (ChatbotBizCodeEnum.PICTURE_QUESTION.getCode().equals(bizParam.getString("bizCode")) && Objects.nonNull(bizParam.getInteger("round")) && bizParam.getInteger("round") == 1) {
            if (bizParam.containsKey("isError") && bizParam.getBoolean("isError")) {
                List<Map> btnList = new ArrayList<>();
                Map reuploadBtn = new HashMap();
                reuploadBtn.put("businessId", "button-10013");
                reuploadBtn.put("text", "重新上传");
                reuploadBtn.put("type", "event");
                btnList.add(reuploadBtn);
                jsonObject.put("btnList", btnList);
            }
        }
    }

    private void updateGuessAsk(String streamChatId, JSONObject jsonObject,Long screenRecordId) {

        //更新营养师跳转入口
        try {
            String hasEnterKey = "robot4_enter_sku_detail_" + streamChatId;
            if (jimRedisService.exsits(hasEnterKey)) {
                final String str = jimRedisService.get(hasEnterKey);
                logger.info("Robot4ShowEndUpdateMessageVega.hasEnterKey | str:{}", str);
                if (StringUtil.isNotBlank(str)) {
                    final JSONObject jsonObject1 = JSON.parseObject(str);
                    jsonObject.put("jumpEnter", jsonObject1);
                    logger.info("Robot4ShowEndUpdateMessageVega.hasEnterKey | 已更新hasEnterKey:{}", jsonObject1.toJSONString());
                }
            }
        } catch (Throwable throwable) {
            logger.error("Robot4ShowEndUpdateMessageVega -> hasEnterKey | throwable", throwable);
        }

        //说明书引用和推荐文章，只取一条，并且说明书优先
        // 2025-03-03 增加了帮你挑   优先级：帮你挑》 说明书 >   > 内容
        try {
            List<Map> quotaList = new ArrayList<>();

            // 增加帮你挑
            String  redisKey = "robot4_llm_return_qa_drug_names_" + streamChatId;

            final String drugNameStr = jimRedisService.get(redisKey);
            logger.info("Robot4ShowEndUpdateMessageVega.redisKey ={},drugNameStr={}",redisKey,drugNameStr);
            if (StringUtil.isNotBlank(drugNameStr)) {
                List<String>  drugNames = JsonUtil.parseArray(drugNameStr,String.class);
                String drugName = drugNames.get(0);
                String  screenRecordShowKey = "robot4_help_choose_show_in_screenRecordId_" +screenRecordId+"_"+drugName ;
                boolean showInScreenRecordId = jimRedisService.exsits(screenRecordShowKey);
                logger.info("Robot4ShowEndUpdateMessageVega screenRecordShowKey={},showInScreenRecordId={}",screenRecordShowKey,showInScreenRecordId);
                if (!showInScreenRecordId){
                    String cacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_DRUG_HELP_CHOOSE_CACHE,drugName);
                    String cacheValue= jimRedisService.get(cacheKey);
                    logger.info("Robot4ShowEndUpdateMessageVega cacheKey={},cacheValue={}",cacheKey,cacheValue);
                    String helpChooseCardShowIntentKey = "robot4_llm_help_choose_intent_key_" + streamChatId;
                    boolean existed = jimRedisService.exsits(helpChooseCardShowIntentKey);
                    logger.info("Robot4ShowEndUpdateMessageVega helpChooseCardShowIntentKey={},existed={}",helpChooseCardShowIntentKey,existed);
                    if (existed && StringUtil.isNotBlank(cacheValue)){
                        Map<String,String>  drugNameConfigMap = JsonUtil.parseObject(cacheValue,Map.class);
                        Map<String, Object> contentMap = new HashMap<>();
                        contentMap.put("labelName","推荐内容" );
                        contentMap.put("title", drugName+"·挑选指南");
                        contentMap.put("url", drugNameConfigMap.get("jumpUrl"));
                        quotaList.add(contentMap);
                        jimRedisService.setEx(screenRecordShowKey,"1",1,TimeUnit.DAYS);
                        logger.info("Robot4ShowEndUpdateMessageVega.quotaList==>{}",JsonUtil.toJSONString(quotaList));
                    }
                }
            }


            String cardQuoteRedisKey = "card_quote_" + streamChatId;
            if (jimRedisService.exsits(cardQuoteRedisKey)) {
                final String str = jimRedisService.get(cardQuoteRedisKey);
                logger.info("Robot4ShowEndUpdateMessageVega.hasCardQuoteRedisKey | cardQuoteStr:{}", str);
                if (StringUtil.isNotBlank(str)) {
                    List<Map> mapList = JSON.parseArray(str, Map.class);
                    for (Map map : mapList) {
                        map.put("labelName", "参考来源");
                    }
                    quotaList.addAll(mapList);
                    logger.info("Robot4ShowEndUpdateMessageVega.hasCardQuoteRedisKey | 已更新guessTraceAsk:{}", jsonObject.toJSONString());
                }
            }




            // 内容
            String cardHasContentRedisKey = "card_content_" + streamChatId;
            if (jimRedisService.exsits(cardHasContentRedisKey)) {
                final String str = jimRedisService.get(cardHasContentRedisKey);
                logger.info("Robot4ShowEndUpdateMessageVega.cardHasContentRedisKey | card_content_:{}", str);
                if (StringUtil.isNotBlank(str)) {
                    final List<Map> contentList = JSON.parseArray(str, Map.class);
                    for (Map map : contentList) {
                        Map<String, Object> contentMap = new HashMap<>();
                        contentMap.put("labelName", "推荐文章");
                        contentMap.put("title", map.get("desc"));
                        contentMap.put("url", map.get("jumpUrl"));
                        quotaList.add(contentMap);
                    }
                    logger.info("Robot4ShowEndUpdateMessageVega.cardHasContentRedisKey | 已更新guessTraceAsk:{}", jsonObject.toJSONString());
                }
            }
            if (CollectionUtil.isNotEmpty(quotaList)) {
                jsonObject.put("cardQuote", quotaList.subList(0, 1));
            }
        } catch (Throwable throwable) {
            logger.error("Robot4ShowEndUpdateMessageVega -> hasCardQuoteRedisKey | throwable", throwable);
        }

        try {
            String addInfoRedisKey = "additional_information_" + streamChatId;
            if (jimRedisService.exsits(addInfoRedisKey)) {
                jsonObject.put("attachmentType", "addInformation");
                logger.info("Robot4ShowEndUpdateMessageVega.addInfoRedisKey | 已更新补充信息卡片:{}", jsonObject.toJSONString());
                return;
            }
        } catch (Throwable throwable) {
            logger.error("Robot4ShowEndUpdateMessageVega -> addInfoRedisKey | throwable", throwable);
        }

        try {
            String guessRedisKey = "guess_trace_ask_" + streamChatId;
            if (jimRedisService.exsits(guessRedisKey)) {
                final String str = jimRedisService.get(guessRedisKey);
                logger.info("Robot4ShowEndUpdateMessageVega.hasGuessAskRedisKey | str:{}", str);
                if (StringUtil.isNotBlank(str)) {
                    final List<Object> strings = JSON.parseArray(str, Object.class);
                    jsonObject.put("guessTraceAsk", strings);
                    logger.info("Robot4ShowEndUpdateMessageVega.hasGuessAskRedisKey | 已更新guessTraceAsk:{}", jsonObject.toJSONString());
                }
            }
        } catch (Throwable throwable) {
            logger.error("Robot4ShowEndUpdateMessageVega -> hasGuessAskRedisKey | throwable", throwable);
        }
    }
}
