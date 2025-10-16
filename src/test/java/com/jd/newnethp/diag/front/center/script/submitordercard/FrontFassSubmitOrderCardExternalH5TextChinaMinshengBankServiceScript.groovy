package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum
import org.springframework.beans.factory.annotation.Value

/**
 * 外投h5-民生银行，定向图文服务卡片
 * zhangkai317
 */
class FrontFassSubmitOrderCardExternalH5TextChinaMinshengBankServiceScript extends SingletonScript {

    // 精神科二级科室
    private static final List<Long> PSYCHIATRY_SECOND_DEPART_ID = Lists.newArrayList(7300087L,7300088L,7300222L)

    private static final String PSYCHIATRY_SUB2_TEXT = "精神科开药需提供本人线下就诊资料"

    private static final String DOCTOR_SUB2_TEXT = "请提交详细的病情信息和检查资料"

    private static final String NON_DOCTOR_SUB2_TEXT = "请详细描述您遇到的问题或困扰"

    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png"

    @Value('${spring.profiles.active}')
    private String env;


    @Override
    Object run(Binding binding) {
        DoctorDiagDTO doctorDiag = binding.getVariable("doctorDiag") as DoctorDiagDTO
        DoctorSKUDTO doctorSku = binding.getVariable("doctorSku") as DoctorSKUDTO
        SubmitOrderCardInfo cardConfigInfo = binding.getVariable("cardConfigInfo") as SubmitOrderCardInfo
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam
        SubmitOrderCardContext submitOrderCardContext = binding.getVariable("submitOrderCardContext") as SubmitOrderCardContext
        logger.info("FrontFassSubmitOrderCardExternalH5TextServiceScript-run")
        DoctorServiceCard showSkuInfoDTO = new DoctorServiceCard()
        showSkuInfoDTO.setAutoSelectCoupon(false)
        showSkuInfoDTO.setSupportCoupon(false)
        showSkuInfoDTO.setDoctorHeadPic(doctorDiag.getDoctorHeadPic())
        showSkuInfoDTO.setTitle("一对一图文问诊")

        Map<String,String> extendData = Maps.newHashMap()
        extendData.put("detailLinkText","详细服务说明")
        showSkuInfoDTO.setExtendsInfo(extendData)

        Map<String,Object> sub1 = Maps.newHashMap()
        sub1.put("icon",SUBTITLE_ICON)
        Map<String,Object> sub2 = Maps.newHashMap()
        sub2.put("icon",SUBTITLE_ICON)
        List<Map<String,Object>> subTitle = Lists.newArrayList(sub1,sub2)
        showSkuInfoDTO.setSubtitleList(subTitle)
        showSkuInfoDTO.setSkuId(doctorSku.getSkuId())
        showSkuInfoDTO.setPrice(doctorSku.getOriginPrice())
        ProfessionInfoDTO professionInfoDTO = getDoctorProfessionInfo(doctorDiag)
        String serviceStr = doctorSku.getServiceTypeId()+"_"+doctorSku.getBusinessType()+"_"+doctorSku.getSceneCode()

        String serviceTimeStr = "30分钟"
        if(Objects.equals(doctorDiag.getJobType(),1)){
            serviceTimeStr = "48小时"
        }


        // 获取医生的职业信息-先看非医
        if(!Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(),professionInfoDTO.getProfessionType()) &&
                Objects.equals(serviceStr,"1_0_basic")){
            if(FrontConstant.PRODUCTION_ENV.equals(env)) {
                showSkuInfoDTO.setScene(622)
            } else {
                showSkuInfoDTO.setScene(622)
            }
            showSkuInfoDTO.setTitle("图文咨询")
            sub1.put("text",serviceTimeStr+"内不限次沟通")
            sub2.put("text",NON_DOCTOR_SUB2_TEXT)
            extendData.put("detailLinkUrl","https://cont.healthjd.com/content/content/proxy/12079736")
            return showSkuInfoDTO
        }

        if(Objects.equals(serviceStr,"1_0_basic")){
            if(FrontConstant.PRODUCTION_ENV.equals(env)) {
                showSkuInfoDTO.setScene(622)
            } else {
                showSkuInfoDTO.setScene(622)
            }
            showSkuInfoDTO.setTitle("图文问诊")
            sub1.put("text","医生接诊后，您可在"+serviceTimeStr+"内不限次提问")
            if(PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())){
                sub2.put("text",PSYCHIATRY_SUB2_TEXT)
            }else{
                sub2.put("text",DOCTOR_SUB2_TEXT)
            }
            extendData.put("detailLinkUrl","https://cont.healthjd.com/content/content/proxy/12079736")
        }

        return showSkuInfoDTO
    }

    private ProfessionInfoDTO getDoctorProfessionInfo(DoctorDiagDTO doctorDiag){
        // 获取医生的职业信息
        List<ProfessionInfoDTO> professionInfoList = doctorDiag.getProfessionInfoList()
        ProfessionInfoDTO professionInfoDTO = null
        if(CollectionUtil.isNotEmpty(professionInfoList)){
            professionInfoDTO = professionInfoList.get(0)
        }
        if(Objects.isNull(professionInfoDTO)){
            professionInfoDTO = new ProfessionInfoDTO()
            professionInfoDTO.setProfessionType(1)
            professionInfoDTO.setProfessionName("医生")
        }
        return professionInfoDTO
    }
}
