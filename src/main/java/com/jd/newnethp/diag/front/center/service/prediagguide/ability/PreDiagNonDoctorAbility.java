package com.jd.newnethp.diag.front.center.service.prediagguide.ability;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 非医能力配置
 * @Author zhangqi1011
 * @Date 2023/2/10 15:30
 * @PackageName:com.jd.newnethp.diag.front.center.service.prediagguide.ability
 * @ClassName: PreDiagNonDcotorAbility
 * @Description: TODO
 * @Version 1.0
 */
@Component
public class PreDiagNonDoctorAbility extends AbstractPreDiagGuideCodeAbilityComponent{
    @Autowired
    private DuccUtil duccUtil;

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagNonDoctorAbility.class);


    private static final String NON_DOCTOR_FREE_CLICK_SKU = "nonDoctorFreeClickSku";

    private static final String NON_DOCTOR_DONGDONG_FREE_CLICK_SKU = "nonDoctorDongDongFreeClickSku";

    /**
     * 配置
     * {
     *     "cardBusinessScene":53,
     *     "submitOrderBusinessScene":297,
     *     "isHideHistoryDiseaseDesc":true,
     *     "businessProcess":"diseaseDescSubmitOrder",
     *     "nonDoctor":1,
     *     "autoSubmitOrder":"1",
     *     "autoSubmitOrderText":"客服转接",
     *     "nonDoctorFreeClickSku":"9631061",
     *     "nonDoctorDongDongFreeClickSku":"9650555",
     *     "showRecommend":1
     * }
     *
     * 逻辑
     * 免费
     * 	submitOrderBusinessScene
     * 	businessProcess
     * 	showRecommend
     * 	clickAddCartSku:9650555
     * 免费 咚咚
     * 	submitOrderBusinessScene
     * 	businessProcess
     * 	showRecommend
     * 	clickAddCartSku:9631061
     * 	autoSubmitOrder
     * 	autoSubmitOrderText
     * 付费
     * 	cardBusinessScene
     * 纯咚咚
     * 	isHideHistoryDiseaseDesc
     *
     *
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteAbilityData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (adviceAssociateDTO == null) {
            return null;
        }
        JSONObject attrConfig = config.getJSONObject(PreDiagGuideConstant.ABILITY);
        // 付费
        if (Objects.equals(adviceAssociateDTO.getPayType(), 1)) {
            // 付费出卡片
            abilityMap.put(PreDiagGuideConstant.CARD_BUSINESS_SCENE, attrConfig.getInteger(PreDiagGuideConstant.CARD_BUSINESS_SCENE));
        }else{
            // 免费直接提单
            abilityMap.put(PreDiagGuideConstant.SUBMIT_ORDER_BUSINESS_SCENE, attrConfig.getInteger(PreDiagGuideConstant.SUBMIT_ORDER_BUSINESS_SCENE));
            // 主诉完成后后续动作
            abilityMap.put(PreDiagGuideConstant.BUSINESS_PROCESS,attrConfig.getString(PreDiagGuideConstant.BUSINESS_PROCESS));
            // 免费的sku埋点
            abilityMap.put(PreDiagGuideConstant.CLICK_ADD_CART_SKU,attrConfig.getString(NON_DOCTOR_FREE_CLICK_SKU));
            // 免费不展示推荐位
            abilityMap.put(PreDiagGuideConstant.SHOW_RECOMMEND,attrConfig.getInteger(PreDiagGuideConstant.SHOW_RECOMMEND));
            // 咚咚客服免费场景
            if(Objects.equals("dongDongCustomer",preDiagGuideBaseParam.findParamVal("pageFrom",String.class))){
                // 自动提单,主诉是客服转接
                abilityMap.put(PreDiagGuideConstant.AUTO_SUBMIT_ORDER,attrConfig.getString(PreDiagGuideConstant.AUTO_SUBMIT_ORDER));
                abilityMap.put(PreDiagGuideConstant.AUTO_SUBMIT_ORDER_TEXT,attrConfig.getString(PreDiagGuideConstant.AUTO_SUBMIT_ORDER_TEXT));
                //咚咚客服免费埋点sku
                abilityMap.put(PreDiagGuideConstant.CLICK_ADD_CART_SKU,attrConfig.getString(NON_DOCTOR_DONGDONG_FREE_CLICK_SKU));
            }
        }
        String defaultDiseaseDesc = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.DEFAULT_DISEASE_DESC, String.class);
        if(StringUtil.isNotBlank(defaultDiseaseDesc)){
            abilityMap.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,defaultDiseaseDesc);
        }

        if(Objects.equals("dongDongCustomer",preDiagGuideBaseParam.findParamVal("pageFrom",String.class))){
            // 咚咚场景下不出历史主诉
            abilityMap.put(PreDiagGuideConstant.IS_HIDE_HISTORY_DISEASE_DESC,attrConfig.getBoolean(PreDiagGuideConstant.IS_HIDE_HISTORY_DISEASE_DESC));
        }
        Object inquiryGuideScene = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE, Object.class);
        if(Objects.nonNull(inquiryGuideScene)){
            Boolean inquiryGuideScene55GuessSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,DuccConstant.INQUIRYGUIDESCENE55_GUESS_SWITCH,false);
            //关闭猜你想问曾经问过按钮，不出历史主诉
            if("55".equals(inquiryGuideScene.toString()) && !inquiryGuideScene55GuessSwitch){
                abilityMap.put(PreDiagGuideConstant.IS_HIDE_HISTORY_DISEASE_DESC,attrConfig.getBoolean(PreDiagGuideConstant.IS_HIDE_HISTORY_DISEASE_DESC));
            }
        }
        abilityMap.put(PreDiagGuideConstant.CONFIG_ID,preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONFIG_ID,Object.class));
        abilityMap.put(PreDiagGuideConstant.CONFIG_TYPE,preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONFIG_TYPE,Object.class));
        abilityMap.put(PreDiagGuideConstant.MATERIAL,preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.MATERIAL,String.class));
        if(Objects.nonNull(adviceAssociateDTO.getExperimentalScheme())){
            abilityMap.put("experiment",adviceAssociateDTO.getExperimentalScheme());
        }
        return abilityMap;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.ABILITY_NON_DOCTOR;
    }
}
