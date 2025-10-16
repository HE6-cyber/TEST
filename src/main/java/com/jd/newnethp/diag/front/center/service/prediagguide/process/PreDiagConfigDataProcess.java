package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Component("preDiagConfigDataProcess")
public class PreDiagConfigDataProcess extends AbstractPreDiagGuideCodeProcessComponent{

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_DRUG_CONFIG_DATA;
    }

    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        ConcurrentMap<String, Object> extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(getAction(config))
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        build.putAllExtendData(extendData);
        return build;
    }
}
