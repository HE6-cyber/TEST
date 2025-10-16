package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentMap;

@Component
public class PreDiagCurrencyProcess extends AbstractPreDiagGuideCodeProcessComponent {
    /**
     * 通用组件,只做静态数据构建
     * 配置示例
     *     {
     *       "name": "preDiagCurrencyProcess",
     *       "action": "feiyiLoadingText",
     *       "text": "根据您的问题，正在为您匹配，请稍等..."
     *     }
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        ProcessComponentModel componentModel = ProcessComponentModel.builder()
                .action(config.getString("action"))
                .text(config.getString("text"))
                .role(config.getString("role"))
                .type(config.getString("type"))
                .continueMode(config.getInteger("continueMode"))
                .pauseMode(config.getString("pauseMode"))
                .build();
        ConcurrentMap<String,Object> extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        componentModel.putAllExtendData(extendData);
        return componentModel;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_CURRENCY;
    }
}
