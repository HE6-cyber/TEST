package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpDiscountDiagFeeDTO;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpPlatformDiagFeeDTO;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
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
 * 查询极速虚拟医生的抵扣价
 *
 * 配置：
 * {
 *     "queryParamMappingList": [
 *         {
 *             "sceneType": "fullJob",
 *             "extraType": "fullJob"
 *         },
 *         {
 *             "sceneType": "fastImage",
 *             "extraType": "fastImage"
 *         }
 *     ]
 * }
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryFastDiagDiscountPriceScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryFastDiagDiscountPriceScript.class);
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
//        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Map<String,Object> result = Maps.newConcurrentMap();
        DoctorDiagDTO doctorDiag61 = context.findContextVal("virtualDoctorType61",DoctorDiagDTO.class);
        DoctorDiagDTO doctorDiag11 = context.findContextVal("virtualDoctorType11",DoctorDiagDTO.class);
        Map<String, DoctorSKUDTO> skuMap61 = context.findContextVal("virtualSkuMap61",Map.class);
        Map<String, DoctorSKUDTO> skuMap11 = context.findContextVal("virtualSkuMap11",Map.class);
        Map<String, FrontNethpPlatformDiagFeeDTO> virtualDoctorExtraPriceMap = context.findContextVal("fastDiagExtraPriceMap",Map.class);
        Map<String, String> algorithmExperimentMap = context.findContextVal("algorithmExperimentMap",Map.class);
        logger.info("SubmitOrderCardQueryFastDiagDiscountPriceScript-->virtualDoctorExtraPriceMap:{}",JsonUtil.toJSONString(virtualDoctorExtraPriceMap));
        try{
//            if(Objects.isNull(paramVal.getSkuId())){
//                return null;
//            }
            if(MapUtils.isEmpty(virtualDoctorExtraPriceMap)){
                return null;
            }
            List<JSONObject> queryParamMappingList = Lists.newArrayList();
            JSONObject p1 = new JSONObject();
            p1.put("sceneType","fullJob");
            p1.put("extraType","fullJob");
            JSONObject p2 = new JSONObject();
            p2.put("sceneType","fastImage");
            p2.put("extraType","fastImage");
            queryParamMappingList.add(p1);
            queryParamMappingList.add(p2);
            UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);
            String userIdentity;
            if(Objects.nonNull(userBeneficialDTO)){
                userIdentity = "plus";
            } else {
                userIdentity = "user";
            }
            // 查询算法价格
            Map<String,Object> individualPricePriceBody = Maps.newHashMap();
            Map<String,Object> userInf = Maps.newHashMap();
            userInf.put("userPin",context.getUserPin());
            userInf.put("userIdentify",userIdentity);
            individualPricePriceBody.put("userInf",userInf);
//            Map<String,Object> patientInf = Maps.newHashMap();
//            patientInf.put("patientId",String.valueOf(patientBaseInfoDTO.getPatientId()));
//            patientInf.put("gender",patientBaseInfoDTO.getSex());
//            patientInf.put("age", AgeUtil.getAge(DateUtil.parseDate(patientBaseInfoDTO.getBirthday(), "yyyy-MM-dd")));
//            patientInf.put("diseaseDesc",paramVal.getDiseaseDesc());
//            patientInf.put("secondDepartmentId",String.valueOf(paramVal.getDepartmentCode()));
//            individualPricePriceBody.put("patientInf",patientInf);
            List<Map<String,Object>> scenesInf = Lists.newArrayList();
            for(JSONObject queryParam : queryParamMappingList){
                Map<String,Object> scenesParam = Maps.newHashMap();
                scenesParam.put("sceneType",queryParam.getString("sceneType"));
                String extraType = queryParam.getString("extraType");
                FrontNethpPlatformDiagFeeDTO frontNethpPlatformDiagFeeDTO = virtualDoctorExtraPriceMap.get(extraType);
                if(Objects.isNull(frontNethpPlatformDiagFeeDTO)){
                    continue;
                }
                scenesParam.put("platFee",frontNethpPlatformDiagFeeDTO.getPrice());
                List<Map<String,Object>> docsInf = Lists.newArrayList();
                Map<String,Object> doc = Maps.newHashMap();
                if(Objects.equals(queryParam.getString("sceneType"),"fastImage")){
                    // 组装医生数据
                    DoctorSKUDTO doctorSKUDTO = skuMap11.get("1_3_basic");
                    doc.put("docId",String.valueOf(doctorDiag11.getDoctorId()));
                    doc.put("docPrice",doctorSKUDTO.getOriginPrice());
                    doc.put("skuId",String.valueOf(doctorSKUDTO.getSkuId()));
                    doc.put("pageFlag","pre_diag_submit_order_card");
                }else{
                    DoctorSKUDTO doctorSKUDTO = skuMap61.get("1_10_basic");
                    doc.put("docId",String.valueOf(doctorDiag61.getDoctorId()));
                    doc.put("docPrice",doctorSKUDTO.getOriginPrice());
                    doc.put("skuId",String.valueOf(doctorSKUDTO.getSkuId()));
                    doc.put("pageFlag","pre_diag_submit_order_card");
                }
                doc.put("platFee",frontNethpPlatformDiagFeeDTO.getPrice());
                docsInf.add(doc);
                scenesParam.put("docsInf",docsInf);
                scenesInf.add(scenesParam);
            }
            individualPricePriceBody.put("scenesInf",scenesInf);
            Map<String,Object> param = Maps.newHashMap();
            param.put("scene","individualPrice");
            param.put("chainName",algorithmExperimentMap.get("platformDiscountChainName"));
            param.put("body",individualPricePriceBody);
            JSONObject individualPricePriceResult = algorithmServiceRpc.inferByJsonStringT(JsonUtil.toJSONString(param));
            if(MapUtils.isEmpty(individualPricePriceResult)){
                logger.info("SubmitOrderCardQueryFastDiagDiscountPriceScript--individualPricePriceResult is null，未查询出极速问诊算法的优惠价对象");
                return null;
            }
            List<JSONObject> scenesResult = individualPricePriceResult.getObject("scenesResult",new TypeReference<List<JSONObject>>(){});
            if(CollectionUtil.isEmpty(scenesResult)){
                return null;
            }
            // 组装最终数据
            Map<String, FrontNethpDiscountDiagFeeDTO> disPrice = Maps.newHashMap();
            Map<String, String> disPriceUuidMap = Maps.newHashMap();
            for(JSONObject res : scenesResult){
                FrontNethpDiscountDiagFeeDTO discount = new FrontNethpDiscountDiagFeeDTO();
                discount.setSceneType(res.getString("sceneType"));
                List<JSONObject> docsResult = res.getObject("docsResult",new TypeReference<List<JSONObject>>(){});
                if(CollectionUtil.isEmpty(docsResult)){
                    continue;
                }
                BigDecimal finalResult = docsResult.get(0).getBigDecimal("finalResult");
                if(Objects.isNull(finalResult)){
                    continue;
                }
                discount.setPrice(finalResult);
                disPrice.put(discount.getSceneType(),discount);
                disPriceUuidMap.put(discount.getSceneType(),docsResult.get(0).getString("uniqueId"));
            }
            if(MapUtils.isEmpty(disPrice)){
                return null;
            }
            result.put("fastDiagDiscountPriceMap",disPrice);
            result.put("fastDiagDiscountPriceUuidMap",disPriceUuidMap);
            return result;
        }catch (Exception e){
           logger.error("SubmitOrderCardQueryFastDiagDiscountPriceScript-->error",e);
        }
        return result;
    }
}
