package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 定向问诊引导语
 * @author zhangkai317
 * @date 2023年02月28日
 */
@Component
public class PreDiagDirectedGreetingProcess extends AbstractPreDiagGuideCodeProcessComponent {

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;


    /**
     * 配置
          {
            "name": "preDiagDirectedGreetingProcess",
            "action": "greeting",
            "attr": {
              "doctorText": "'尊贵的PLUS会员，我是您的导诊助手。本次您可享受免费问诊服务（剩'+plusBeneficial.residueCount+'次/共'+plusBeneficial.totalCount+'次)。'",
              "nonDoctorText": "尊贵的PLUS会员，我是您的导诊助手。"
            }
          }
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
        String doctorText;
        if(Objects.equals(professionInfoClient.getProfessionType(),1)){
            // 医生
            doctorText = attrConfig.getString(PreDiagGuideConstant.DOCTOR_TEXT);
        }else{
            // 非医
            doctorText = attrConfig.getString(PreDiagGuideConstant.NON_DOCTOR_TEXT);
        }
        String text = contentReplacementUtil.getContentByScript(textEnvMap,doctorText);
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
        return PreDiagComponentEnum.PROCESS_DIRECTED_GREETING;
    }
}
