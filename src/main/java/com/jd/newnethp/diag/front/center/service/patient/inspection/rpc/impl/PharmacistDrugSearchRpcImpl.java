package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.cps.center.export.dto.recommend.CombineDrugQueryDTO;
import com.jd.newnethp.cps.center.export.dto.recommend.RecommendDpgDrugAggregationDTO;
import com.jd.newnethp.cps.center.export.dto.recommend.RecommendImMsgParam;
import com.jd.newnethp.cps.center.export.service.recommend.PharmacistDrugSearchExportService;
import com.jd.newnethp.cps.center.export.service.recommend.PharmacistRecommendExportService;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.PharmacistDrugSearchRpc;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author anyongcong
 * @date 2025-09-09 14:51
 */
@Service
public class PharmacistDrugSearchRpcImpl implements PharmacistDrugSearchRpc {

    /**
     * logger
     */
    private static final Logger logger = LoggerFactory.getLogger(PharmacistDrugSearchRpcImpl.class);

    @Resource
    private PharmacistDrugSearchExportService pharmacistDrugSearchExportService;

    @Resource
    private PharmacistRecommendExportService pharmacistRecommendExportService;


    /**
     * 查询联合用药新接口 JSF
     *
     * @param combineDrugQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl.PharmacistDrugSearchRpcImpl.queryDpgDetailInfoNewJSF")
    public RecommendDpgDrugAggregationDTO queryDpgDetailInfoNewJSF(CombineDrugQueryDTO combineDrugQueryDTO) {
        logger.info("PharmacistDrugSearchRpcImpl-->queryDpgDetailInfoNewJSF start, combineDrugQueryDTO={}", JsonUtil.toJSONString(combineDrugQueryDTO));
        try{
            JsfResult<RecommendDpgDrugAggregationDTO> result = pharmacistDrugSearchExportService.queryDpgDetailInfoNewJSF(combineDrugQueryDTO);
            logger.info("PharmacistDrugSearchRpcImpl-->queryDpgDetailInfoNewJSF end, result={}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
            }
            return result.getData();
        }catch (Throwable t){
            logger.error("PharmacistDrugSearchRpcImpl-->queryDpgDetailInfoNewJSF 业务异常, exception:", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }

    /**
     * 批量构建联合用药发送记录
     *
     * @param param
     * @return 每个批次的购买链接
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl.PharmacistDrugSearchRpcImpl.batchBuildSendCombineDrugRecord")
    public List<String> batchBuildSendCombineDrugRecord(List<RecommendImMsgParam> param) {
        logger.info("PharmacistDrugSearchRpcImpl-->batchBuildSendCombineDrugRecord start, param={}", JsonUtil.toJSONString(param));
        try{
            JsfResult<List<String>> result = pharmacistRecommendExportService.batchBuildSendCombineDrugRecord(param);
            logger.info("PharmacistDrugSearchRpcImpl-->batchBuildSendCombineDrugRecord end, result={}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
            }
            return result.getData();
        }catch (Throwable t){
            logger.error("PharmacistDrugSearchRpcImpl-->batchBuildSendCombineDrugRecord 业务异常, exception:", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }
}
