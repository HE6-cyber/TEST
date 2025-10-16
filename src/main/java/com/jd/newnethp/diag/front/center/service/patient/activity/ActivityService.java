package com.jd.newnethp.diag.front.center.service.patient.activity;

import com.jd.medicine.inventory.export.dto.FictitiousActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivityExportDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagCareServiceCardDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorSkuActivityDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 医生参与的活动
 *
 * @author dupenglun
 * @date 2020-11-12 18:05
 */
public interface ActivityService {


    /**
     * 根据医生id与skuId获取对应服务活动信息
     * @param doctorId
     * @param skuId
     * @return
     */
    DoctorSkuActivityDTO getDoctorServiceSkuActivity(Long doctorId, Long skuId,String userPin);

    /**
     * 批量获取医生服务活动信息
     * @param doctorIds
     * @return
     */
    Map<String, ActivitySkuDTO> getDoctorActivityInfo(List<Long> doctorIds);

    /**
     * 根据活动id查询活动信息
     * @param activityId
     * @return
     */
    ActivityExportDTO getActivityInfoById(String activityId);

    /**
     * 通过活动id、订单id、参与id查询活动服务信息
     * @param pin  用户pin
     * @param body 活动id、订单id、活动参与id 任一个即可 {"activityId":123,"orderId":234,"activityAttendId":345}
     * @return 关爱卡dto
     */
    DiagCareServiceCardDTO getActivityInfoByIds(String pin,String body);

    /**获取活动价
     * @return
     */
    Map<String, BigDecimal> getActivityPrice();



}