package com.jd.newnethp.diag.front.center.script.questionnaire;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.service.rpc.jdsurvey.SurveyOpenApiServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2025/6/6
 * @Description: NPS问卷信息构建脚本
 * @Version 1.0
 */
public class QuestionnaireInfoBuildScript extends SingletonScript {

    @Autowired
    private SurveyOpenApiServiceRpc surveyOpenApiServiceRpc;

    @Override
    public Object run(Binding binding) {
        Map variables = binding.getVariables();
        if (!variables.containsKey("diagInfoDTO")){
            return null;
        }
        DiagInfoDTO diagInfoDTO = (DiagInfoDTO)variables.get("diagInfoDTO");
        QuestionnaireDTO questionnaireDTO = (QuestionnaireDTO)variables.get("questionnaireDTO");
        //根据问诊单类型 场景等识别
        //满足次条件投放开方类问卷
        //复诊续方 10004  全部场景
        //极速问诊 10003  场景 684 京东保门诊险问诊
        //极速问诊 10003  场景 757  极速问诊-高警示药品-757
        //购药店送 10005
        // 图文问诊-药诊店   10007
        Integer diagType = diagInfoDTO.getDiagType();
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        if (Objects.isNull(innerBusinessData)){
            return null;
        }
        Integer businessScene = innerBusinessData.getBusinessScene();
        // 是否是10004 10005 10007 问诊类型
        boolean RX_DIAG = DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG.getId().equals(diagType)
        || DiagTypeEnum.IMAGE_TEXT_SHOP_RX_DIAG.getId().equals(diagType)
        || DiagTypeEnum.IMAGE_TEXT_DRUG_STORE_DIAG.getId().equals(diagType);

        boolean DIAG_10003_684_or_757 = DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId().equals(diagType)
                && (Objects.equals(684,businessScene) || Objects.equals(757,businessScene));


        //问诊类型：40038 服务-AI问诊   问诊场景值：843    AI大为免费问诊
        boolean DIAG_AI_40038_843 = Objects.equals(40038,diagType) && Objects.equals(businessScene,843);

        if (RX_DIAG || DIAG_10003_684_or_757){
            questionnaireDTO.setSurveyType("NPS_JDJK_HYKF");
            questionnaireDTO.setSource("NPS_JDJK_HYKF");
        }else if(DIAG_AI_40038_843){
            questionnaireDTO.setSurveyType("NPS_JDJK_HYAI");
            questionnaireDTO.setSource("NPS_JDJK_HYAI");
        }

        String url = surveyOpenApiServiceRpc.getAutoSurveyInfo(questionnaireDTO.getSurveyType(), questionnaireDTO.getSource());

        
        return url;
    }
}
