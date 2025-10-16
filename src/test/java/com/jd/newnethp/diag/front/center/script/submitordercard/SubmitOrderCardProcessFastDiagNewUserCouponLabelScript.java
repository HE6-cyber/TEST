package com.jd.newnethp.diag.front.center.script.submitordercard;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 提交订单卡片-极速问诊新用户优惠券标签处理脚本
 * @author pengdeman
 */
public class SubmitOrderCardProcessFastDiagNewUserCouponLabelScript extends SingletonScript {

    private static List<String> inquiryGuideSceneList = Lists.newArrayList("", "27","101","137","102","42","105", "106", "48", "49", "50", "5", "95", "6", "97", "111", "118", "119");

    @Autowired
    private NewUserService newUserService;

    @Override
    public Object run(Binding binding) {
        if (false) {
            logger.info("SubmitOrderCardProcessFastDiagNewUserCouponLabelScript->处理极速新人券标签逻辑降级！！！");
            return null;
        }
        if (Objects.isNull(binding.getVariable("submitOrdersCardParam")) || Objects.isNull(binding.getVariable("showSkuResultDTO"))) {
            logger.error("SubmitOrderCardProcessFastDiagNewUserCouponLabelScript->参数异常！！！");
            return null;
        }
        SubmitOrderCardParam submitOrdersCardParam = (SubmitOrderCardParam) binding.getVariable("submitOrdersCardParam");
        CardResultDTO showSkuResultDTO = (CardResultDTO) binding.getVariable("showSkuResultDTO");
        String userPin = submitOrdersCardParam.getUserPin();
        String inquiryGuideScene = null;
        if (Objects.nonNull(submitOrdersCardParam.getExtendedParam()) && Objects.nonNull(submitOrdersCardParam.getExtendedParam().get("inquiryGuideScene"))) {
            inquiryGuideScene = (String) submitOrdersCardParam.getExtendedParam().get("inquiryGuideScene");
        }
        if (Objects.nonNull(inquiryGuideScene) && !inquiryGuideSceneList.contains(inquiryGuideScene)) {
            logger.info("SubmitOrderCardProcessFastDiagNewUserCouponLabelScript->当前预问诊场景不符合查询极速新人券标签条件！！！userPin={}, inquiryGuideScene={}", userPin, inquiryGuideScene);
            return null;
        }

        JSONObject bodyJson = new JSONObject();
        bodyJson.put("userPin", userPin);
        bodyJson.put("sceneCode", "QuickDiagNewUser");
        bodyJson.put("sourcePage", "preInquiry");
        Object fastDiagNewUserLabel = newUserService.getNewUserLabel(bodyJson);
        if (Objects.isNull(fastDiagNewUserLabel)) {
            logger.info("SubmitOrderCardProcessFastDiagNewUserCouponLabelScript->fastDiagNewUserLabel is null! userPin={}", userPin);
            return null;
        }
        Map<String, Object> fastDiagNewUserLabelInfo = (Map<String, Object>) fastDiagNewUserLabel;
        List<DoctorServiceCard> doctorServiceCards = showSkuResultDTO.getDoctorServiceCardList();
        for (DoctorServiceCard doctorServiceCard : doctorServiceCards) {
            if (!Objects.equals(115, doctorServiceCard.getScene()) && !Objects.equals(476, doctorServiceCard.getScene())) {
                continue;
            }
            if (Objects.nonNull(doctorServiceCard.getExtendsInfo())) {
                if (Objects.nonNull(fastDiagNewUserLabelInfo.get("labelUrl"))) {
                    doctorServiceCard.getExtendsInfo().put("fastDiagNewUserlabelUrl", fastDiagNewUserLabelInfo.get("labelUrl").toString());
                }
            } else {
                Map<String, String> extendsInfo = new HashMap<>();
                if (Objects.nonNull(fastDiagNewUserLabelInfo.get("labelUrl"))) {
                    extendsInfo.put("fastDiagNewUserlabelUrl", fastDiagNewUserLabelInfo.get("labelUrl").toString());
                }
                doctorServiceCard.setExtendsInfo(extendsInfo);
            }
        }

        return null;
    }
}
