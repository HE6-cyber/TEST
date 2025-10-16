//package com.jd.newnethp.diag.front.center;
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.alibaba.fastjson.TypeReference;
//import com.google.common.collect.Lists;
//import com.google.common.collect.Maps;
//import com.google.common.collect.Sets;
//import com.jd.laf.config.ConfiguratorManager;
//import com.jd.laf.config.Property;
//import com.jd.medicine.base.common.util.CollectionUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.medicine.base.common.util.StringUtil;
//import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
//import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
//import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import groovy.lang.Binding;
//import org.apache.commons.collections4.MapUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.json.JSONException;
//import org.skyscreamer.jsonassert.JSONCompare;
//import org.skyscreamer.jsonassert.JSONCompareMode;
//import org.skyscreamer.jsonassert.JSONCompareResult;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.util.*;
//
//public class FrontFassPreDiagDuccDiff extends SingletonScript {
////    @Autowired
////    private ConfiguratorManager configuratorManager;
////    @Autowired
////    private Map<String, GetCardInfoService> getCardInfoServiceMap;
//
//    @Override
//    public Object run(Binding binding) {
//        return preDiagDiffResult();
//    }
//
//    private Map<String,Object> preDiagDiffResult(){
//        List<Property> coreProperties = configuratorManager.getConfiguration(DuccResource.SUBMIT_ORDER_CARD_GROUP.resource).getProperties();
//
//        Set<String> skuGetService = Sets.newHashSet();
//        for(Property p : coreProperties){
//            JSONObject jsonObject = JsonUtil.parseObject(p.getValue().toString());
//            List<SubmitOrderCardInfo> cardListjs = jsonObject.getObject("cardList",new TypeReference<List<SubmitOrderCardInfo>>(){});
//
//            for(SubmitOrderCardInfo submitOrderCardInfo :cardListjs){
//                logger.info("FrontFassPreDiagDuccDiff-->submitOrderCardInfo1:{}",JsonUtil.toJSONString(submitOrderCardInfo));
//                if(CollectionUtil.isNotEmpty(submitOrderCardInfo.getSkuGetService())){
//                    skuGetService.addAll(submitOrderCardInfo.getSkuGetService());
//                }
//            }
//        }
//
//        List<String> no = Lists.newArrayList();
//        for(String s : skuGetService){
//            if(Objects.isNull(getCardInfoServiceMap.get(s))){
//                no.add(s);
//            }
//        }
//        Map m = Maps.newHashMap();
//        m.put("all",skuGetService);
//        m.put("no",no);
//        return m;
////        List<Property> preDiagProperties = configuratorManager.getConfiguration(DuccResource.PRE_DIAG_SYSTEM.resource).getProperties();
////        Map<String,Property> preDiagConfigMap = Maps.newHashMap();
////        for(Property p : preDiagProperties){
////            String key = p.getKey();
////            preDiagConfigMap.put(key,p);
////        }
////
////        Map<String,Object> diff = Maps.newHashMap();
////        Map<String,Object> non = Maps.newHashMap();
////        for(Property p : coreProperties){
////            String key = p.getKey();
////            if(Objects.equals(key,"pro_diag_guide_config")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(key.contains("pro_diag_guide_config_")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(Objects.equals(key,"pro_diag_guide_greeting_detail_config")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(Objects.equals(key,"pro_diag_guide_ignore_ump_config")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(Objects.equals(key,"pro_diag_guide_ai_triage_config")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(Objects.equals(key,"pre_diag_guide_defualt_follow_scene")){
////                diffString(p,preDiagConfigMap,diff,non);
////            }
////            if(key.contains("pro_diag_guide_component_")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(key.contains("pro_diag_guide_sign_")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(Objects.equals(key,"pre_diag_guide_dependencies_config")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(Objects.equals(key,"pre_diag_guide_timeout_config")){
////                diffString(p,preDiagConfigMap,diff,non);
////            }
////            if(Objects.equals(key,"pre_diag_guide_scene_demotion_config")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(key.contains("pre_diag_guide_scene_config_")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////            if(key.contains("business_component_ignore_warning_")){
////                diffJson(p,preDiagConfigMap,diff,non);
////            }
////        }
////        Map<String,Object> result = Maps.newHashMap();
////        result.put("diff",diff);
////        result.put("non",non);
////        return result;
//    }
//
//    private void diffString(Property p,
//                          Map<String,Property> preDiagConfigMap,
//                          Map<String,Object> diff,
//                          Map<String,Object> non){
//        try {
//            Property preDiagProperty = preDiagConfigMap.get(p.getKey());
//            if(Objects.isNull(preDiagProperty)){
//                non.put(p.getKey(),"缺失");
//                return;
//            }
//            if(!Objects.equals(preDiagProperty.getValue().toString(),p.getValue().toString())){
//                diff.put(p.getKey(),false);
//            }
//        } catch (Exception e) {
//            logger.info("FrontFassPreDiagDuccDiff-->diff,key:{}",p.getKey());
//            throw new RuntimeException(e);
//        }
//    }
//    private void diffJson(Property p,
//                      Map<String,Property> preDiagConfigMap,
//                      Map<String,Object> diff,
//                      Map<String,Object> non){
//        try {
//            Property preDiagProperty = preDiagConfigMap.get(p.getKey());
//            if(Objects.isNull(preDiagProperty)){
//                non.put(p.getKey(),"缺失");
//                return;
//            }
//            String message = JSONCompare.compareJSON(preDiagProperty.getValue().toString(), p.getValue().toString(), JSONCompareMode.LENIENT).getMessage();
//            if(StringUtil.isNotBlank(message)){
//                diff.put(p.getKey(),message);
//            }
//        } catch (Exception e) {
//            logger.info("FrontFassPreDiagDuccDiff-->diff,key:{}",p.getKey());
//            throw new RuntimeException(e);
//        }
//    }
//
//}
