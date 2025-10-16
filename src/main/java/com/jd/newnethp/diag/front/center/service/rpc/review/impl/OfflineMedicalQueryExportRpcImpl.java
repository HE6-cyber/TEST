package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.OfflineMedicalQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalRecordsDTO;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryDiseaseListParam;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryEsListParam;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryListParam;
import com.jd.newnethp.diag.review.center.export.service.offlinemedical.OfflineMedicalQueryExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 线下就诊查询
 *
 * @author zhaobaolin1
 * @date 2022-03-28 3:50 PM
 **/
@Service
public class OfflineMedicalQueryExportRpcImpl implements OfflineMedicalQueryExportRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(OfflineMedicalQueryExportRpcImpl.class);

    @Resource
    private OfflineMedicalQueryExport offlineMedicalQueryExport;

    @Override
    @JProfiler(jKey = "rpc.message.OfflineMedicalQueryExportRpc.queryOfflineMedicalRecordsPageList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<OfflineMedicalRecordsDTO> queryOfflineMedicalRecordsPageList(OfflineMedicalQueryEsListParam param) {
        logger.info("OfflineMedicalQueryExportRpcImpl->queryOfflineMedicalRecordsPageList,param={}", JsonUtil.toJSONString(param));
        Result<Pagination<OfflineMedicalRecordsDTO>> result = offlineMedicalQueryExport.queryOfflineMedicalRecordsPageList(RxClientUtil.getNhpClientInfo(), param);
        logger.info("OfflineMedicalQueryExportRpcImpl->queryOfflineMedicalRecordsPageList,result={}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new RuntimeException("OfflineMedicalQueryExportRpcImpl->queryOfflineMedicalRecordsPageList error");
        }
        return result.getData();
    }

    @Override
    @JProfiler(jKey = "rpc.message.OfflineMedicalQueryExportRpc.queryById", mState = {JProEnum.TP, JProEnum.FunctionError})
    public OfflineMedicalRecordsDTO queryById(Long recordsId) {
        logger.info("OfflineMedicalQueryExportRpcImpl->queryById,recordsId={}", recordsId);
        Result<OfflineMedicalRecordsDTO> result = offlineMedicalQueryExport.queryById(RxClientUtil.getNhpClientInfo(), recordsId);
        logger.info("OfflineMedicalQueryExportRpcImpl->queryById,result={}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new RuntimeException("OfflineMedicalQueryExportRpcImpl->queryById error");
        }
        return result.getData();
    }

    @Override
    @JProfiler(jKey = "rpc.message.OfflineMedicalQueryExportRpc.queryDiseaseListByPatientIdList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, List<OfflineMedicalRecordsDTO>> queryDiseaseListByPatientIdList(OfflineMedicalQueryDiseaseListParam param) {
        logger.info("OfflineMedicalQueryExportRpcImpl->queryDiseaseListByPatientIdList,param={}", JsonUtil.toJSONString(param));
        Result<Map<Long, List<OfflineMedicalRecordsDTO>>> mapResult = offlineMedicalQueryExport.queryDiseaseListByPatientIdList(RxClientUtil.getNhpClientInfo(), param);
        logger.info("OfflineMedicalQueryExportRpcImpl->queryDiseaseListByPatientIdList,mapResult={}", JsonUtil.toJSONString(mapResult));
        if (mapResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(mapResult.getCode())) {
            throw new RuntimeException("OfflineMedicalQueryExportRpcImpl->queryDiseaseListByPatientIdList error");
        }
        return mapResult.getData();
    }

    @Override
    @JProfiler(jKey = "rpc.message.OfflineMedicalQueryExportRpc.queryOfflineMedicalRecordsList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<OfflineMedicalRecordsDTO> queryOfflineMedicalRecordsList(OfflineMedicalQueryListParam param) {
        logger.info("OfflineMedicalQueryExportRpcImpl->queryOfflineMedicalRecordsPageList,param={}", JsonUtil.toJSONString(param));
        Result<List<OfflineMedicalRecordsDTO>> result = offlineMedicalQueryExport.queryOfflineMedicalRecordsList(RxClientUtil.getNhpClientInfo(), param);
        logger.info("OfflineMedicalQueryExportRpcImpl->queryOfflineMedicalRecordsList,result={}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new RuntimeException("OfflineMedicalQueryExportRpcImpl->queryOfflineMedicalRecordsList error");
        }
        return result.getData();
    }

}