package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemSessionCacheDto;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class TeamRobotConfigInitVega extends SingletonScript {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private JimRedisService jimRedisService;

    private final static Map<String, String> pageSlotConfigMap = new HashMap();

    static {
        pageSlotConfigMap.put("firstLayer", "CharacterAnimation");
        pageSlotConfigMap.put("latestMessageReplenish", "GuessYouMayAsk");
        pageSlotConfigMap.put("messageExtra", "MessageTool");
        pageSlotConfigMap.put("addonComposerInputBefore", "RefreshSession");
        pageSlotConfigMap.put("navBar", "SlickAvatarBanner");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("TeamRobotConfigInitVega-->inter");
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("TeamRobotConfigInitVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String pin = (String) userPin;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;
            logger.info("TeamRobotConfigInitVega dto:{}", JsonUtil.toJSONString(dto));
            logger.info("TeamRobotConfigInitVega param:{}", JsonUtil.toJSONString(info));

            Map<String, Object> objectMap = info.getScreenDetailsExt().get("screenTitle");
            if (MapUtils.isEmpty(objectMap)) {
                return null;
            }
            dto.setIntroduceCardText(buildText(pin, info, objectMap));
            dto.setIntroduceCardUrl(objectMap.get("introduceCardUrl") != null ? objectMap.get("introduceCardUrl").toString() : null);
            dto.setIntroduceFloatCardUrl(objectMap.get("introduceFloatCardUrl") != null ? objectMap.get("introduceFloatCardUrl").toString() : null);

            //设置前端需要的动态参数：当前角色pin、前端插槽等
            setPageConfig(info, dto);

        } catch (Exception e) {
            logger.error("TeamRobotConfigInitVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_TEAMROBOTCONFIGINITVEGA_ERROR, String.format("TeamRobotConfigInitVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    private String buildText(String pin, ScreenItemInfo info, Map<String, Object> objectMap) {
        if (info == null || !objectMap.containsKey("introduceCardText")) {
            return null;
        }
        String peopleNum = getScreenCount(pin, info);
        if (StringUtil.isBlank(peopleNum)) {
            return null;
        }
        String introduceCardText = objectMap.get("introduceCardText").toString();
        introduceCardText = MessageFormat.format(introduceCardText, peopleNum);
        return introduceCardText;
    }

    private String getScreenCount(String pin, ScreenItemInfo info) {
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(pin);
        param.setScreenItemIds(info.getScreenItemIds());
        Long count = screenToolExportRpc.countScreen(param);
        if (count < 1) {
            return "";
        }
        return count + "+";
    }

    private void setPageConfig(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO) {
        String cacheItemJson = jimRedisService.get(ScreenItemInfo.getScreenItemInfoCacheKey(itemInfo.getPin(), itemInfo.getScreenRecordId().toString()));
        ScreenItemInfo cacheItem = itemInfo;
        if (StringUtil.isNotEmpty(cacheItemJson)) {
            cacheItem = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
        }
        Map slotMap = new HashMap();
        slotMap.putAll(pageSlotConfigMap);

        /**
         * 判断是否已启动
         */
        String sessionCacheKey = ScreenItemInfo.getScreenItemSessionCacheKey(itemInfo.getPin(), itemInfo.getSid());
        String sessionCache = jimRedisService.get(sessionCacheKey);
        ScreenItemSessionCacheDto sessionCacheDto = new ScreenItemSessionCacheDto();
        if (StringUtil.isNotEmpty(sessionCache)) {
            sessionCacheDto = JsonUtil.parseObject(sessionCache, ScreenItemSessionCacheDto.class);
        }
        if (sessionCacheDto.getSessionStartFlag()) {
            slotMap.remove("firstLayer");
        }
        //判断如果是营养师入口或者主搜入口，移除首屏
        String bizCode = HttpUtil.getParamFromUrl(itemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        if (StringUtil.isNotEmpty(bizCode)) {
            ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
            if(Objects.nonNull(chatbotUrlBizEnum) && chatbotUrlBizEnum.getForceStartSession()) {
                slotMap.remove("firstLayer");
                slotMap.put("latestMessageReplenish", "CombinedTextAsk");
            }
        }
        baseInfoDTO.getExtInfo().put("slot", slotMap);
        if (Objects.nonNull(baseInfoDTO.getExtInfo()) && baseInfoDTO.getExtInfo().containsKey("roleInfo")) {
            JSONObject roleInfo = (JSONObject) baseInfoDTO.getExtInfo().get("roleInfo");
            roleInfo.put("currentPin", cacheItem.getChatBotPin());
        }
    }
}
