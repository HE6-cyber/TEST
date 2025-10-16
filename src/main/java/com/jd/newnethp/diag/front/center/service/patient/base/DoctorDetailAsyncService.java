package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import java.util.concurrent.Future;

/**
 * 医生详情异步处理接口
 *
 * @author pengdeman
 */
public interface DoctorDetailAsyncService {


    /**
     * 医生主页前置数据查询
     * 数据均放到DoctorDetailModuleDTO的middleObject中
     *
     * @param doctorDetail 医生详情基础信息
     * @param response 医生详情返回结果
     * @param moduleInfo 医生详情配置信息
     * @param beforeComponent 执行的组件名
     * @param param 接口查询入参
     * @return
     */
    Future<Boolean> executeDoctorDetailBeforeProcess(DoctorInfoDetailClientDTO  doctorDetail, DoctorDetailConfigDTO response, DoctorDetailModuleDTO moduleInfo, String beforeComponent, QueryDoctorDetailParam param);

    /**
     * 组装医生详情相关业务数据
     *
     * @param doctorDetail 医生详情基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     * @param queryDoctorDetailParam 接口查询入参
     * @param module 要执行的模块
     * @return 执行结果
     */
    Future<Boolean> queryDoctorDetailScheduling(DoctorInfoDetailClientDTO  doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, String module, QueryDoctorDetailParam queryDoctorDetailParam);

    /**
     * 医生主页后置数据处理
     *
     * @param doctorDetail 医生详情基础信息
     * @param response 医生详情返回结果
     * @param moduleInfo 医生详情配置信息
     * @param afterComponent 执行的组件名
     * @param param 接口查询入参
     * @return
     */
    Future<Boolean> executeDoctorDetailAfterProcess(DoctorInfoDetailClientDTO  doctorDetail, DoctorDetailConfigDTO response, DoctorDetailModuleDTO moduleInfo, String afterComponent, QueryDoctorDetailParam param);

}