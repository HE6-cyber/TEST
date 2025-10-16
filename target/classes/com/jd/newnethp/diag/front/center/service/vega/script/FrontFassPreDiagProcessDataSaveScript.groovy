package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.lang3.BooleanUtils
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.util.concurrent.TimeUnit

/**
 * 预问诊流程数据存放
 * @author zhangkai317
 * @date 2025年04月15日
 */
class FrontFassPreDiagProcessDataSaveScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassPreDiagProcessDataSaveScript.class);
    private static final String CACHE_KEY = "HistoricalConsultationInfo";


    @Autowired
    private JimRedisService jimRedisService;

    @Override
    Object run(Binding binding) {
        String userPin = submitOrdersCardParam.getUserPin();
        logger.info("FrontFassCheckHaveHistoricalConsultationCheckCardShowRuleServiceScript->run，userPin：{}", userPin);
        String value = jimRedisService.get(CACHE_KEY);
        if (StringUtil.isNotBlank(value)) {
            logger.info("FrontFassCheckHaveHistoricalConsultationCheckCardShowRuleServiceScript->run，userPin：{}， 缓存中存在历史咨询信息", userPin);
            return BooleanUtils.toBoolean(value);
        }

        Map<String, Object> param = new HashMap<>();
        param.put("pin", userPin);
        // 查询历史咨询信息
        Map extendMap = (Map) vegaService.executeScript("FrontFassGetHistoricalConsultationScript", param);
        logger.info("FrontFassCheckHaveHistoricalConsultationCheckCardShowRuleServiceScript->run，userPin：{}，cacheValue：{}", userPin, !Objects.equals("notHaveHistoricalConsultation", extendMap.get("historicalConsultationFlag")));
        // 缓存3秒，如果extendMap.get("historicalConsultationFlag")的值为notHaveHistoryDiag代表没有历史咨询信息
        Boolean haveHistoricalConsultation = !Objects.equals("notHaveHistoricalConsultation", extendMap.get("historicalConsultationFlag"))
        jimRedisService.setEx(CACHE_KEY, cacheValue, 3, TimeUnit.SECONDS);
        return haveHistoricalConsultation;
    }
}
