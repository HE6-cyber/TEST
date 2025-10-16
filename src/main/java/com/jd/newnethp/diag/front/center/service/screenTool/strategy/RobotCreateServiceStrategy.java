package com.jd.newnethp.diag.front.center.service.screenTool.strategy;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: 机器人创建服务策略
 * @date 2024/5/22 10:40
 */

public interface RobotCreateServiceStrategy {

    Logger log =LoggerFactory.getLogger(RobotCreateServiceStrategy.class);
    /**
     * 创建服务
     *
     * @param screenItemInfo
     */
    void createService(ScreenItemInfo screenItemInfo);


    default void handlerChatCodeRenewal(ScreenItemInfo screenItemInfo){
        try {
            if (Objects.isNull(screenItemInfo)) {
                log.info("RobotCreateServiceStrategy.handlerChatCodeRenewal.dto 为空");
                return;
            }
            String extInfo = screenItemInfo.getRecordExtInfo();
            if (StringUtil.isBlank(extInfo)) {
                log.info("RobotCreateServiceStrategy.handlerChatCodeRenewal.dto.extInfo 为空");
                return;
            }
            Map<String, Object> extInfoMap = JsonUtil.parseObject(extInfo, Map.class);
            Integer chatCodeDuration = (Integer) extInfoMap.get("chatCodeDuration");
            Long chatCodeTime = (Long) extInfoMap.get("chatCodeTime");
            String chatCodeSessionId = (String) extInfoMap.get("chatCodeSessionId");
            if (StringUtil.isBlank(chatCodeSessionId) || Objects.isNull(chatCodeDuration) || Objects.isNull(chatCodeTime)) {
                log.info("RobotCreateServiceStrategy.handlerChatCodeRenewal.dto.续期失败 必须参数为空");
                return;
            }
            Map infoExtInfo = screenItemInfo.getExtInfo();
            if (MapUtils.isNotEmpty(infoExtInfo)){
                boolean isNewRecord = (boolean) infoExtInfo.getOrDefault("isNewRecord", true);
                if (isNewRecord) {
                    log.info("RobotCreateServiceStrategy.handlerChatCodeRenewal.dto.新检测Id 不处理续期");
                    return;
                }
            }

            // 计算当前时间，提前两天判断是不是过期
            Long currentTime = System.currentTimeMillis();
            // 将 chatCodeDuration 转换为毫秒
            Long chatCodeDurationMillis = chatCodeDuration * 60 * 1000L;
            // 检查是否需要续期
            boolean needsRenewal = (currentTime - chatCodeTime) > chatCodeDurationMillis - (2 * 24 * 60 * 60 * 1000L);
            log.info("RobotCreateServiceStrategy.handlerChatCodeRenewal needsRenewal={}", needsRenewal);
            //距离有效期1小时内，创建新的
            boolean needsCreate = (currentTime - chatCodeTime) > chatCodeDurationMillis - (60 * 60 * 1000L);
            log.info("RobotCreateServiceStrategy.handlerChatCodeRenewal needsCreate={}", needsCreate);
            if (needsRenewal || needsCreate) {
                Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get("createJDHChatFass");
                if (MapUtils.isNotEmpty(objectMap)) {
                    FassExecuteService vegaService = SpringContextHolder.getBean(FassExecuteService.class);
                    Map<String, Object> faasParam = Maps.newHashMap();
                    faasParam.put("param", screenItemInfo);
                    faasParam.put("userPin", screenItemInfo.getPin());
                    faasParam.put("sid", screenItemInfo.getSid());
                    faasParam.put("isNewTopic", false);
                    if(!needsCreate) {
                        faasParam.put("chatCodeSessionId", chatCodeSessionId);
                    }
                    Map object = vegaService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
                    if (CollectionUtil.isEmpty(object)) {
                        return;
                    }
                    ScreenRecordParam screenRecordParam = new ScreenRecordParam();
                    screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
                    screenRecordParam.setUserPin(screenItemInfo.getPin());
                    screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
                    JSONObject jsonObject = JSON.parseObject(extInfo);
                    if (object.containsKey("chatCode")) {
                        jsonObject.putAll(object);
                    }
                    ScreenToolExportRpc screenToolExportRpc = SpringContextHolder.getBean(ScreenToolExportRpc.class);
                    screenRecordParam.setExtInfo(jsonObject.toJSONString());
                    screenToolExportRpc.saveScreenRecord(screenRecordParam);
                    screenItemInfo.setRecordExtInfo(screenRecordParam.getExtInfo());
                    log.info("RobotCreateServiceStrategy.handlerChatCodeRenewal 续期成功 newObject={}", JsonUtil.toJSONString(object));
                }
            }
        }catch (Throwable ex){
            log.error("RobotCreateServiceStrategy.handlerChatCodeRenewal ex",ex);
        }

    }

    /**
     * 通过试金石，分桶流程编排
     * @param screenItemInfo
     * @return:true--新流程编排
     */
    default boolean aiFlowShuntle(ScreenItemInfo screenItemInfo){
        try {
            DuccUtil  duccUtil = SpringContextHolder.getBean(DuccUtil.class);
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_item_new_flow_gray_config");
            if (StringUtil.isBlank(config)){
                 log.info("RobotCreateServiceStrategy.aiFlowShuntle config为空");
                 return false;
            }
            Map<String, Map<String,String>> configMap = JsonUtil.parseObject(config, Map.class);
            String screenItemIdStr = String.valueOf(screenItemInfo.getScreenItemId());
            Map<String, String> shuntMap = configMap.get(screenItemIdStr);
            if (MapUtil.isEmpty(shuntMap)){
                log.info("RobotCreateServiceStrategy.aiFlowShuntle itemId={}暂不支持新流程编排",screenItemIdStr);
                return false;
            }
            String open = shuntMap.getOrDefault("open", "false");
            if (Objects.equals(open, "false")){
                return false;
            }
            String abTestName = shuntMap.get("abTestName");

            GrayscaleService grayscaleService = SpringContextHolder.getBean(GrayscaleService.class);
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPageName(abTestName);
            pageABTestDTO.setPin(screenItemInfo.getPin());
            PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);
            if(digitalHumanFlag.getRunning() && "new".equals(digitalHumanFlag.getLabel())){
                return true;
            }
            return false;
        }catch (Throwable ex){
            log.error("RobotCreateServiceStrategy.aiFlowShuntle ex",ex);
            return false;
        }
    }
}
