package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author liliting1
 * @Date 2025/5/29
 * @Description: 非医引导极速问诊气泡入口
 * @Version 1.0
 */
@Component
public class PreDiagAdviceGuideBubbleProcessScript extends SingletonScript {


    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagAdviceGuideBubbleProcessScript.class);


    @Override
    public Object run(Binding binding) {
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        Boolean isPlus = preDiagGuideContext.findContextVal(PreDiagGuideConstant.IS_PLUS, Boolean.class);
        UserBeneficialDTO plusInfo = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);

        String action = getAction(nodeConfig);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(nodeConfig.getString(PreDiagGuideConstant.TEXT))
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);

        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
        for (AdviceCardDTO adviceCardDTO : cardList) {
            if (AdviceConfigEnumCollection.CardTypeEnum.NO_DOCTOR.getType().equals(adviceCardDTO.getCardType())){
                String cardDTOExtendData = adviceCardDTO.getExtendData();
                if (StringUtil.isNotEmpty(cardDTOExtendData)){
                    JSONObject jsonObject = JsonUtil.parseObject(cardDTOExtendData);
                    if (jsonObject.containsKey("bubbleList") && Objects.nonNull(jsonObject.getString("bubbleList"))){
                        //userRole 用户身份 1:plus  2:普通用户
                        //bubbleText 气泡文案
                        // bubbleJumpUrl 气泡跳转地址
                        List<Map> bubbleList = JsonUtil.parseArray(jsonObject.getString("bubbleList"), Map.class);
                        //3 全部
                        List<Map> allRoleSet = bubbleList.stream().filter(e -> Objects.equals(3, e.get("userRole"))).collect(Collectors.toList());
                        List bubbleSets = new ArrayList(allRoleSet);
                        if (isPlus){
                            bubbleSets.addAll(bubbleList.stream().filter(e -> Objects.equals(1, e.get("userRole"))).collect(Collectors.toList()));
                        }else {
                            bubbleSets.addAll(bubbleList.stream().filter(e -> Objects.equals(2, e.get("userRole"))).collect(Collectors.toList()));
                        }
                        extendData.put("guideBubbleList",bubbleSets);
                    }
                }
            }
        }
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }

    private String  getAction(JSONObject config) {
        if (config == null) {
            return "";
        }
        return config.getString(PreDiagGuideConstant.ACTION);
    }
}
