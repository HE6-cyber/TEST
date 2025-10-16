package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitDiagLimit
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 卡片展示规则检查器：检查没有免费提单次数
 * @author zhangyafeng1
 * @date 2023-10-13 12:02
 */
@Deprecated
class FrontFassCheckHaveNotRemaingFreeSubmitOrderNumCheckCardShowRuleServiceScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassCheckHaveNotRemaingFreeSubmitOrderNumCheckCardShowRuleServiceScript.class);

    @Autowired
    private VegaService vegaService;

    @Override
    Object run(Binding binding) {

        logger.info("FrontFassCheckHaveNotRemaingFreeSubmitOrderNumCheckCardShowRuleServiceScript->run,binding:{}", JsonUtil.toJSONString(binding));
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam;
        logger.info("FrontFassCheckHaveNotRemaingFreeSubmitOrderNumCheckCardShowRuleServiceScript->run,submitOrdersCardParam:{}", JsonUtil.toJSONString(submitOrdersCardParam));
        SubmitOrderCardInfo cardConfigInfo = binding.getVariable("cardConfigInfo") as SubmitOrderCardInfo;
        logger.info("FrontFassCheckHaveNotRemaingFreeSubmitOrderNumCheckCardShowRuleServiceScript->run,cardConfigInfo:{}", JsonUtil.toJSONString(cardConfigInfo));


        Map param = new HashMap();
        param.put("pin", submitOrdersCardParam.getUserPin());
        param.put("businessScene", cardConfigInfo.getScene());
        param.put("diagSubmitLimitType", 1);
        logger.info("FrontFassCheckHaveNotRemaingFreeSubmitOrderNumCheckCardShowRuleServiceScript->run,param:{}", JsonUtil.toJSONString(param));
        SubmitDiagLimit limit = (SubmitDiagLimit) vegaService.executeScript("FrontFassGetRemainingSubmitOrderNumScript", param);
        Boolean haveRemainingFreeSubmitOrderNum = Objects.nonNull(limit) && Objects.nonNull(limit.getRemainingNum()) && limit.getRemainingNum() > 0;
        return !haveRemainingFreeSubmitOrderNum;

    }
}
