package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.scale.export.dto.AnswerScaleFactorDTO;
import com.jd.health.scale.export.dto.AnswerSheetDTO;
import com.jd.health.scale.export.param.AnswerSheetParam;
import com.jd.health.scale.export.param.TenantParam;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 心理数字人量表消息监听
 * @date 2024/10/29 21:42
 */
public class PsychologyRobotScaleAnswerVega extends SingletonScript {

    @Autowired
    private ScaleExportServiceRpc scaleExportServiceRpc;

    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private JimRedisService jimRedisService;

    private static final Map<Long, List<String>> SCALE_URL_MAP = new HashMap<>();

    static {
        SCALE_URL_MAP.put(96550368894976L, Arrays.asList("https://laputa.jd.com/fun-assessment/mbti/cover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/mbti/mbtiresult?answerSheetId=%s&ReturnUrl=-1&closeWebview=1&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(96550383565824L, Arrays.asList("https://laputa.jd.com/fun-assessment/emotion/emotionCover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/emotion/emotionResult?answerSheetId=%s&ReturnUrl=-1&closeWebview=1&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(96550389857280L, Arrays.asList("https://laputa.jd.com/fun-assessment/underwater/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/underwater/result?answerSheetId=%s&ReturnUrl=-1&closeWebview=1&hy_entry=AIpsych"));


        SCALE_URL_MAP.put(97833910320128L, Arrays.asList("https://laputa.jd.com/fun-assessment/emotion/emotionCover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/emotion/emotionResult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97834813151232L, Arrays.asList("https://laputa.jd.com/fun-assessment/mbti/cover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/mbti/mbtiresult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97834001031168L, Arrays.asList("https://laputa.jd.com/fun-assessment/underwater/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/underwater/result?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97836297953280L, Arrays.asList("https://laputa.jd.com/xlszrqxttjd/pages/index/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/emotionChest12v/pages/result/index?answerSheetId=%s&hy_entry=AIpsych"));

        SCALE_URL_MAP.put(97467222768640L, Arrays.asList("https://laputa.jd.com/xlszrqxcp/pages/index/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/emotionChest12v/pages/result/index?answerSheetId=%s&hy_entry=AIpsych"));

    }

    @Override
    public Object run(Binding binding) {
        logger.info("PsychologyRobotScaleAnswerVega1 -> run | binding:{}", JSON.toJSONString(binding));
        Map map = new HashMap();
        map.put("success", true);
        JSONObject jsonObject = (JSONObject) binding.getVariable("jsonObject");
        //监听答卷完成消息
        if (!jsonObject.containsKey("answerStatus")) {
            return map;
        }
        if (!Objects.equals(2, jsonObject.getInteger("answerStatus"))) {
            return map;
        }

        final String userPin = jsonObject.getString("userSourceId");
        if (StringUtil.isBlank(userPin)) {
            return map;
        }

        final Long scaleId = jsonObject.getLong("scaleId");

        final ScreenRecordPageParam screenRecordPageParam = new ScreenRecordPageParam();
        screenRecordPageParam.setScreenItemIds(Collections.singletonList(162L));
        screenRecordPageParam.setUserPin(userPin);
        screenRecordPageParam.setIndex(1);
        screenRecordPageParam.setPageSize(1);

        final Pagination<ScreenRecordDTO> listScreenRecord = screenToolExportRpc.pageListScreenRecord(screenRecordPageParam);

        if (CollectionUtil.isEmpty(listScreenRecord.getData())) {
            return map;
        }
        final ScreenRecordDTO screenRecordDTO = listScreenRecord.getData().get(0);
        final String extInfo = screenRecordDTO.getExtInfo();
        final JSONObject jsonObject1 = JSONObject.parseObject(extInfo);
        if (!jsonObject1.containsKey("scaleIds")) {
            return map;
        }

        final List<Long> scaleIds = JSON.parseArray(JSON.toJSONString(jsonObject1.get("scaleIds")), Long.class);
        if (!scaleIds.contains(scaleId)) {
            return map;
        }
        logger.info("PsychologyRobotScaleAnswerVega -> run | userPin:{},scaleId:{}", userPin, scaleId);

        final String screenItemInfoCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(screenRecordDTO.getUserPin(), screenRecordDTO.getScreenRecordId().toString());

        final String string = jimRedisService.get(screenItemInfoCacheKey);
        if (StringUtil.isBlank(string)) {
            return map;
        }
        final ScreenItemInfo screenItemInfo = JSON.parseObject(string, ScreenItemInfo.class);

        // 根据检测id+answerSheetId 进行防重
        Long screenRecordId = screenItemInfo.getScreenRecordId();
        Long answerSheetId = jsonObject.getLong("answerSheetId");
        String  havePushedKey = "ai_psy_scale_answer_result_pushed_key:"+screenRecordId+":"+ answerSheetId;
        String  pushed = jimRedisService.get(havePushedKey);
        if (StringUtil.isNotBlank(pushed)){
            logger.info("PsychologyRobotScaleAnswerVega -> run 已经推送过了 | userPin:{},scaleId:{}", userPin, scaleId);
            return map;
        }

        //查询测评结果
        final AnswerSheetDTO answerSheetDTO = getAnswerSheetDTO(jsonObject);
        if (Objects.isNull(answerSheetDTO)) {
            return map;
        }

        //推送测评结果-咚咚消息
        buildAndSendScaleTestResultCard(answerSheetDTO, screenItemInfo);

        String msgContent = "我们推荐您尝试一下专业的心理健康评估服务。";
        String prompt = "用户在%s测试中结果为%s，接下来会向用户推荐“心理健康评估服务”，请根据用户的测试结果给出一句承上启下的话术。";

        if (CollectionUtil.isNotEmpty(answerSheetDTO.getAnswerScaleFactorDTOS())) {
            try {
                final ShanHeLlmCompletionsRequest completionsRequest = getShanHeLlmCompletionsRequest(answerSheetDTO, prompt);
                ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = null;
                try {
                    shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
                    if (Objects.isNull(shanHeLlmCompletionsDto) || CollectionUtil.isEmpty(shanHeLlmCompletionsDto.getChoices())) {
                        logger.info("PsychologyRobotScaleAnswerVega run no result keyword:{}", completionsRequest.getQuery());
                    }
                    msgContent = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                } catch (Throwable throwable) {
                    logger.error("PsychologyRobotScaleAnswerVega run invoke llm timeout");
                    msgContent = "感谢您完成心理测评，这只是您心理健康旅程的第一步。接下来推荐您专家解读服务，为您的身心健康提供更全面的分析。";
                }
            } catch (Exception e) {
                logger.error("PsychologyRobotScaleAnswerVega run exception", e);
            }
        }

        //推送心理评估服务卡片
        buildAndSendPsychologyLinkCard(msgContent, screenItemInfo);
        jimRedisService.setEx(havePushedKey,"ok",1, TimeUnit.DAYS);
        return map;
    }

    private AnswerSheetDTO getAnswerSheetDTO(JSONObject jsonObject) {
        final AnswerSheetParam answerSheetParam = new AnswerSheetParam();
        answerSheetParam.setAnswerSheetId(jsonObject.getLong("answerSheetId"));
        answerSheetParam.setIsQueryAnswerScale(1);

        TenantParam tenantParam = new TenantParam();
        tenantParam.setTenantUnid("83865626d76b4225a3fb71450377af19");
        tenantParam.setAppUnid(FrontConstant.SCALE_APP_UNID);
        return scaleExportServiceRpc.queryAnswerSheet(answerSheetParam, tenantParam);
    }

    private void buildAndSendScaleTestResultCard(AnswerSheetDTO answerSheetDTO, ScreenItemInfo screenItemInfo) {

        if (CollectionUtil.isEmpty(answerSheetDTO.getAnswerScaleFactorDTOS())) {
            return;
        }

        final AnswerScaleFactorDTO answerScaleFactorDTO = answerSheetDTO.getAnswerScaleFactorDTOS().get(0);

        JSONObject templateData = new JSONObject();

        JSONObject head = new JSONObject();
        head.put("title", answerSheetDTO.getScaleInfoDTO().getScaleName());
        head.put("leftIcon", "https://img13.360buyimg.com/imagetools/jfs/t1/60703/25/25168/2173/65f8100bF0c874c3d/700c8a82f0698c72.png");

        JSONObject content = new JSONObject();
        content.put("title", answerScaleFactorDTO.getFactorDesc());
        content.put("desc", answerScaleFactorDTO.getFactorItemAttrDesc());
        content.put("detail", answerScaleFactorDTO.getFactorItemAttrDetail());


        JSONObject foot = new JSONObject();
        foot.put("buttonName", "查看详情");
        foot.put("jumpUrl", getScaleResultUrl(answerSheetDTO.getAnswerSheetId(), answerSheetDTO.getScaleId()));

        templateData.put("head", head);
        templateData.put("content", content);
        templateData.put("detail", foot);


        JSONObject template = new JSONObject();
        template.put("msgType", "template2");
        template.put("nativeId", "00010232");
        template.put("templateData", templateData);
        template.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));
        DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(template);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
    }


    private String getScaleResultUrl(Long answerSheetId, Long scaleId) {
        String url;
        if (SCALE_URL_MAP.containsKey(scaleId)) {
            url = String.format(SCALE_URL_MAP.get(scaleId).get(1), answerSheetId);
        } else {
            String u = "https://scale.healthjd.com/ScaleResult?sheetId=%s&scaleId=%s&application=1&sceneType=1&ReturnUrl=-1&closeWebview=1&hy_entry=AIpsych";
            url = String.format(u, answerSheetId, scaleId);
        }
        return url;
    }

    private void buildAndSendPsychologyLinkCard(String msgContent, ScreenItemInfo screenItemInfo) {
        JSONObject psyAccessCard = new JSONObject();
        psyAccessCard.put("msgContent", msgContent);
        psyAccessCard.put("doctorImg", "https://img10.360buyimg.com/imagetools/jfs/t1/217499/7/44428/4812/672c2c06Fa16f972a/de7fea7482e28008.png");
        psyAccessCard.put("cardTitle", "心理健康评估");
        psyAccessCard.put("cardDesc", "24小时在线，专业心理咨询师");
        psyAccessCard.put("cardUrl", "https://laputa.jd.com/psyCounselingMainPage/psyCounselingMain/psyCounselingMainDetail?pageFrom=AIxinli&hy_entry=AIpsych&_psyTarget=_blank");

        JSONObject template = new JSONObject();
        template.put("msgType", "template2");
        template.put("nativeId", "00010230");
        template.put("templateData", psyAccessCard);
        template.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));
        DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(template);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
    }

    @NotNull
    private static ShanHeLlmCompletionsRequest getShanHeLlmCompletionsRequest(AnswerSheetDTO answerSheetDTO, String prompt) {
        final AnswerScaleFactorDTO answerScaleFactorDTO = answerSheetDTO.getAnswerScaleFactorDTOS().get(0);
        final String format = String.format(prompt, answerSheetDTO.getScaleInfoDTO().getScaleName(), answerScaleFactorDTO.getFactorItemAttrDetail());

        //调用山河id
        ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
        completionsRequest.setAppId(300L);
        completionsRequest.setAppToken("1C298906AC33C2C094C1D1D47D12254A");
        completionsRequest.setQuery(format);
        completionsRequest.setTimeout(8000);
        return completionsRequest;
    }

}
