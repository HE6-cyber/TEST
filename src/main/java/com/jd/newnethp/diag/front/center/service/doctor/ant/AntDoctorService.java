package com.jd.newnethp.diag.front.center.service.doctor.ant;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.nethp.export.dto.DoctorPracticeDTO;
import com.jd.nethp.export.dto.QualificationDTO;
import com.jd.newnethp.diag.front.center.export.doctor.ant.param.DoctorStatusSyncParam;
import com.jd.newnethp.diag.front.center.export.doctor.ant.param.FrontDoctorImgParam;
import com.jd.newnethp.diag.front.center.export.doctor.ant.param.QualificationParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorAuthStatus;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.AntRequestVo;


/**
 * 蚂蚁大夫医生端服务
 *
 * @author madekai
 * @date 2019-12-14 15:41
 */
public interface AntDoctorService {

    /**
     * 查询医生资质认证信息
     *
     * @param doctorPin 医生pin
     * @param source 调用方
     * @return QualificationDTO
     */
    QualificationDTO getQualificationByPin(String doctorPin, Short source);

    /**
     * 保存医生资质认证信息
     *
     * @param qualificationParam 资质认证信息
     * @return JsfResult<Boolean>
     */
    JsfResult<Boolean> saveQualification(QualificationParam qualificationParam);

    /**
     * 查询医生执医认证信息
     *
     * @param doctorPin 医生pin
     * @return DoctorPracticeDTO
     */
    DoctorPracticeDTO getPracticeByPin(String doctorPin);

    /**
     * 保存医生执医认证信息
     *
     * @param frontDoctorImgParam 执医认证信息
     * @return JsfResult<Boolean>
     */
    JsfResult<Boolean> savePracticeImgs(FrontDoctorImgParam frontDoctorImgParam);

    /**
     * 医生认证状态同步
     *
     * @param doctorStatusSyncParam 同步参数
     * @return Boolean
     */
    Boolean syncDoctorAuthStatusToAntPlatform(DoctorStatusSyncParam doctorStatusSyncParam);

    /**
     * 医生基础信息同步
     *
     * @param qualificationParam 医生基础信息
     * @return Boolean
     */
    Boolean syncDoctorDataToAntPlatform(QualificationParam qualificationParam);

    /**
     * 获取医生邀请患者二维码
     *
     * @param openId 医生OpenId
     * @param widthLogo True|false 默认true
     * @return String
     */
    String getQrCodeToPatient(String openId, Boolean widthLogo);

    /**
     * 查询医生认证状态
     *
     * @param openId 微信openId
     * @return DoctorAuthStatus
     */
    DoctorAuthStatus getDoctorAuthStatus(String openId);

    /**
     * 医生招募 统计医生信息
     * @param antRequestVo
     * @return
     */
    Boolean doctorExpInfo(AntRequestVo antRequestVo);


}
