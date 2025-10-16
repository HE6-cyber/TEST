package com.jd.newnethp.diag.front.center.service.patient.checkrule.questionnairecheckruleimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.StrategyEnum;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckBlackService;
import com.jd.newnethp.diag.front.center.service.rpc.datacenter.DataCenterRemoteServiceRpc;
import com.jd.risk.riskservice.v2.vo.result.StrategyResult;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/11/7 18:44
 */
@Service("isRiskUser")
public class IsRiskUserImpl implements QuestionnaireCheckBlackService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private DataCenterRemoteServiceRpc dataCenterRemoteServiceRpc;
    @Override
    public Boolean runCheckBlack(String userPin) {
        try {
            StrategyResult strategyResult = dataCenterRemoteServiceRpc.queryStrategy(userPin);
            if (strategyResult != null) {
                //白名单:white  风险:risk 未识别:none
                String strategy = strategyResult.getStrategy();
                if (StrategyEnum.RISK.getType().equals(strategy)) {
                    logger.info("isRiskUser-->queryStrategy risk userPin={}", userPin);
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            logger.error("isRiskUser-->queryStrategy exception");
            return false;
        }
    }
}
