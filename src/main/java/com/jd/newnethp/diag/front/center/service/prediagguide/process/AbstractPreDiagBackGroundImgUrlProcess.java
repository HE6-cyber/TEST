package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;

import java.util.Objects;

public abstract class AbstractPreDiagBackGroundImgUrlProcess extends AbstractPreDiagGuideCodeProcessComponent  {
    /**
     * 配置
     *     {
     *       "name": "preDiagJdDoctorBackGroundImgUrlProcess",
     *       "action": "jdDoctorBackGroundImgUrl"
     *     }
     * @param preDiagGuideBaseParam
     * @param config
     * @return
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        String quickAnswerScene = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.QUICK_ANSWER_SCENE, String.class);
        if (StringUtil.isNotEmpty(quickAnswerScene)) {
            String introduceCardUrl = null;
            String introduceCardUrlConfigKey = PreDiagGuideConstant.QUICK_ANSWER_SCENE+quickAnswerScene+PreDiagGuideConstant.INTRODUCE_CARD_URL;
            if (Objects.nonNull(config.getJSONObject(PreDiagGuideConstant.PROCESS_ATTR))
                    && Objects.nonNull(config.getJSONObject(PreDiagGuideConstant.PROCESS_ATTR).getString(introduceCardUrlConfigKey))) {
                introduceCardUrl = config.getJSONObject(PreDiagGuideConstant.PROCESS_ATTR).getString(introduceCardUrlConfigKey);
            }
            if (StringUtil.isNotEmpty(introduceCardUrl)) {
                return ProcessComponentModel.builder()
                        .action(getAction(config))
                        .text(introduceCardUrl)
                        .build();
            }
        }
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if(Objects.isNull(adviceAssociateDTO) || StringUtil.isBlank(adviceAssociateDTO.getIntroduceCardUrl())){
            return null;
        }
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(getAction(config))
                .text(adviceAssociateDTO.getIntroduceCardUrl())
                .build();

        /**
         * AdviceAssociateDTO dynamicInfo
         * 跑马灯配置
         */
        Integer dynamicInfo =  adviceAssociateDTO.getDynamicInfo();
        processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE_DYNAMIC_INFO, Objects.isNull(dynamicInfo) ? 1 : dynamicInfo);
        return  processComponentModel;
    }

}
