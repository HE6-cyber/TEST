package com.jd.newnethp.diag.front.center.service.rpc.drug.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.medicine.instrument.platform.base.common.standard.Result;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.query.BatchDrugQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.query.DrugDetailInfoQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugInformationDTO;
import com.jdh.medicine.instrument.platform.export.medicine.export.drug.BpDrugInfoExport;
import com.jdh.medicine.instrument.platform.export.medicine.export.drug.BpDrugInfoQueryExport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
@Slf4j
@Service
public class BpDrugInfoExportRpcImpl implements BpDrugInfoExportRpc {

    @Resource
    private BpDrugInfoExport bpDrugInfoExport;

    /**
     * 批量查询药品信息
     */
    @Autowired
    private BpDrugInfoQueryExport bpDrugInfoQueryExport ;


    // todo rpc监控
    @Override
    @JProfiler(jKey = "front.center.BpDrugInfoExportRpcImpl.getBpDrugDetailInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DrugDetailInfoDTO getBpDrugDetailInfo(Long drugSkuId) {
        try {
            DrugDetailInfoQueryDTO dto = new DrugDetailInfoQueryDTO();
            dto.setSkuId(drugSkuId);
            dto.setQueryTextField(true);
            log.info("BpDrugInfoExportRpcImpl->getBpDrugDetailInfo,param={}", JsonUtil.toJSONString(dto));
            Result<DrugDetailInfoDTO> result = bpDrugInfoExport.getBpDrugDetailInfo(RxClientUtil.getMedicineClientInfo(),dto);
            log.info("BpDrugInfoExportRpcImpl->getBpDrugDetailInfo,result={}", JsonUtil.toJSONString(result));
            if(result != null && Objects.equals(result.getCode(), "0000")){
                return result.getData();
            }
        } catch (Exception e) {
            log.error("BpDrugInfoExportRpcImpl->getBpDrugDetailInfo,error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "front.center.BpDrugInfoExportRpcImpl.getBpDrugDetailInfoNew", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DrugDetailInfoDTO getBpDrugDetailInfoNew(DrugDetailInfoQueryDTO dto) {
        try {
            log.info("BpDrugInfoExportRpcImpl->getBpDrugDetailInfoNew,param={}", JsonUtil.toJSONString(dto));
            Result<DrugDetailInfoDTO> result = bpDrugInfoExport.getBpDrugDetailInfo(RxClientUtil.getMedicineClientInfo(),dto);
            log.info("BpDrugInfoExportRpcImpl->getBpDrugDetailInfoNew,result={}", JsonUtil.toJSONString(result));
            if(result != null && Objects.equals(result.getCode(), "0000")){
                return result.getData();
            }
        } catch (Exception e) {
            log.error("BpDrugInfoExportRpcImpl->getBpDrugDetailInfoNew,error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     * 批量查询药品信息
     * @param drugToSkuListParam 批量查询药品信息的参数
     * @return 返回查询到的药品信息列表
     * @throws BusinessException 查询药品信息失败时抛出业务异常
     */
    @Override
    @JProfiler(jKey = "front.center.BpDrugInfoExportRpcImpl.batchQueryDrugInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DrugInformationDTO> batchQueryDrugInfo(BatchDrugQueryDTO drugToSkuListParam) {
        try {
            log.info("BpDrugInfoExportRpcImpl->batchQueryDrugInfo->查询药品信息:drugToSkuListParam:{}", JsonUtil.toJSONString(drugToSkuListParam));
            com.jdh.medicine.instrument.platform.base.common.standard.Result<List<DrugInformationDTO>> result = bpDrugInfoQueryExport.batchQueryDrugInfo(ClientUtil.buildMedicineClientInfo(),drugToSkuListParam);
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                log.error("BpDrugInfoExportRpcImpl->batchQueryDrugInfo->查询药品信息失败.drugToSkuListParam:{},result:{}", JsonUtil.toJSONString(drugToSkuListParam), JsonUtil.toJSONString(result));
                throw new BusinessException(AppBusinessErrorCode.SEARCH_MEDICINE_NULL);
            }
            log.info("BpDrugInfoExportRpcImpl -> batchQueryDrugInfo | 查询药品result:{}", JsonUtil.toJSONString(result.getData()));
            return result.getData();
        } catch (Throwable e) {
            log.error("BpDrugInfoExportRpcImpl -> batchQueryDrugInfo exception", e);
            throw new BusinessException(AppBusinessErrorCode.SEARCH_MEDICINE_NULL);
        }
    }

}
