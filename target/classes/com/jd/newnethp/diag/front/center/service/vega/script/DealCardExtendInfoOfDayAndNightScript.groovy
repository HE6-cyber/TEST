package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.medicine.base.common.logging.LogUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 处理提单卡片扩展信息中的dayAndNight信息
 * @author zhangyafeng1
 * @date 2023-09-19 17:55
 */
class DealCardExtendInfoOfDayAndNightScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(DealCardExtendInfoOfDayAndNightScript.class);
    @Autowired
    private VegaService vegaService;

    @Override
    Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();

        // 取得参数
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam;
        Map<String, Object> data = binding.getVariable("data") as Map;

        Map<String, Object> param = new HashMap<>();
        param.put("tenantId", submitOrdersCardParam.getTenantType());
        // 检查当前时间是否处于夜间时段内
        param.put("type", "chechCurrentTimeAtNight");
        Map checkMap = (Map) vegaService.executeScript("GetNightTimePeriod", param);
        Boolean checked = (Boolean) checkMap.get("result");
        if (Objects.nonNull(data.get("cardTitleStyle"))) {
            //卡片title
            resultMap.put("cardTitleStyle", data.get("cardTitleStyle"));
        }
        if (checked) {
            // 夜间
            Map nightMap = (Map) data.get("night");
            if (Objects.nonNull(nightMap.get("handerImg"))) {
                resultMap.put("handerImg", nightMap.get("handerImg"));
            }
            if (Objects.nonNull(nightMap.get("cardUseScence"))) {
                resultMap.put("cardUseScence", nightMap.get("cardUseScence"));
            }
            if (Objects.nonNull(nightMap.get("nightNotice"))) {
                String adviceNotice = nightMap.get("nightNotice") as String;
                // 查询夜间起止小时数
                param.put("type", "getNightHourPerios");
                List<Integer> nightHourPeriosList = (List<Integer>) vegaService.executeScript("GetNightTimePeriod", param);
                adviceNotice = adviceNotice.replace("{startHour}", String.valueOf(nightHourPeriosList.get(0)));
                adviceNotice = adviceNotice.replace("{endHour}", String.valueOf(nightHourPeriosList.get(1)));
                resultMap.put("nightNotice", adviceNotice);
            }
            if (Objects.nonNull(nightMap.get("nightIcon"))) {
                resultMap.put("nightIcon", nightMap.get("nightIcon"));
            }
        } else {
            // 日间
            Map dayMap = (Map) data.get("day");
            if (Objects.nonNull(dayMap)) {
                if (Objects.nonNull(dayMap.get("handerImg"))) {
                    resultMap.put("handerImg", dayMap.get("handerImg"));
                }
                if (Objects.nonNull(dayMap.get("cardUseScence"))) {
                    resultMap.put("cardUseScence", dayMap.get("cardUseScence"));
                }
            }
            // 只有在日间时段才处理夜间预告文案
            // 判断当前时间是否处于夜间预告时间内
            param.put("type", "chechCurrentTimeAtNightAdviceNotice");
            checkMap = (Map) vegaService.executeScript("GetNightTimePeriod", param);
            checked = (Boolean) checkMap.get("result");
            if (checked) {
                // 构造夜间预告文案
                if (Objects.nonNull(dayMap.get("adviceNotice"))) {
                    String adviceNotice = dayMap.get("adviceNotice") as String;
                    // 查询夜间起止小时数
                    param.put("type", "getNightHourPerios");
                    List<Integer> nightHourPeriosList = (List<Integer>) vegaService.executeScript("GetNightTimePeriod", param);
                    adviceNotice = adviceNotice.replace("{startHour}", String.valueOf(nightHourPeriosList.get(0)));
                    adviceNotice = adviceNotice.replace("{endHour}", String.valueOf(nightHourPeriosList.get(1)));
                    resultMap.put("adviceNotice", adviceNotice);
                }
                if (Objects.nonNull(dayMap.get("adviceIcon"))) {
                    resultMap.put("adviceIcon", dayMap.get("adviceIcon"));
                }
            }

        }
        return resultMap;
    }
}
