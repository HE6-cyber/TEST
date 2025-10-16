package com.jd.newnethp.diag.front.center.service.rpc.benefical;

import com.jdh.rights.core.servicepack.export.servicepackage.query.ServicePackageSkuBusinessQuery;
import com.jdh.rights.export.servicepack.jo.CooperateServicePackageConfigJo;

import java.util.List;

/**
 * 查权益配置维度数据rpc
 *
 * @author zhangyafeng1
 * @date 2023-11-22 21:21
 */
public interface CooperateServicePackageClientServiceRpc {

    /**
     * 按sku查权益属性
     * @param query
     * @return
     */
    List<CooperateServicePackageConfigJo> queryBySkus(ServicePackageSkuBusinessQuery query);
}
