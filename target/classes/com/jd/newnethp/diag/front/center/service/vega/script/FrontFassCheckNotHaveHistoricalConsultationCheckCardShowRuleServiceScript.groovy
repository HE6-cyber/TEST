package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 提单卡片露出规则：检查存在历史咨询
 * @author zhangyafeng1
 * @date 2023-10-11 23:08
 */
@Deprecated
class FrontFassCheckNotHaveHistoricalConsultationCheckCardShowRuleServiceScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassCheckNotHaveHistoricalConsultationCheckCardShowRuleServiceScript.class);

    @Autowired
    private VegaService vegaService;

    @Override
    Object run(Binding binding) {
        logger.info("FrontFassCheckNotHaveHistoricalConsultationCheckCardShowRuleServiceScript->run");
        logger.info("FrontFassCheckNotHaveHistoricalConsultationCheckCardShowRuleServiceScript->run,binding:{}", JsonUtil.toJSONString(binding));
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam;
        String userPin = submitOrdersCardParam.getUserPin();
        logger.info("FrontFassCheckNotHaveHistoricalConsultationCheckCardShowRuleServiceScript->run，userPin：{}", userPin);

        Map<String, Object> param = new HashMap<>();
        param.put("submitOrdersCardParam", submitOrdersCardParam);
        // 查询有无历史咨询信息，返回true代表有历史咨询信息
        Boolean haveHistoricalConsultation = (Boolean) vegaService.executeScript("FrontFassCheckHaveHistoricalConsultationCheckCardShowRuleServiceScript", param);
        // 对haveHistoricalConsultation取反，返回true代表没有历史咨询信息，返回true代表有历史咨询信息
        return !haveHistoricalConsultation;

    }
}
