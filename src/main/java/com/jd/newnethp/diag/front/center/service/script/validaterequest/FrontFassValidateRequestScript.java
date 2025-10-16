package com.jd.newnethp.diag.front.center.service.script.validaterequest;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 所有接口均会进入此脚本进行统一校验
 *
 * @author pengdeman
 */
public class FrontFassValidateRequestScript extends SingletonScript {

    /**
     * 最大页码
     */
    private static final int MAX_PAGE_INDEX = 50;
    /**
     * 最大每页条数
     * NHPF_getSurveyPlanList随访记录列表查询设置的为50
     */
    private static final int MAX_PAGE_SIZE = 50;

    @Autowired
    private VegaService vegaService;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Object run(Binding binding) {
        Map requestParams = binding.getVariables();
        if (MapUtils.isEmpty(requestParams)) {
            return null;
        }
        if (Objects.nonNull(requestParams.get("ip"))) {
            String ip = (String) requestParams.get("ip");
            String ipBlackList = duccUtil.getStringConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "ip_black_list", "");
            if (ipBlackList.contains(ip)) {
                JsfResult jsfResult = new JsfResult();
                jsfResult.setCode("202000");
                jsfResult.setMsg("请求过于频繁");
                return jsfResult;
            }
            if (Objects.equals(ip, "2408:80e0:41fc:0:fe2c:0:3:c30d") || Objects.equals(ip, "116.95.143.5")) {
                JsfResult jsfResult = new JsfResult();
                jsfResult.setCode("202001");
                jsfResult.setMsg("请求过于频繁");
                return jsfResult;
            }
        }
        if (Objects.nonNull(requestParams.get("body"))) {
            try {
                JSONObject jsonObject = JsonUtil.parseObject(requestParams.get("body").toString());
                if (jsonObject.containsKey("pageSize")) {
                    Integer pageSize = jsonObject.getInteger("pageSize");
                    if (pageSize > MAX_PAGE_SIZE) {
                        Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("前置校验异常，查询每页条数过大触发限制, 当前请求每页条数%s, 限制最大支持%s，pin=%s, logId=%s", pageSize, MAX_PAGE_SIZE, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                        JsfResult jsfResult = new JsfResult();
                        jsfResult.setCode("202002");
                        jsfResult.setMsg("参数异常");
                        return jsfResult;
                    }
                }
                if (jsonObject.containsKey("pageIndex")) {
                    Integer pageIndex = jsonObject.getInteger("pageIndex");
                    if (pageIndex > MAX_PAGE_INDEX) {
                        Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("前置校验异常，查询页码过大触发限制, 当前请求页码%s, 限制最大支持%s，pin=%s, logId=%s", pageIndex, MAX_PAGE_INDEX, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                        JsfResult jsfResult = new JsfResult();
                        jsfResult.setCode("202003");
                        jsfResult.setMsg("参数异常");
                        return jsfResult;
                    }
                }
            } catch (Exception e) {
                logger.error("FrontFassValidateRequestScript-> body 数据类型不是map，body={}", requestParams.get("body"));
            }
        }
        // 配置各接口自己的验证脚本
        String validateParamConfig = duccUtil.getStringConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "validate_request_param_config", "");
        if (StringUtils.isNotBlank(validateParamConfig)) {
            Map checkParamConfigMap = JSON.parseObject(validateParamConfig, Map.class);
            String checkParamKey = requestParams.get("interfaceName").toString();
            if (MapUtils.isNotEmpty(checkParamConfigMap) && Objects.nonNull(checkParamConfigMap.get(checkParamKey))) {
                String faasName = checkParamConfigMap.get(checkParamKey).toString();
                Object faasResult = vegaService.executeScript(faasName, requestParams);
                if (Objects.nonNull(faasResult)) {
                    Map<String, Object> faasResultMap = (Map<String, Object>) faasResult;
                    if (MapUtils.isNotEmpty(faasResultMap) && Objects.nonNull(faasResultMap.get("checkResult"))
                            && !(boolean) faasResultMap.get("checkResult") && Objects.nonNull(faasResultMap.get("resultInfo"))) {
                        logger.info("FrontFassValidateRequestScript -> 命中通过脚本校验接口入参逻辑，命中方法={}, 使用脚本={}", checkParamKey, faasName);
                        return faasResultMap.get("resultInfo");
                    }
                }
            }
        }
        return null;
    }
}
