package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 默认引导语
 * @author zhangkai317
 * @date 2023年02月28日
 */
@Component
public class PreDiagGreetingProcess extends AbstractPreDiagGuideCodeProcessComponent {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PreDiagGreetingProcess.class);


    @Autowired
    private ContentReplacementUtil contentReplacementUtil;

    /**
     * 是plus 有权益次数
     */
    private static final String PLUS_HAVE_COUNT = "plusHaveCount";
    private static final String PLUS_HAVE_REAL_COUNT = "plusHaveRealCount";
    private static final String PLUS_HAVE_VIRTUAL_COUNT = "plusHaveVirtualCount";
    /**
     * 是plus 没有权益次数
     */
    private static final String PLUS_NON_COUNT = "plusNonCount";
    /**
     * 新人
     */
    private static final String NEW_USER = "newUser";
    /**
     * 默认身份
     */
    private static final String DEFAULT_TEXT = "default";

    /**
     * 配置
          {
            "name": "preDiagGreetingProcess",
            "action": "greeting",
            "attr": {
              "plusHaveCount": "'尊贵的PLUS会员，我是您的导诊助手。本次您可享受免费问诊服务（剩'+plusBeneficial.residueCount+'次/共'+plusBeneficial.totalCount+'次)。'",
              "plusNonCount": "尊贵的PLUS会员，我是您的导诊助手。",
              "newUser": "新人 您好，我是您的导诊助手。本次您可享受新人问诊服务。"
              "default":"您好，我是您的导诊助手。"
            }
          }
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        String action = getAction(config);
        JSONObject attrConfig = getAttrConfig(config);
        Boolean isNewUser = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON, Boolean.class);
        Boolean isPlus = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.IS_PLUS, Boolean.class);
        UserBeneficialDTO plusInfo = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
        Integer realPlusBeneficialResidueCount = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.REAL_PLUS_BENEFICIAL_RESIDUE_COUNT, Integer.class);
        Integer virtualPlusBeneficialResidueCount = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.VIRTUAL_PLUS_BENEFICIAL_RESIDUE_COUNT, Integer.class);
        Boolean hasMultiUseCard = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.HAS_MULTI_USE_CARD, Boolean.class);
        logger.info("PreDiagGreetingProcess->getPreDiagExecuteProcessData|hasMultiUseCard={}",hasMultiUseCard);
        String text = null;
        if(Objects.nonNull(plusInfo) && Objects.equals(isPlus,Boolean.TRUE)){
            // 新逻辑，区分真包和假包
            //兼容有次卡的情况，是plus且有次卡，则文案是：尊敬的PLUS会员，我是您的导诊助手。
            if (BooleanUtils.isTrue(hasMultiUseCard)){
                text = attrConfig.getString(PLUS_HAVE_VIRTUAL_COUNT);
            }else if (realPlusBeneficialResidueCount != null && realPlusBeneficialResidueCount > 0) {
                // 有真包
                text = attrConfig.getString(PLUS_HAVE_REAL_COUNT);
            } else if (virtualPlusBeneficialResidueCount != null && virtualPlusBeneficialResidueCount > 0) {
                // 有假包-即有积分
                text = attrConfig.getString(PLUS_HAVE_VIRTUAL_COUNT);
            }
            // 若当前配置中没有真包和假包的配置则text为null，需要按老逻辑取欢迎语
            if (Objects.isNull(text)) {
                // 是plus 有次数
                String plusHaveCountText = attrConfig.getString(PLUS_HAVE_COUNT);
                Map<String, Object> tmpMap = Maps.newHashMap();
                tmpMap.put(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL,plusInfo);
                text = (String) AviatorEvaluator.execute(plusHaveCountText,tmpMap, true);
            }

        }else if(Objects.equals(isNewUser,Boolean.TRUE)){
            // 是新人
            text = attrConfig.getString(NEW_USER);
        }else if (Objects.equals(isPlus,Boolean.TRUE)){
            // 是plus 且有次卡服务时
            if (BooleanUtils.isTrue(hasMultiUseCard)) {
                text = attrConfig.getString(PLUS_HAVE_VIRTUAL_COUNT);
            }else {
                text = attrConfig.getString(PLUS_NON_COUNT);
            }
        }else{
            // 啥也没有
            text = attrConfig.getString(DEFAULT_TEXT);
        }
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        JSONObject extendData = config.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        build.putAllExtendData(extendData);
        return build;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_GREETING;
    }
}
