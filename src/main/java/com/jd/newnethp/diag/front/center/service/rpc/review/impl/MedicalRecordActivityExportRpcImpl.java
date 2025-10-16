package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.MedicalRecordActivityExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.DoctorActivityExport;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.DoctorActivityDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.DoctorActivityParam;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author lvzefeng
 * @description 诊后医生活动（药企合作）
 * @date 2025/7/2 14:35
 */
@Service
public class MedicalRecordActivityExportRpcImpl implements MedicalRecordActivityExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private DoctorActivityExport doctorActivityExport;

    /**
     * 医生活动
     *
     * @param doctorActivityParam
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.review.impl.MedicalRecordActivityExportRpcImpl.queryDoctorActivityByDoc", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorActivityDTO queryDoctorActivityByDoc(DoctorActivityParam doctorActivityParam) {
        try {
            logger.info("MedicalRecordReviewExportRpcImpl-->queryDoctorActivityByDoc,param:{}", JsonUtil.toJSONString(doctorActivityParam));
            JsfResult<DoctorActivityDTO> result = doctorActivityExport.queryDoctorActivityByDoc(doctorActivityParam);
            logger.info("MedicalRecordReviewExportRpcImpl-->queryDoctorActivityByDoc,result:{}",JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        }catch (Exception e){
            logger.error("MedicalRecordReviewExportRpcImpl-->queryDoctorActivityByDoc,param: exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsInfoExport.isApplyServicePackageByConfigSucc exception");
        }
        return null;
    }
}
