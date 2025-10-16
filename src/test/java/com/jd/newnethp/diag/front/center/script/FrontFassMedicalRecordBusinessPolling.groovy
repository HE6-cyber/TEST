package com.jd.newnethp.diag.front.center.script


import com.google.common.collect.Maps
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode
import com.jd.newnethp.diag.front.center.service.rpc.review.MedicalRecordReviewExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.MedicalRecordInformationDTO
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.ExamineDoctorStatusEnum
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.ExamineOperateStatusEnum
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

/**
 *
 *
 * 描述
 * author zhangkai317
 * @date 2023/3/22 14:53
 */
class FrontFassMedicalRecordBusinessPolling extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private MedicalRecordReviewExportRpc medicalRecordReviewExportRpc;

    /**
     * @param binding
     * @return
     */
    @Override
    Object run(Binding binding) {
        String pin = binding.getVariable("pin") as String
        Long doctorId = binding.getVariable("doctorId") as Long
        String tenantType = binding.getVariable("tenantType") as String
        logger.info("FrontFassMedicalRecordBusinessPolling-->run,pin:{},doctorId:{},tenantType:{}",pin,doctorId,tenantType)
        MedicalRecordInformationDTO medicalRecordInformation = medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(pin, doctorId, tenantType)
        if(Objects.isNull(medicalRecordInformation)){
            logger.error("FrontFassMedicalRecordBusinessPolling-->run 病历资料为空!,pin:{},doctorId:{},tenantType:{}",pin,doctorId,tenantType)
            throw BusinessException.asBusinessException(new RpcResultErrorCode("200019","未查询到资料!"))
        }
        Map<String, Object> result = Maps.newHashMap()
        if(Objects.nonNull(medicalRecordInformation.getDiagId())){
            result.put("operationType",1)
            result.put("toast","您的资料已被接收成功")
            if("JD1000".equals(tenantType)){
                result.put("jumpUrl","https://hospital.healthjd.com/smk/inquiry/socket?diagId="+medicalRecordInformation.getDiagId())
            }else{
                result.put("jumpUrl","https://im.healthjd.com/im/?diagId="+medicalRecordInformation.getDiagId())
            }
        }else if(Objects.equals(ExamineDoctorStatusEnum.Examine_Reject.code,medicalRecordInformation.getExamineDoctorStatus()) || Objects.equals(ExamineOperateStatusEnum.Examine_Reject.code,medicalRecordInformation.getExamineOperateStatus())){
            result.put("operationType",2)
            result.put("toast","您的资料被审核驳回，请您修改资料")
        }
        logger.info("FrontFassMedicalRecordBusinessPolling->result:{}", JsonUtil.toJSONString(result))
        return result
    }
}
