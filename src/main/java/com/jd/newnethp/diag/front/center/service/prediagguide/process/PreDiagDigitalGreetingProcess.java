package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 数字人引导语
 * @author zhangkai317
 * @date 2023年02月28日
 */
@Component
public class PreDiagDigitalGreetingProcess extends AbstractPreDiagGuideCodeProcessComponent {

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;


    /**
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        String action = getAction(config);
        JSONObject attrConfig = getAttrConfig(config);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, DoctorInfoDetailClientDTO.class);
        if(Objects.isNull(doctorInfoDetailClientDTO)){
            return null;
        }
        Map<String, Object> textEnvMap = Maps.newHashMap();
        textEnvMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO,doctorInfoDetailClientDTO);
        ProfessionInfoClientDTO professionInfoClient = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, ProfessionInfoClientDTO.class);
        textEnvMap.put("professionInfo",professionInfoClient);
        Boolean hasDoingService = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.HAS_DOING_SERVICE, Boolean.class);
        Boolean cannotSubmitRepeatOrder = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CANNOT_SUBMIT_REPEAT_ORDER, Boolean.class);
        String greetingText = null;
        if (hasDoingService != null && hasDoingService) {
            if (cannotSubmitRepeatOrder != null && cannotSubmitRepeatOrder) {
                greetingText = attrConfig.getString(PreDiagGuideConstant.CANNOT_ORDER);
            } else {
                greetingText = attrConfig.getString(PreDiagGuideConstant.CAN_ORDER);
            }
        }
        String text = contentReplacementUtil.getContentByScript(textEnvMap,greetingText);
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        JSONObject extendData = config.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        build.putAllExtendData(extendData);
        return build;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_DIGITAL_GREETING;
    }
}
