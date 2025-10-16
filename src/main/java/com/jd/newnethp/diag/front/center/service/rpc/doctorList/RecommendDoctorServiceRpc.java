package com.jd.newnethp.diag.front.center.service.rpc.doctorList;

import com.jd.newnethp.diag.front.center.common.domain.QueryRecommendDoctorParam;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain.AlgorithmRecommendDTO;
import com.jdh.user.front.jsf.export.dto.DoctorListResultDTO;
import com.jdh.user.front.jsf.export.dto.GetDoctorListBySearchParamDTO;

/**
 * @Author liliting1
 * @Date 2024/1/29
 * @Description: 推荐医生服务
 * @Version 1.0
 */
public interface RecommendDoctorServiceRpc {

    /**
     * 查询推荐医生服务列表
     *
     * @param param
     * @return
     */
    AlgorithmRecommendDTO queryRecommendDoctorList(QueryRecommendDoctorParam param);


    DoctorListResultDTO getDoctorListForAIDoctor(GetDoctorListBySearchParamDTO param);

}
