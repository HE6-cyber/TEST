package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jd.health.patient.dto.MenstrualRecordDTO;
import com.jd.health.patient.param.MenstrualRecordParam;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;

import java.util.List;

/**
 * 健康档案接口  从患者中心迁过来的
 * author zhangshaodi
 *
 * @date 2022/11/21 18:13
 */
public interface PatientInfoQueryExportServiceRpc {

    /**
     * 查健康档案V2
     * @param userPin
     * @param patientId
     * @return
     */
    PatientBaseInfoDTO queryPatientInfo(String userPin, Long patientId);

    /**
     * 查询健康档案列表V2
     * @param userPin
     * @return
     */
    List<PatientBaseInfoDTO> queryPatientInfoList(String userPin);


    /**
     * 添加月经记录信息
     * @param menstrualRecordDTO
     * @return
     */
    MenstrualRecordDTO addMenstrualRecord(MenstrualRecordDTO menstrualRecordDTO);

    /**
     * 添加月经记录信息
     * @param menstrualRecordDTO
     * @return
     */
    MenstrualRecordDTO updateMenstrualRecord(MenstrualRecordDTO menstrualRecordDTO);


    /**
     * 添加月经记录信息
     * @param menstrualRecordDTO
     * @return
     */
    Boolean deleteMenstrualRecord(MenstrualRecordParam menstrualRecordDTO);

    /**
     * 添加月经记录信息
     * @param menstrualRecordDTO
     * @return
     */
    MenstrualRecordDTO queryMenstrualRecord(MenstrualRecordParam menstrualRecordDTO);


    /**
     * 添加月经记录信息
     * @param menstrualRecordDTO
     * @return
     */
    List<MenstrualRecordDTO> pageMenstrualRecord(MenstrualRecordParam menstrualRecordDTO);

}
