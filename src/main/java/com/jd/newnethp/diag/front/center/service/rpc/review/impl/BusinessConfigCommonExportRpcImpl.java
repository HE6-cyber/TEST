package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.BusinessConfigCommonExportRpc;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonInstRelPropResultDTO;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonQueryPropDTO;
import com.jd.newnethp.diag.review.center.export.service.nethpconfig.BusinessConfigCommonExport;
import com.jd.newnethp.trade.center.export.core.dto.JmiDiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.JmiDiagInfoParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author liliting1
 * @Date 2024/3/8
 * @Description:
 * @Version 1.0
 */
@Slf4j
@Service
public class BusinessConfigCommonExportRpcImpl implements BusinessConfigCommonExportRpc {

    @Resource
    private BusinessConfigCommonExport businessConfigCommonExport;
    @Override
    @JProfiler(jKey = "rpc.review.BusinessConfigCommonExport.queryPropByConfigId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, List<BusinessConfigCommonInstRelPropResultDTO>> queryPropByConfigId(BusinessConfigCommonQueryPropDTO businessConfigCommonQueryPropDTO) {
        try {
            log.info("BusinessConfigCommonExportRpcImpl->queryPropByConfigId rpc-before,param={}", JsonUtil.toJSONString(businessConfigCommonQueryPropDTO));
            Result<Map<String, List<BusinessConfigCommonInstRelPropResultDTO>>> mapResult = businessConfigCommonExport.queryPropByConfigId(ClientUtil.buildNhpClientInfo(), businessConfigCommonQueryPropDTO);
            log.info("BusinessConfigCommonExportRpcImpl->queryPropByConfigId-rpc-after,result={}", JsonUtil.toJSONString(mapResult));
            if (mapResult != null && BusinessErrorCode.SUCCESS.getCode().equals(mapResult.getCode()) && mapResult.getData() != null){
                return mapResult.getData();
            }
        }catch (Exception e){
            log.error("BusinessConfigCommonExportRpcImpl->queryPropByConfigId error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR, String.format("从复诊查询权益配置异常!，logId=%s，param=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(businessConfigCommonQueryPropDTO)));
        }
       return null;
    }
}
