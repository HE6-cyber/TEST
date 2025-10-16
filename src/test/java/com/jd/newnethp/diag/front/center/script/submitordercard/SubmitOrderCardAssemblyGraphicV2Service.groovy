package com.jd.newnethp.diag.front.center.script.submitordercard

import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.TypeReference
import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum
import com.jdh.nethp.doctor.base.client.dto.doctorservice.NethpPlatformDiagFeeDTO
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceFeeItemParam
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceFeeParam
import org.apache.commons.collections.MapUtils
import org.springframework.beans.factory.annotation.Autowired

/**
 * 定向图文提单卡内容输出-千人千价
 * zhangkai317
 */
@Deprecated
class SubmitOrderCardAssemblyGraphicV2Service extends SingletonScript {

    // 精神科二级科室
    private static final List<Long> PSYCHIATRY_SECOND_DEPART_ID = Lists.newArrayList(7300087L,7300088L,7300222L)

    private static final String PSYCHIATRY_SUB2_TEXT = "精神科开药需提供本人线下就诊资料"

    private static final String DOCTOR_SUB2_TEXT = "请提交详细的病情信息和检查资料"

    private static final String NON_DOCTOR_SUB2_TEXT = "请详细描述您遇到的问题或困扰"

    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png"

    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;


    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Override
    Object run(Binding binding) {
        DoctorDiagDTO doctorDiag = binding.getVariable("doctorDiag") as DoctorDiagDTO
        DoctorSKUDTO doctorSku = binding.getVariable("doctorSku") as DoctorSKUDTO
        SubmitOrderCardInfo cardConfigInfo = binding.getVariable("cardConfigInfo") as SubmitOrderCardInfo
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam
        SubmitOrderCardContext submitOrderCardContext = binding.getVariable("submitOrderCardContext") as SubmitOrderCardContext
        logger.info("SubmitOrderCardAssemblyGraphicService-run")
        DoctorServiceCard showSkuInfoDTO = new DoctorServiceCard()
        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setSupportCoupon(true)
        showSkuInfoDTO.setDoctorHeadPic(doctorDiag.getDoctorHeadPic())
        showSkuInfoDTO.setTitle("一对一图文问诊")

        Map<String,String> extendData = Maps.newHashMap()
        extendData.put("detailLinkText","详细服务说明")

        extendData.put("doctorId",String.valueOf(doctorDiag.getDoctorId()))
        showSkuInfoDTO.setExtendsInfo(extendData)

        Map<String,Object> sub1 = Maps.newHashMap()
        sub1.put("icon",SUBTITLE_ICON)
        Map<String,Object> sub2 = Maps.newHashMap()
        sub2.put("icon",SUBTITLE_ICON)
        List<Map<String,Object>> subTitle = Lists.newArrayList(sub1,sub2)
        showSkuInfoDTO.setSubtitleList(subTitle)
        showSkuInfoDTO.setSkuId(doctorSku.getSkuId())
        showSkuInfoDTO.setPrice(doctorSku.getOriginPrice())
        showSkuInfoDTO.setOriginalPrice(doctorSku.getOriginPrice())
        ProfessionInfoDTO professionInfoDTO = getDoctorProfessionInfo(doctorDiag)
        String serviceStr = doctorSku.getServiceTypeId()+"_"+doctorSku.getBusinessType()+"_"+doctorSku.getSceneCode()

        String serviceTimeStr = "30分钟"
        if(Objects.equals(doctorDiag.getJobType(),1)){
            serviceTimeStr = "48小时"
        }

        // 先看有没有义诊服务
        DoctorSkuInfoDTO activitySku = submitOrderCardContext.getContextParam().get("activity") as DoctorSkuInfoDTO
        if(Objects.nonNull(activitySku)){
            showSkuInfoDTO.setScene(65)
            showSkuInfoDTO.setActivityId(activitySku.getActivityId())
            showSkuInfoDTO.setSkuId(activitySku.getRelationSku())
            showSkuInfoDTO.setPrice(activitySku.getActivityPrice())
            Integer roundTimes = 5
            if(Objects.nonNull(activitySku.getRoundTimes())){
                roundTimes = activitySku.getRoundTimes()
            }

            if(Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(),professionInfoDTO.getProfessionType())){
                showSkuInfoDTO.setTitle("图文义诊-"+roundTimes+"轮次")
                sub1.put("text","医生接诊后，您可在48小时内追问"+roundTimes+"次")
                if(PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())){
                    sub2.put("text",PSYCHIATRY_SUB2_TEXT)
                }else{
                    sub2.put("text",DOCTOR_SUB2_TEXT)
                }
            }else{
                showSkuInfoDTO.setTitle("图文咨询")
                sub1.put("text","您可在48小时内追问"+roundTimes+"次")
                sub2.put("text",NON_DOCTOR_SUB2_TEXT)
            }
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12080015?source=proxy")
            return showSkuInfoDTO
        }

        // 获取医生的职业信息-先看非医
        if(!Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(),professionInfoDTO.getProfessionType()) &&
                Objects.equals(serviceStr,"1_0_basic")){
            showSkuInfoDTO.setScene(318)
            showSkuInfoDTO.setTitle("图文咨询")
            sub1.put("text",serviceTimeStr+"内不限次沟通")
            sub2.put("text",NON_DOCTOR_SUB2_TEXT)
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12080014?source=proxy")
            return showSkuInfoDTO
        }
        Boolean qianRen = false
        // 剩下的就全按照是医生的情况出场景值,但是文案要区分科室,职业等
        if(Objects.equals(serviceStr,"1_0_examineMinutely")){
            showSkuInfoDTO.setScene(128)
            showSkuInfoDTO.setTitle("便捷复诊-3次追问")
            sub1.put("text","医生接诊后，您可在48小时内追问3次")
            if(PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())){
                sub2.put("text",PSYCHIATRY_SUB2_TEXT)
            }else{
                sub2.put("text","医生会根据您的病情变化给出相应建议")
            }
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12079738?source=proxy")
        }else if(Objects.equals(serviceStr,"1_0_sessionRound")){
            showSkuInfoDTO.setScene(127)
            if(Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(),professionInfoDTO.getProfessionType())){
                showSkuInfoDTO.setTitle("图文问诊-5次追问")
                sub1.put("text","医生接诊后，您可在48小时内追问5次")
                if(PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())){
                    sub2.put("text",PSYCHIATRY_SUB2_TEXT)
                }else{
                    sub2.put("text",DOCTOR_SUB2_TEXT)
                }
            }else{
                showSkuInfoDTO.setTitle("图文咨询-5次追问")
                sub1.put("text",professionInfoDTO.getProfessionName()+"接单后，您可在48小时内追问5次")
                sub2.put("text",NON_DOCTOR_SUB2_TEXT)
            }
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12079737?source=proxy")
            qianRen = true
        }else if(Objects.equals(serviceStr,"1_0_basic")){
            showSkuInfoDTO.setScene(67)
            showSkuInfoDTO.setTitle("图文问诊")
            sub1.put("text","医生接诊后，您可在"+serviceTimeStr+"内不限次提问")
            if(PSYCHIATRY_SECOND_DEPART_ID.contains(doctorDiag.getSecondDepartId())){
                sub2.put("text",PSYCHIATRY_SUB2_TEXT)
            }else{
                sub2.put("text",DOCTOR_SUB2_TEXT)
            }
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12079736?source=proxy")
            qianRen = true
        }else {
            return null
        }
        if(qianRen){
            showSkuInfoDTO.setFeeType("platformFee")
            showSkuInfoDTO.setExtraType("image")
            showSkuInfoDTO.setSceneType("image")
            extendData.put("submitOrderFeeFloatWindow","show")
            extendData.put("discountLabelImg","https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png")
            // 先查询plus
            UserBeneficialDTO beneficial = submitOrderCardContext.getPlusUserBeneficial()
            String userIdentity
            if(Objects.nonNull(beneficial)){
                userIdentity = "user"
            } else {
                userIdentity = "plus"
            }
            // 查询定义的平台价
            NethpPlatformDiagFeeDTO nethpPlatformDiagFeeDTO = getNethpPlatformDiagFeeDTO(doctorDiag.getDoctorId(),userIdentity,showSkuInfoDTO.getSkuId())
            // 查询平台优惠价
            if(Objects.nonNull(nethpPlatformDiagFeeDTO)){
                BigDecimal discountPrice = getDiscountPrice(submitOrderCardContext.getUserPin(),userIdentity,nethpPlatformDiagFeeDTO,doctorSku)
                if(Objects.nonNull(discountPrice)){
                    showSkuInfoDTO.setExtraPrice(nethpPlatformDiagFeeDTO.getPrice())
                    showSkuInfoDTO.setDiscountPrice(discountPrice)
                    BigDecimal price = showSkuInfoDTO.getPrice().add(nethpPlatformDiagFeeDTO.getPrice()).subtract(discountPrice);
                    if(price.compareTo(BigDecimal.ZERO) < 0){
                        showSkuInfoDTO.setPrice(BigDecimal.ZERO);
                    }else{
                        showSkuInfoDTO.setPrice(price);
                    }
                }
            }

        }
        return showSkuInfoDTO
    }

    private BigDecimal getDiscountPrice(String userPin,String userIdentity,NethpPlatformDiagFeeDTO nethpPlatformDiagFeeDTO,DoctorSKUDTO doctorSku){
        // 查询算法价格
        Map<String,Object> individualPricePriceBody = Maps.newHashMap()
        Map<String,Object> userInf = Maps.newHashMap()
        userInf.put("userPin",userPin)
        userInf.put("userIdentify",userIdentity)
        individualPricePriceBody.put("userInf",userInf)

        //组装场景数据
        List<Map<String,Object>> scenesInf = Lists.newArrayList()
        Map<String,Object> scenesParam = Maps.newHashMap()
        scenesParam.put("sceneType","image")
        // 组装医生数据
        List<Map<String,Object>> docsInf = Lists.newArrayList()
        Map<String,Object> doc = Maps.newHashMap()
        doc.put("docId",String.valueOf(nethpPlatformDiagFeeDTO.getDoctorId()))
        doc.put("docPrice",doctorSku.getOriginPrice())
        doc.put("skuId",String.valueOf(doctorSku.getSkuId()))
        doc.put("platFee",nethpPlatformDiagFeeDTO.getPrice())
        docsInf.add(doc)
        scenesParam.put("docsInf",docsInf)
        scenesInf.add(scenesParam)
        individualPricePriceBody.put("scenesInf",scenesInf)
        // 组装最终提参
        Map<String,Object> param = Maps.newHashMap()
        param.put("scene","individualPrice")
        param.put("chainName","predictBatch")
        param.put("body",individualPricePriceBody)
        JSONObject individualPricePriceResult = algorithmServiceRpc.inferByJsonStringT(JsonUtil.toJSONString(param))
        if(MapUtils.isEmpty(individualPricePriceResult)){
            return null
        }
        List<JSONObject> scenesResult = individualPricePriceResult.getObject("scenesResult",new TypeReference<List<JSONObject>>(){})
        if(CollectionUtil.isEmpty(scenesResult)){
            return null
        }
        JSONObject res = scenesResult.get(0)
        // 组装最终数据
        List<JSONObject> docsResult = res.getObject("docsResult",new TypeReference<List<JSONObject>>(){})
        if(CollectionUtil.isEmpty(docsResult)){
            return null
        }
        BigDecimal finalResult = docsResult.get(0).getBigDecimal("finalResult")
        return finalResult
    }

    /**
     * 查询平台价
     * @param doctorId
     * @param userIdentity
     * @return
     */
    private NethpPlatformDiagFeeDTO getNethpPlatformDiagFeeDTO(Long doctorId,String userIdentity,Long skuId){
        DoctorServiceFeeParam doctorServiceFeeParam = new DoctorServiceFeeParam()
        List<DoctorServiceFeeItemParam> itemParams = Lists.newArrayList()
        DoctorServiceFeeItemParam item = new DoctorServiceFeeItemParam()
        item.setDoctorId(doctorId)
        item.setFeeType("platformFee")
        item.setExtraType("image")
        item.setUserIdentity(userIdentity)
        item.setSkuId(skuId)
        itemParams.add(item)
        doctorServiceFeeParam.setDoctorServiceFeeItemParams(itemParams)
        try{
            List<NethpPlatformDiagFeeDTO> nethpPlatformDiagFeeDTOS = doctorInfoSearchExportClientServiceRpc.queryDoctorDiagFeeInfo(doctorServiceFeeParam);
            if(CollectionUtil.isEmpty(nethpPlatformDiagFeeDTOS)){
                return null
            }
            return nethpPlatformDiagFeeDTOS.get(0)
        }catch (Exception e){
            logger.info("SubmitOrderCardAssemblyGraphicV2Service->getNethpPlatformDiagFeeDTO->error",e)
        }
        return null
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
