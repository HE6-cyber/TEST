package com.jd.newnethp.diag.front.center.service.doctor.base;

import com.jd.health.recommend.export.domain.DepartmentDoctorRecommend;

import java.util.List;
import java.util.Map;

/**
 * 推荐系统相关接口
 *
 * @author dupenglun
 * @date 2020-09-21 14:56
 */
public interface DoctorRecommendInfoService {

    /**
     * 楼层找医生推荐科室和推荐医生信息
     * @param departId 科室id
     * @param doctorNum 医生数量
     * @return
     */
    DepartmentDoctorRecommend getDepartmentDoctorRecommend(Long departId, Integer doctorNum);

    /**
     * 楼层找医生推荐科室和推荐医生信息
     * @param departId 科室id
     * @param doctorNum 医生数量
     * @return
     */
    DepartmentDoctorRecommend getDepartmentDoctorRecommendByPin(String userPin,Long departId, Integer doctorNum);

    /**
     * 医生服务集合页-从主站订单详情页领取优惠券卡片点击进入
     * functionId: NHPFDoctorRecommendExport/doctorServiceListDoctorRecommend
     * @param map
     * @return
     */
    List<Object> doctorServiceListDoctorRecommend(String userPin, Map map);
}