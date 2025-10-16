package com.jd.newnethp.diag.front.center.service.rpc.diagin;

import com.jd.newnethp.in.diag.export.im.dto.DiagSessionReplyDTO;
import com.jd.newnethp.in.diag.export.im.dto.DoctorPinPatientIdParam;
import com.jd.newnethp.in.diag.export.im.dto.NethpNewSessionDto;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;

import java.util.List;


/**
 * 诊中医患关系
 * author zhangshaodi
 *
 * @date 2021/6/27 21:48
 */
public interface ImMessageExportRpc {

    /**
     * 查询mid信息
     * @param diagId
     * @param type
     * @return
     */
    DiagSessionReplyDTO queryByDiagIdAndType(Long diagId, Integer type);
    /**
     * 根据sid查医患关系
     * @param sid
     * @return
     */
    PatientRelationBaseDTO getPatientRelationBysid(String sid);

    /**
     * 根据relationId查医患关系
     * @param sid
     * @return
     */
    PatientRelationBaseDTO getNethpPatientRelationId(Long sid);

    /**
     * 查询进行中的问诊单
     * @param patientId
     * @param doctorPin
     * @param tenantType
     * @return
     */
    PatientRelationBaseDTO getRelationInfoByTenantInfo(Long patientId, String doctorPin, String tenantType);

    /**
     * 批量查询医患最新relation
     *
     * @param var2
     * @return
     */
    List<PatientRelationBaseDTO> getBatchRelation(List<DoctorPinPatientIdParam> var2);

    /**
     * 是否是诊后管理的单子
     * @param userPin
     * @param doctorPin
     * @return
     */
    Boolean isDoctorNewPatient(String userPin, String doctorPin);

    /**
     * 判断医患是否有历史会话
     *
     * @param userPin   用户pin
     * @param doctorPin 医生pin
     * @return true || false -> 没有历史会话 或 有历史会话
     */
    Long checkDiagIdNull(String userPin, String doctorPin);

    /***
     * 查询医患最新会话
     * @param userPin
     * @param doctorPin
     * @return 医患关系dto
     */
    NethpNewSessionDto getPDPinNewSession(String userPin, String doctorPin, String tenantId);

}