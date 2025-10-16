package com.jd.newnethp.diag.front.center.service.rpc.laputa.impl;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.newnethp.diag.front.center.service.rpc.laputa.LaputaBaseServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.laputa.biz.client.dto.MedicationHistoryDTO;
import com.jdh.laputa.biz.client.jsf.LaputaBaseService;
import com.jdh.laputa.biz.client.res.JsfResult;
import com.jdh.laputa.biz.client.res.MedicationHistoryReq;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 查询用户历史购药信息RPC实现
 * @author pengdeman
 */
@Slf4j
@Service
public class LaputaBaseServiceRpcImpl implements LaputaBaseServiceRpc {

    @Autowired
    private LaputaBaseService laputaBaseService;


    @Override
    @JProfiler(jKey = "rpc.laputaBaseService.queryMedicationHistoryList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MedicationHistoryDTO> queryMedicationHistoryList(MedicationHistoryReq medicationHistoryReq) {
        try {
            log.info("LaputaBaseServiceRpcImpl->queryMedicationHistoryList->medicationHistoryReq={}", JSON.toJSONString(medicationHistoryReq));
            JsfResult<List<MedicationHistoryDTO>> rpcResult = laputaBaseService.queryMedicationHistoryList(medicationHistoryReq);
            log.info("LaputaBaseServiceRpcImpl->queryMedicationHistoryList->rpcResult={}", JSON.toJSONString(rpcResult));
            if (Objects.nonNull(rpcResult) && rpcResult.getCode() == 0) {
                return rpcResult.getData();
            }
        } catch (Exception e) {
            log.error("LaputaBaseServiceRpcImpl->queryMedicationHistoryList->error=", e);
            Profiler.businessAlarm("UmpCustom_laputaBaseService.queryMedicationHistoryList_error", String.format("查询用户历史购药信息RPC异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }
}
