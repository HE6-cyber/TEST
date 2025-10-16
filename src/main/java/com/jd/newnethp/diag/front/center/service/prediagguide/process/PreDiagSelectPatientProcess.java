package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jdh.healthy.inspect.bridge.api.third.hy.result.NethpDiagInfoResponse;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author zhangqi1011
 * @Date 2023/2/13 20:51
 * @Description: 选择患者档案流程节点
 */
@Component
public class PreDiagSelectPatientProcess extends AbstractPreDiagGuideCodeProcessComponent {
    private static final Logger logger = LoggerFactory.getLogger(PreDiagSelectPatientProcess.class);

    /**
     * 配置
     *    {
     *       "name": "preDiagSelectPatientProcess",
     *       "attr": {
     *         "defaultPatient":{
     *
     *         } ,
     *         "selectPatient": {
     *           "action": "selectPatient",
     *           "text": "请问您想为以下哪位患者咨询？"
     *         },
     *         "createPatient": {
     *           "action": "creatPatient",
     *           "text": "为了帮您匹配合适的医生，请您完善患者信息。"
     *         }
     *       }
     *     }
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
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
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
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
        return processComponentModel;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_SELECT_PATIENT;
    }
}
