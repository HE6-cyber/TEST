package com.jd.newnethp.diag.front.center.service.commonlist.modulecheck.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleCheckConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.modulecheck.ParamChecker;
import com.jd.newnethp.vega.core.VegaEngine;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 通用参数校验器(faas)
 * @author chenweixu3
 * @date 2023/3/21 9:45 PM
 **/
@Slf4j
@Service("commonFaasParamChecker")
public class CommonFaasParamChecker implements ParamChecker {

    @Autowired
    private VegaEngine vegaEngine;

    @Override
    @JProfiler(jKey = "ParamChecker.CommonFaasParamChecker", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void checkParam(ModuleCheckConfig moduleCheckConfig, ListBaseContext context) {
        log.debug("CommonFaasParamChecker#checkParam -> moduleCheckConfig={}, context={}", JsonUtil.toJSONString(moduleCheckConfig), JsonUtil.toJSONString(context));
        if (Objects.isNull(context) || Objects.isNull(moduleCheckConfig) || StringUtil.isBlank(moduleCheckConfig.getBean().getFaasBeanName())) {
            return;
        }
        VegaEngineRequest vegaRequest = new VegaEngineRequest.Builder()
                .scriptId(moduleCheckConfig.getBean().getFaasBeanName())
                .addVariable("context", context)
                .addVariable("moduleCheckConfig", moduleCheckConfig)
                .build();
        try {
            Object evaluate = vegaEngine.evaluate(vegaRequest);
            log.info("CommonFaasParamChecker#checkParam -> faasBeanName={}, evaluate={}", moduleCheckConfig.getBean().getFaasBeanName(), JsonUtil.toJSONString(evaluate));
        } catch (Throwable t) {
            BusinessException businessException = getBusinessException(t);
            if (Objects.nonNull(businessException)) {
                log.error("CommonFaasParamChecker#checkParam -> has business error", t);
                throw businessException;
            }
            log.error("CommonFaasParamChecker#checkParam -> has unknown error", t);
            throw t;
        }
    }

    private BusinessException getBusinessException(Throwable throwable) {
        if (Objects.isNull(throwable)) {
            return null;
        }
        if (throwable instanceof BusinessException) {
            return (BusinessException) throwable;
        } else {
            return getBusinessException(throwable.getCause());
        }
    }

}