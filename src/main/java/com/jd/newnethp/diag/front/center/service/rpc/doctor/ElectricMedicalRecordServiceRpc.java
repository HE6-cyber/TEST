package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.doctor.illcase.audit.export.dto.electricmedical.ElectricMedicalRecordDTO;

import java.util.List;

/**
 * 电子病例
 * author zhangshaodi
 *
 * @date 2021/12/27 10:25
 */
public interface ElectricMedicalRecordServiceRpc {
    /**
     * 查电子病例详情
     * @param electricMedicalRecordId
     * @return
     */
    ElectricMedicalRecordDTO queryElectricMedicalRecordDetail(Long electricMedicalRecordId);

    /**
     * 查电子病例详情(带userPin)
     * @param electricMedicalRecordId
     * @param UserPin
     * @return
     */
    ElectricMedicalRecordDTO queryElectricMedicalRecordByIdAndPatientPin(Long electricMedicalRecordId,String UserPin);

    /**
     * 查询病历基础信息
     *
     * @param usageScenario RPC接口在前台的使用场景，主要用来监控前台使用该接口的流量分布，在使用该接口的时候请传你使用的场景字符串
     * @param diagId 问诊单id
     * @return 病例基础信息
     */
    ElectricMedicalRecordDTO queryElectricMedicalRecordBaseInfo(String usageScenario, Long diagId);

    /**
     * 根据问诊单id查询已发送的电子病历信息-通用接口，支持配置
     * @param usageScenario RPC接口在前台的使用场景，主要用来监控前台使用该接口的流量分布，在使用该接口的时候请传你使用的场景字符串
     * @param diagId 问诊单id
     * @return 电子病历信息
     */
    List<ElectricMedicalRecordDTO> queryEmRecordByDiagId(String usageScenario, Long diagId);

}
