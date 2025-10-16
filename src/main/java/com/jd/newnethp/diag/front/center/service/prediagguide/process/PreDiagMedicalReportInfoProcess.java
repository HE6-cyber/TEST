package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jdh.healthy.inspect.bridge.api.third.hy.result.NethpDiagInfoResponse;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting1
 * @Date 2023/8/28
 * @Description:
 * @Version 1.0
 */
@Component
public class PreDiagMedicalReportInfoProcess extends AbstractPreDiagGuideCodeProcessComponent{
    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_REPORT_INFO;
    }

    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        NethpDiagInfoResponse nethpDiagInfoResponse = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.MEDICAL_REPORT_DIAG_NEED_INFO, NethpDiagInfoResponse.class);
        if (Objects.isNull(nethpDiagInfoResponse)){
            return null;
        }
        String action = getAction(config);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        ConcurrentMap<String,Object> extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        extendData.put(PreDiagGuideConstant.MEDICAL_REPORT_DIAG_NEED_INFO, JsonUtil.toJSONString(nethpDiagInfoResponse));
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }
}
