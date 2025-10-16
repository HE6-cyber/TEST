package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 卡片展示规则检查器：检查是否是夜间
 * @author zhangyafeng1
 * @date 2023-09-07 22:49
 */
class CheckNightCheckCardShowRuleService extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(CheckNightCheckCardShowRuleService.class);

    @Autowired
    private VegaService vegaService;

    @Override
    Object run(Binding binding) {
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam;
        String tenantId = submitOrdersCardParam.getTenantType();
        Map<String, Object> param = new HashMap<>();
        if(StringUtil.isBlank(tenantId)){
            tenantId = "JD8888"
        }
        param.put("tenantId", tenantId);
        // 检查当前时间是否处于夜间时段内
        param.put("type", "chechCurrentTimeAtNight");
        Map map = vegaService.executeScript("GetNightTimePeriod", param) as Map;
        Boolean checked = map.get("result") as Boolean;
        logger.info("CheckNightCheckCardShowRuleService->run,checked:{}", checked);
        return checked;
    }
}
