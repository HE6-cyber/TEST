package com.jd.newnethp.diag.front.center.service.script.validaterequest.precheck;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import java.util.HashMap;
import java.util.Map;

/**
 *GetMiniProgramSchemeCode接口参数前置校验
 * @author pengdeman
 */
public class GetMiniProgramSchemeCodePrecheckScript extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        logger.info("GetMiniProgramSchemeCodePrecheckScript->binding={}", JsonUtil.toJSONString(binding));
        try {
            // 白名单配置
            if (binding.hasVariable("agent")) {
                String agent = (String) binding.getVariable("agent");
                if (agent.contains("Bytespider")) {
                    logger.info("GetMiniProgramSchemeCodePrecheckScript->黑名单请求！agent={}", agent);
                    Map<String, Object> result = new HashMap<>();
                    result.put("checkResult", Boolean.FALSE);
                    JsfResult jsfResult = new JsfResult();
                    jsfResult.setCode("202000");
                    jsfResult.setMsg("请求过于频繁");
                    result.put("resultInfo", jsfResult);
                    return result;
                }
            }
        } catch (Exception e) {
            logger.error("GetMiniProgramSchemeCodePrecheckScript error=", e);
        }
        return null;
    }

}