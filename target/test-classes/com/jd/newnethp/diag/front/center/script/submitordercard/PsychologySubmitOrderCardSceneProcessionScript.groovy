package com.jd.newnethp.diag.front.center.script.submitordercard

import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardExtendedParamConstant
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorConstant
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorContext
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import javax.annotation.Resource

class PsychologySubmitOrderCardSceneProcessionScript extends SingletonScript{

    private Logger logger = LoggerFactory.getLogger(getClass())

    @Resource
    private IntentIdentificationExportRpc intentIdentificationExportRpc

    @Resource
    private GrayscaleService grayscaleService;


    @Override
    Object run(Binding binding) {
        SubmitOrderCardParamProcessorContext context = (SubmitOrderCardParamProcessorContext) binding.getVariable(SubmitOrderCardParamProcessorConstant.CONTEXT_PARAM_KEY)
        logger.info("PsychologySubmitOrderCardSceneProcession new script, SubmitOrderCardParamProcessorContext={}",JsonUtil.toJSONString(context))
        if(Objects.isNull(context)){
            return null
        }
        String cardScene = context.getCardProcessorResult().getCardScene()

        if(StringUtil.endsWith(cardScene,"_psychology")){
            // 意图识别为其他作为兜底配置
            String cardConfigSuffix = "_intentId_other"
            if (Objects.isNull(context.getCardProcessorParam().getSubmitOrderCardParam().getExtendedParam())
                    || Objects.isNull(context.getCardProcessorParam().getSubmitOrderCardParam().getExtendedParam().get(SubmitOrderCardExtendedParamConstant.PSYCHIATRY_DEPARTMENT_INTENT_ID))) {
                logger.info("PsychologySubmitOrderCardSceneProcessingScript->扩展字段psychiatryDepartmentIntentId属性为空");
            } else {
                String psychiatryDepartmentIntentId = context.getCardProcessorParam().getSubmitOrderCardParam().getExtendedParam().get(SubmitOrderCardExtendedParamConstant.PSYCHIATRY_DEPARTMENT_INTENT_ID)
                // 意图识别id：1001-购药、1007-心理、1008-精神、other为其他流程
                if ("1001".equals(psychiatryDepartmentIntentId) || "1007".equals(psychiatryDepartmentIntentId)
                        || "1008".equals(psychiatryDepartmentIntentId) || "other".equals(psychiatryDepartmentIntentId)) {
                    cardConfigSuffix = "_intentId_"+psychiatryDepartmentIntentId
                }
            }
            context.getCardProcessorResult().setCardScene(cardScene+cardConfigSuffix)
        }
        return null
    }
}
