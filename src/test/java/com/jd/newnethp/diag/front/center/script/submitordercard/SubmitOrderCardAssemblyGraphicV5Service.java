package com.jd.newnethp.diag.front.center.script.submitordercard;


import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jdh.user.front.jsf.export.dto.price.*;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 定向图文提单卡内容输出-到手价
 *
 * @author zhangyafeng1
 * @date 2025-03-18 22:31
 */
public class SubmitOrderCardAssemblyGraphicV5Service extends SingletonScript {
    // 精神科二级科室
    private static final List<Long> PSYCHIATRY_SECOND_DEPART_ID = Lists.newArrayList(7300087L, 7300088L, 7300222L);

    private static final String PSYCHIATRY_SUB2_TEXT = "精神科开药需提供本人线下就诊资料";

    private static final String DOCTOR_SUB2_TEXT = "请提交详细的病情信息和检查资料";

    private static final String NON_DOCTOR_SUB2_TEXT = "请详细描述您遇到的问题或困扰";

    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png";
    // 到手价接口返回的数据中是活动的FeeType，对应活动类型是99、95、96
    private static final Set<String> ACTIVITY_FEE_TYPE_SET = Sets.newHashSet("videoDiagNewUser", "videoDiagNewUserCanJoin", "zhanWaiNewUserOfPlatform", "zhanWaiNewUserOfDoctor");

    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;


    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        DoctorServiceCard showSkuInfoDTO = (DoctorServiceCard) binding.getVariable("showSkuInfoDTO");
        DoctorDiagDTO doctorDiag = context.findContextVal("doctorInfo", DoctorDiagDTO.class);
        DoctorSKUDTO doctorSku = context.findContextVal("doctorInfoService", DoctorSKUDTO.class);
        Boolean isOpenInsurance = context.findContextVal("isOpenInsurance", Boolean.class);
        if (Objects.isNull(doctorDiag) || Objects.isNull(doctorSku)) {
            return null;
        }
        Boolean havaAfterOrder = context.findContextVal("havaAfterOrder",Boolean.class);
        Boolean havaBlackDoctor = context.findContextVal("havaBlackDoctor",Boolean.class);

        Boolean useOldScene = Boolean.FALSE;
        if(Objects.equals(havaAfterOrder,Boolean.TRUE) || Objects.equals(havaBlackDoctor,Boolean.TRUE)){
            useOldScene = Boolean.TRUE;
        }
        logger.info("SubmitOrderCardAssemblyGraphicV5Service-run");
        showSkuInfoDTO.setAutoSelectCoupon(true);
        showSkuInfoDTO.setSupportCoupon(true);
        showSkuInfoDTO.setDoctorHeadPic(doctorDiag.getDoctorHeadPic());
        showSkuInfoDTO.setTitle("一对一图文问诊");
        showSkuInfoDTO.setBeneficialId(null);
        showSkuInfoDTO.setRightsTotalNum(null);
        showSkuInfoDTO.setRightsResidueNum(null);
        showSkuInfoDTO.setBeneficialProvider(null);

        Map<String, String> extendData = showSkuInfoDTO.getExtendsInfo();
        if (MapUtils.isEmpty(extendData)) {
            extendData = Maps.newHashMap();
        }
        extendData.put("detailLinkText", "详细服务说明");
        extendData.put("doctorId", String.valueOf(doctorDiag.getDoctorId()));

        showSkuInfoDTO.setExtendsInfo(extendData);

        Map<String, Object> sub1 = Maps.newHashMap();
        sub1.put("icon", SUBTITLE_ICON);
        Map<String, Object> sub2 = Maps.newHashMap();
        sub2.put("icon", SUBTITLE_ICON);
        List<Map<String, Object>> subTitle = Lists.newArrayList(sub1, sub2);
        showSkuInfoDTO.setSubtitleList(subTitle);
        showSkuInfoDTO.setSkuId(doctorSku.getSkuId());
        showSkuInfoDTO.setPrice(doctorSku.getOriginPrice());
        showSkuInfoDTO.setOriginalPrice(doctorSku.getOriginPrice());
        ProfessionInfoDTO professionInfoDTO = getDoctorProfessionInfo(doctorDiag);
        String serviceStr = doctorSku.getServiceTypeId() + "_" + doctorSku.getBusinessType() + "_" + doctorSku.getSceneCode();
        String serviceTimeStr = "30分钟";
        if (Objects.equals(doctorDiag.getJobType(), 1)) {
            serviceTimeStr = "48小时";
        }
        // 千人千价实验参数，需要算千人千价的sku才赋值，否则不赋值，无职时到手价不会为该sku计算千人千价
        String platformDiscountChainName = null;

        // 先看有没有义诊服务
        DoctorSkuInfoDTO activitySku = context.findContextVal("activity", DoctorSkuInfoDTO.class);
        if (Objects.nonNull(activitySku)) {
            showSkuInfoDTO.setScene(65);
            showSkuInfoDTO.setActivityId(activitySku.getActivityId());
            showSkuInfoDTO.setSkuId(activitySku.getRelationSku());
            showSkuInfoDTO.setPrice(activitySku.getActivityPrice());
            Integer roundTimes = 5;
            if (Objects.nonNull(activitySku.getRoundTimes())) {
                roundTimes = activitySku.getRoundTimes();
            }

            if (Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(), professionInfoDTO.getProfessionType())) {
                showSkuInfoDTO.setTitle("图文义诊-" + roundTimes + "轮次");
                sub1.put("text", "医生接诊后，您可在48小时内追问" + roundTimes + "次");
                if (PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())) {
                    sub2.put("text", PSYCHIATRY_SUB2_TEXT);
                } else {
                    sub2.put("text", DOCTOR_SUB2_TEXT);
                }
            } else {
                showSkuInfoDTO.setTitle("图文咨询");
                sub1.put("text", "您可在48小时内追问" + roundTimes + "次");
                sub2.put("text", NON_DOCTOR_SUB2_TEXT);
            }
            extendData.put("detailLinkUrl", "https://cont.jd.com/content/12080015?source=proxy");
            setInsuranceContent(isOpenInsurance,extendData);
            return showSkuInfoDTO;
        }

        // 获取医生的职业信息-先看非医
        if (!Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(), professionInfoDTO.getProfessionType()) &&
                Objects.equals(serviceStr, "1_0_basic")) {
            showSkuInfoDTO.setScene(318);
            showSkuInfoDTO.setTitle("图文咨询");
            sub1.put("text", serviceTimeStr + "内不限次沟通");
            sub2.put("text", NON_DOCTOR_SUB2_TEXT);
            extendData.put("detailLinkUrl", "https://cont.jd.com/content/12080014?source=proxy");
//            return showSkuInfoDTO;
        } else {
            // 剩下的就全按照是医生的情况出场景值,但是文案要区分科室,职业等
            if (Objects.equals(serviceStr, "1_0_examineMinutely")) {
                showSkuInfoDTO.setScene(128);
                showSkuInfoDTO.setTitle("便捷复诊-3次追问");
                sub1.put("text", "医生接诊后，您可在48小时内追问3次");
                if (PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())) {
                    sub2.put("text", PSYCHIATRY_SUB2_TEXT);
                } else {
                    sub2.put("text", "医生会根据您的病情变化给出相应建议");
                }
                extendData.put("detailLinkUrl", "https://cont.jd.com/content/12079738?source=proxy");
            } else if (Objects.equals(serviceStr, "1_0_sessionRound")) {
                showSkuInfoDTO.setScene(813);
                if (useOldScene) {
                    showSkuInfoDTO.setScene(127);
                }
                if (Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(), professionInfoDTO.getProfessionType())) {
                    showSkuInfoDTO.setTitle("图文问诊-5次追问");
                    sub1.put("text", "医生接诊后，您可在48小时内追问5次");
                    if (PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())) {
                        sub2.put("text", PSYCHIATRY_SUB2_TEXT);
                    } else {
                        sub2.put("text", DOCTOR_SUB2_TEXT);
                    }
                } else {
                    showSkuInfoDTO.setTitle("图文咨询-5次追问");
                    sub1.put("text", professionInfoDTO.getProfessionName() + "接单后，您可在48小时内追问5次");
                    sub2.put("text", NON_DOCTOR_SUB2_TEXT);
                }
                setInsuranceContent(isOpenInsurance, extendData);
                extendData.put("detailLinkUrl", "https://cont.jd.com/content/12079737?source=proxy");
                // 轮次图文计算千人千价
                platformDiscountChainName = "predictBatch_00";
            } else if (Objects.equals(serviceStr, "1_0_basic")) {
                showSkuInfoDTO.setScene(812);
                if (useOldScene) {
                    showSkuInfoDTO.setScene(67);
                }
                showSkuInfoDTO.setTitle("图文问诊");
                sub1.put("text", "医生接诊后，您可在" + serviceTimeStr + "内不限次提问");
                if (PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())) {
                    sub2.put("text", PSYCHIATRY_SUB2_TEXT);
                } else {
                    sub2.put("text", DOCTOR_SUB2_TEXT);
                }
                setInsuranceContent(isOpenInsurance, extendData);
                extendData.put("detailLinkUrl", "https://cont.jd.com/content/12079736?source=proxy");
                // 普通图文计算千人千价
                platformDiscountChainName = "predictBatch_00";
            } else {
                logger.info("SubmitOrderCardAssemblyGraphicV5Service-run，serviceStr:{}", serviceStr);
                return null;
            }
        }

        SubmitOrderCardParam cardParam = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        // 调用到手价接口
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(cardParam.getChannel());
        jdhFinalPriceParam.setUserPin(context.getUserPin());
        jdhFinalPriceParam.setTenantId(doctorDiag.getTenantId());
        jdhFinalPriceParam.setCalculateType("order");
        JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam();
        jdhFinalPriceSkuParam.setSkuId(String.valueOf(showSkuInfoDTO.getSkuId()));
        jdhFinalPriceSkuParam.setBusinessScene(showSkuInfoDTO.getScene());
        if (Objects.equals("JD8888", doctorDiag.getTenantId())) {
            jdhFinalPriceSkuParam.setPlatformDiscountChainName(platformDiscountChainName);
        }
        jdhFinalPriceParam.setSkuParamList(Lists.newArrayList(jdhFinalPriceSkuParam));
        logger.info("调用到手价接口,SubmitOrderCardAssemblyGraphicV5Service.run.215");
        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
        JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(showSkuInfoDTO.getSkuId()));
        showSkuInfoDTO.setPrice(feeDetailDTO.getFinalPrice());
        showSkuInfoDTO.setCanUseCouponList(feeDetailDTO.getCanUseCouponList());
        showSkuInfoDTO.setCanNotUseCouponList(feeDetailDTO.getCanNotUseCouponList());
        extendData.put("finalPriceFlag", "jdhFinalPrice");

        showSkuInfoDTO.setCouponDiscountPrice(feeDetailDTO.getTotalDiscount());
        if (CollectionUtil.isNotEmpty(feeDetailDTO.getFeeList())) {
            for (JdhFinalPriceSkuFeeItemDTO feeItemDTO : feeDetailDTO.getFeeList()) {
                // 平台服务费
                if (Objects.equals("platformServiceFee", feeItemDTO.getFeeType())) {
                    showSkuInfoDTO.setExtraPrice(feeItemDTO.getPrice());
                    continue;
                }
                // 平台立减
                if (Objects.equals("platformDiscountFee", feeItemDTO.getFeeType())) {
                    showSkuInfoDTO.setDiscountPrice(feeItemDTO.getPrice());
                    if (showSkuInfoDTO.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0) {
                        extendData.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                        extendData.put("discountLabelDesc", "立减" + showSkuInfoDTO.getDiscountPrice());
                    }
                    continue;
                }
                if (Objects.equals("jdCoupon", feeItemDTO.getFeeType())) {
                    showSkuInfoDTO.setCouponDiscountType("coupon");
                } else if (ACTIVITY_FEE_TYPE_SET.contains(feeItemDTO.getFeeType())) {
                    showSkuInfoDTO.setCouponDiscountType("activity");
                } else if (Objects.equals("plusBeneficial", feeItemDTO.getFeeType())) {
                    showSkuInfoDTO.setCouponDiscountType("plus");
                }
            }
        }
        // 千人千价埋点
        if (MapUtils.isNotEmpty(feeDetailDTO.getExtendMap()) && feeDetailDTO.getExtendMap().containsKey("qianRenExtendData")) {
            Map<String, String> qianRenExtendData = (Map<String, String>) feeDetailDTO.getExtendMap().get("qianRenExtendData");
            extendData.put("platformDiscountChainName", jdhFinalPriceSkuParam.getPlatformDiscountChainName());
            extendData.put("uniqueId", qianRenExtendData.get("uniqueId"));
            extendData.put("individualPriceId", qianRenExtendData.get("individualPriceId"));
            extendData.put("platformDiscountFeeBurialPoint", qianRenExtendData.get("individualPriceId"));
            extendData.put("platformServiceFeeUuid", qianRenExtendData.get("individualPriceId"));
            extendData.put("platformDeductionAssetUuid", qianRenExtendData.get("individualPriceId"));
        }
        if (Objects.nonNull(platformDiscountChainName)) {
            // 走千人千价的就出新弹层
            extendData.put("submitOrderFeeFloatWindow","show");
        }

        if (showSkuInfoDTO.getPrice().compareTo(showSkuInfoDTO.getOriginalPrice()) == -1) {
            showSkuInfoDTO.setInitialPrice(showSkuInfoDTO.getOriginalPrice());
        }
        return showSkuInfoDTO;
    }

    private void setInsuranceContent(Boolean isOpenInsurance,Map<String,String> extendData){
        if(Objects.equals(isOpenInsurance,Boolean.TRUE)){
            Map<String,Object> insuranceContent = Maps.newHashMap();
            insuranceContent.put("icon","https://img13.360buyimg.com/imagetools/jfs/t1/132846/38/52492/4481/67502146F710766f5/2fac0b4cbd9940a3.png");
            insuranceContent.put("text","免费赠送·1小时内接诊·超时赔付");
            insuranceContent.put("jumpIcon","https://img14.360buyimg.com/imagetools/jfs/t1/222199/19/48453/368/673d9d6fFd9bf6792/0ac0404453ffcbdf.png");
            insuranceContent.put("jumpUrl","https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no");
            insuranceContent.put("policyTypeId","timelyShield");
            extendData.put("insuranceContent",JsonUtil.toJSONString(insuranceContent));
        }
    }


    private ProfessionInfoDTO getDoctorProfessionInfo(DoctorDiagDTO doctorDiag) {
        // 获取医生的职业信息
        List<ProfessionInfoDTO> professionInfoList = doctorDiag.getProfessionInfoList();
        ProfessionInfoDTO professionInfoDTO = null;
        if (CollectionUtil.isNotEmpty(professionInfoList)) {
            professionInfoDTO = professionInfoList.get(0);
        }
        if (Objects.isNull(professionInfoDTO)) {
            professionInfoDTO = new ProfessionInfoDTO();
            professionInfoDTO.setProfessionType(1);
            professionInfoDTO.setProfessionName("医生");
        }
        return professionInfoDTO;
    }
}
