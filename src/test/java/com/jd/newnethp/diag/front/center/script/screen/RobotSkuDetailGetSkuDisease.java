package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotOrderStatusService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 商详页面获取最新sku和最新主诉
 * @date 2024/6/26 21:24
 */
public class RobotSkuDetailGetSkuDisease extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Resource
    private RobotOrderStatusService robotOrderStatusService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotSkuDetailGetSkuDisease.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> map = new HashMap<>();
        try {
            if (!binding.hasVariable("pin")) {
                logger.error("RobotSkuDetailGetSkuDisease pin is null");
                throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
            }
            String pin = (String) binding.getVariable("pin");
            if (!binding.hasVariable("screenRecordId")) {
                logger.error("RobotSkuDetailGetSkuDisease screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String interfaceFlag = "1";
            if (binding.hasVariable("interfaceFlag")) {
                interfaceFlag = (String) binding.getVariable("interfaceFlag");
            }
            String screenRecordId = (String) binding.getVariable("screenRecordId");
            final String infoCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(pin, screenRecordId);
            final String s = jimRedisService.get(infoCacheKey);
            final ScreenItemInfo screenItemInfo = JSON.parseObject(s, ScreenItemInfo.class);

            final String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenRecordId, pin);
            final String lastSkuId = jimRedisService.get(skuRedisKey);
            String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenRecordId, pin);
            String chiefComplaint = jimRedisService.get(lastChiefComplaintKey);
            logger.info("RobotSkuDetailGetSkuDisease -> run | lastSkuId:{},chiefComplaint:{}", lastSkuId, chiefComplaint);
            String robotUuid = null;
            if (StringUtil.isNotEmpty(chiefComplaint)) {
                robotUuid = UuidUtils.getUUID();
                String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(pin, robotUuid);
                jimRedisService.setEx(redisKey, chiefComplaint, screenItemInfo.getSessionStrategyDurationSecond(), TimeUnit.SECONDS);
            }
            ChatbotRoleEnum chatbotRoleEnum = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());
            String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            String jump_url = null;
            if (chatbotRoleEnum == ChatbotRoleEnum.PHARMACIST_ROBOT) {
                //快捷按钮：skuId、主诉
                //文字链：skuId、主诉、会话记录
                jump_url = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5&hy_entry=ChatBot_Nutritionist";
                if (StringUtil.isNotEmpty(bizCode) && StringUtil.isNotEmpty(lastSkuId)) {
                    //药师场景
                    if (bizCode.equals("drugdetail") || bizCode.equals("orderdetail")) {
                        Integer channel = null;
                        if (bizCode.equals("orderdetail")) {
                            channel = 17;
                        }
                        if (bizCode.equals("drugdetail")) {
                            channel = 1;
                        }
                        jump_url = robotOrderStatusService.getDrugPreInquiryUrl(lastSkuId, channel, true);
                        if (StringUtil.isNotEmpty(jump_url)) {
                            //带入主诉和对话记录
                            jump_url += "&screenRecordId=" + screenItemInfo.getScreenRecordId();
                        }
                    }
                }
                if (StringUtil.isNotEmpty(robotUuid)) {
                    jump_url += "&robotUuid=" + robotUuid;
                }
            }
            if (chatbotRoleEnum == ChatbotRoleEnum.NUTRITIONIST_ROBOT) {
                //快捷功能医生问诊
                if ("2".equals(interfaceFlag)) {
                    jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&hy_entry=YYSXY_AskDoc&saveSession=true&sourceId=1";
                } else {
                    jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&sourceId=1&needRx=1&hy_entry=SXY_AItoManual";
                    if (StringUtil.isNotEmpty(lastSkuId)) {
                        jump_url += "&drugskuId=" + lastSkuId;
                    }
                }
                if (StringUtil.isNotEmpty(robotUuid)) {
                    jump_url += "&robotUuid=" + robotUuid;
                }
            } else if (chatbotRoleEnum == ChatbotRoleEnum.HEALTH_ROBOT || chatbotRoleEnum == ChatbotRoleEnum.PHARMACIST_ROBOT) {
                if (chatbotRoleEnum == ChatbotRoleEnum.PHARMACIST_ROBOT && Objects.equals(interfaceFlag, "3")) {
                    //泛场景兜底链接
                    jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&hy_entry=YSSXY_AskDoc";
                    //文字链兜底链接
                    if (StringUtil.isNotEmpty(bizCode)) {
                        jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=YSSXY_AskDoc&pageFrom=AiPharmacist";
                    }
                    if (StringUtil.isNotEmpty(robotUuid)) {
                        jump_url += "&robotUuid=" + robotUuid;
                    }
                } else if (chatbotRoleEnum == ChatbotRoleEnum.HEALTH_ROBOT) {
                    //泛场景兜底链接
                    jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&sourceId=1&hy_entry=QXSXY_AskDoc";
                    //文字链兜底链接
                    if (StringUtil.isNotEmpty(bizCode)) {
                        jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=QXSXY_AskDoc&pageFrom=AiInstrument";
                    }
                    //快捷按钮入口调用时，不拼接drugskuId
                    if (!"2".equals(interfaceFlag)) {
                        if (StringUtil.isNotEmpty(lastSkuId)) {
                            jump_url += "&drugskuId=" + lastSkuId;
                        }
                    }
                    if (StringUtil.isNotEmpty(robotUuid)) {
                        jump_url += "&robotUuid=" + robotUuid;
                    }
                }
            }
            if (Objects.equals(screenItemInfo.getScreenItemId(), 173L)) {
                jump_url = "https://hospital.jd.com/pethospital/inquiry/im?jdreactkey=JDReactNewPetPreconsult&jdreactapp=JDReactNewPetPreconsult&transparentenable=true&disableReuse=true&needLogin=true&hy_entry=SXY_AskPetDoc";
            }
            map.put("jump_url", jump_url);
        } catch (Throwable throwable) {
            logger.error("RobotSkuDetailGetSkuDisease -> run | throwable", throwable);
        }
        logger.info("RobotSkuDetailGetSkuDisease -> run result:{}", JsonUtil.toJSONString(map));
        return map;
    }
}
