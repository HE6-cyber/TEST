package com.jd.newnethp.diag.front.center.service.patient.color;

import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.IMRecommendDoctorListItem;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;

import java.util.List;
import java.util.Map;

/**
 * 推荐医生接口
 *
 * @author chenweixu3
 * @date 2022/4/7 11:08 AM
 **/
public interface RecommendDoctorService {

    /**
     * 通用泛化调用推荐医生接口
     */
    List<IMRecommendDoctorListItem> commonRecommendDoc(GenericDTO genericDTO);

    /**
     * 泛化调用推荐医生
     * 推荐接口：com.jd.nethp.model.center.export.service.DoctorRecommendExport#doctorRecommend
     *
     * @param genericId 泛化调用id
     * @param param 请求参数
     * @return 推荐医生信息
     */
    List<DoctorRecommendRankDTO> generalizationCallRecommend(String genericId, Map param);

    /**
     * 基于医生列表异步框架实现医生信息填充
     *
     * @param config 医生列表异步框架配置信息
     * @param doctorIds 医生id集合
     * @param param 接口入参
     * @return 医生列表信息
     */
    List<DoctorListItemDTO> buildRecommendDoctorInfoList(String config, List<Long> doctorIds, Map param);

}