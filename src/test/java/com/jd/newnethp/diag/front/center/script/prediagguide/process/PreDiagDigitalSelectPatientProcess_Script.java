package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import java.util.List;
import java.util.Objects;

/**
 * 定向预问诊选患者数据
 * @author zhangkai317
 *
 */
public class PreDiagDigitalSelectPatientProcess_Script extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        Boolean havePatientInfo = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO, Boolean.class);
        PatientInfoListItemDTO diagPatient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_DEFAULT_PATIENT, PatientInfoListItemDTO.class);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        ProfessionInfoClientDTO professionInfoClient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, ProfessionInfoClientDTO.class);
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        String text = null;
        JSONObject selectConfig = null;
       // ExpLabel expLabel = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_SPECIAL_AB_LABEL, ExpLabel.class);

        if(!Objects.equals(professionInfoClient.getProfessionType(),1) && Objects.equals(havePatientInfo,true)){
                // 非医有患者
                selectConfig = attrConfig.getJSONObject(PreDiagGuideConstant.SELECT_PATIENT);
                text = selectConfig.getString(PreDiagGuideConstant.NON_DOCTOR_TEXT);

        }else if(!Objects.equals(professionInfoClient.getProfessionType(),1) && Objects.equals(havePatientInfo,false)){
            // 非医无患者
            selectConfig = attrConfig.getJSONObject(PreDiagGuideConstant.CREATE_PATIENT);
            text = selectConfig.getString(PreDiagGuideConstant.NON_DOCTOR_TEXT);
        }else if(Objects.equals(professionInfoClient.getProfessionType(),1) && Objects.equals(havePatientInfo,true)){
            // 医生有患者
            selectConfig = attrConfig.getJSONObject(PreDiagGuideConstant.SELECT_PATIENT);
            text = selectConfig.getString(PreDiagGuideConstant.DOCTOR_TEXT);
        }else{
            // 医生 无患者
            selectConfig = attrConfig.getJSONObject(PreDiagGuideConstant.CREATE_PATIENT);
            text = selectConfig.getString(PreDiagGuideConstant.DOCTOR_TEXT);
        }
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(getAction(nodeConfig))
                .text(text)
                .build();
        JSONObject attrExtendData = selectConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        if(MapUtils.isNotEmpty(attrExtendData)){
            extendData = attrExtendData;
        }
        if(MapUtils.isEmpty(extendData)){
            extendData = new JSONObject();
        }
        if(Objects.nonNull(diagPatient)){
           // if ( "base".equals(expLabel.getLabel()) ||  "A".equals(expLabel.getLabel()) || "B".equals( expLabel.getLabel())) {
                extendData.put("autoNextStep", true);
                extendData.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, diagPatient);
            //}
        }
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;

    }

    private PatientInfoListItemDTO getDiagPatient(List<PatientInfoListItemDTO> patientInfoListItemDTOList,  DiagInfoDTO diagInfoDTO){
        PatientInfoListItemDTO patientInfoListItemDTO = null;
        if(Objects.nonNull(diagInfoDTO) && CollectionUtil.isNotEmpty(patientInfoListItemDTOList)){
            patientInfoListItemDTO = patientInfoListItemDTOList.stream().filter(p -> Objects.equals(p.getPatientId(),diagInfoDTO.getPatientId())).findFirst().orElse(null);
        }
        return patientInfoListItemDTO;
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
