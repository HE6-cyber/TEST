package com.jd.newnethp.diag.front.center.service.prediagguide;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractCodeCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;

/**
 * 抽象的代码沉淀组件
 * @author zhangkai317
 * @data 2022年12月21日
 */
public abstract class AbstractPreDiagGuideCodeComponent extends AbstractCodeCommonComponentExecute<PreDiagGuideContext> {

    @Override
    protected void codeExecute(PreDiagGuideContext preDiagGuideContext, ComponentExecuteParam componentExecuteParam) {
        // 获取节点配置
        Map<String, Object> executeParam = componentExecuteParam.getExecuteParam();
        JSONObject nodeConfig = null;
        if(MapUtils.isNotEmpty(executeParam)){
            nodeConfig = (JSONObject) executeParam.get(PreDiagGuideConstant.COMPONENT_CONFIG);
        }
        preDiagExecute(preDiagGuideContext,nodeConfig);
    }

    protected JSONObject getAttrConfig(JSONObject config) {
        if (config == null) {
            return new JSONObject();
        }
        return config.getJSONObject(PreDiagGuideConstant.PROCESS_ATTR);
    }

    protected String  getAction(JSONObject config) {
        if (config == null) {
            return "";
        }
        return config.getString(PreDiagGuideConstant.ACTION);
    }


    protected abstract void preDiagExecute(PreDiagGuideContext preDiagGuideContext,JSONObject config);

    protected abstract PreDiagComponentEnum getPreDiagComponentEnum();

    @Override
    public BusinessModuleEnum businessModule() {
        return BusinessModuleEnum.PRE_DIAG;
    }

    @Override
    public String id() {
        return getPreDiagComponentEnum().getId();
    }

    @Override
    public String name() {
        return getPreDiagComponentEnum().getName();
    }

    @Override
    public String desc() {
        return getPreDiagComponentEnum().getDesc();
    }


}
