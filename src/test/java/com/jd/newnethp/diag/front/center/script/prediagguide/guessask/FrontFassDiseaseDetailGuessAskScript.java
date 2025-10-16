package com.jd.newnethp.diag.front.center.script.prediagguide.guessask;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.recommend.RecommendService;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Author liliting1
 * @Date 2024/10/29
 * @Description:
 * @Version 1.0
 */
public class FrontFassDiseaseDetailGuessAskScript extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Resource
    private RecommendService recommendService;


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassDiseaseDetailGuessAskScript param:{}", binding.getVariables());
        Map variables = binding.getVariables();
        JSONObject param = new JSONObject(variables);
        String diseaseName = param.getString("diseaseName");
        String pin = param.getString("pin");
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setMaterial(diseaseName);
        adviceParamDTO.setConfigType(AdviceConfigEnumCollection.ConfigType.QUERY.getType());
        adviceParamDTO.setTenantId(TenantTypeEnum.JD_JD.getCode());
        adviceParamDTO.setChannel(6);
        adviceParamDTO.setRole(0);
        adviceParamDTO.setPin(pin);
        AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.singleQueryAdviceByMaterial(adviceParamDTO);
        if (adviceAssociateDTO != null){
            //1,只走复诊配置的猜你想问  2,AI提供+复诊提供
            Integer guessAskDataSource = adviceAssociateDTO.getGuessAskDataSource();
            Map map = builManGuessAskResult(adviceAssociateDTO);
            //String jumpUrl = "https://m.healthjd.com/s/preInquiryNew?pageFrom=AppSearch_Guidefloat&queryWord="+diseaseName;
            //https://m.healthjd.com/s/preInquiryNew?configId=1470705012178948&configType=4&material=%E7%B3%96%E5%B0%BF%E7%97%85&pageFrom=AppSearch_Guidefloat&queryWord=%E7%B3%96%E5%B0%BF%E7%97%85&saveSession=true
            String jumpUrl = "https://m.healthjd.com/s/preInquiryNew?configId=%s&configType=4&material=%s&pageFrom=AppSearch_Guidefloat" ;
            jumpUrl = String.format(jumpUrl,adviceAssociateDTO.getConfigId(),diseaseName);
            if (Objects.equals(1,guessAskDataSource)){
                map.put("jumpUrl",jumpUrl);
                return map;
            }else {
                String scene = "guessAsk";
                //算法猜你想问
                List<Map<String, Object>> list = recommendService.guessAskRecommend(scene, buildParamMap(param, pin));
                Map aiGuessAsk = builRecommendResult(list);
                logger.info("FrontFassGuessAskScript aiGuessAsk-aiGuessAsk:{}", JsonUtil.toJSONString(aiGuessAsk));
                if (!map.isEmpty()){
                    List<Map> materialList = (List<Map>) map.get("materialList");
                    List<Map> aiMaterialList = (List<Map>)aiGuessAsk.get("materialList");
                    aiMaterialList.addAll(materialList);
                }
                logger.info("FrontFassGuessAskScript aiGuessAsk-result:{}", JsonUtil.toJSONString(aiGuessAsk));
                aiGuessAsk.put("jumpUrl",jumpUrl);
                return aiGuessAsk;
            }
        }
        return null;
    }

    private Map builRecommendResult(List<Map<String, Object>> list) {
        List materialList = new ArrayList();
        for (Map<String, Object> map : list) {
            if (Objects.nonNull(map.get("recommendKey"))){
                Object o = map.get("recommendKey");
                JSONObject jsonObject  = JSONObject.parseObject(o.toString());
                String relativeMaterial = jsonObject.getString("corpus");
                String material = jsonObject.getString("material");
                Map materialMap = new HashMap();
                materialMap.put("relativeMaterial",relativeMaterial);
                List<String> strings = JsonUtil.parseArray(material, String.class);
                materialMap.put("material",strings);
                if (CollectionUtils.isNotEmpty(strings)){
                    materialMap.put("guessAskText", StringUtil.replace(relativeMaterial,"{#word#}",strings.get(0)));
                }else {
                    materialMap.put("guessAskText", relativeMaterial);
                }
                materialList.add(materialMap);
                //map.putAll(materialMap);
            }
        }
        Map resultMap = new HashMap();
        resultMap.put("materialList",materialList);
        return  resultMap;
    }

    private Map builManGuessAskResult(AdviceAssociateDTO adviceAssociateDTO) {
        if (adviceAssociateDTO != null) {
            List materialLists = new ArrayList();
            List<AdviceMaterialDTO> materialList = adviceAssociateDTO.getMaterialList();
            for (AdviceMaterialDTO adviceMaterialDTO : materialList) {
                Map materialMap = new HashMap();
                String relativeMaterial = adviceMaterialDTO.getRelativeMaterial();
                materialMap.put("relativeMaterial",relativeMaterial);
                materialMap.put("material", Lists.newArrayList(adviceAssociateDTO.getMaterial()));
                materialMap.put("guessAskText", StringUtil.replace(relativeMaterial,"{#word#}",adviceAssociateDTO.getMaterial()));
                materialLists.add(materialMap);
            }
            Map resultMap = new HashMap();
            resultMap.put("materialList",materialLists);
            return  resultMap;
        }
        return  null;
    }

    private Map<String,Object> buildParamMap(JSONObject jsonObject,String pin){
        String drugSkuId = jsonObject.getString("drugSkuId");
        String material = jsonObject.getString("diseaseName");

        Map map = new HashMap();
        map.put("pin",pin);
        map.put("recommendCount",20);
        map.put("useScene","guessAsk");
        map.put("scrollNum",2);
        if (Objects.nonNull(drugSkuId)){
            map.put("skuId",drugSkuId);
        }
        if (Objects.isNull(material) && Objects.isNull(drugSkuId)) {
            map.put("query","askDoc10003");
        }else {
            map.put("query",material);
            if (Objects.nonNull(drugSkuId)){
                map.put("sceneSource","drugSkuId");
            }else if (Objects.nonNull(material)){
                map.put("sceneSource","query");
            }else {
                map.put("sceneSource","other");
            }
        }
        map.put("firstCatalogId",jsonObject.get("firstCatalogId"));
        map.put("professionId",jsonObject.get("professionId"));

        return map;
    }
}
