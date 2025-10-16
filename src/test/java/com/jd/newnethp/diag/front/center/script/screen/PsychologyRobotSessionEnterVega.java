package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.ScaleInfoParam;
import com.jd.health.scale.export.param.TenantParam;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;

import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @author lijinzhao6
 * @description: 心理对话机器人会话进入脚本
 * @date 2024/7/24
 */
public class PsychologyRobotSessionEnterVega extends SingletonScript {

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private ScaleExportServiceRpc scaleExportServiceRpc;

    private static final Map<Long, List<String>> SCALE_URL_MAP = new HashMap<>();

    static {
        SCALE_URL_MAP.put(96550368894976L, Arrays.asList("https://laputa.jd.com/fun-assessment/mbti/cover?scaleId=%s&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/mbti/mbtiresult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(96550383565824L, Arrays.asList("https://laputa.jd.com/fun-assessment/emotion/emotionCover?scaleId=%s&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/emotion/emotionResult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(96550389857280L, Arrays.asList("https://laputa.jd.com/fun-assessment/underwater/index?scaleId=%s&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/underwater/result?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97467222768640L, Arrays.asList("https://laputa.jd.com/xlszrqxcp/pages/index/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/emotionChest12v/pages/result/index?answerSheetId=%s&hy_entry=AIpsych"));



        SCALE_URL_MAP.put(97833910320128L, Arrays.asList("https://laputa.jd.com/fun-assessment/emotion/emotionCover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/emotion/emotionResult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97834813151232L, Arrays.asList("https://laputa.jd.com/fun-assessment/mbti/cover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/mbti/mbtiresult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97834001031168L, Arrays.asList("https://laputa.jd.com/fun-assessment/underwater/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/underwater/result?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97836297953280L, Arrays.asList("https://laputa.jd.com/xlszrqxttjd/pages/index/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/emotionChest12v/pages/result/index?answerSheetId=%s&hy_entry=AIpsych"));

    }

    @Override
    public Object run(Binding binding) {
        logger.info("PsychologyRobotSessionEnterVega -> run");
        Object param = binding.getVariable("param");
        if (Objects.isNull(param)) {
            logger.error("RobotSessionEnterVega paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String url = binding.getVariable("url").toString();
        if (StringUtil.isEmpty(url)) {
            logger.info("RobotSessionEnterVega bizCode is null");
            return null;
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
        String bizCode = HttpUtil.getParamFromUrl(url, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        String scaleId = HttpUtil.getParamFromUrl(url, ScreenRecordConstant.CHATBOT_CONTENT_ID);
        ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
        if (Objects.isNull(chatbotUrlBizEnum)) {
            return null;
        }
        switch (bizCode) {
            case "psychologyScale":
                sendScaleCard(scaleId, screenItemInfo);
                break;
            default:
                break;
        }

        return null;
    }

    private void sendScaleCard(String scaleId, ScreenItemInfo screenItemInfo) {
        //推送量表卡片
        if (StringUtil.isBlank(scaleId)) {
            return;
        }

        ScaleInfoParam scaleInfoParam = new ScaleInfoParam();
        scaleInfoParam.setScaleIds(Collections.singletonList(Long.valueOf(scaleId)));
        scaleInfoParam.setWithQuesitonInfos(true);

        TenantParam tenantParam = new TenantParam();
        tenantParam.setTenantUnid("83865626d76b4225a3fb71450377af19");
        tenantParam.setAppUnid(FrontConstant.SCALE_APP_UNID);
        final List<ScaleInfoDTO> scaleInfoDTOS = scaleExportServiceRpc.queryScaleInfoList(scaleInfoParam, tenantParam);
        if (CollectionUtil.isNotEmpty(scaleInfoDTOS)) {
            final JSONObject map = buildScaleChat(screenItemInfo, scaleInfoDTOS);
            messageCenterService.sendDongDongMsg(screenItemInfo.buildTextMessage(map));
        }
    }

    private JSONObject buildScaleChat(ScreenItemInfo screenItemInfo, List<ScaleInfoDTO> scaleInfoDTOS) {

        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010228");
        resultAddChat.put("templateData", buildTemplateData10189(scaleInfoDTOS));
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));

        return resultAddChat;
    }


    private Object buildTemplateData10189(List<ScaleInfoDTO> scaleInfoDTOS) {
        Map<String, List<JSONObject>> content = new HashMap<>();

        List<JSONObject> list = new ArrayList<>();

        for (ScaleInfoDTO scaleInfoDTO : scaleInfoDTOS) {
            JSONObject js = new JSONObject();
            js.put("scaleTitle", scaleInfoDTO.getScaleName());
            js.put("scaleDesc", scaleInfoDTO.getGuide());
            js.put("coverImage", scaleInfoDTO.getCoverImage());
            js.put("clickType", "link");
            js.put("buttonName", "去测评");
            js.put("linkUrl", getScaleUrl(scaleInfoDTO.getScaleId()));
            js.put("headsImg", "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
            js.put("headsDesc", "20398人已测");
            list.add(js);
        }
        content.put("scaleList", list);
        return content;
    }

    private String getScaleUrl(Long scaleId) {
        String url;
        if (SCALE_URL_MAP.containsKey(scaleId)) {
            url = String.format(SCALE_URL_MAP.get(scaleId).get(0), scaleId);
        } else {
            String u = "https://scale.healthjd.com/Details?scaleId=%s&application=1&sceneType=1&_psyTarget=_blank&hy_entry=AIpsych";
            url = String.format(u, scaleId);
        }
        logger.info("PsychologyRobotSessionEnterVega -> getScaleUrl | scaleId:{},url:{}", scaleId, url);
        return url;
    }

}
