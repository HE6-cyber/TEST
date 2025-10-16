package com.jd.newnethp.diag.front.center.service.patient.doctor;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MyDoctorServiceListNewDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientDoctorPersonalDetailNewDTO;

import java.util.List;

/**
 * @author : 我的服务列表
 * @version V1.0
 * @date Date : 2022年09月28日 下午5:16
 */
public interface PatientDoctorDetailInfoService {

    /**
     * 获取全部私人医生列表
     *
     * @param pageNum
     * @param pageSize
     * @param userPin
     * @return
     */
    List<PatientDoctorPersonalDetailNewDTO> getPersonalDoctorDetailList(Integer pageNum, Integer pageSize, String userPin);

    /**
     * @param pageNum
     * @param pageSize
     * @param userPin
     * @return
     */
    MyDoctorServiceListNewDTO getMyService(Integer pageNum, Integer pageSize, String userPin);
}