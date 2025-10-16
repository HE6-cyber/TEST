package com.jd.newnethp.diag.front.center.service.rpc.detectuser.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.trade.center.export.detect.DetectUserExport;
import com.jd.medicine.b2c.trade.center.export.detect.param.DetectUserHuYiParam;
import com.jd.medicine.b2c.trade.center.export.domain.detect.DetectUserInfoDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.detectuser.DetectUserExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Objects;

/**
 * 查询受检人信息
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DetectUserExportRpcImpl implements DetectUserExportRpc {

    @Autowired
    private DetectUserExport detectUserExport;

    @Override
    @JProfiler(jKey = "newnethpfront.rpc.detectUserExport.getDetectUserByHuYi", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DetectUserInfoDTO getDetectUserByHuYi(DetectUserHuYiParam param) {
        log.info("DetectUserExportRpcImpl->getDetectUserByHuYi->param={}", JsonUtil.toJSONString(param));
        if (Objects.isNull(param) || Objects.isNull(param.getUserPin())) {
            log.info("DetectUserExportRpcImpl->getDetectUserByHuYi->参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JsfResult<DetectUserInfoDTO> result = detectUserExport.getDetectUserByHuYi(param);
        log.info("DetectUserExportRpcImpl->getDetectUserByHuYi->result:{}", JsonUtil.toJSONString(result));
        if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        log.error("DetectUserExportRpcImpl->getDetectUserByHuYi->error code={}, msg={}", result.getCode(), result.getMsg());
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, result.getMsg());
    }
}
