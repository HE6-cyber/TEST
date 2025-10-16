package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.JmiDiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.JmiDiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.JmiDiagInfoParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.trade.client.core.service.JmiDiagInfoQueryExport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 获取订单详情页地址
 * author zhangshaodi
 *
 * @date 2022/12/31 17:38
 */
@Slf4j
@Service
public class JmiDiagInfoQueryExportRpcImpl implements JmiDiagInfoQueryExportRpc {
    @Autowired
    private JmiDiagInfoQueryExport jmiDiagInfoQueryExport;
    @Override
    @JProfiler(jKey = "com.jdh.nethp.trade.client.core.service.JmiDiagInfoQueryExport.queryOrderDetailUrl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String queryOrderDetailUrl(Long orderId) {
        try {
            log.info("JmiDiagInfoQueryExportRpcImpl->queryOrderDetailUrl orderId={}", orderId);
            JmiDiagInfoParam jmiDiagInfoParam = new JmiDiagInfoParam();
            jmiDiagInfoParam.setOrderId(orderId);
            Result<JmiDiagInfoDTO> jmiDiagInfoDTOResult = jmiDiagInfoQueryExport.queryOrderDetailUrl(new NhpClientInfo(), jmiDiagInfoParam);
            log.info("JmiDiagInfoQueryExportRpcImpl->queryOrderDetailUrl jmiDiagInfoDTOResult={}", JsonUtil.toJSONString(jmiDiagInfoDTOResult));
            if (jmiDiagInfoDTOResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jmiDiagInfoDTOResult.getCode()) && jmiDiagInfoDTOResult.getData() != null){
                return jmiDiagInfoDTOResult.getData().getOrderDetailUrl();
            }
        }catch (Exception e){
            log.error("JmiDiagInfoQueryExportRpcImpl->queryOrderDetailUrl error",e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
    @Override
    @JProfiler(jKey = "com.jdh.nethp.trade.client.core.service.JmiDiagInfoQueryExport.queryOrderDetailUrlByConfig", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String queryOrderDetailUrl(Long orderId,String config) {
        try {
            log.info("JmiDiagInfoQueryExportRpcImpl->queryOrderDetailUrl orderId={}, config={}", orderId,config);
            JmiDiagInfoParam jmiDiagInfoParam = new JmiDiagInfoParam();
            jmiDiagInfoParam.setOrderId(orderId);
            jmiDiagInfoParam.setConfig(config);
            Result<JmiDiagInfoDTO> jmiDiagInfoDTOResult = jmiDiagInfoQueryExport.queryOrderDetailUrl(new NhpClientInfo(), jmiDiagInfoParam);
            log.info("JmiDiagInfoQueryExportRpcImpl->queryOrderDetailUrl jmiDiagInfoDTOResult={}", JsonUtil.toJSONString(jmiDiagInfoDTOResult));
            if (jmiDiagInfoDTOResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jmiDiagInfoDTOResult.getCode()) && jmiDiagInfoDTOResult.getData() != null){
                return jmiDiagInfoDTOResult.getData().getOrderDetailUrl();
            }
        }catch (Exception e){
            log.error("JmiDiagInfoQueryExportRpcImpl->queryOrderDetailUrl error",e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
