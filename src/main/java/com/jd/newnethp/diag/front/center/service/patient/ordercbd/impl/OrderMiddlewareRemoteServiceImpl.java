package com.jd.newnethp.diag.front.center.service.patient.ordercbd.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.patient.ordercbd.OrderMiddlewareRemoteService;
import com.jd.order.sdk.domain.param.ClientInfo;
import com.jd.order.sdk.domain.param.OrderInfoQueryVoParam;
import com.jd.order.sdk.domain.result.OrderInfoQueryResult;
import com.jd.order.sdk.export.QueryOrderInfoService;
import com.jd.tp.common.i18n.Language;
import com.jd.tp.common.masterdata.BU;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * Class OrderMiddlewareRemoteServiceImpl
 * <p>
 * http://cjg.jd.com/web/#!/method/17530?interface=com.jd.order.sdk.export.QueryOrderInfoService&name=queryOrderInfo
 * https://cf.jd.com/pages/viewpage.action?pageId=167667682
 *
 * @author jinxin25
 * @date 2019-12-20
 */
@Service
public class OrderMiddlewareRemoteServiceImpl implements OrderMiddlewareRemoteService {

    /**
     * 日志
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * queryOrderInfoService
     */
    @Resource
    private QueryOrderInfoService queryOrderInfoService;

    @Value("${com.jd.order.sdk.export.QueryOrderInfoService.interface.token}")
    private String token;

    /**
     * Method getOrderData
     * @param orderId
     * @param pin
     *
     * @return Map<String, Object>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-OrderMiddlewareRemoteServiceImpl.getOrderData", mState = {JProEnum.TP, JProEnum.FunctionError})
    public OrderInfoQueryResult getOrderData(String pin, Long orderId) {

        OrderInfoQueryVoParam orderInfoQueryVoParam = new OrderInfoQueryVoParam();
        orderInfoQueryVoParam.setPin(pin);
        orderInfoQueryVoParam.setBiz(1);
        orderInfoQueryVoParam.setBuId(BU.JD_COM.getId());
        orderInfoQueryVoParam.setLanguage(Language.ZH_CN.code());

        orderInfoQueryVoParam.setOrderId(String.valueOf(orderId));

        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setServerIP(IpUtil.getInet4AddressNoException());
        clientInfo.setUserIP(IpUtil.getInet4AddressNoException());
        clientInfo.setSystemName(FrontConstant.JDOS_APP_NAME);
        clientInfo.setToken(token);
        orderInfoQueryVoParam.setClientInfo(clientInfo);

        try {
            logger.info("OrderMiddlewareRemoteServiceImpl->getOrderData,param:{}", JsonUtil.toJSONString(orderInfoQueryVoParam));
            OrderInfoQueryResult orderInfoQueryResult = queryOrderInfoService.queryOrderInfo(orderInfoQueryVoParam);
            logger.info("OrderMiddlewareRemoteServiceImpl->getOrderData,result:{}", JsonUtil.toJSONString(orderInfoQueryResult));
            return orderInfoQueryResult;
        } catch (Throwable e) {
            logger.error("OrderMiddlewareRemoteServiceImpl->getOrderData,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "查询中台订单信息异常");
    }
}
