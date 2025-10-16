package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpDiscountDiagFeeDTO;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 查询推荐的定向医生的优惠价
 *
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryDirectedDoctorAlgorithmPriceScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryDirectedDoctorAlgorithmPriceScript.class);

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
//        ComponentExecuteParam executeParam = (ComponentExecuteParam)binding.getVariable("executeParam");
        Map<String,Object> result = Maps.newConcurrentMap();
        PatientBaseInfoDTO patientBaseInfoDTO = context.findContextVal("patientInfo",PatientBaseInfoDTO.class);
//        FrontNethpPlatformDiagFeeDTO directedDoctorExtraPrice = context.findContextVal("directedDoctorExtraPrice",FrontNethpPlatformDiagFeeDTO.class);
        NethpDoctorCombinedDTO nethpDoctorCombinedDTO = context.findContextVal("recommendDoctorInfo",NethpDoctorCombinedDTO.class);
        Map<String, String> directedAlgorithmExperimentMap = context.findContextVal("directedAlgorithmExperimentMap",Map.class);
        try{
//            if(Objects.isNull(directedDoctorExtraPrice)){
//                return null;
//            }
            if(Objects.isNull(nethpDoctorCombinedDTO)){
                return null;
            }
            // 医生服务
            // 医生服务
            DoctorServiceBasicClientDTO doctorServiceBasicClientDTO = context.findContextVal("recommendDoctorService",DoctorServiceBasicClientDTO.class);

            UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);
            String userIdentity;
            if(Objects.nonNull(userBeneficialDTO)){
                userIdentity = "plus";
            } else {
                userIdentity = "user";
            }
            // 查询算法价格
            Map<String,Object> individualPricePriceBody = Maps.newHashMap();

            // 组装用户数据
            Map<String,Object> userInf = Maps.newHashMap();
            userInf.put("userPin",context.getUserPin());
            userInf.put("userIdentify",userIdentity);
            individualPricePriceBody.put("userInf",userInf);

            // 组装患者数据
            Map<String,Object> patientInf = Maps.newHashMap();
            patientInf.put("patientId",String.valueOf(patientBaseInfoDTO.getPatientId()));
            patientInf.put("gender",patientBaseInfoDTO.getSex());
            patientInf.put("age", AgeUtil.getAge(DateUtil.parseDate(patientBaseInfoDTO.getBirthday(), "yyyy-MM-dd")));
            patientInf.put("diseaseDesc",paramVal.getDiseaseDesc());
            patientInf.put("secondDepartmentId",String.valueOf(paramVal.getDepartmentCode()));
            individualPricePriceBody.put("patientInf",patientInf);

            //组装场景数据
            List<Map<String,Object>> scenesInf = Lists.newArrayList();
            Map<String,Object> scenesParam = Maps.newHashMap();
            scenesParam.put("sceneType","image");
            // 组装医生数据
            List<Map<String,Object>> docsInf = Lists.newArrayList();
            Map<String,Object> doc = Maps.newHashMap();
            doc.put("docId",String.valueOf(nethpDoctorCombinedDTO.getDocId()));
            doc.put("docPrice",doctorServiceBasicClientDTO.getOriginPrice());
            doc.put("skuId",String.valueOf(doctorServiceBasicClientDTO.getSkuId()));
            doc.put("secondDepartmentId",String.valueOf(nethpDoctorCombinedDTO.getSecondDepartId()));
//            doc.put("platFee",directedDoctorExtraPrice.getPrice());
            doc.put("pageFlag","pre_diag_submit_order_card");
            docsInf.add(doc);
            scenesParam.put("docsInf",docsInf);
            scenesInf.add(scenesParam);
            individualPricePriceBody.put("scenesInf",scenesInf);
            // 组装最终提参
            Map<String,Object> param = Maps.newHashMap();
            param.put("scene","individualPrice");
            String platformDiscountChainName = directedAlgorithmExperimentMap.get("platformDiscountChainName");

            param.put("chainName",StringUtil.isNotBlank(platformDiscountChainName) ? platformDiscountChainName : "predictBatch_0");
            param.put("body",individualPricePriceBody);
            JSONObject individualPricePriceResult = algorithmServiceRpc.inferByJsonStringT(JsonUtil.toJSONString(param));
            if(MapUtils.isEmpty(individualPricePriceResult)){
                return null;
            }
            List<JSONObject> scenesResult = individualPricePriceResult.getObject("scenesResult",new TypeReference<List<JSONObject>>(){});
            if(CollectionUtil.isEmpty(scenesResult)){
                return null;
            }
            JSONObject res = scenesResult.get(0);
            // 组装最终数据
            FrontNethpDiscountDiagFeeDTO discount = new FrontNethpDiscountDiagFeeDTO();
            discount.setSceneType(res.getString("sceneType"));
            List<JSONObject> docsResult = res.getObject("docsResult",new TypeReference<List<JSONObject>>(){});
            if(CollectionUtil.isEmpty(docsResult)){
                return null;
            }
            JSONObject docr = docsResult.get(0);
            if(MapUtils.isEmpty(docr)){
                return null;
            }
            BigDecimal finalResult = docr.getBigDecimal("finalResult");
            BigDecimal platFee = docsResult.get(0).getBigDecimal("platFee");
            if(Objects.isNull(finalResult) || Objects.isNull(platFee)){
                return null;
            }
            if(finalResult.compareTo(platFee) > 0){
                finalResult = platFee;
            }

            discount.setFeePrice(platFee);
            discount.setPrice(finalResult);
            discount.setDoctorId(nethpDoctorCombinedDTO.getDocId());
            discount.setUniqueId(docsResult.get(0).getString("uniqueId"));
            result.put("directedDoctorDiscountPrice",discount);
            String individualPriceId = docr.getString("individualPriceId");
            if(StringUtil.isNotBlank(individualPriceId)){
                result.put("individualPriceId",individualPriceId);
            }
            return result;
        }catch (Exception e){
           logger.error("SubmitOrderCardQueryDirectedDoctorDiscountPriceScript-->error",e);
        }
        return result;
    }
}
