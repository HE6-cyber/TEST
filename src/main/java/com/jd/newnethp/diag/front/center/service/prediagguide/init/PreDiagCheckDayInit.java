package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

@Component("preDiagCheckDayInit")
@Slf4j
public class PreDiagCheckDayInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private VegaService vegaService;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_CHECK_DAY_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        String tenantId = preDiagGuideBaseParam.findParamVal("tenantId", String.class);
        Map<String, Object> param = new HashMap<>();
        if(StringUtil.isBlank(tenantId)){
            tenantId = "JD8888";
        }
        param.put("tenantId", tenantId);
        // 检查当前时间是否处于夜间时段内
        param.put("type", "chechCurrentTimeAtNight");
        Map map = (Map) vegaService.executeScript("GetNightTimePeriod", param);
        Boolean checked = (Boolean) map.get("result");
        logger.info("PreDiagCheckDayInit->run,checked:{}", !checked);
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        context.put(PreDiagGuideConstant.IS_DAY,!checked);
        return context;
    }
}
