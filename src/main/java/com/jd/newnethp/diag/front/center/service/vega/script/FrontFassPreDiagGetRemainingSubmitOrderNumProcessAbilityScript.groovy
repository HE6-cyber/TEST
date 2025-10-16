package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant
import com.jd.newnethp.diag.front.center.service.rpc.trade.SubmitDiagLimitManagerExportRpc
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitDiagLimit
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.util.concurrent.ConcurrentHashMap;

/**
 * 导诊语检查获取剩余可提单次数
 * @author zhangyafeng1
 * @date 2023-10-12 19:06
 */
class FrontFassPreDiagGetRemainingSubmitOrderNumProcessAbilityScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassPreDiagGetRemainingSubmitOrderNumProcessAbilityScript.class);

    @Autowired
    private VegaService vegaService;

    @Autowired
    private SubmitDiagLimitManagerExportRpc submitDiagLimitManagerExportRpc;

    @Override
    Object run(Binding binding) {
        JSONObject configJson = null;
        if (binding.hasVariable("config")) {
            configJson = binding.getVariable("config") as JSONObject;
        }
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        logger.info("FrontFassPreDiagGetRemainingSubmitOrderNumProcessAbilityScript->run,config:{}, preDiagGuideContext:{}", configJson.toJSONString(), JsonUtil.toJSONString(preDiagGuideContext));
        if (Objects.nonNull(configJson)) {
            JSONObject ablityJson = configJson.getJSONObject(PreDiagGuideConstant.ABILITY);
            Integer businessScene = ablityJson.getInteger("businessScene");
            Integer diagSubmitLimitType = ablityJson.getInteger("diagSubmitLimitType");

            Map param = new HashMap();
            param.put("pin", preDiagGuideContext.getUserPin());
            param.put("businessScene", businessScene);
            param.put("diagSubmitLimitType", diagSubmitLimitType);
            SubmitDiagLimit limit = (SubmitDiagLimit) vegaService.executeScript("FrontFassGetRemainingSubmitOrderNumScript", param);
            Map map = new ConcurrentHashMap();
            map.put("remainingSubmitOrderNum", limit.getRemainingNum());

            return map;
        }

        return false;
    }
}
