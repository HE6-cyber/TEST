package com.jd.newnethp.diag.front.center.service.prediagguide.ability;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentMap;

/**
 * 通用能力组件只做静态数据
 * @author zhangkai317
 * @date 2023年02月16日
 */
@Component
public class PreDiagCurrencyAbility extends AbstractPreDiagGuideCodeAbilityComponent {


    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteAbilityData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        return config.getObject(PreDiagGuideConstant.ABILITY, new TypeReference<ConcurrentMap<String, Object>>(){});
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.ABILITY_CURRENCY;
    }
}
