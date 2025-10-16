package com.jd.newnethp.diag.front.center.service.patient.healthfile;

import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientGuardianDTO;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.UserBasicInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.healthfile.DiseaseTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.healthfile.PatientDiseaseTagRequest;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.model.DiseaseTagRequest;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.newnethp.in.diag.export.im.dto.PidDpinNewDTO;
import com.jd.pop.patient.client.domain.BasePatientInfoDTO;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 * 患者健康档案服务
 */
public interface PatientHealthFileService {

    /**
     * 获取患者疾病标签值
     * @param request
     * @return
     */
    List<DiseaseTagDTO> getDiseaseTagList(DiseaseTagRequest request);
    

    /**
     * 保存标签
     * @param diseaseTagRequest
     * @return
     */
    boolean savePatientHide(PatientDiseaseTagRequest diseaseTagRequest);

    /**
     * 查询患者详情信息
     * @param map
     * @return
     */
    PatientInfoDetailDTO getPatientDetailInfo(Map map);

    /**
     * 修改健康档案
     * 统一健康档案后，使用此接口
     *
     * @param gwParam need id
     * @return Boolean boolean
     */
    Boolean updatePatientInfoUnit(Map gwParam);

    /**
     * 修改健康档案
     * 处方实名优化-患者信息变更
     *
     * @param diagId diagId
     * @param basePatientInfoDTO need patientId
     * @return Boolean boolean
     */
    Boolean updatePatientInfoForRx(Long diagId, BasePatientInfoDTO basePatientInfoDTO) throws ParseException;

    /**
     * 添加患者档案新接口
     * @param patientInfoDetailDTO
     * @return
     */
    Map<String,Object> addPatientInfo(PatientInfoDetailDTO patientInfoDetailDTO) throws ParseException;

    /**
     * 删除患者档案新
     * @param patientId
     * @param userPin
     * @param tenantType
     * @return
     */
    Boolean deletePatientInfo(Long patientId, String userPin, String tenantType);

    /**
     * 更新患者档案新
     * @param patientInfoDetailDTO
     * @return
     */
    Map<String,Object> updatePatientInfo(PatientInfoDetailDTO patientInfoDetailDTO) throws ParseException;

    /**
     * 查询患者档案新
     * @param patientId
     * @param userPin
     * @param tenantType
     * @return
     */
    PatientInfoDetailDTO queryPatientInfo(Long patientId,String userPin,String tenantType);
    /**
     * 批量查询患者档案新
     * @param userPin
     * @param tenantType
     * @return
     */
    List<PatientInfoDetailDTO> queryPatientInfoList(String userPin,String tenantType);

    /**
     * 分页查询查询患者档案新
     * @param patientId
     * @param patientIds
     * @param tenantType
     * @param pageSize
     * @param pageNo
     * @return
     */
    List<PatientInfoDetailDTO> pagePatientInfo(String userPin,Long patientId, List<Long> patientIds, String tenantType, Integer pageSize, Integer pageNo);

     /**
     * 分页查询查询患者档案 便捷复诊
     * @return
     */
    List<PatientInfoDetailDTO> fastServicePagePatientInfo(Long doctorId, String userPin);

    /**
     * 便捷复诊服务 拉取该pin下与该医生有过问诊单的pid 患者信息集合
     * @param doctorId
     * @param userPin
     * @return
     */
    List<IntHosPatientInfoDTO> getFastServicePatientInfoList(Long doctorId, String userPin);


    /**
     * 更新或者插入患者信息
     * @param userPin
     * @param patientInfoListItemDTO
     * @return
     */
    PatientInfoListItemDTO upOrInsertPatientInfo(String userPin, PatientInfoListItemDTO patientInfoListItemDTO);

    PatientInfoDetailDTO upOrInsertPatientInfoV2(String userPin, PatientInfoDetailDTO patientInfoDetailDTO) throws ParseException;

    /**
     * 重复的时候使用
     * @param userPin
     * @param patientInfoListItemDTO
     * @return
     */
    PatientInfoListItemDTO getDuplicatePatientInfo(String userPin, PatientInfoListItemDTO patientInfoListItemDTO);

    /**
     * 查询患者监护人信息
     *
     * @param userPin
     * @param patientId
     * @return
     */
    PatientGuardianDTO queryPatientGuardianInfo(String userPin, Long patientId);

    /**
     * 新增/修改患者信息
     *
     * @param patientGuardianDTO
     * @return
     */
    Boolean addOrUpdatePatientGuardianInfo(PatientGuardianDTO patientGuardianDTO);
    /**
     * 根据患者PIN查询基础信息
     * @param userPin
     * @return
     */
    UserBasicInfoDTO getUserBasicInfoByPin(String userPin);

    /**
     * 获取健康档案列表  老接口，从患者中心迁过来的
     * @param userPin
     * @return
     */
    @Deprecated
    List<PatientInfoListItemDTO> getPatientInfoListV2(String userPin);

    /**
     * 删除患者档案 老的老接口，从患者中心迁过来的
     * @param patientId
     * @param userPin
     * @param tenantType
     * @return
     */
    @Deprecated
    Boolean deletePatientInfoV2(Long patientId,String userPin,String tenantType);

    /**
     * 查患者档案下的最新会话
     * @param doctorId
     * @param userPin
     * @return
     */
    PidDpinNewDTO queryLatestSession(Long doctorId, String userPin);

}