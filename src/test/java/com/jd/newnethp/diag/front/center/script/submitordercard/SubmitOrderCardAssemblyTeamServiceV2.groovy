package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam
import org.springframework.beans.factory.annotation.Autowired

/**
 * 专家团队提单卡内容输出
 * zhangkai317
 */
class SubmitOrderCardAssemblyTeamServiceV2 extends SingletonScript {

    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png"

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;

    @Override
    Object run(Binding binding) {
        DoctorDiagDTO doctorDiag = binding.getVariable("doctorDiag") as DoctorDiagDTO
        DoctorSKUDTO doctorSku = binding.getVariable("doctorSku") as DoctorSKUDTO
//        SubmitOrderCardInfo cardConfigInfo = binding.getVariable("cardConfigInfo") as SubmitOrderCardInfo
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam
//        SubmitOrderCardContext submitOrderCardContext = binding.getVariable("submitOrderCardContext") as SubmitOrderCardContext
        logger.info("SubmitOrderCardAssemblyTeamServiceV2-run")

        DoctorServiceCard showSkuInfoDTO = new DoctorServiceCard()
        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setSupportCoupon(true)
        showSkuInfoDTO.setDoctorHeadPic(doctorDiag.getDoctorHeadPic())
        showSkuInfoDTO.setTitle("一对一图文问诊")

        Map<String, String> extendData = Maps.newHashMap()

        extendData.put("detailLinkText", "详细服务说明")
        extendData.put("submitOrderFeeFloatWindow","show");
        showSkuInfoDTO.setExtendsInfo(extendData)
        Map<String, Object> sub1 = Maps.newHashMap()
        sub1.put("icon", SUBTITLE_ICON)
        Map<String, Object> sub2 = Maps.newHashMap()
        sub2.put("icon", SUBTITLE_ICON)
        List<Map<String, Object>> subTitle = Lists.newArrayList(sub1, sub2)
        showSkuInfoDTO.setSubtitleList(subTitle)
        showSkuInfoDTO.setPrice(doctorSku.getOriginPrice())
        ProfessionInfoDTO professionInfoDTO = getDoctorProfessionInfo(doctorDiag)
        String serviceStr = doctorSku.getServiceTypeId() + "_" + doctorSku.getBusinessType() + "_" + doctorSku.getSceneCode()

        showSkuInfoDTO.setSkuId(doctorSku.getSkuId())
        if (!Objects.equals(serviceStr, "1_13_familyDoctorTeam")) {
            showSkuInfoDTO.setScene(14)
            showSkuInfoDTO.setTitle("专家团队")
            if (Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(), professionInfoDTO.getProfessionType())) {
                sub1.put("text", "医生接诊后，您可在48小时内不限次提问")
                sub2.put("text", "请提交详细的病情信息和检查资料")
                extendData.put("detailLinkUrl", "https://cont.jd.com/content/12079739?source=proxy")
            } else {
                showSkuInfoDTO.setTitle("图文咨询")
                sub1.put("text", "48小时内不限次沟通")
                sub2.put("text", "请详细描述您遇到的问题或困扰")
                extendData.put("detailLinkUrl", "https://cont.jd.com/content/12080017?source=proxy")
            }
        }

        // 处理到手价
        dealFinalPrice(submitOrdersCardParam, doctorDiag, showSkuInfoDTO, extendData);
        return showSkuInfoDTO
    }

    private ProfessionInfoDTO getDoctorProfessionInfo(DoctorDiagDTO doctorDiag) {
        // 获取医生的职业信息
        List<ProfessionInfoDTO> professionInfoList = doctorDiag.getProfessionInfoList()
        ProfessionInfoDTO professionInfoDTO = null
        if (CollectionUtil.isNotEmpty(professionInfoList)) {
            professionInfoDTO = professionInfoList.get(0)
        }
        if (Objects.isNull(professionInfoDTO)) {
            professionInfoDTO = new ProfessionInfoDTO()
            professionInfoDTO.setProfessionType(1)
            professionInfoDTO.setProfessionName("医生")
        }
        return professionInfoDTO
    }

    private void dealFinalPrice(SubmitOrderCardParam submitOrdersCardParam, DoctorDiagDTO doctorDiag, DoctorServiceCard showSkuInfoDTO, Map<String, String> extendData) {
        PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(submitOrdersCardParam.getUserPin())
        if(StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
            extendData.put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
        }
        if (!Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) && !Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
            return;
        }
        // 调用到手价接口
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(submitOrdersCardParam.getChannel());
        jdhFinalPriceParam.setUserPin(submitOrdersCardParam.getUserPin());
        jdhFinalPriceParam.setTenantId(doctorDiag.getTenantId());
        jdhFinalPriceParam.setCalculateType("order");
        JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam();
        jdhFinalPriceSkuParam.setSkuId(String.valueOf(showSkuInfoDTO.getSkuId()));
        jdhFinalPriceSkuParam.setBusinessScene(showSkuInfoDTO.getScene());
        // 团队没有平台立减和加费，chainName不给值
//        if (Objects.equals("JD8888", doctorDiag.getTenantId())) {
//            jdhFinalPriceSkuParam.setPlatformDiscountChainName("predictBatch_00");
//        }
        jdhFinalPriceParam.setSkuParamList(Lists.newArrayList(jdhFinalPriceSkuParam));
        logger.info("调用到手价接口,SubmitOrderCardAssemblyTeamService.dealFinalPrice.134");
        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
        JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(showSkuInfoDTO.getSkuId()));
        showSkuInfoDTO.setPrice(feeDetailDTO.getFinalPrice());
        showSkuInfoDTO.setCanUseCouponList(feeDetailDTO.getCanUseCouponList());
        showSkuInfoDTO.setCanNotUseCouponList(feeDetailDTO.getCanNotUseCouponList());
        extendData.put("finalPriceFlag", "jdhFinalPrice");
        showSkuInfoDTO.setCouponDiscountPrice(feeDetailDTO.getTotalDiscount());
    }

    /**
     * plus v2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin) {
        //开始灰度
        PageABTestDTO dto = new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin == null ? GrayscaleConstants.DEFAULT_NULL_PIN : userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        logger.info("SubmitOrderCardAssemblyTeamService.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }
}
