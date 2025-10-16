package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.nethp.model.center.export.domain.DoctorRecommendParam;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.nethp.model.center.export.domain.DoctorRecommendResultDTO;
import com.jd.nethp.model.center.export.domain.ReservationInfoDto;

import java.util.List;
import java.util.Map;

/**
 * @Classname nethpAICenter
 * @Description 互医AI
 * @Date 2021/4/14 2:10 AM
 * @Created by xuheng
 */
public interface NethpAICenterRpc {

    /**
     * 首页根据经纬度推荐医生
     * @param param
     * @return
     */
    List<DoctorRecommendResultDTO> getDoctorRankByGrid(DoctorRecommendParam param);

    /**
     * 医生推荐标准接口
     * @param sceneCode 场景code
     * @param map 参数列表
     * @return
     */
    List<DoctorRecommendRankDTO> doctorRecommend(String sceneCode, Map map);

    /**
     * 查询科室可预约信息
     *
     * @param departId 科室id
     * @param dateList 日期列表
     * @return 可预约信息列表
     */
    List<ReservationInfoDto> reservationInformation(String departId, List<String> dateList);
}
