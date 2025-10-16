package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoCommandExportServiceRpc;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.service.diagrecord.PatientDiagRecordInfoCommandExportService;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartTagDTO;
import com.jdh.nethp.doctor.base.client.param.depart.DepartTagQueryParam;
import com.jdh.nethp.doctor.base.client.service.department.DepartmentTagInfoSearchExportClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 患者复诊资料RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class PatientDiagRecordInfoCommandExportServiceRpcImpl implements PatientDiagRecordInfoCommandExportServiceRpc {

    @Resource
    private PatientDiagRecordInfoCommandExportService patientDiagRecordInfoCommandExportService;

    @Resource
    private DepartmentTagInfoSearchExportClient departmentTagInfoSearchExportClient;

    @Override
    public List<PatientDiagRecordInfoDTO> addOrUpdatePatientDiagRecord(List<PatientDiagRecordInfoDTO> param) {
        JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("PatientDiagRecordInfoCommandExportServiceRpcImpl#addOrUpdatePatientDiagRecord", null);
        try {
            log.info("PatientDiagRecordInfoCommandExportServiceRpcImpl->addOrUpdatePatientDiagRecord, param={}", JsonUtil.toJSONString(param));
            JsfResult<List<PatientDiagRecordInfoDTO>> result = patientDiagRecordInfoCommandExportService.addOrUpdatePatientDiagRecord(param, jsfClientInfo);
            log.info("PatientDiagRecordInfoCommandExportServiceRpcImpl->addOrUpdatePatientDiagRecord, result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Throwable e) {
            log.error("PatientDiagRecordInfoCommandExportServiceRpcImpl->addOrUpdatePatientDiagRecord, error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    public List<TenantLineDepartTagDTO> queryTenantLineDepartTagList (DepartTagQueryParam param) {
        try {
            log.info("PatientDiagRecordInfoCommandExportServiceRpcImpl->queryTenantLineDepartTagList->param={}", JsonUtil.toJSONString(param));
            JsfResult<List<TenantLineDepartTagDTO>> result = departmentTagInfoSearchExportClient.queryTenantLineDepartTagList(param);
            log.info("PatientDiagRecordInfoCommandExportServiceRpcImpl->queryTenantLineDepartTagList->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Exception e) {
            log.error("PatientDiagRecordInfoCommandExportServiceRpcImpl->queryTenantLineDepartTagList, error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

}
