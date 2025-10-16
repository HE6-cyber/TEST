package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

public class RobotPageConfigBuild_174Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    private final static Map<String, String> pageSlotConfigMap = new HashMap();

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotPageConfigBuild_174Vega-->inter:{}", JsonUtil.toJSONString(binding));
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object urlObj = binding.getVariable("url");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("RobotPageConfigBuild_174Vega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String pin = (String) userPin;
            String url = (String) urlObj;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;
            logger.info("RobotPageConfigBuild_174Vega dto:{}", JsonUtil.toJSONString(dto));
            logger.info("RobotPageConfigBuild_174Vega param:{}", JsonUtil.toJSONString(info));

            //设置前端需要的动态参数：当前角色pin、前端插槽等
            setPageConfig(info, dto, url);

        } catch (Exception e) {
            logger.error("RobotPageConfigBuild_174Vega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ROBOTPAGECONFIGBUILDVEGA_ERROR, String.format("RobotPageConfigBuild_174Vega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }


    private void setPageConfig(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, String url) {
        String cacheItemJson = jimRedisService.get(ScreenItemInfo.getScreenItemInfoCacheKey(itemInfo.getPin(), itemInfo.getScreenRecordId().toString()));
        ScreenItemInfo cacheItem = itemInfo;
        if (StringUtil.isNotEmpty(cacheItemJson)) {
            cacheItem = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
        }
        Map slotMap = new HashMap();
        slotMap.put("latestMessageReplenish", "CombinedTextAsk");
        slotMap.put("beforeMessageLayer", "BeginScreen");

        //判断最后一条消息是否30分钟，如果在30分钟内，进入历史页面
        ChatMessage userLastMsg = getUserLastMsg(itemInfo, System.currentTimeMillis() - 60 * 30 * 1000);

        baseInfoDTO.getExtInfo().put("enterPullHistory", false);

        String bizCode = HttpUtil.getParamFromUrl(itemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
        if (Objects.nonNull(chatbotUrlBizEnum) && chatbotUrlBizEnum.getForceStartSession()) {
            baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            slotMap.remove("beforeMessageLayer");
        }

        baseInfoDTO.getExtInfo().put("isShowAIPeople", true);


        boolean isNewChat = false;
        if (cacheItem.getExtInfo().containsKey("isNewChat")) {
            isNewChat = (boolean) cacheItem.getExtInfo().get("isNewChat");
        }
        boolean isNewRecord = false;
        if (cacheItem.getExtInfo().containsKey("isNewRecord")) {
            isNewRecord = (boolean) cacheItem.getExtInfo().get("isNewRecord");
        }
        logger.info("RobotPageConfigBuild_174Vega -> setPageConfig | isNewChat:{},isNewRecord:{}", isNewChat, isNewRecord);
        if (isNewChat || isNewRecord) {
            baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", true);
        }


        ChatbotRoleEnum chatbotRoleEnum = ChatbotRoleEnum.getByChatbotPin(itemInfo.getChatBotPin());

        String isRnStr = HttpUtil.getParamFromUrl(itemInfo.getUrl(), "isRN");
        final boolean isRn = StringUtil.isNotBlank(isRnStr);

        //30min内有消息，进入历史
        if (Objects.nonNull(userLastMsg)) {
            baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", false);
            slotMap.remove("beforeMessageLayer");
        }



        JSONObject scripts = new JSONObject();
        scripts.put("headScript", "RobotKBMYFunctions_174Vega");
        scripts.put("contentScript", "RobotKBMYOpenScreenCard_174Vega");
        baseInfoDTO.getExtInfo().put("firstScreenScript", scripts);

        baseInfoDTO.getExtInfo().put("isShowAIPeople", true);
        baseInfoDTO.getExtInfo().put("ChatPageAIPeopleType", 2);

        if (Objects.nonNull(chatbotUrlBizEnum) && Objects.equals(chatbotUrlBizEnum.getCode(), ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode())) {
            slotMap.remove("beforeMessageLayer");
            baseInfoDTO.getExtInfo().remove("firstScreenScript");
        }
        baseInfoDTO.getExtInfo().put("screenFlag", 1);
        // 如果是消息过来的，有消息则不显示开屏。先兼容下，我实在不知道是什么含义
        if (ChatbotUrlBizEnum.JD_MESSAGE_LIST.getCode().equals(bizCode) && Objects.nonNull(userLastMsg)) {
            slotMap.remove("beforeMessageLayer");
//            baseInfoDTO.getExtInfo().remove("firstScreenScript");
            logger.info("RobotPageConfigBuild_174Vega setPageConfig | biz=msg且有消息，移除开屏");
        }
        //非弹窗且30min内有消息
        if (Objects.isNull(chatbotUrlBizEnum) && Objects.nonNull(userLastMsg) || Arrays.asList("HYJump").contains(bizCode)) {
            slotMap.remove("beforeMessageLayer");
//            baseInfoDTO.getExtInfo().remove("firstScreenScript");
        }

        logger.info("RobotPageConfigBuild_174Vega setPageConfig, slotMap:{}", JsonUtil.toJSONString(slotMap));
        //补充副标题数据
        baseInfoDTO.getExtInfo().put("slot", slotMap);
    }


    private ChatMessage getUserLastMsg(ScreenItemInfo itemInfo, Long startTime) {
        try {
            //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(itemInfo.getPin());
            queryMsgParam.setSid(itemInfo.getSid());
            queryMsgParam.setStartTime(startTime);
            queryMsgParam.setEndTime(System.currentTimeMillis());
            logger.info("RobotPageConfigBuild_174Vega->queryMsgDesc queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                Optional<ChatMessage> firstMsg = chatMessages.stream().filter(msg -> msg.getFrom().getPin().equals(itemInfo.getPin().toLowerCase())).findFirst();
                if (firstMsg.isPresent()) {
                    return firstMsg.get();
                }
            }
        } catch (Exception e) {
            logger.error("RobotPageConfigBuild_174Vega#run getUserLastMsg error", e);
        }
        return null;
    }
}
