package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.apache.commons.lang.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 非医引导语
 */
@Component
public class PreDiagNonDoctorGreetingProcess extends AbstractPreDiagGuideCodeProcessComponent {

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;

    /**
     * 非plus免费
     */
    public static final String NON_PLUS_FREE = "nonPlusFree";

    /**
     * plus免费
     */
    public static final String PLUS_FREE = "plusFree";

    /**
     * 非plus 收费
     */
    public static final String NON_PLUS_CHARGES = "nonPlusCharges";

    /**
     * 配置
     *     {
     *       "name": "preDiagNonDoctorGreetingProcess",
     *       "action": "greeting",
     *       "attr": {
     *         "nonPlusFree": "您好，京东健康为您提供健康咨询服务，本次您可享受免费服务，我是您的AI助手，先收集您最关心的问题，稍后请专业人员为您解答。",
     *         "plusFree": "您好，京东健康为您提供健康咨询服务，我是您的AI助手，先收集您最关心的问题，稍后请专业人员为您解答。",
     *         "nonPlusCharges": "'您好，尊贵的Plus会员，本次您可免费享受健康咨询服务（'+plusBeneficial.residueCount+'/'+plusBeneficial.totalCount+'次Plus权益）。我是您的AI助手，先收集您最关心的问题，稍后请专业人员为您解答。'"
     *       }
     *     }
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (adviceAssociateDTO == null) {
            return null;
        }
        // 有头图不展示欢迎语     2023-12-14  2024plus需求中需要引导语，产品何辰煜
        //prd：https://cf.jd.com/pages/viewpage.action?pageId=1406107655
//        if(StringUtil.isNotBlank(adviceAssociateDTO.getIntroduceCardUrl())){
//            return null;
//        }
        String action = getAction(config);
        JSONObject attrConfig = getAttrConfig(config);
        Boolean isPlus = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.IS_PLUS, Boolean.class);
        UserBeneficialDTO userBeneficialDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
        // 非plus
        if (!Objects.equals(isPlus,Boolean.TRUE)){
            return ProcessComponentModel.builder()
                    .action(action)
                    .text(attrConfig.getString(NON_PLUS_CHARGES))
                    .build();
        }
        //plus
        Map<String, Object> plusMap = Maps.newHashMap();
        plusMap.put(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, userBeneficialDTO);
        return ProcessComponentModel.builder()
                .action(action)
                .text(contentReplacementUtil.getContentByScript(plusMap,attrConfig.getString(PLUS_FREE)))
                .build();

    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_NON_DOCTOR_GREETING;
    }
}
