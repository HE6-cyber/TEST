package com.jd.newnethp.diag.front.center.service.patient.hall;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;

import java.util.List;
import java.util.Map;

/**
 * 门诊大厅服务接口
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/6 11:17 上午
 */
public interface PatientHallService {

    /**
     * 查询科室列表
     *
     * @param hallDepartmentParam 入参
     * @return 科室列表
     */
    List<HallDepartmentDTO> queryDepartmentList(HallDepartmentParam hallDepartmentParam);

    /**
     * 查询预约信息列表
     *
     * @param hallDepartmentParam 入参
     * @return 预约信息列表
     */
    List<HallDoctorStoreDTO> queryReservationList(HallDepartmentParam hallDepartmentParam);

    /**
     * 查询医生信息列表
     *
     * @param hallDepartmentParam 入参
     * @return 医生列表
     */
    List<HallDoctorDTO> queryDoctorList(HallDepartmentParam hallDepartmentParam);

    /**
     * 查询医生电话及视频问诊服务
     *
     * @param hallDoctorParam 入参
     * @return 问诊服务列表
     */
    List<DoctorPhoneDiagDTO> queryDoctorServiceList(HallDoctorParam hallDoctorParam);

    /**
     * 查询医生号源信息列表
     *
     * @param hallDoctorParam 入参
     * @return 医生号源信息列表
     */
    List<HallDoctorStoreDTO> queryDoctorStoreList(HallDoctorParam hallDoctorParam);

    /**
     * 查询单条医生号源信息,验证号源是否可用
     *
     * @param hallDoctorParam 入参
     * @return 医生号源信息
     */
    HallStoreVerifyDTO verifyDoctorStore(HallDoctorParam hallDoctorParam);

    /**
     * 批量查询医生号源信息列表
     *
     * @param hallDoctorParam 入参
     * @return 医生号源信息集合
     */
    Map<Long, List<HallDoctorStoreDTO>> queryBatchDoctorStoreList(HallDoctorParam hallDoctorParam);

    /**
     * 查询轮播用户提单信息
     *
     * @return
     */
    List<String> queryUserOrderScore();

    /**
     * 门诊大厅判断返回图文还是电话视频预问诊链接
     * @param userPin
     * @param doctorId
     * @return
     */
    HallDoctorRedirectDTO getDoctorListHallPreHref(String userPin, Long doctorId);
}
