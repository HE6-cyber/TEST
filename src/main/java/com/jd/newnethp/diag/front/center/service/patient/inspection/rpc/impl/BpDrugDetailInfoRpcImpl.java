package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.BpDrugDetailInfoRpc;
import com.jd.ump.annotation.JProfiler;
import com.jdh.medicine.instrument.platform.base.common.standard.Result;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDTO;
import com.jdh.medicine.instrument.platform.export.medicine.export.drug.BpDrugDetailInfoExport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 请填写类的描述
 *
 * @author anyongcong
 * @date 2025-09-10 10:37
 */
@Service
public class BpDrugDetailInfoRpcImpl implements BpDrugDetailInfoRpc {

    /**
     * logger
     */
    private static final Logger logger = LoggerFactory.getLogger(BpDrugDetailInfoRpcImpl.class);

    @Resource
    private BpDrugDetailInfoExport bpDrugDetailInfoExport;

    /**
     * 根据药品id查询药品详情
     *
     * @param drugId
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl.BpDrugDetailInfoRpcImpl.queryDrugDetailById")
    public DrugDTO queryDrugDetailById(Long drugId) {
        logger.info("BpDrugDetailInfoRpcImpl-->queryDrugDetailById start, drugId={}", JsonUtil.toJSONString(drugId));
        try{
            Result<DrugDTO> result = bpDrugDetailInfoExport.queryDrugDetailById(drugId);
            logger.info("BpDrugDetailInfoRpcImpl-->queryDrugDetailById end, result={}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
            }
            return result.getData();
        }catch (Throwable t){
            logger.error("BpDrugDetailInfoRpcImpl-->queryDrugDetailById 业务异常, exception:", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }
}
