package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonInstRelPropResultDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.collections.MapUtils

/**
 * @Author liliting1
 * @Date 2024/3/13
 * @Description: 权益免费卡片组装脚本
 * @Version 1.0
 */
class SubmitOrderCardAssemblyBeneficialBindSceneScript extends SingletonScript {

    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/93025/12/35094/2897/647dde8aF9e9c5c08/742ce6073e829a14.png"

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class)
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("userBeneficial", UserBeneficialDTO.class);
        logger.info("SubmitOrderCardAssemblyBeneficialBindSceneScript-run")
        try {
            Map<String, List<BusinessConfigCommonInstRelPropResultDTO>> beneficialConfig = context.findContextVal("beneficialConfig", Map.class) as Map<String, List<BusinessConfigCommonInstRelPropResultDTO>>
            List<BusinessConfigCommonInstRelPropResultDTO> businessConfigCommonInstRelPropResultDTOS = beneficialConfig.get(SubmitOrderCardConstant.ORDER_BUSINESS_SCENE)
//            List<Integer> values = businessConfigCommonInstRelPropResultDTOS.stream().map(e -> Integer.valueOf(e.getPropValue())).collect(Collectors.toList());
            Integer businessScene = Integer.valueOf(businessConfigCommonInstRelPropResultDTOS.get(0).getPropValue());
            showSkuInfoDTO.setAutoSelectCoupon(false)
            showSkuInfoDTO.setSupportCoupon(false)
            showSkuInfoDTO.setScene(businessScene);
            showSkuInfoDTO.setSceneCode("rights")
            showSkuInfoDTO.setBeneficialId(userBeneficialDTO.getBeneficialId())
            showSkuInfoDTO.setBeneficialProvider(String.valueOf(userBeneficialDTO.getBeneficialProvider()))
            Map<String, String> extendData = showSkuInfoDTO.getExtendsInfo()
            if (MapUtils.isEmpty(extendData)) {
                extendData = Maps.newHashMap()
            }
            extendData.put("detailLinkText", "详细服务说明")
            showSkuInfoDTO.setExtendsInfo(extendData)
            showSkuInfoDTO.setSkuImage("jfs/t1/151512/32/28643/14521/63ec91c9F5b97e247/6d85ce7c08eda97f.png")
            Map<String, Object> sub1 = Maps.newHashMap()
            sub1.put("icon", SUBTITLE_ICON)
            Map<String, Object> sub2 = Maps.newHashMap()
            sub2.put("icon", SUBTITLE_ICON)
            showSkuInfoDTO.setPrice(0.00)
            List<BusinessConfigCommonInstRelPropResultDTO> diagTypeListResult = beneficialConfig.get(SubmitOrderCardConstant.ORDER_DIAGTYPE)
//            List<Integer> diagTypes = diagTypeListResult.stream().map(e -> Integer.valueOf(e.getPropValue())).collect(Collectors.toList());
            Integer diagType = Integer.valueOf(diagTypeListResult.get(0).getPropValue());
            logger.info("SubmitOrderCardAssemblyBeneficialBindSceneScript->diagType:{}", diagType)
            if (Objects.equals(diagType, DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId())) {
                showSkuInfoDTO.setTitle("图文咨询")
                sub1.put("text", "30分钟图文沟通")
                sub2.put("text", "99%用户好评")
            } else if (Objects.equals(diagType, DiagTypeEnum.PHONE_FAST_DIAG.getId())) {
                showSkuInfoDTO.setTitle("三甲医生电话沟通")
                showSkuInfoDTO.setSubtitle("平均3分钟接诊·另赠15分钟图文");
                sub1.put("text", "48小时内不限次沟通")
                sub2.put("text", "请详细描述您遇到的问题或困扰")
                showSkuInfoDTO.setCardId("78")
            } else if (Objects.equals(diagType, DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId())) {
                showSkuInfoDTO.setTitle("京医速诊")
                showSkuInfoDTO.setSubtitle("京医速诊-平均3分钟接诊·另赠15分钟图文");
                sub1.put("text", "京医速诊-48小时内不限次沟通")
                sub2.put("text", "京医速诊-请详细描述您遇到的问题或困扰")
            } else if (Objects.equals(diagType, DiagTypeEnum.PHONE_FAST_DIAG.getId())) {
                showSkuInfoDTO.setTitle("极速电话")
                showSkuInfoDTO.setSubtitle("极速电话-平均3分钟接诊·另赠15分钟图文");
                sub1.put("text", "极速电话-48小时内不限次沟通")
                sub2.put("text", "极速电话-请详细描述您遇到的问题或困扰")
            }
            List<Map<String, Object>> subTitle = Lists.newArrayList(sub1, sub2)
            showSkuInfoDTO.setSubtitleList(subTitle)

            if (Objects.equals(showSkuInfoDTO.getBeneficialProvider(), "215")) {
                // 是vip会员服务，返回vip服务标
                extendData.put("beneficialFlag", "vip");
            }

            return showSkuInfoDTO
        } catch (Exception e) {
            logger.error("SubmitOrderCardAssemblyBeneficialBindSceneScript-run -> error", e);
        }
        return null;
    }

}
