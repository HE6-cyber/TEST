package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.NewUserTagDTO;
import com.jd.newnethp.diag.review.center.export.service.OrderRightsExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Objects;

/**
 * 订单权益检验
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class OrderRightsExportRpcImpl implements OrderRightsExportRpc {

    @Resource
    private OrderRightsExport orderRightsExport;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderRightsExportRpcImpl.whetherNewUser", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NewUserTagDTO whetherNewUser(String userPin, Integer source) {
        RxClientDTO clientInfo = new RxClientDTO();
        clientInfo.setClient("newnethpfront");
        clientInfo.setServerIp(IpUtil.getInet4AddressNoException());
        log.info("OrderRightsServiceImpl->getNewUserRight,before,userPin:{},source:{},clientInfo:{}", userPin, source, JsonUtil.toJSONString(clientInfo));
        Result<NewUserTagDTO> newUserTagDTOResult = orderRightsExport.whetherNewUser(clientInfo, userPin, source);
        log.info("OrderRightsServiceImpl->getNewUserRight,after:{}", JsonUtil.toJSONString(newUserTagDTOResult));
        if (newUserTagDTOResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(newUserTagDTOResult.getCode()) || newUserTagDTOResult.getData() == null) {
            log.error("OrderRightsServiceImpl->getNewUserRight,查询权益失败!");
            return null;
        }
        return newUserTagDTOResult.getData();
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderRightsExportRpcImpl.isNewUser", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isNewUser(String userPin) {
        try {
            RxClientDTO clientInfo = new RxClientDTO();
            clientInfo.setClient("newnethpfront");
            clientInfo.setServerIp(IpUtil.getInet4AddressNoException());
            log.info("OrderRightsServiceImpl->isNewUser,before,userPin:{}", userPin);
            Result<Boolean> result = orderRightsExport.isNewUser(clientInfo, userPin);
            log.info("OrderRightsServiceImpl->isNewUser,result:{}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("OrderRightsExportRpcImpl->isNewUser->error=", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, e.getMessage());
        }
        return false;
    }
}
