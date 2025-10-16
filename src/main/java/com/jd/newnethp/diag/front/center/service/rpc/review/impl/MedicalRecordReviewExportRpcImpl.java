package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.MedicalRecordReviewExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.MedicalRecordReviewExport;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.MedicalRecordInformationDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.MedicalRecordInformationParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 诊后病历审核,线下就诊记录
 * @author zhangkai317
 * @date 2023年07月17日
 */
@Service
public class MedicalRecordReviewExportRpcImpl implements MedicalRecordReviewExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private MedicalRecordReviewExport medicalRecordReviewExport;
    /**
     * 根据医生id和userPin查询资料
     * @param userPin
     * @param doctorId
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.medical.record.review.MedicalRecordReviewExport.queryMedicalRecordInformationByUserPinAndDoctorIdForRotation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MedicalRecordInformationDTO queryMedicalRecordInformationByUserPinAndDoctorId(String userPin, Long doctorId,String tenantType) {
        try {
            MedicalRecordInformationParam medicalRecordInformationParam = new MedicalRecordInformationParam();
            medicalRecordInformationParam.setUserPin(userPin);
            medicalRecordInformationParam.setDoctorId(doctorId);
            medicalRecordInformationParam.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888":tenantType);
            logger.info("MedicalRecordReviewExportRpcImpl-->queryMedicalRecordInformationByUserPinAndDoctorIdForRotation,param:{}",JsonUtil.toJSONString(medicalRecordInformationParam));
            JsfResult<MedicalRecordInformationDTO> result = medicalRecordReviewExport.queryMedicalRecordInformationByUserPinAndDoctorIdForRotation(medicalRecordInformationParam, RxClientUtil.getNhpClientInfo());
            logger.info("MedicalRecordReviewExportRpcImpl-->queryMedicalRecordInformationByUserPinAndDoctorIdForRotation,result:{}",JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        }catch (Exception e){
            logger.error("MedicalRecordReviewExportRpcImpl-->queryMedicalRecordInformationByUserPinAndDoctorIdForRotation,param: exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsInfoExport.isApplyServicePackageByConfigSucc exception");
        }
        return null;
    }




}
