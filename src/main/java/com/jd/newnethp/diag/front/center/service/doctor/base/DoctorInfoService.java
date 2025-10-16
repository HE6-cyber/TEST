package com.jd.newnethp.diag.front.center.service.doctor.base;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.nethp.export.dto.DoctorImgDTO;
import com.jd.nethp.export.dto.DoctorUpdateAuditDTO;
import com.jd.nethp.export.param.DoctorBaseInfoParam;
import com.jd.newnethp.diag.export.doctor.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.export.doctor.dto.BindDataDTO;
import com.jd.newnethp.diag.front.center.export.doctor.dto.DepartmentDiseaseLabelDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.yellowpagesdoctor.YellowPagesDoctorDutyListDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPosterInfoDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorStatusInfoDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.YellowPagesDoctorInfoDTO;
import com.jd.newnethp.diag.man.center.export.dto.NethpDiagVO;
import com.jd.newnethp.diag.man.center.export.param.DiagESQueryExportParam;
import com.jd.pop.nethp.base.export.dto.HospitalDTO;
import com.jd.pop.nethp.base.export.param.YellowPagesDoctorQueryParam;

import java.util.Date;
import java.util.List;

public interface DoctorInfoService {

    /**
     * 根据pin查询医生所属组织是否是胡大一心脏中心
     * @param doctorPin
     * @return
     */
    boolean getDoctorIsHeartCenter(String doctorPin);

    /**
     * 根据pin获取医生审核信息
     * @param doctorPin
     * @return
     */
    DoctorStatusInfoDTO getDoctorStatusInfo(String doctorPin);

    /**
     * 根据pin查询出医生信息
     * @param doctorPin
     * @return
     */
    DoctorInfoDTO getDoctorBaseInfo(String doctorPin);

    /**
     * 根据pin组装义诊海报信息
     * @param doctorPin
     * @return
     */
    DoctorPosterInfoDTO getDoctorPosterInfo(String doctorPin);

    /**
     * 获取医生绑定信息
     * 该服务不是纯包接口，互医有自己的业务
     * @param doctorPin
     * @return
     */
    BindDataDTO getDoctorBindInfo(String doctorPin);

    /**
     * 医生绑定信息 pin
     * 该服务不是纯包接口，互医有自己的业务
     * @param doctorPin
     * @return
     */
    Boolean bindDoctorAccount(String doctorPin);

    /**
     * 删除医生信息 pin
     * 该服务不是纯包接口，互医有自己的业务
     * @param doctorPin
     * @return
     */
    Boolean deleteWaitBindDoctor(String doctorPin);
    /**
     * 根据医生 id 获取医生的私域医院信息
     * @param doctorId
     * @return
     */
    List<HospitalDTO> getDoctorHospitalPri(Long doctorId);

    /**
     * 查询医生下某一时间段中除去diagType类型订单之外的接诊的订单数量
     * @param receptionDoctorPin
     * @param diagType 排除的订单类型-追问包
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
     * 查询黄页医生详情
     * @param yellowPagesDoctorQueryParam
     * @return
     */
    YellowPagesDoctorInfoDTO queryYellowPagesDoctorDetail(YellowPagesDoctorQueryParam yellowPagesDoctorQueryParam, String userPin);

    /**
     * 根据条件查询问诊记录
     * @param param
     * @return
     */
    Pagination<NethpDiagVO> queryDiagInfoList(DiagESQueryExportParam param);

    /**
     * 根据科室id查询疾病标签id列表
     * @param departmentId
     * @return
     */
    List<DepartmentDiseaseLabelDTO> queryDiseaseLabelByDepartmentId(String departmentId, String diseaseTenantLine, String tenantType);

    /**
     * 根据科室id查询疾病标签id列表
     * @param departmentId
     * @return
     */
    List<DepartmentDiseaseLabelDTO> diseaseLabelByDepartmentIdRecord(String departmentId, String diseaseTenantLine);

    /**
     * 根据科室id查询疾病标签id列表
     * @param departmentId
     * @return
     */
    List<DepartmentDiseaseLabelDTO> queryDiseaseLabelByDoctorIdAndDepartmentId(Long doctorId,String departmentId, String tenantType);

    /**
     * 获取黄页医生值班信息
     * @param queryParam
     * @return
     */
    YellowPagesDoctorDutyListDTO getDutyList(YellowPagesDoctorQueryParam queryParam);

}
