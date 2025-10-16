package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.service.rpc.trade.SubmitDiagLimitManagerExportRpc
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitDiagLimit
import com.jd.newnethp.trade.center.export.core.param.limit.SubmitDiagLimitParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 获取剩余可提单次数
 * @author zhangyafeng1
 * @date 2023-10-13 11:55
 */
class FrontFassGetRemainingSubmitOrderNumScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetRemainingSubmitOrderNumScript.class);

    @Autowired
    private SubmitDiagLimitManagerExportRpc submitDiagLimitManagerExportRpc;

    @Override
    Object run(Binding binding) {
        logger.info("FrontFassGetRemainingSubmitOrderNumScript->run,binding:{}", JsonUtil.toJSONString(binding));
        String pin = binding.getVariable("pin") as String;
        Integer businessScene = binding.getVariable("businessScene") as Integer;
        Integer diagSubmitLimitType = binding.getVariable("diagSubmitLimitType") as Integer;

        SubmitDiagLimitParam param = new SubmitDiagLimitParam();
        param.setUserPin(pin);
        param.setBusinessScene(businessScene);
        param.setDiagSubmitLimitType(diagSubmitLimitType);
        SubmitDiagLimit limit = submitDiagLimitManagerExportRpc.querySubmitDiagLimit(param);
        logger.info("FrontFassGetRemainingSubmitOrderNumScript->run,limit:{}", JsonUtil.toJSONString(limit));

        return limit;
    }
}
