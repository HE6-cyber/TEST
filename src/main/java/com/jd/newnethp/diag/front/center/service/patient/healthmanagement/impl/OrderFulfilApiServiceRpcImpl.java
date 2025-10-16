package com.jd.newnethp.diag.front.center.service.patient.healthmanagement.impl;

import com.jd.health.management.platform.employee.export.dto.AppOrderDetailDTO;
import com.jd.health.management.platform.employee.export.dto.UserRightInfoDTO;
import com.jd.health.management.platform.employee.export.dto.UserServiceInfoDTO;
import com.jd.health.management.platform.employee.export.param.OrderQueryParam;
import com.jd.health.management.platform.employee.export.service.OrderFulfilApiService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.healthmanagement.OrderFulfilApiServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 健管-订单履约接口实现
 *
 * @author chenweixu3
 * @date 2021-06-03 15:27
 */
@Service
public class OrderFulfilApiServiceRpcImpl implements OrderFulfilApiServiceRpc {

    private final Logger logger = LogUtil.getLogger(OrderFulfilApiServiceRpcImpl.class);

    @Autowired
    private OrderFulfilApiService orderFulfilApiService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderFulfilApiServiceRpcImpl.queryServiceListByOrder", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserServiceInfoDTO> queryServiceListByOrder(String userPin, Long orderId) {
        logger.info("OrderFulfilApiServiceRpcImpl-->queryServiceListByOrder rpc userPin={}, orderId={}", userPin, orderId);
        JsfResult<List<UserServiceInfoDTO>> result = orderFulfilApiService.queryServiceListByOrder(userPin, orderId);
        logger.info("OrderFulfilApiServiceRpcImpl-->queryServiceListByOrder rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderFulfilApiServiceRpcImpl.queryRightInfoListByOrder", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserRightInfoDTO> queryRightInfoListByOrder(String userPin, Long orderId) {
        logger.info("OrderFulfilApiServiceRpcImpl-->queryRightInfoListByOrder rpc userPin={}, orderId={}", userPin, orderId);
        JsfResult<List<UserRightInfoDTO>> result = orderFulfilApiService.queryRightInfoListByOrder(userPin, orderId);
        logger.info("OrderFulfilApiServiceRpcImpl-->queryRightInfoListByOrder rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderFulfilApiServiceRpcImpl.queryOrderDetailByOrder", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AppOrderDetailDTO queryOrderDetailByOrder(OrderQueryParam queryParam) {
        logger.info("OrderFulfilApiServiceRpcImpl->queryOrderDetailByOrder,orderid={},queryParam={}", queryParam.getOrderId(), JsonUtil.toJSONString(queryParam));
        JsfResult<AppOrderDetailDTO> jsfResult = orderFulfilApiService.queryOrderDetailByOrder(queryParam);
        logger.info("OrderFulfilApiServiceRpcImpl->queryOrderDetailByOrder,jsfResult={}",JsonUtil.toJSONString(jsfResult));
        if (jsfResult == null){
            return null;
        }
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }
}