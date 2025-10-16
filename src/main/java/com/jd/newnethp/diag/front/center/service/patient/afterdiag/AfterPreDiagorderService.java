package com.jd.newnethp.diag.front.center.service.patient.afterdiag;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.front.center.export.dto.*;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.ApplyPrescriptionDrugListParam;
import com.jd.newnethp.diag.front.center.export.dto.param.*;
import com.jd.newnethp.diag.front.center.export.patient.color.afterdiag.PrescriptionClinicSceneDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiagAfterCenterInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PrescriptionClinicDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PreAfterDiagOrderDTO;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.PrescriptionClinicReportRelationDTO;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalRecordsDTO;

import java.util.List;
import java.util.Map;

/**
 * 诊后相关业务接口
 *
 * @author pengdeman
 */
public interface AfterPreDiagorderService {

    /**
     * 获取诊后提单页详情
     *
     * @param userPin
     * @param doctorId
     * @param businessType
     * @param serviceTypeId
     * @return
     */
    PreAfterDiagOrderDTO getPreAfterDiagOrderInfo(String userPin, Long doctorId, Integer businessType, Integer serviceTypeId);

    /**
     * 获取诊后开药流程患者信息
     *
     * @param doctorId 医生id
     * @param userPin 用户pin
     * @param tenantId 租户id
     * @param rxId 处方id
     * @param patientId 患者id
     * @return
     */
    PatientInfoDetailDTO queryAfterDiagPatientInfo(Long doctorId, String userPin, String tenantId, Long rxId, Long patientId);

    /**
     * 通过医生id和患者pin查询最新的诊后报道问诊单的患者信息
     * 开药门诊专用-从处方列表或购药单列表进入页面查询相关信息
     * 新的接口增加0元开药门诊服务逻辑
     *
     * @param doctorId   医生Id
     * @param userPin 患者pin
     * @param tenantId   租户id
     * @param rxId       处方id
     * @return 患者信息
     */
    @Deprecated
    PatientInfoDetailDTO getAfterDiagPatientInfoOld(Long doctorId, String userPin, String tenantId, Long rxId);

    /**
     * 本次续方药品查询复诊疾病列表
     * 复诊资料已经迁移到主数据，该接口弃用了
     *
     * @param param
     * @return
     */
    @Deprecated
    Pagination<OfflineMedicalRecordsDTO> drugPageDiseaseList(ApplyPrescriptionDrugListParam param);

    /**
     * 医患是否存在诊后订单
     * 用新的订单接库判断10001单
     *
     * @param doctorId 医生id
     * @param userPin  患者pin
     * @return 是否存在诊后订单
     */
    @Deprecated
    Boolean checkExistDiagAfter(Long doctorId, String userPin);

    /**
     * 获取开药门诊卡片场景值
     *
     * @param userPin 用户pin
     * @param doctorId 医生id
     * @return 结果对象
     */
    PrescriptionClinicSceneDTO getPrescriptionClinicScene(String userPin, Long doctorId);

    PrescriptionClinicSceneDTO getPrescriptionClinicSceneFass(Map map);

    /**
     * 查询诊后中心【去开药】医生列表
     *
     * @return 医生列表
     */
    DiagAfterCenterInfoDTO prescriptionClinicDoctorList(PrescriptionClinicDoctorListParam param);

    /**
     * 判断开药门诊医患是否存在诊后报到关系
     * 只适用于开药门诊，规则：有诊后报到问诊单+问诊单上的pid未被删除
     *
     * @param patientPin 患者pin
     * @param doctorId   医生id
     * @return 患者信息+问诊单信息，返回null代表没有报到关系
     */
    PrescriptionClinicReportRelationDTO judgePrescriptionClinicReportRelation(String patientPin, Long doctorId);

    /**
     * 判断是否有开药门诊服务
     * 规则：医生存在开药门诊服务或者存在0元开药且患者开药首单
     *
     * @param patientPin 患者pin
     * @param doctorId   医生id
     * @return 判断结果 true有 false没有
     */
    @Deprecated
    Boolean judgePrescriptionClinicService(String patientPin, Long doctorId);

    /**
     * 判断是否有开药门诊服务并且医患有报道关系
     *
     * @param patientPin 患者pin
     * @param doctorId 医生id
     * @return 判断结果 true有 false没有
     */
    @Deprecated
    Boolean judgePrescriptionClinicServiceAndRelation(String patientPin, Long doctorId);

    /**
     * 判断开药门诊展示规则
     * 医患间有10001单 且 医生开通付费开药门诊
     *
     * @param patientPin 患者pin
     * @param doctorId 医生id
     * @return 判断结果 true展示 false不展示
     */
    Boolean judgePrescriptionClinicShow(String patientPin, Long doctorId);

    /**
     * 批量查询医生是否开通开药门诊服务
     * 规则：医生存在开药门诊服务或者存在0元开药且患者开药首单
     *
     * @param patientPin 患者pin
     * @param doctorIdList 医生id集合
     * @return map<医生id, 判断结果>
     */
    Map<Long, Boolean> batchJudgePrescriptionClinicService(String patientPin, List<Long> doctorIdList);

    /**
     * 判断是否存在0元开药门诊服务&&还是开药门诊首单
     *
     * @param patientPin 患者pin
     * @param doctorId 医生id
     * @return 判断结果 true存在 false不存在
     */
    Boolean judgeZeroPrescriptionClinicService(String patientPin, Long doctorId);

    /**
     * 通过提单场景查询问诊单列表
     *
     * @param patientPin 患者pin
     * @param doctorId 医生id
     * @param businessScenes 提单场景值集合
     * @return 问诊单列表
     */
    List<Map<String, Object>> queryDiagOrderByScene(String patientPin, Long doctorId, List<Integer> businessScenes);

    /**
     * 查询诊后问诊单信息
     *
     * @param patientPin 患者pin
     * @param doctorId 医生id
     * @return 诊后问诊单信息
     */
    List<Map<String, Object>> queryDiagAfterOrder(String patientPin, Long doctorId);

    /**
     * 诊后：中间页去开药url跳转：根据openId跳转不同页面url接口(前置跳转)
     *
     * @param skipAfterDiagUrlParam
     * @return skipAfterDiagUrl
     */
    String skipAfterDiagUrl(SkipAfterDiagUrlParam skipAfterDiagUrlParam);

    /**
     * 诊后：小程序授权登录跳转链接(后置跳转)
     */
    String skipAuthAfterDiagUrl(SkipAuthAfterDiagUrlParam skipAuthAfterDiagUrlParam);

    /**
     * 问医生跳转中间页
     * 可能包括 未登录 和 登录后
     *
     * 登录后 判断依据是是否有 userPin
     *
     *
     * @param request
     * @return
     */
    QueryAskDoctorJumpTargetResponseDTO queryAskDoctorJumpTarget(QueryAskDoctorJumpTargetParam request);

    /**
     * 问医生登录后分流页面接口(问医生)
     * @param param
     * @return
     */
    QueryLoggedAskDoctorJumpTargetResponseDTO queryLoggedAskDoctorJumpTarget(QueryLoggedAskDoctorJumpTargetParam param);


    /**
     * 随访分流页面接口(随访服务)
     *
     * 可能包括 未登录 和 登录后
     *
     *  登录后 判断依据是是否有 userPin
     * @param request
     * @return
     */
    QuerySurveyJumpTargetResponseDTO querySurveyJumpTarget(QuerySurveyJumpTargetParam request);

    /**
     * 病历审核分流页面接口
     *
     * 可能包括 未登录 和 登录后
     *
     *  登录后 判断依据是是否有 userPin
     * @param request
     * @return
     */
    QueryMedicalRecordJumpTargetResponseDTO queryMedicalRecordJumpTarget(QueryMedicalRecordJumpTargetParam request);


    /**
     * 随访登录后分流页面接口(随访服务)
     * @param request
     * @return
     */
    QueryLoggedSurveyJumpTargetResponseDTO queryLoggedSurveyJumpTarget(QueryLoggedSurveyJumpTargetParam request);

    /**
     * 病历审核
     * @param request
     * @return
     */
    QueryLoggedMedicalRecordTargetResponseDTO queryLoggedMedicalRecordJumpTarget(QueryLoggedMedicalRecordTargetParam request);

    /**
     * 医生列表详情
     * @param request
     * @return
     */
    QueryScanFollowDoctorListResponseDTO queryScanFollowDoctorList(QueryScanFollowDoctorListParam request);

    /**
     * 获取诊后的跳转地址
     *
     * @param paramMap
     * @param skipType
     * @return
     */
    String getSkipUrl(Map<String, Object> paramMap, Integer skipType);

}