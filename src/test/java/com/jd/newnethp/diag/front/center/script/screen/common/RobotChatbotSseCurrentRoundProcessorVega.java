package com.jd.newnethp.diag.front.center.script.screen.common;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * RobotChatbotSseCurrnetRoundProcessorVega
 * 总结会话信息
 *
 * @author lihongdou3
 * @date 2025/6/10
 */
public class RobotChatbotSseCurrentRoundProcessorVega extends SingletonScript {

    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSseCurrentRoundProcessorVega.run:{}", JsonUtil.toJSONString(binding));
        String finalText = (String) binding.getVariable("finalText");
        boolean error = false;
        if (binding.hasVariable("isError")) {
            error = (boolean) binding.getVariable("isError");
        }

        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("chatbotSseListener");
        ChatbotStreamRequestParam requestParam = listener.getParam();
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        if (Objects.isNull(screenItemInfo)) {
            logger.info("RobotChatbotSseCurrentRoundProcessorVega.run,当前流程信息为空不进行总结");
            return true;
        }

        String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNumGlobal(screenItemInfo.getScreenRecordId() + "", screenItemInfo.getPin());
        String count = jimRedisService.get(turnNumKey);
        logger.info("RobotChatbotSseCurrentRoundProcessorVega.run,turnNumKey={},count={}", turnNumKey, count);
        if (StringUtil.isNotBlank(count) && Long.parseLong(count) > 1) {
            logger.info("RobotChatbotSseCurrentRoundProcessorVega.run,非首轮不进行总结");
            return true;
        }

        //防止因为缓存设置,获取不到最新的总结开关设置,重新查询判断
        Long screenItemId = screenItemInfo.getScreenItemId();
        String screenItemConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
        if (StringUtil.isBlank(screenItemConfig)) {
            logger.error("RobotChatbotSseCurrentRoundProcessorVega.run, ducc没有配置");
            return true;
        }
        JSONObject jsonObject = JsonUtil.parseObject(screenItemConfig, JSONObject.class);
        if (Objects.isNull(jsonObject) || !jsonObject.containsKey("isSummary") || !jsonObject.getBoolean("isSummary")) {
            logger.info("RobotChatbotSseCurrentRoundProcessorVega.run, ducc配置的screenTool_itemId_" + screenItemId + "没有isSummary或者为false");
            return true;
        }

        Long screenRecordId = screenItemInfo.getScreenRecordId();
        String pin = screenItemInfo.getPin();
        //从url获取bizCode
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), "biz");
        Long mid = listener.getParam().getMid();
        //判断类型输入
        String content = "";
        //用户输入,判断类型
        if ("text".equals(listener.getParam().getQuery().getType())) {
            content = listener.getParam().getQuery().getContent();
        }
        //165大为医生特殊场景
        if (ChatbotUrlBizEnum.INQUIRY_GUIDE_DEFAULT.getCode().equals(bizCode) && screenItemId == 165) {
            // 第一次进入，获取业务配置
            if (StringUtil.isBlank(content)) {
                content = "新咨询";
            }
            updateScreenRecord(screenRecordId, pin, content, mid, screenItemId);
            return true;
        }
        //大模型异常,取输入作为内容
        if (error) {
            updateScreenRecord(screenRecordId, pin, content, mid, screenItemId);
            return true;
        }
        String summery = getSummery(content, finalText);
        updateScreenRecord(screenRecordId, pin, summery, mid, screenItemId);
        return true;
    }

    /**
     * 获取总结
     *
     * @param content
     * @param text
     * @return
     */
    private String getSummery(String content, String text) {
        String defaultSummery = content;
        //用户qa传递给山河进行总结
        ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
        completionsRequest.setAppId(619L);
        completionsRequest.setAppToken("BD7D204ADC43870F60EDF339F25BD51B");
        completionsRequest.setQuery(content + text);
        try {
            ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
            if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
                if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                    String llmSummeryRResult = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                    if (StringUtil.isNotBlank(llmSummeryRResult)) {
                        defaultSummery = llmSummeryRResult;
                    }
                }
            }
        } catch (Exception e) {
            logger.info("RobotChatbotSseCurrentRoundProcessorVega.run.llm.error", e);
            defaultSummery = "新咨询";
        }
        defaultSummery = defaultSummery.replace("\n", "");
        return defaultSummery;
    }

    /**
     * 更新检测记录表
     *
     * @param screenRecordId
     * @param pin
     * @param mid
     */
    private void updateScreenRecord(Long screenRecordId, String pin, String summary, Long mid, Long screenItemId) {
        if (Objects.isNull(screenRecordId) || Objects.isNull(pin)) {
            logger.info("RobotChatbotSseCurrentRoundProcessorVega.updateScreenRecord.screenRecordId或者pin为空");
            return;
        }
        if (Objects.isNull(summary) && Objects.isNull(screenItemId)) {
            logger.info("RobotChatbotSseCurrentRoundProcessorVega.updateScreenRecorde,需要更新的拓展信息都为空,不处理");
            return;
        }
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordId);
        screenRecordParam.setUserPin(pin);
        screenRecordParam.setScreenItemId(screenItemId);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (Objects.nonNull(screenRecord)) {
            String extInfo = screenRecord.getExtInfo();
            JSONObject extObject = JsonUtil.parseObject(extInfo, JSONObject.class);
            if (StringUtil.isNotBlank(summary)) {
                extObject.put("summary", summary);
            }
            if (Objects.nonNull(mid)) {
                extObject.put("mid", mid);
            }
            screenRecordParam.setExtInfo(extObject.toJSONString());
            logger.info("RobotChatbotSseCurrentRoundProcessorVega.run.更新总结信息为 screenRecordParam:{}", JsonUtil.toJSONString(screenRecordParam));
            screenToolExportRpc.saveScreenRecord(screenRecordParam);
        }
    }
}
