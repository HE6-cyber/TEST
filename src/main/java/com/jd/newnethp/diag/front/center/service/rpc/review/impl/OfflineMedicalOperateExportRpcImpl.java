package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.PatientInfoChangeParam;
import com.jd.newnethp.diag.front.center.service.rpc.review.OfflineMedicalOperateExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalRecordsDTO;
import com.jd.newnethp.diag.review.center.export.param.JdhPatientChangeParam;
import com.jd.newnethp.diag.review.center.export.service.offlinemedical.OfflineMedicalOperationExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhangzengke
 * @description
 * @date 2022/4/27
 */
@Slf4j
@Service("offlineMedicalOperateExportRpc")
public class OfflineMedicalOperateExportRpcImpl implements OfflineMedicalOperateExportRpc {

    @Autowired
    private OfflineMedicalOperationExport offlineMedicalOperationExport;

    @Override
    @JProfiler(jKey = "rpc.review.OfflineMedicalOperateExportRpc.updateOfflineRecordsByPatientId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean updateOfflineRecordsByPatientId(PatientInfoChangeParam param) {

        try {
            log.info("OfflineMedicalOperateExportRpcImpl -> updateOfflineRecordsByPatientId param={}", JsonUtil.toJSONString(param));
            JdhPatientChangeParam jdhPatientChangeParam = new JdhPatientChangeParam();
            jdhPatientChangeParam.setPatientId(param.getPatientId());
            jdhPatientChangeParam.setUserPin(param.getUserPin());
            Result<Boolean> result = offlineMedicalOperationExport.updateOfflineRecordsByPatientId(jdhPatientChangeParam);
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("OfflineMedicalOperateExportRpcImpl#updateOfflineRecordsByPatientId exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call OfflineMedicalOperateExportRpcImpl.updateOfflineRecordsByPatientId exception");
        }
        return false;
    }
}
