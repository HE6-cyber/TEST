package com.jd.newnethp.diag.front.center.service.patient.homepage;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.*;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

/**
 * 异步推荐医生及医生信息获取相关接口
 */
public interface AsyncRecommendDoctorService {

    /**
     * 获取推荐医生
     * @param sceneCode
     * @param paramJson
     * @param map
     * @return
     */
    Future<Boolean> recommendDoctor(String logId, String sceneCode, Map paramJson, ConcurrentHashMap<String, List<DoctorRecommendRankDTO>> map);

    /**
     * 根据医院获取医生列表
     * @param logId
     * @param doctorListParamDTO
     * @param pageIndex
     * @param pageSize
     * @param hospitalDocsMap
     * @return
     */
    Future<Boolean> getHospitalDocs(String logId, DoctorListParamDTO doctorListParamDTO, Integer pageIndex, Integer pageSize, ConcurrentHashMap<Long, DoctorForPageDTO> hospitalDocsMap);

}