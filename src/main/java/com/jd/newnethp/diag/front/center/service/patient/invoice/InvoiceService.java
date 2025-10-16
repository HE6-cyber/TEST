package com.jd.newnethp.diag.front.center.service.patient.invoice;

import com.jd.fms.ivcsbd.domain.dto.OrderCheckResult;

import java.util.List;
import java.util.Map;

/**
 * Interface InvoiceService
 * 发票信息查询接口
 * https://cf.jd.com/pages/viewpage.action?pageId=202846019
 *
 * @author jinxin25
 * @date 2019-08-05
 */
public interface InvoiceService {

    /**
     * Method findInvoiceInfoByOrderIds
     * 根据订单Id查询发票详情
     *
     * @param queryParams of type String
     * @return RpcResult
     */
    List<OrderCheckResult> findInvoiceInfoByOrderIds(String queryParams);

    /**
     * Method findOrderInvoiceUrl
     * 根据多个问诊单查询 发票链接
     *
     * @param orderIds
     * @param channel
     * @return Map<Long, String>
     */
    Map<Long, String> findOrderInvoiceUrl(String pin, List<Long> orderIds, Integer channel);
}
