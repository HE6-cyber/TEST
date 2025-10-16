package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceConfigDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceSkuDTO;
import com.jd.newnethp.diag.review.center.export.service.advice.AdviceConfigQueryExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class AdviceConfigQueryExportRpcImpl implements AdviceConfigQueryExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private AdviceConfigQueryExport adviceConfigQueryExport;

    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    @JProfiler(jKey = "rpc.review.AdviceConfigQueryExport.queryAdviceByMaterial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AdviceAssociateDTO> queryAdviceByMaterial(List<AdviceParamDTO> adviceParamDTOS) {
        try {
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            logger.info("AdviceConfigQueryExportRpcImpl->queryAdviceByMaterial,materials={}", JsonUtil.toJSONString(adviceParamDTOS));
            JsfResult<List<AdviceAssociateDTO>> result = adviceConfigQueryExport.queryAdviceByMaterial(rxClientDTO, adviceParamDTOS);
            logger.info("AdviceConfigQueryExportRpcImpl->queryAdviceByMaterial,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("AdviceConfigQueryExportRpcImpl->queryAdviceByMaterial,error", e);
            return null;
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.review.AdviceConfigQueryExport.singleQueryAdviceByMaterial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AdviceAssociateDTO singleQueryAdviceByMaterial(AdviceParamDTO adviceParamDTO) {
        try {
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            logger.info("AdviceConfigQueryExportRpcImpl->singleQueryAdviceByMaterial,materials={}", JsonUtil.toJSONString(adviceParamDTO));
            JsfResult<AdviceAssociateDTO> result = adviceConfigQueryExport.queryByMaterial(rxClientDTO, adviceParamDTO);
            logger.info("AdviceConfigQueryExportRpcImpl->singleQueryAdviceByMaterial,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("AdviceConfigQueryExportRpcImpl->singleQueryAdviceByMaterial,error", e);
            return null;
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.review.AdviceConfigQueryExport.queryByConfigAndMaterial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AdviceAssociateDTO queryByConfigAndMaterial(AdviceParamDTO adviceParamDTO) {
        try {
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            logger.info("AdviceConfigQueryExportRpcImpl->queryByConfigAndMaterial,adviceParamDTO={}",JsonUtil.toJSONString(adviceParamDTO));
            JsfResult<AdviceAssociateDTO> result = adviceConfigQueryExport.queryByConfigAndMaterial(rxClientDTO,adviceParamDTO);
            logger.info("AdviceConfigQueryExportRpcImpl->queryByConfigAndMaterial,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess() && result.getData() != null){
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("AdviceConfigQueryExportRpcImpl->queryByConfigAndMaterial,error", e);
            return null;
        }
        return null;
    }

    /**
     * 按sku查询非医配置，有优先级，sku>店铺>类目，rpc接口内会用sku查店铺和类目
     *
     * @param adviceSkuDTO
     * @return
     */
    @JProfiler(jKey = "rpc.review.AdviceConfigQueryExport.queryByConfigAndMaterial", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public AdviceConfigDTO queryAdviceConfigBySkuId(AdviceSkuDTO adviceSkuDTO) {
        try {
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            logger.info("AdviceConfigQueryExportRpcImpl->queryAdviceConfigBySkuId,adviceSkuDTO={}", JsonUtil.toJSONString(adviceSkuDTO));
            JsfResult<AdviceConfigDTO> result = adviceConfigQueryExport.queryAdviceConfigBySkuId(rxClientDTO, adviceSkuDTO);
            logger.info("AdviceConfigQueryExportRpcImpl->queryAdviceConfigBySkuId,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("AdviceConfigQueryExportRpcImpl->queryByConfigAndMaterial,error", e);
            throw e;
        }
        return null;
    }

    /**
     * 无物料查询
     *
     * @param paramDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.review.AdviceConfigQueryExport.queryNoMaterialNoChannel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AdviceAssociateDTO queryNoMaterialNoChannel(AdviceParamDTO paramDTO) {
        try {
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            logger.info("AdviceConfigQueryExportRpcImpl->queryNoMaterial,adviceParamDTO={}",JsonUtil.toJSONString(paramDTO));
            JsfResult<AdviceAssociateDTO> result = adviceConfigQueryExport.queryNoMaterialNoChannel(rxClientDTO, paramDTO);
            logger.info("AdviceConfigQueryExportRpcImpl->queryNoMaterialNoChannel,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("AdviceConfigQueryExportRpcImpl->queryNoMaterialNoChannel,error", e);
            return null;
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.review.AdviceConfigQueryExport.queryConfigAndPlusByMaterial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AdviceAssociateDTO queryConfigAndPlusByMaterial(AdviceParamDTO paramDTO) {
        try {
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            logger.info("AdviceConfigQueryExportRpcImpl->queryConfigAndPlusByMaterial,adviceParamDTO={}",JsonUtil.toJSONString(paramDTO));
            JsfResult<AdviceAssociateDTO> result = adviceConfigQueryExport.queryConfigAndPlusByMaterial(rxClientDTO,paramDTO);
            logger.info("AdviceConfigQueryExportRpcImpl->queryConfigAndPlusByMaterial,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }else{
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
        } catch (Throwable e) {
            logger.error("AdviceConfigQueryExportRpcImpl->queryConfigAndPlusByMaterial,error", e);
            throw e;
        }
    }

}
