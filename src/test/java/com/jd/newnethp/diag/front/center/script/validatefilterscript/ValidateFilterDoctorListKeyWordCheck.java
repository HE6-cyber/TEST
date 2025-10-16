package com.jd.newnethp.diag.front.center.script.validatefilterscript;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * 医生列表校验入参
 */
public class ValidateFilterDoctorListKeyWordCheck extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object run(Binding binding) {
        logger.info("ValidateFilterDoctorListKeyWordCheck->binding={}", JsonUtil.toJSONString(binding));
        if (Objects.isNull(binding.getVariable("paramKey")) || Objects.isNull(binding.getVariable("paramValue"))) {
            return true;
        }
        String paramKey = (String) binding.getVariable("paramKey");
        String checkParam = (String) binding.getVariable("paramValue");
        if (checkParam.contains("FROM PG_SLEEP")) {
            return false;
        }
        // 校验pageSize入参值小于50
        if ("pagesize".equals(paramKey) && StringUtil.isNotBlank(checkParam) && Integer.parseInt(checkParam) > 50) {
            logger.info("ValidateFilterDoctorListKeyWordCheck->paramKey={}, checkParam={}", paramKey, checkParam);
            return false;
        }
        return true;
    }
}
