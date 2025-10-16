package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;

/**
 * 医生详情服务
 */
public interface DoctorDetailServiceUnit {

    /**
     * 组装相关业务数据
     * 各组件名称以doctor_detail_frame_开头，日志均以doctor_detail_frame_+组件名开头便于日志排查问题
     *
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     * @param queryDoctorDetailParam 查询入参
     */
    void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam);

}