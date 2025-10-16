package com.jd.newnethp.diag.front.center.service.rpc.medicine.impl;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.BPDrugSkuQueryExportRpc;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.content.common.exception.BusinessErrorCode;
import com.jdh.medicine.instrument.platform.base.common.standard.Result;
import com.jdh.medicine.instrument.platform.export.base.ClientInfo;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.query.DrugConvertToSkuQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.query.SkuToDrugQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.result.DrugSkuSimpleDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.result.SkuIdAndDrugDTO;
import com.jdh.medicine.instrument.platform.export.medicine.export.drugSku.BPDrugSkuQueryExport;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 药品SKU查询RPC接口实现
 * @author pengdeman
 */
@Slf4j
@Service
public class BPDrugSkuQueryExportRpcImpl implements BPDrugSkuQueryExportRpc {

    @Autowired
    private BPDrugSkuQueryExport bpDrugSkuQueryExport;

    @Override
    public Map<Long, List<DrugSkuSimpleDTO>> drugConvertToSku(DrugConvertToSkuQueryDTO drugConvertToSkuQuery, String userPin) {
        try {
            log.info("BPDrugSkuQueryExportRpcImpl->drugConvertToSku->drugConvertToSkuQuery={}", JSON.toJSONString(drugConvertToSkuQuery));
            ClientInfo clientInfo = new ClientInfo(FrontConstant.JDOS_APP_NAME, FrontConstant.JDOS_APP_NAME, IpUtil.getInet4AddressNoException(), null, null, null, userPin);
            Result<Map<Long, List<DrugSkuSimpleDTO>>> rpcResult = bpDrugSkuQueryExport.drugConvertToSku(clientInfo, drugConvertToSkuQuery);
            log.info("BPDrugSkuQueryExportRpcImpl->drugConvertToSku->rpcResult={}", JSON.toJSONString(rpcResult));
            if (Objects.nonNull(rpcResult) && BusinessErrorCode.SUCCESS.getCode().equals(rpcResult.getCode())) {
                return rpcResult.getData();
            }
        } catch (Exception e) {
            log.error("BPDrugSkuQueryExportRpcImpl->drugConvertToSku->error=", e);
            Profiler.businessAlarm("UmpCustom_bpDrugSkuQueryExport.drugConvertToSku_error", String.format("查询用户历史购药信息RPC异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    /**
     * 根据skuId集合查询药品信息
     *
     * @param skuToDrugQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.medicine.impl.BPDrugSkuQueryExportRpcImpl.getDrugInfoBySkuIdSet")
    public List<SkuIdAndDrugDTO> getDrugInfoBySkuIdSet(SkuToDrugQueryDTO skuToDrugQueryDTO) {
        log.info("BPDrugSkuQueryExportRpcImpl-->getDrugInfoBySkuIdSet start, skuToDrugQueryDTO={}", JsonUtil.toJSONString(skuToDrugQueryDTO));
        try{
            ClientInfo clientInfo = new ClientInfo(FrontConstant.JDOS_APP_NAME, FrontConstant.JDOS_APP_NAME, IpUtil.getInet4AddressNoException(), null, null, null, null);
            Result<List<SkuIdAndDrugDTO>> result = bpDrugSkuQueryExport.getDrugInfoBySkuIdSet(clientInfo, skuToDrugQueryDTO);
            log.info("BPDrugSkuQueryExportRpcImpl-->getDrugInfoBySkuIdSet end, result={}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                return null;
            }
            return result.getData();
        }catch (Throwable t){
            log.error("BPDrugSkuQueryExportRpcImpl-->getDrugInfoBySkuIdSet 业务异常, exception:", t);
        }
        return null;
    }
}
