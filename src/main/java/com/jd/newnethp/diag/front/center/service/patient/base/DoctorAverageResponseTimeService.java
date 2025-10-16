package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;

/**
 * 医生平均响应时间处理服务
 *
 * @author pengdeman
 */
public interface DoctorAverageResponseTimeService {
    /**
     * 通过响应时长获取对应的响应实体
     * @param responseMinute 响应时长，单位分钟
     * @return
     */
    DoctorAverageResponseTimeDTO getResponseTime(Double responseMinute);

    /**
     * 通过响应时长获取对应的响应实体
     * @param responseSeconds 响应时长，单位秒
     * @return
     */
    DoctorAverageResponseTimeDTO getResponseTimeBySeconds(Double responseSeconds);

    /**
     * 根据时间段返回等待时间，时间取自大数据推数
     * @param doctorId
     * @return
     */
    DoctorAverageResponseTimeDTO getResponseTimeByDoctorId(Long doctorId);

}
