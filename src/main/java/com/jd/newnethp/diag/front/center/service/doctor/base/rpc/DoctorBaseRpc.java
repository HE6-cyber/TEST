package com.jd.newnethp.diag.front.center.service.doctor.base.rpc;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.nethp.export.dto.DoctorImgDTO;
import com.jd.nethp.export.dto.DoctorStatusInfoDTO;
import com.jd.nethp.export.dto.DoctorUpdateAuditDTO;
import com.jd.nethp.export.param.DoctorBaseInfoParam;
import com.jd.nethp.export.param.DoctorBindParam;
import com.jd.newnethp.diag.man.center.export.dto.NethpDiagVO;
import com.jd.newnethp.diag.man.center.export.param.DiagESQueryExportParam;
import com.jd.pop.nethp.base.export.dto.HospitalDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.AfterDiagDoctorDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.DepartDiseaseRelationDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.AfterDiagDoctorParam;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.DepartDiseaseRelationParam;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantDepartDiseaseDTO;

import java.util.Date;
import java.util.List;

/**
 * 获取医生信息rpc接口
 *
 * @author makai5
 * @date 2019-12-11 18:38
 */
public interface DoctorBaseRpc {
    /**
     * 查询医生基本信息
     * @param pin
     * @return
     */
    com.jd.nethp.export.dto.DoctorInfoDTO getDoctorInfoByPin(String pin);

    /**
     * 查询医生基本信息
     * @param phone
     * @return
     */
    com.jd.nethp.export.dto.DoctorInfoDTO getDoctorInfoByPhone(String phone);

    /**
     * 通过pin医生审核信息
     * @param pin
     * @return
     */
    DoctorStatusInfoDTO queryDoctorStatusInfoByPin(String pin);

    /**
     * 查询医生基本信息
     * @param pin
     * @return
     */
    com.jd.newnethp.diag.export.doctor.dto.DoctorInfoDTO getDoctorBaseInfo(String pin);

    /**
     * 医生绑定 pin
     * @param param
     * @return
     */
    Boolean bindDoctorAccount(DoctorBindParam param);

    /**
     * 删除医生信息
     * @param phone
     * @return
     */
    Boolean deleteDoctor(String phone);

    /**
     * 根据医生 id 获取医生的私域医院信息
     * @param doctorId
     * @return
     */
    List<HospitalDTO> getDoctorHospitalPri(Long doctorId);

    /**
     * 根据医生id和医生服务场景类型查询医生公域二维码
     * @param doctorId
     * @param serviceType
     * @param businessType
     * @return
     */
    String queryDoctorQRCode(Long doctorId, Integer serviceType, Integer businessType);

    /**
     * ES 查询医生接诊数量
     * @param receptionDoctorPin
     * @param diagType
     * @param startTime
     * @param endTime
     * @return
     */
    Long queryOrderNumOfDoctor(String receptionDoctorPin, Integer diagType, Date startTime, Date endTime);

    /** 查询医生身份证正反图片信息
     * @param pin 医生pin,登录即可查询
     * @return
     */
    List<DoctorImgDTO> getDoctorIdCardImgInfo(String pin);

    /**修改医生基本信息的方法
     * 本方法适用于需要审核的医生信息修改，支持：头像、职称、医院、科室
     * NHFDDoctorBase/updateInfoByPinWithAudit
     * 文档地址：https://cf.jd.com/pages/viewpage.action?pageId=287604230
     * @param doctorBaseInfoParam
     * @return
     */
    Boolean updateInfoByPinWithAudit(DoctorBaseInfoParam doctorBaseInfoParam);

    /**查询医生所有未通过审核的数据（包括待审核数据和驳回数据）
     * NHFDDoctorBase/getUpdateAuditUnpassInfo
     * 文档地址：https://cf.jd.com/pages/viewpage.action?pageId=287604230
     * @param pin
     * @return
     */
    List<DoctorUpdateAuditDTO> getDoctorUpdateAuditUnpassInfo(String pin);

    /**查询医生某项个人信息是否处于待审状态
     * NHFDDoctorBase/getUpdateAuditWaitInfo
     * 文档地址：https://cf.jd.com/pages/viewpage.action?pageId=287604230
     * @param pin
     * @param modifiedItem
     * @return
     */
    Boolean getDoctorUpdateAuditWaitInfo(String pin,Integer modifiedItem);

    /**
     * 根据条件查询问诊记录
     * @param param
     * @return
     */
    Pagination<NethpDiagVO> queryDiagInfoList(DiagESQueryExportParam param);

    /**
     * 根据部门id查询疾病标签
     * @param departmentId
     * @return
     */
    List<TenantDepartDiseaseDTO> queryDiseaseLabelList(String departmentId, String diseaseTenantLine, String tenantType);

    /**
     * 根据部门id查询疾病标签
     * @param secondDepartIds
     * @return
     */
    List<TenantDepartDiseaseDTO> queryTenantLineDepartDiseaseByParam(String diseaseTenantLine, List<Long> secondDepartIds);

    /**
     * 查询科室下对应的疾病
     * @param departDiseaseRelationParam
     * @return
     */
    DepartDiseaseRelationDTO queryDepartDiseaseRelationForDetail(DepartDiseaseRelationParam departDiseaseRelationParam);

    /**
     * 查询诊后医生详情
     * @param afterDiagDoctorParam
     * @return
     */
    AfterDiagDoctorDTO queryAfterDiagDoctorInfoByDoctorId(AfterDiagDoctorParam afterDiagDoctorParam);
}
