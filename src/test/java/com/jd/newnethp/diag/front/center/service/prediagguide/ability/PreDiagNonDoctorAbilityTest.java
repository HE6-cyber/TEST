package com.jd.newnethp.diag.front.center.service.prediagguide.ability;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PreDiagNonDoctorAbilityTest{

    @InjectMocks
    private PreDiagNonDoctorAbility preDiagNonDoctorAbility;


    /**
     * 免费
     * 	submitOrderBusinessScene
     * 	businessProcess
     * 	showRecommend
     * 	clickAddCartSku
     * 免费 咚咚
     * 	submitOrderBusinessScene
     * 	businessProcess
     * 	showRecommend
     * 	clickAddCartSku
     * 	autoSubmitOrder
     * 	autoSubmitOrderText
     * 付费
     * 	cardBusinessScene
     * 纯咚咚
     * 	isHideHistoryDiseaseDesc
     */
    @Test
    public void getPreDiagExecuteAbilityData(){

        // case1 :付费
        Map<String,Object> paramParam = Maps.newHashMap();
        AdviceAssociateDTO adviceAssociateDTO = new AdviceAssociateDTO();
        adviceAssociateDTO.setPayType(1);
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        PreDiagGuideBaseParam diagGuideBaseParam = PreDiagGuideBaseParam.builder()
                .paramMap(paramParam)
                .contextParam(contextMap)
                .build();
        JSONObject config = getConfig();
        ConcurrentMap<String, Object> preDiagExecuteAbilityDataCase1 = preDiagNonDoctorAbility.getPreDiagExecuteAbilityData(diagGuideBaseParam, config);
        System.out.println("case1:-->"+JsonUtil.toJSONString(preDiagExecuteAbilityDataCase1));
        Assert.assertEquals(preDiagExecuteAbilityDataCase1.keySet().size(),1);
        Assert.assertEquals(preDiagExecuteAbilityDataCase1.get(PreDiagGuideConstant.CARD_BUSINESS_SCENE),53);

        // case2 免费
        adviceAssociateDTO.setPayType(0);
        ConcurrentMap<String, Object> preDiagExecuteAbilityDataCase2 = preDiagNonDoctorAbility.getPreDiagExecuteAbilityData(diagGuideBaseParam, config);
        System.out.println("case2:-->"+JsonUtil.toJSONString(preDiagExecuteAbilityDataCase2));
        Assert.assertEquals(preDiagExecuteAbilityDataCase2.keySet().size(),4);
        Assert.assertEquals(preDiagExecuteAbilityDataCase2.get(PreDiagGuideConstant.SHOW_RECOMMEND),1);
        Assert.assertEquals(preDiagExecuteAbilityDataCase2.get(PreDiagGuideConstant.CLICK_ADD_CART_SKU),"9631061");
        Assert.assertEquals(preDiagExecuteAbilityDataCase2.get(PreDiagGuideConstant.SUBMIT_ORDER_BUSINESS_SCENE),297);
        Assert.assertEquals(preDiagExecuteAbilityDataCase2.get(PreDiagGuideConstant.BUSINESS_PROCESS),"diseaseDescSubmitOrder");

        // case3:付费咚咚
        adviceAssociateDTO.setPayType(1);
        paramParam.put("pageFrom","dongDongCustomer");
        ConcurrentMap<String, Object> preDiagExecuteAbilityDataCase3 = preDiagNonDoctorAbility.getPreDiagExecuteAbilityData(diagGuideBaseParam, config);
        System.out.println("case3:-->"+JsonUtil.toJSONString(preDiagExecuteAbilityDataCase3));
        Assert.assertEquals(preDiagExecuteAbilityDataCase3.keySet().size(),2);
        Assert.assertEquals(preDiagExecuteAbilityDataCase3.get(PreDiagGuideConstant.CARD_BUSINESS_SCENE),53);
        Assert.assertEquals(preDiagExecuteAbilityDataCase3.get(PreDiagGuideConstant.IS_HIDE_HISTORY_DISEASE_DESC),true);

        // case4:免费咚咚
        adviceAssociateDTO.setPayType(0);
        ConcurrentMap<String, Object> preDiagExecuteAbilityDataCase4 = preDiagNonDoctorAbility.getPreDiagExecuteAbilityData(diagGuideBaseParam, config);
        System.out.println("case3:-->"+JsonUtil.toJSONString(preDiagExecuteAbilityDataCase4));
        Assert.assertEquals(preDiagExecuteAbilityDataCase4.keySet().size(),7);
        Assert.assertEquals(preDiagExecuteAbilityDataCase4.get(PreDiagGuideConstant.SUBMIT_ORDER_BUSINESS_SCENE),297);
        Assert.assertEquals(preDiagExecuteAbilityDataCase4.get(PreDiagGuideConstant.BUSINESS_PROCESS),"diseaseDescSubmitOrder");
        Assert.assertEquals(preDiagExecuteAbilityDataCase4.get(PreDiagGuideConstant.SHOW_RECOMMEND),1);
        Assert.assertEquals(preDiagExecuteAbilityDataCase4.get(PreDiagGuideConstant.CLICK_ADD_CART_SKU),"9650555");
        Assert.assertEquals(preDiagExecuteAbilityDataCase4.get(PreDiagGuideConstant.AUTO_SUBMIT_ORDER),"1");
        Assert.assertEquals(preDiagExecuteAbilityDataCase4.get(PreDiagGuideConstant.AUTO_SUBMIT_ORDER_TEXT),"客服转接");
        Assert.assertEquals(preDiagExecuteAbilityDataCase4.get(PreDiagGuideConstant.IS_HIDE_HISTORY_DISEASE_DESC),true);
    }


    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagNonDoctorAbility\",\n" +
                "      \"ability\": {\n" +
                "        \"cardBusinessScene\": 53,\n" +
                "        \"submitOrderBusinessScene\": 297,\n" +
                "        \"isHideHistoryDiseaseDesc\": true,\n" +
                "        \"businessProcess\": \"diseaseDescSubmitOrder\",\n" +
                "        \"autoSubmitOrder\": \"1\",\n" +
                "        \"autoSubmitOrderText\": \"客服转接\",\n" +
                "        \"nonDoctorFreeClickSku\": \"9631061\",\n" +
                "        \"nonDoctorDongDongFreeClickSku\": \"9650555\",\n" +
                "        \"showRecommend\": 1\n" +
                "      }\n" +
                "    }");
    }
}