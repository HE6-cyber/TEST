package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;

import java.util.List;
import java.util.Objects;

/**
 * 导购引导语
 * @author zhangkai317
 * @date 2024年04月28日15
 */
public class PreDiagShoppingGuideGreetingProcess_Script extends SingletonScript {

    /**
     * plus免费
     */
    public static final String PLUS_FREE = "plusFree";

    /**
     * 非plus 收费
     */
    public static final String NON_PLUS_CHARGES = "nonPlusCharges";

    @Override
    public Object run(Binding binding) {

        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        Boolean isPlus = preDiagGuideContext.findContextVal(PreDiagGuideConstant.IS_PLUS, Boolean.class);

        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (adviceAssociateDTO == null) {
            return null;
        }

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        String text = null;
        try{
            List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
            if (CollectionUtil.isNotEmpty(cardList)){
                AdviceCardDTO adviceCardDTO = cardList.stream().filter(e -> Objects.equals(e.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.NO_DOCTOR.getType())).findFirst().orElse(null);
                if (adviceCardDTO != null){
                    logger.info("PreDiagShoppingGuideGreetingProcess_Script-->getPreDiagExecuteProcessData adviceCardDTO:{}", JsonUtil.toJSONString(adviceCardDTO));
                    String cardDTOExtendData = adviceCardDTO.getExtendData();
                    if (cardDTOExtendData != null){
                        JSONObject extMap = JsonUtil.parseObject(cardDTOExtendData);
                        if (MapUtils.isNotEmpty(extMap)){
                            if(Objects.equals(isPlus,Boolean.TRUE)){
                                text = extMap.getString("plusGreeting");
                            }else{
                                text = extMap.getString("greeting");
                            }

                        }
                    }
                }
            }
        }catch (Exception e){
            logger.error("PreDiagShoppingGuideGreetingProcess_Script-->AdviceCardDTO 处理失败",e);
        }

        // 处理没有运营配置的结果
        if(StringUtil.isBlank(text)){
            if(Objects.equals(isPlus,Boolean.TRUE)){
                text = attrConfig.getString(PLUS_FREE);
            }else{
                text = attrConfig.getString(NON_PLUS_CHARGES);
            }
        }
        //plus
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        processComponentModel.putAllExtendData(extendData);

        return processComponentModel;
    }

    private String  getAction(JSONObject config) {
        if (config == null) {
            return "";
        }
        return config.getString(PreDiagGuideConstant.ACTION);
    }

    private JSONObject getAttrConfig(JSONObject config) {
        if (config == null) {
            return new JSONObject();
        }
        return config.getJSONObject(PreDiagGuideConstant.PROCESS_ATTR);
    }
}