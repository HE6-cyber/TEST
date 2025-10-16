package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author zhangqi1011
 * @Date 2023/2/3 14:16
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.process
 * @ClassName: PreDiagNonDoctorMainComplaintProcess
 * @Description: 非医主诉
 * @Version 1.0
 */
public abstract class AbstractPreDiagSymptomProcess extends AbstractPreDiagGuideCodeProcessComponent {
    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(AbstractPreDiagSymptomProcess.class);

    /**
     * 配置
          {
            "name": "preDiagSymptomProcess",
            "action": "symptom",
            "text": "如继续咨询药师，请在下方输入想咨询的问题，如商品功效、用法用量等",
            "extendData": {
              "askRole": 0
            }
          }
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        String action = getAction(config);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        JSONObject extendData = config.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);

        processComponentModel.putAllExtendData(extendData);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (Objects.nonNull(adviceAssociateDTO)) {
            Boolean guessAsk = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Boolean.class);
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Objects.equals(guessAsk,Boolean.TRUE) ? Boolean.TRUE.toString() : Boolean.FALSE.toString());
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, String.class));
        }
        return processComponentModel;
    }
}
