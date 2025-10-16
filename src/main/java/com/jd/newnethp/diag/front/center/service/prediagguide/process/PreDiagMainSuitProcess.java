package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jdh.message.sdk.dto.ai.AiMainSuitResponse;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting1
 * @Date 2023/9/19
 * @Description:
 * @Version 1.0
 */
@Component("preDiagMainSuitProcess")
public class PreDiagMainSuitProcess extends AbstractPreDiagGuideCodeProcessComponent{
    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_MAIN_SUIT_INFO;
    }

    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        String diseaseDesc = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.DEFAULT_DISEASE_DESC, String.class);
        if (StringUtil.isBlank(diseaseDesc)){
            return null;
        }
        String action = getAction(config);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        ConcurrentMap<String,Object> extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        extendData.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC, diseaseDesc);
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }
}
