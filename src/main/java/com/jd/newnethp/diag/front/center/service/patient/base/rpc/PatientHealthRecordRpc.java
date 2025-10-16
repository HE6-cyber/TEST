package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.pop.patient.client.domain.*;
import com.jd.pop.patient.client.domain.contact.PatientContactInfoDTO;
import java.util.List;
import java.util.Set;

/**
 * 健康档案rpc操作
 *
 * @author jinxin25
 * @date 2018 -11-27 19:06:14
 */
public interface PatientHealthRecordRpc {

    /**
     * 获取健康档案列表
     *
     * @param userPin the user pin
     * @return List<IntHosPatientInfoDTO> patient info list
     */
    List<IntHosPatientInfoDTO> getPatientInfoList(String userPin);

    /**
     * 新增健康档案
     *
     * @param intHosPatientInfoDTO the int hos patient info dto
     * @return IntHosPatientInfoDTO int hos patient info dto
     */
    IntHosPatientInfoDTO savePatientInfo(IntHosPatientInfoDTO intHosPatientInfoDTO);
    /**
     * 修改健康档案
     * 统一健康档案后，此接口不再使用
     *
     * @param intHosPatientInfoDTO need id
     * @return Boolean boolean
     */
    @Deprecated
    Boolean updatePatientInfo(IntHosPatientInfoDTO intHosPatientInfoDTO);

    /**
     * 修改健康档案
     * 统一健康档案后使用此接口
     *
     * @param intHosPatientInfoDTO need id
     * @return Boolean boolean
     */
    Boolean updatePatientInfoUnit(IntHosPatientInfoDTO intHosPatientInfoDTO);

    /**
     * 删除健康档案
     *
     * @param intHosPatientInfoDTO need id
     * @return Boolean boolean
     */
    Boolean delPatientInfo(IntHosPatientInfoDTO intHosPatientInfoDTO);

    /**
     * 查询患者信息某项属性具体信息列表
     *
     * @param userPin the user pin
     * @param type    the type
     * @return List<IntHosPatienSpecificInfoDTO> assigned attribute info
     */
    List<IntHosPatienSpecificInfoDTO> getAssignedAttributeInfo(String userPin, Integer type);

    /**
     * 查询患者详情
     *
     * @param intHosPatientInfoDTO need id & userPin
     * @return IntHosPatientInfoDTO patient detail info
     */
    IntHosPatientInfoDTO getPatientDetailInfo(IntHosPatientInfoDTO intHosPatientInfoDTO);

    /**
     * 更新患者信息
     * @param pin
     * @param patientId
     */
    Boolean updatePatientInfoByUserPinAndPatientId(String pin, Long patientId);

    /**
     * 保存患者疾病标签
     * @param patientTagInfoParam
     * @return
     */
    Boolean updatePatientDiseaseTag(List<PatientTagInfoParam> patientTagInfoParam);

    /**
     * 获取患者明细，用于下单
     *
     * @param patientId 业务主键
     * @param userPin   用户PIN
     * @return 患者信息
     */
    IntHosPatientInfoDTO getPatientDetailByPatientId(Long patientId, String userPin);


    /**
     * 实名认证
     * https://cf.jd.com/pages/viewpage.action?pageId=257524927
     * @param idCardNum
     * @param userName
     * @return
     */
    boolean verifyIdCardInfo(String idCardNum, String userName);

    List<PatientContactInfoDTO> queryPatientContactList(Long patientId,Set<Integer> contactTypes);

}
