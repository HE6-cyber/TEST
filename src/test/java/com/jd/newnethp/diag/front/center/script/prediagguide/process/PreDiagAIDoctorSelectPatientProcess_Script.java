package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 数字人预问诊选患者处理
 * @author zhangkai317
 * @date 2025年04月24日
 */
public class PreDiagAIDoctorSelectPatientProcess_Script extends SingletonScript {
    @Override
    public Object run(Binding binding){
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideBaseParam= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        Boolean havePatientInfo = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO, Boolean.class);
        IntHosPatientInfoDTO intHosPatientInfoDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, IntHosPatientInfoDTO.class);

        JSONObject selectConfig;
        logger.info("PreDiagAIDoctorSelectPatientProcess_Script-->getPreDiagExecuteProcessData->havePatientInfo:{},intHosPatientInfoDTO:{}", havePatientInfo, JsonUtil.toJSONString(intHosPatientInfoDTO));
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
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(getAction(selectConfig))
                .text(selectConfig.getString(PreDiagGuideConstant.TEXT))
                .build();
        ConcurrentMap<String,Object> extendData = selectConfig.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        if(MapUtils.isEmpty(extendData)){
            extendData = nodeConfig.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        }
        if (Objects.nonNull(intHosPatientInfoDTO)){
            extendData.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,intHosPatientInfoDTO);
        }
        processComponentModel.putAllExtendData(extendData);

        Boolean isDay = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.IS_DAY, Boolean.class);
        JSONObject selectAttrConfig = getAttrConfig(selectConfig);
        if(MapUtils.isNotEmpty(selectAttrConfig)){
            String videoUrl = null;
            if(Objects.equals(isDay,Boolean.FALSE)){
                videoUrl = selectAttrConfig.getString(PreDiagGuideConstant.ATTR_NIGHT_VIDEO_URL_PREFIX);
            }else{
                videoUrl = selectAttrConfig.getString(PreDiagGuideConstant.ATTR_DAY_VIDEO_URL_PREFIX);
            }
            if(StringUtil.isNotBlank(videoUrl)){
                processComponentModel.putExtendData(PreDiagGuideConstant.PARAM_AI_DOCTOR_VIODE_TARGET_PATH,videoUrl);
            }
        }

        return processComponentModel;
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