package com.jd.newnethp.diag.front.center.service.prediagguide.ability;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.AbstractPreDiagGuideCodeComponent;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentMap;

/**
 * 预问诊能力组件抽象
 * @author zhangkai317
 */
public abstract class AbstractPreDiagGuideCodeAbilityComponent extends AbstractPreDiagGuideCodeComponent {

    private static final Logger logger = LoggerFactory.getLogger(AbstractPreDiagGuideCodeAbilityComponent.class);

    @Override
    protected void preDiagExecute(PreDiagGuideContext preDiagGuideContext, JSONObject config) {
        PreDiagGuideBaseParam param = PreDiagGuideBaseParam.builder()
                .contextParam(preDiagGuideContext.getContextParam())
                .paramMap(preDiagGuideContext.getParamMap())
                .userPin(preDiagGuideContext.getUserPin())
                .scene(preDiagGuideContext.getScene())
                .build();
        ConcurrentMap<String, Object> preDiagExecuteAbilityData = getPreDiagExecuteAbilityData(param,config);
        logger.info("能力组件执行结果-->组件名:{},组件描述:{},abilityData:{}",name(),desc(), JsonUtil.toJSONString(preDiagExecuteAbilityData));
        if(MapUtils.isNotEmpty(preDiagExecuteAbilityData)){
            preDiagGuideContext.putAllPreDiagGuideAbility(preDiagExecuteAbilityData);
        }
    }
    protected abstract ConcurrentMap<String, Object> getPreDiagExecuteAbilityData(PreDiagGuideBaseParam preDiagGuideBaseParam,JSONObject config);
}



