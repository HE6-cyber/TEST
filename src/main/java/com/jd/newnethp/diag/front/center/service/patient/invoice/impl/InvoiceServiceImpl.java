package com.jd.newnethp.diag.front.center.service.patient.invoice.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.fms.ivcsbd.common.enums.CheckSourceIdEnum;
import com.jd.fms.ivcsbd.common.enums.InvoiceInfoIvcStatusEnum;
import com.jd.fms.ivcsbd.domain.base.RpcResult;
import com.jd.fms.ivcsbd.domain.dto.OrderCheckResult;
import com.jd.fms.ivcsbd.domain.jsf.OrderCheckQuery;
import com.jd.fms.ivcsbd.jsf.InvoiceOrderCheckJsfService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.ttl.LogIdTtlCallable;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.invoice.InvoiceService;
import com.jd.newnethp.diag.front.center.service.patient.ordercbd.OrderMiddlewareRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.ordercbd.impl.LoadOrderDataTask;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.order.sdk.domain.result.OrderInfoQueryResult;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Class InvoiceServiceImpl
 * 发票信息查询接口
 *
 * @author jinxin25
 * @date 2019-08-05
 */
@Service
public class InvoiceServiceImpl implements InvoiceService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(InvoiceServiceImpl.class);

    /**
     * Field invoiceOrderCheckJsfService
     */
    @Resource
    private InvoiceOrderCheckJsfService invoiceOrderCheckJsfService;

    /**
     * findInvoiceInfoByOrderIds 接口成功code
     */
    private static final String CODE_SUCCESS_FINDINVOICEINFOBYORDERIDS = "success";

    /**
     * findInvoiceInfoByOrderIds 查询结果为空 msg
     */
    private static final String MSG_EMPTY_FINDINVOICEINFOBYORDERIDS = "查询结果为空";

    /**
     * 自营订单 pc端 发票详情链接
     */
    private static String URL_PROPRIETARY_PC = "//myivc.jd.com/fpzz/ivcLand.action?orderId=%s&tagStr=%s";

    /**
     * 自营订单 app端 发票详情链接
     */
    private static String URL_PROPRIETARY_APP = "//myivc.jd.com/appFpzz/appIvcLand.action?orderId=%s&tagStr=%s";

    /**
     * threadPoolTaskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * orderMiddlewareRemoteService
     */
    @Resource
    private OrderMiddlewareRemoteService orderMiddlewareRemoteService;

    /**
     * Method findInvoiceInfoByOrderIds
     * 根据订单Id查询发票详情
     *
     * @param queryParams of type String
     *
     * @return RpcResult
     */
    @Override
    @JProfiler(jKey = "front.rpc.InvoiceServiceImpl.findInvoiceInfoByOrderIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<OrderCheckResult> findInvoiceInfoByOrderIds(String queryParams) {

        logger.info("InvoiceServiceImpl->findInvoiceInfoByOrderIds,queryParams:{}", queryParams);
        try {
            RpcResult rpcResult = invoiceOrderCheckJsfService.checkOrderIvcLand(queryParams);
            logger.info("InvoiceServiceImpl->findInvoiceInfoByOrderIds,rpc result:{}", JsonUtil.toJSONString(rpcResult));
            if (rpcResult != null) {
                if (CODE_SUCCESS_FINDINVOICEINFOBYORDERIDS.equals(rpcResult.getCode()) &&
                        !StringUtil.isEmpty(rpcResult.getData()) &&
                        !MSG_EMPTY_FINDINVOICEINFOBYORDERIDS.equals(rpcResult.getResult())) {
                    List<OrderCheckResult> list = JsonUtil.parseObject(rpcResult.getData(), new TypeReference<List<OrderCheckResult>>(){});
                    if(!CollectionUtil.isEmpty(list)) {
                        return list;
                    }
                    return null;
                }
            }
        } catch (Throwable e) {
            logger.error("InvoiceServiceImpl->findInvoiceInfoByOrderIds,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "RPC查询发票信息异常");
    }

    /**
     * Method findOrderInvoiceUrl
     * 根据多个问诊单查询 发票链接
     *
     * @param orderIds
     * @param channel
     * @return Map<Long, String>
     */
    @Override
    public Map<Long, String> findOrderInvoiceUrl(String pin, List<Long> orderIds, Integer channel) {

        if (CollectionUtil.isEmpty(orderIds) || channel == null) {
            logger.warn("InvoiceServiceImpl->findOrderInvoiceUrl,请求参数不合法");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID, "请求参数不合法");
        }
        Map<Long, String> map = new HashMap<>();

        List<OrderCheckQuery> queryList = buildQueryList(orderIds, pin);

        List<OrderCheckResult> invoiceInfos = findInvoiceInfoByOrderIds(JsonUtil.toJSONString(queryList));
        if(CollectionUtil.isEmpty(invoiceInfos)) {
            return map;
        }
        for (OrderCheckResult invoiceInfo : invoiceInfos) {
            if(invoiceInfo != null && InvoiceInfoIvcStatusEnum.OPENED.getValue().equals(invoiceInfo.getIvcLandStatus())) {
                String url = buildInvoiceViewUrl(invoiceInfo.getOrderId(), channel, invoiceInfo.getIvcLandTagStr());
                if(!StringUtil.isEmpty(url)) {
                    map.put(Long.valueOf(invoiceInfo.getOrderId()), url);
                }
            }
        }
        return map;
    }

    /**
     * Method buildInvoiceViewUrl
     *
     * @param channel of type Integer
     * @param orderId
     * @param ivcLandTagStr
     * @return String
     */
    private String buildInvoiceViewUrl(String orderId, Integer channel, String ivcLandTagStr) {
        // 1=自营，2=pop
        // 只返自营
        if (!StringUtil.isEmpty(ivcLandTagStr)) {
            if (DiagChannelEnum.PC.getChannel().equals(channel)) {
                return String.format(URL_PROPRIETARY_PC, orderId, ivcLandTagStr);
            } else {
                return String.format(URL_PROPRIETARY_APP, orderId, ivcLandTagStr);
            }
        }
        return null;
    }

    /**
     * Method buildOrderCheckQuery
     *
     * @param orderData of type OrderInfoQueryResult
     * @return OrderCheckQuery
     */
    private OrderCheckQuery buildOrderCheckQuery(OrderInfoQueryResult orderData) {
        try {
            OrderCheckQuery orderCheckQuery = new OrderCheckQuery();
            // 订单号 1
            orderCheckQuery.setOrderId(orderData.getId());
            // 机构号 1
            orderCheckQuery.setOrgId(orderData.getBaseInfoVo().getIdCompanyBranch());
            // 订单类型 1 135
            orderCheckQuery.setOrderType(orderData.getBaseInfoVo().getOrderType());
            // 订单标记 1
            orderCheckQuery.setSendPay(orderData.getBaseInfoVo().getSendPay());
            // 是否取消 1
            orderCheckQuery.setYn(orderData.getOrderStatusInfoVo().getYn());
            // 发票状态
            orderCheckQuery.setIdInvoicePutType(orderData.getBaseInfoVo().getInvoiceVos().get(0).getIdInvoiceState());
            // 发票类型
            orderCheckQuery.setIdInvoiceType(Integer.valueOf(orderData.getBaseInfoVo().getInvoiceVos().get(0).getIdInvoiceType()));
            // 下单时间 1
            orderCheckQuery.setOrderDate(new Date(orderData.getDisplayPayInfoVo().getDateSubmit()));
            // 商家编号 1
            orderCheckQuery.setVenderId(orderData.getRelationVo().getVenderIds().get(0));
            // 订单状态 1
            orderCheckQuery.setOrderState(orderData.getOrderStatusInfoVo().getOrderState());
            // sourceId
            orderCheckQuery.setSourceId(CheckSourceIdEnum.YILIAO.getValue());
            return orderCheckQuery;
        } catch (Exception e) {
            logger.error("InvoiceServiceImpl->buildOrderCheckQuery,cause error", e);
        }
        return null;
    }

    /**
     * Method buildQueryList
     *
     * @param orderIds of type List<Long>
     * @param userPin of type String
     * @return List<OrderCheckQuery>
     */
    private List<OrderCheckQuery> buildQueryList(List<Long> orderIds, String userPin) {

        List<OrderCheckQuery> list = new ArrayList<>();
        CountDownLatch countDownLatch = new CountDownLatch(orderIds.size());
        List<Future<OrderInfoQueryResult>> resultList = new ArrayList<>();
        for (Long orderId : orderIds) {
            Future<OrderInfoQueryResult> future = threadPoolTaskExecutor.submit(FrontCallable.get(new LoadOrderDataTask(userPin, orderId, orderMiddlewareRemoteService, countDownLatch)));
            resultList.add(future);
        }
        try {
            countDownLatch.await(2, TimeUnit.SECONDS);
            for (Future<OrderInfoQueryResult> future : resultList) {
                if(future != null && future.get() != null) {
                    OrderCheckQuery orderCheckQuery = buildOrderCheckQuery(future.get());
                    if(orderCheckQuery != null) {
                        list.add(orderCheckQuery);
                    }
                }
            }
        } catch (Exception e) {
        }
        return list;
    }
}



























