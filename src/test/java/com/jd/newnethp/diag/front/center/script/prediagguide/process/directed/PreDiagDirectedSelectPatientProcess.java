package com.jd.newnethp.diag.front.center.script.prediagguide.process.directed;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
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
public class PreDiagDirectedSelectPatientProcess extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        Boolean havePatientInfo = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO, Boolean.class);
        PatientInfoListItemDTO diagPatient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_DEFAULT_PATIENT, PatientInfoListItemDTO.class);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        ProfessionInfoClientDTO professionInfoClient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, ProfessionInfoClientDTO.class);
        DiagInfoDTO diagInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,DiagInfoDTO.class);
        String diagSourceType = preDiagGuideContext.findContextVal("diagSourceType", String.class);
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
                .action(getAction(selectConfig))
                .text(text)
                .build();
        JSONObject attrExtendData = selectConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        if(MapUtils.isNotEmpty(attrExtendData)){
            extendData = attrExtendData;
        }
        if(MapUtils.isEmpty(extendData)){
            extendData = new JSONObject();
        }
        if(Objects.nonNull(diagInfoDTO)){
            if(diagInfoDTO.getDiagType() == 10004 || diagInfoDTO.getDiagType() == 10005 || diagInfoDTO.getDiagType() == 10006 || diagInfoDTO.getDiagType() == 10007 || diagInfoDTO.getDiagType() == 10008 || diagInfoDTO.getDiagType() == 10011 || diagInfoDTO.getDiagType() == 10012){
                diagInfoDTO = null;
            }
        }
        if(Objects.nonNull(diagPatient) && Objects.nonNull(diagInfoDTO)){
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
            Integer businessScene = innerBusinessData.getBusinessScene();
            extendData.put("autoNextStep", true);
            extendData.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, diagPatient);
            // 除便捷复诊128外，其他问诊场景值，即便有历史医患关系，也不自动带入主诉和患者
            if(businessScene!=128 && Objects.equals("newDiag",diagSourceType)){
                extendData.remove("autoNextStep");
                extendData.remove(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT);
            }
            //覆盖inquiryGuideScene=68、70中的所有问诊场景值，有历史医患关系，就自动带入主诉和患者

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
