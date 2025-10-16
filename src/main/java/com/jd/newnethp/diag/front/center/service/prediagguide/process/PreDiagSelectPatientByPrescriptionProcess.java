package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import com.alibaba.fastjson.TypeReference;

/**
 * @Author lijingyi30
 * @Description: 患者档案
 */
@Component
public class PreDiagSelectPatientByPrescriptionProcess extends AbstractPreDiagGuideCodeProcessComponent {
    private static final Logger logger = LoggerFactory.getLogger(PreDiagSelectPatientByPrescriptionProcess.class);

    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        PatientInfoListItemDTO patientInfo = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, PatientInfoListItemDTO.class);
        logger.info("PreDiagSelectPatientProcess-->getPreDiagExecuteProcessData|patientInfo:{}", JsonUtil.toJSONString(patientInfo));
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder().action("defaultPatient").text("默认患者").build();
        if (Objects.nonNull(patientInfo)){
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,patientInfo);
            processComponentModel.putExtendData("canBeChanged",false);
        }else {
            Boolean havePatientInfo = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO, Boolean.class);
            IntHosPatientInfoDTO intHosPatientInfoDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, IntHosPatientInfoDTO.class);

            JSONObject attrConfig = getAttrConfig(config);
            JSONObject selectConfig;
            logger.info("PreDiagSelectPatientProcess-->getPreDiagExecuteProcessData|havePatientInfo:{}", havePatientInfo, JsonUtil.toJSONString(intHosPatientInfoDTO));
            if(Objects.nonNull(intHosPatientInfoDTO)){
                selectConfig = attrConfig.getJSONObject(PreDiagGuideConstant.DEFAUL_PATIENT);
                if(Objects.isNull(selectConfig)){
                    selectConfig = new JSONObject();
                    selectConfig.put("action","defaultPatient");
                    selectConfig.put("text","默认患者");
                }
            } else if (Objects.equals(havePatientInfo,Boolean.TRUE)){
                selectConfig = attrConfig.getJSONObject(PreDiagGuideConstant.SELECT_PATIENT);
            }else{
                selectConfig = attrConfig.getJSONObject(PreDiagGuideConstant.CREATE_PATIENT);
            }
            processComponentModel = ProcessComponentModel.builder()
                    .action(getAction(selectConfig))
                    .text(selectConfig.getString(PreDiagGuideConstant.TEXT))
                    .build();
            ConcurrentMap<String,Object> extendData = selectConfig.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
            if(MapUtils.isEmpty(extendData)){
                extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
            }
            if (Objects.nonNull(intHosPatientInfoDTO)){
                extendData.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,intHosPatientInfoDTO);
            }
            processComponentModel.putAllExtendData(extendData);
        }
        return processComponentModel;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_PATIENT_BY_PRESCRIPTION;
    }
}
