package com.jd.newnethp.diag.front.center.script.prediagguide.process.directed;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;

import java.util.Objects;

/**
 * 定向主诉相关不受数据
 * @author zhangkai317
 *
 */
public class PreDiagDirectedSymptomProcess  extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        String pageFrom = preDiagGuideContext.findParamVal(PreDiagGuideConstant.PAGE_FROM,String.class);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        DiagInfoDTO diagInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,DiagInfoDTO.class);
        //ExpLabel expLabel = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_SPECIAL_AB_LABEL, ExpLabel.class);
        String diagSourceType = preDiagGuideContext.findContextVal("diagSourceType", String.class);
        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        if(MapUtils.isEmpty(extendData)){
            extendData = new JSONObject();
        }
        String chiefComplaint = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,String.class);
        logger.info("PreDiagDirectedSymptomProcess->run->chiefComplaint:{}", chiefComplaint);
        if(StringUtil.isNotBlank(chiefComplaint) && "BOTkangkang".equals(pageFrom)){
           extendData.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,chiefComplaint);
           extendData.put("autoNextStep",true);
        }else if(StringUtil.isNotBlank(chiefComplaint)){
            extendData.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,chiefComplaint);
            extendData.put("autoNextStep",true);
        }

        ProfessionInfoClientDTO professionInfoClient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, ProfessionInfoClientDTO.class);
        String text = null;
        if(Objects.equals(professionInfoClient.getProfessionType(),1)){
            // 医生
            text = attrConfig.getString(PreDiagGuideConstant.DOCTOR_TEXT);
            if(StringUtil.isNotBlank(extendData.getString("exampleDoctor"))){
                extendData.put("example",extendData.getString("exampleDoctor"));
            }
        }else{
            // 非医
            text = attrConfig.getString(PreDiagGuideConstant.NON_DOCTOR_TEXT);
            if(StringUtil.isNotBlank(extendData.getString("exampleNonDoctor"))){
                extendData.put("example",extendData.getString("exampleNonDoctor"));
            }
        }
        if(Objects.nonNull(diagInfoDTO)){
            if(diagInfoDTO.getDiagType() == 10004 || diagInfoDTO.getDiagType() == 10005 || diagInfoDTO.getDiagType() == 10006 || diagInfoDTO.getDiagType() == 10007 || diagInfoDTO.getDiagType() == 10008 || diagInfoDTO.getDiagType() == 10011 || diagInfoDTO.getDiagType() == 10012){
                diagInfoDTO = null;
            }
        }
        if(Objects.nonNull(diagInfoDTO) && StringUtil.isNotBlank(diagInfoDTO.getDiseaseDesc())){
            logger.info("PreDiagDirectedSymptomProcess->run->diagInfoDTO:{}", JSONObject.toJSONString(diagInfoDTO));
            extendData.put("autoNextStep", true);
            extendData.put("defaultDiseaseDesc", diagInfoDTO.getDiseaseDesc());
            // 除便捷复诊128外，其他问诊场景值，即便有历史医患关系，也不自动带入主诉和患者
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
            logger.info("PreDiagDirectedSymptomProcess->showReturnButton routeAB innerBusinessData.getBusinessScene():{}", innerBusinessData.getBusinessScene());
            if(null!=innerBusinessData.getBusinessScene() && innerBusinessData.getBusinessScene()!=128 && Objects.equals("newDiag",diagSourceType)){
                extendData.remove("defaultDiseaseDesc");
                extendData.remove("autoNextStep");
            }
            //覆盖inquiryGuideScene=68、70中的所有问诊场景值，有历史医患关系，就自动带入主诉和患者
        }
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }

    private String getAction(JSONObject config) {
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
