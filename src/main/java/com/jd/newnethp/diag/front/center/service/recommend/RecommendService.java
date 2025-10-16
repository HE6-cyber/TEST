package com.jd.newnethp.diag.front.center.service.recommend;

import com.jd.newnethp.diag.front.center.export.recommend.dto.DoctorQuickRecommendDTO;
import com.jd.newnethp.diag.front.center.export.recommend.dto.ImRecommendDoctorServiceDTO;
import com.jd.newnethp.diag.front.center.export.recommend.dto.PreInquiryRecommendDoctorParam;

import java.util.List;
import java.util.Map;

/**
 * 推荐相关业务
 *
 * @author pengdeman
 */
public interface RecommendService {

    /**
     * IM推荐医生服务
     *
     * @param paramMap 入参
     * @return 推荐医生服务
     */
    ImRecommendDoctorServiceDTO   imRecommendDoctorService(Map<String, Object> paramMap);

    /**
     * 极速问诊预问诊推荐医生
     *
     * @param param 入参对象
     * @return 预问诊推荐医生
     */
    List<DoctorQuickRecommendDTO> rapidDiagPreInquiryRecommendDoctor(PreInquiryRecommendDoctorParam param);

    /**
     * 猜你想问算法推荐
     * @param scene
     * @param param
     * @return
     */
    List<Map<String, Object>> guessAskRecommend(String scene,Map param);


}
