package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.NethpPlatformDiagFeeDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.base.client.dto.level.DoctorScoreInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceFeeParam;
import com.jdh.nethp.doctor.base.client.param.doctorservice.NethpPlatformDiagFeeItemParam;
import com.jdh.nethp.doctor.base.client.param.doctorservice.NethpPlatformDiagFeeQueryParam;
import com.jdh.nethp.doctor.base.client.param.level.DoctorSortScoreQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import com.jdh.nethp.doctor.base.client.service.doctorservice.DoctorServiceQueryExportClient;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

/**
 * 通过skuId+租户id查询医生服务信息
 *
 * @author zhangshaodi
 * @date 2022/4/15 11:12
 */
@Service
public class DoctorInfoSearchExportClientServiceRpcImpl implements DoctorInfoSearchExportClientServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DoctorInfoSearchExportClient doctorInfoSearchExportClient;

    @Autowired
    private DoctorServiceQueryExportClient doctorServiceQueryExportClient;
    @Override
    @JProfiler(jKey = "rpc.com.jdh.nethp.doctor.doctorInfoSearchExportClient.queryDoctorServiceBySkuId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorServiceInfoClientDTO queryDoctorServiceBySkuId(DoctorServiceQueryClientParam clientParam) {
        logger.info("DoctorInfoSearchExportClientServiceRpcImpl-->queryDoctorServiceBySkuId clientParam={}", JsonUtil.toJSONString(clientParam));
        JsfResult<DoctorServiceInfoClientDTO> result = doctorInfoSearchExportClient.queryDoctorServiceBySkuId(clientParam, RxClientUtil.getNhpClientInfo());
        logger.info("DoctorInfoSearchExportClientServiceRpcImpl-->queryDoctorServiceBySkuId result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_INFO_SEARCH_QUERY_DOCTOR_INFO_BY_ID_LIST, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorInfoClientDTO> queryDoctorInfoByIdList(DoctorBatchClientParam param) {
        logger.info("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorInfoByIdList->param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<List<DoctorInfoClientDTO>> result = doctorInfoSearchExportClient.queryDoctorInfoByIdList(param, ClientUtil.buildNhpClientInfo(new HashMap<>()));
            logger.info("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorInfoByIdList->result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorInfoByIdList->error=", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_INFO_SEARCH_QUERY_DOCTOR_SCORE_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorScoreInfoClientDTO> queryDoctorScoreByDocIdList(DoctorSortScoreQueryClientParam param) {
        logger.info("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorScoreByDocIdList->param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<List<DoctorScoreInfoClientDTO>> result = doctorInfoSearchExportClient.queryDoctorScoreByDocIdList(param, ClientUtil.buildClientInfo());
            logger.info("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorScoreByDocIdList->result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorScoreByDocIdList->error={}", JsonUtil.toJSONString(e));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethpfront.rpc.DoctorServiceQueryExportClient.queryPlatformDiagFeeInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<NethpPlatformDiagFeeDTO> queryPlatformDiagFeeInfo(NethpPlatformDiagFeeQueryParam nethpPlatformDiagFeeQueryParam) {
        logger.info("DoctorInfoSearchExportClientServiceRpcImpl->queryPlatformDiagFeeInfo->param={}", JsonUtil.toJSONString(nethpPlatformDiagFeeQueryParam));
        try {
            JsfResult<List<NethpPlatformDiagFeeDTO>> result = doctorServiceQueryExportClient.queryPlatformDiagFeeInfo(nethpPlatformDiagFeeQueryParam, ClientUtil.buildClientInfo());
            logger.info("DoctorInfoSearchExportClientServiceRpcImpl->queryPlatformDiagFeeInfo->result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorScoreByDocIdList->error={}", JsonUtil.toJSONString(e));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethpfront.rpc.DoctorServiceQueryExportClient.queryDoctorDiagFeeInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<NethpPlatformDiagFeeDTO> queryDoctorDiagFeeInfo(DoctorServiceFeeParam doctorServiceFeeParam) {
        logger.info("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorDiagFeeInfo->param={}", JsonUtil.toJSONString(doctorServiceFeeParam));
        try {
            JsfResult<List<NethpPlatformDiagFeeDTO>> result = doctorServiceQueryExportClient.queryDoctorDiagFeeInfo(doctorServiceFeeParam, ClientUtil.buildClientInfo());
            logger.info("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorDiagFeeInfo->result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorInfoSearchExportClientServiceRpcImpl->queryDoctorScoreByDocIdList->error={}", JsonUtil.toJSONString(e));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
