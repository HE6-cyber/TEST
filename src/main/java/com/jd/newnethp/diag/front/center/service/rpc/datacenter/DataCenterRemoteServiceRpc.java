package com.jd.newnethp.diag.front.center.service.rpc.datacenter;

import com.jd.crm.csms.facade.jsf.domain.CustomerLevelVo;
import com.jd.risk.riskservice.v2.vo.result.StrategyResult;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-05-08 10:36
 */
public interface DataCenterRemoteServiceRpc {


    /**
     * 通过用户pin和系统来源查询标签信息
     * @param userPin
     * @return
     */
    CustomerLevelVo queryCsmsInfoByCustomerVo(String userPin);

    /**
     * RCS风险识别服务
     * @param pin     用户pin
     * @return
     */
    StrategyResult queryStrategy(String pin);
}
