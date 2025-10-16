package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import IceInternal.Ex;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientMedicalReportServiceRpc;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.healthy.inspect.bridge.api.base.JsfResult;
import com.jdh.healthy.inspect.bridge.api.third.hy.NethpDiagInfoQry;
import com.jdh.healthy.inspect.bridge.api.third.hy.param.NethpDiagInfoRequest;
import com.jdh.healthy.inspect.bridge.api.third.hy.result.NethpDiagInfoResponse;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2023/8/23
 * @Description:
 * @Version 1.0
 */
@Service("patientMedicalReportServiceRpc")
public class PatientMedicalReportServiceRpcImpl implements PatientMedicalReportServiceRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private NethpDiagInfoQry nethpDiagInfoQry;

    private static final String bizType = "TJ00003";

    @Override
    public NethpDiagInfoResponse getMedicalReportDiagInfoBydiagRecordId(String userPin, Long diagRecordId) {
        try {
            NethpDiagInfoRequest request = new NethpDiagInfoRequest();
            request.setDiagRecordId(diagRecordId);
            request.setPin(userPin);
            request.setBizType(bizType);
            logger.info("PatientMedicalReportServiceRpcImpl->getMedicalReportDiagInfoBydiagRecordId|request={}", JsonUtil.toJSONString(request));
            JsfResult<NethpDiagInfoResponse> result = nethpDiagInfoQry.getNethpDiagInfo(request);
            logger.info("PatientMedicalReportServiceRpcImpl->getMedicalReportDiagInfoBydiagRecordId|result={}", JsonUtil.toJSONString(result));
            if (result != null && Objects.equals(result.getCode(), BusinessErrorCode.SUCCESS.getCode())){
                return result.getData();
            }
        }catch (Exception e){
            logger.error("PatientMedicalReportServiceRpcImpl->getMedicalReportDiagInfoBydiagRecordId|异常｜error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_PATIENT_EXAMINATION_ERROR,
                    System.currentTimeMillis(),
                    String.format("查询报告解读结果异常,问诊记录id=%s,userPin=%s,logId=%s",diagRecordId,userPin, MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }
}
