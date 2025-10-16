package com.jd.newnethp.diag.front.center.service.rpc.benefical.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.CooperateServicePackageClientServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.rights.core.servicepack.export.servicepackage.query.ServicePackageSkuBusinessQuery;
import com.jdh.rights.export.servicepack.jo.CooperateServicePackageConfigJo;
import com.jdh.rights.export.servicepack.service.CooperateServicePackageClientService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 查权益配置维度数据rpc实现
 *
 * @author zhangyafeng1
 * @date 2023-11-22 21:22
 */
@Service
public class CooperateServicePackageClientServiceRpcImpl implements CooperateServicePackageClientServiceRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(CooperateServicePackageClientServiceRpcImpl.class);

    @Autowired
    private CooperateServicePackageClientService cooperateServicePackageClientService;

    /**
     * 按sku查权益属性
     *
     * @param query
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CooperateServicePackageClientServiceRpcImpl.queryBySkus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CooperateServicePackageConfigJo> queryBySkus(ServicePackageSkuBusinessQuery query) {
        logger.info("CooperateServicePackageClientServiceRpcImpl->queryBySkus|query:{}", JsonUtil.toJSONString(query));
        JsfResult<List<CooperateServicePackageConfigJo>> jsfResult = cooperateServicePackageClientService.queryBySkus(query);
        logger.info("CooperateServicePackageClientServiceRpcImpl->queryBySkus|result={}", JsonUtil.toJSONString(jsfResult));
        return jsfResult.getData();
    }
}
