package com.jd.newnethp.diag.front.center.service.rpc.datacenter.impl;

import com.jd.crm.csms.facade.jsf.domain.CustomerLevelVo;
import com.jd.crm.csms.facade.jsf.domain.CustomerVo;
import com.jd.crm.csms.facade.jsf.domain.JsfCsmsResponse;
import com.jd.crm.csms.facade.jsf.service.JsfCsmsQueryService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.ExceptionMethodCloseService;
import com.jd.newnethp.diag.front.center.service.rpc.datacenter.DataCenterRemoteServiceRpc;
import com.jd.risk.riskservice.v2.RiskQueryService;
import com.jd.risk.riskservice.v2.vo.QueryRequest;
import com.jd.risk.riskservice.v2.vo.result.RiskResult;
import com.jd.risk.riskservice.v2.vo.result.StrategyResult;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-05-08 10:49
 */
@Service
public class DataCenterRemoteServiceRpcImpl implements DataCenterRemoteServiceRpc {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Value("${ducc-env}")
    private String env;

    @Resource
    private RiskQueryService riskQueryService;
    @Resource
    private JsfCsmsQueryService jsfCsmsQueryService;
    @Autowired
    private ExceptionMethodCloseService exceptionMethodCloseService;
    @Override
    @JProfiler(jKey = "DataCenterRemoteServiceImpl.queryCsmsInfoByCustomerVo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CustomerLevelVo queryCsmsInfoByCustomerVo(String userPin) {
        try {
            logger.info("DataCenterRemoteServiceImpl-->queryCsmsInfoByCustomerVo userPin={}", userPin);
//            if(exceptionMethodCloseService.exceptionMethodClose("com.jd.crm.csms.facade.jsf.service.JsfCsmsQueryService.queryCsmsInfoByCustomerVo")){
//                return null;
//            }
            CustomerVo customerVo = new CustomerVo();
            customerVo.setCustomerId(userPin);
            customerVo.setSource("newnethpfront");
            customerVo.setIsQueryRisk("1");
            customerVo.setIsQueryStrategy("1");
            logger.info("DataCenterRemoteServiceImpl-->queryCsmsInfoByCustomerVo customerVo={}", JsonUtil.toJSONString(customerVo));
            JsfCsmsResponse jsfCsmsResponse = jsfCsmsQueryService.queryCsmsInfoByCustomerVo(customerVo);
            logger.info("DataCenterRemoteServiceImpl-->queryCsmsInfoByCustomerVo jsfCsmsResponse={}", JsonUtil.toJSONString(jsfCsmsResponse));
            if (jsfCsmsResponse != null && jsfCsmsResponse.isSuccess() && jsfCsmsResponse.getResultDto() != null) {
                CustomerLevelVo customerLevelVo = (CustomerLevelVo) jsfCsmsResponse.getResultDto();
                return customerLevelVo;
            }
        } catch (Exception e) {
            logger.error("DataCenterRemoteServiceImpl-->queryCsmsInfoByCustomerVo exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call jsfCsmsQueryService.queryCsmsInfoByCustomerVo exception");
        }

        return null;
    }

    @Override
    @JProfiler(jKey = "DataCenterRemoteServiceImpl.queryStrategy", mState = {JProEnum.TP, JProEnum.FunctionError})
    public StrategyResult queryStrategy(String userPin) {
        StrategyResult strategy = null;
        try {
            logger.info("DataCenterRemoteServiceImpl-->queryStrategy userPin={}", userPin);
//            if(exceptionMethodCloseService.exceptionMethodClose("com.jd.risk.riskservice.v2.RiskQueryService.queryStrategy")){
//                return null;
//            }

            QueryRequest queryRequest = new QueryRequest();
            queryRequest.setAppName("newnethpfront");
            queryRequest.setPin(userPin);
            String useType = "newnethp";
            if ("yfb".equals(env)) {
                useType = useType + "_pre";
            }
            queryRequest.setUseType(useType);
            queryRequest.setTime(new Date());
            logger.info("DataCenterRemoteServiceImpl-->queryStrategy queryRequest={}", JsonUtil.toJSONString(queryRequest));
            RiskResult<StrategyResult> strategyResultRiskResult = riskQueryService.queryStrategy(queryRequest);
            logger.info("DataCenterRemoteServiceImpl-->queryStrategy strategyResultRiskResult={}", JsonUtil.toJSONString(strategyResultRiskResult));
            if (strategyResultRiskResult.isSuccess() && strategyResultRiskResult.getResult() != null) {
                strategy = strategyResultRiskResult.getResult();
            }
            logger.info("DataCenterRemoteServiceImpl-->queryStrategy strategy={}", strategy);
        } catch (Exception e) {
            logger.error("DataCenterRemoteServiceImpl-->queryStrategy exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call riskQueryService.queryStrategy exception");
        }
        return strategy;
    }
}
