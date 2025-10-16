package com.jd.newnethp.diag.front.center.service.patient.doctor;

import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-07-04 18:30
 */
public interface DoctorActiveService {

    /**
     * 查询医生是否在线
     * @param fullTimeDoctorId 全职医生
     * @param partTimeDoctorId 兼职医生
     * @return
     */
    Map<Long,Boolean> queryDoctorIsOnline(List<Long> fullTimeDoctorId,List<Long> partTimeDoctorId);

    /**
     * 批量查询医生在线状态
     *
     * @param doctorInfos 医生信息列表
     * @return 医生在线状态
     */
    Map<Long, Boolean> queryOnlineStatus(List<DoctorInfoClientDTO> doctorInfos);

}
