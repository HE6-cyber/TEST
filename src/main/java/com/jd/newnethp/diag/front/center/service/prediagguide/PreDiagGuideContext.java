package com.jd.newnethp.diag.front.center.service.prediagguide;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.commoncomponent.ComponentBaseContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.concurrent.ConcurrentMap;

/**
 * 预问诊上下文
 * @author zhangkai317
 * @date 2023年01月30日
 */
@Getter
@SuperBuilder
public class PreDiagGuideContext extends ComponentBaseContext {


    /**
     * 流程组件 key-组件名称
     */
    private final ConcurrentMap<String, ProcessComponentModel> preDiagGuideProcessMap = Maps.newConcurrentMap();

    /**
     * 能力组件 key-能力名称
     */
    private final ConcurrentMap<String,Object> preDiagGuideAbilityMap = Maps.newConcurrentMap();

    public void putPreDiagGuideProcess(ProcessComponentModel processComponentModel){
        preDiagGuideProcessMap.put(processComponentModel.getAction(),processComponentModel);
    }

    public void putPreDiagGuideAbility(String key,Object val){
        preDiagGuideAbilityMap.put(key,val);
    }

    public void putAllPreDiagGuideAbility(ConcurrentMap<String,Object> map){
        preDiagGuideAbilityMap.putAll(map);
    }
}
