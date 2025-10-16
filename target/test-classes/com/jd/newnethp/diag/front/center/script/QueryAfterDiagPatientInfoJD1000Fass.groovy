package com.jd.newnethp.diag.front.center.script

import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * 卫材开药门诊获取医生skuId
 * queryAfterDiagPatientInfo
 * @date 2023/4/7 15:08
 */
class QueryAfterDiagPatientInfoJD1000Fass extends Script{
    private Logger log = LoggerFactory.getLogger(getClass());
    @Override
    Object run() {
        Binding binding = this.getBinding();
        log.info("QueryAfterDiagPatientInfoJD1000Fass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            log.error("QueryAfterDiagPatientInfoJD1000Fass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> param = (Map<String, Object>)paramObj;
        Object doctorIdObject = param.get("doctorId");
        if(Objects.isNull(doctorIdObject)){
            log.error("QueryAfterDiagPatientInfoJD1000Fass doctorIdObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Long doctorId = (Long)doctorIdObject;

        Object patientIdObject = param.get("patientId");
        if(Objects.isNull(patientIdObject)){
            log.error("QueryAfterDiagPatientInfoJD1000Fass patientIdObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Long patientId = (Long)patientIdObject;

        Object tenantIdObject = param.get("tenantId");
        if(Objects.isNull(tenantIdObject)){
            log.error("QueryAfterDiagPatientInfoJD1000Fass tenantIdObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String tenantId = (String)tenantIdObject;

        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setTenantId(tenantId);
        doctorDetailClientParam.setDoctorId(doctorId);
        DoctorSearchRpc doctorSearchRpc = SpringContextHolder.getBean("doctorSearchRpcImpl");
        DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        log.info("QueryAfterDiagPatientInfoJD1000Fass doctorInfoDetailClient:{}", JsonUtil.toJSONString(doctorInfoDetailClient));
        if (Objects.isNull(doctorInfoDetailClient)) {
            log.error("QueryAfterDiagPatientInfoJD1000Fass->queryAfterDiagPatientInfo->没有查到医生信息");
            throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
        }
        if (CollectionUtil.isEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
            log.error("QueryAfterDiagPatientInfoJD1000Fass->queryAfterDiagPatientInfo->医生服务为空");
            throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
        }

        boolean judgeRxStatus = Objects.nonNull(doctorInfoDetailClient.getOperationalOpenRxStatus()) && doctorInfoDetailClient.getOperationalOpenRxStatus() == 1;
        log.info("QueryAfterDiagPatientInfoJD1000Fass judgeRxStatus:{}", judgeRxStatus);
        if (!judgeRxStatus) {
            return null;
        }

        List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO();

        for(DoctorServiceInfoClientDTO doctorServiceInfoClientDTO : filterResult){
            if("applyPrescribe".equals(doctorServiceInfoClientDTO.getSceneCode()) &&
                    1.equals(doctorServiceInfoClientDTO.getServiceTypeId()) &&
                    0.equals(doctorServiceInfoClientDTO.getBusinessTypeId())
            ){
                PatientInfoDetailDTO patientInfoDetail = new PatientInfoDetailDTO();
                patientInfoDetail.setPatientId(patientId);
                patientInfoDetail.setDoctorId(doctorId)
                patientInfoDetail.setDoctorPin(doctorInfoDetailClient.getDoctorPin());
                patientInfoDetail.setSecondDepartId(doctorInfoDetailClient.getSecondDepartId());
                patientInfoDetail.setSkuId(doctorServiceInfoClientDTO.getSkuId());
                patientInfoDetail.setOpenService(true);
                return patientInfoDetail;
            }
        }

        return null;
    }
}
