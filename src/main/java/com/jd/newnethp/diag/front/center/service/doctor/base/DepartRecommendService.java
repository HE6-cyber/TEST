package com.jd.newnethp.diag.front.center.service.doctor.base;

import com.jd.newnethp.diag.front.center.export.dto.param.DepartRecommendParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DepartRecommendDTO;
import java.util.List;

/**
 * @author hexushuai@jd.com
 * @version 1.0.0
 * @description 科室推荐相关接口
 * @date 2022/3/23 6:42 下午
 */
public interface DepartRecommendService {

    /**
     * 京医-获取推荐科室列表
     * @return
     */
    List<DepartRecommendDTO> queryDepartRecommendList(DepartRecommendParamDTO departRecommendParamDTO);
}
