package com.jd.newnethp.diag.front.center.service.rpc.userfront;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jdh.user.front.jsf.export.dto.DoctorListResultDTO;
import com.jdh.user.front.jsf.export.dto.GetDoctorListByIdListParamDTO;
import com.jdh.user.front.jsf.export.dto.SearchAiDoctorListParamDTO;

/**
 * 用户前台系统医生列表接口RPC
 *
 * @author pengdeman
 */
public interface DoctorListExportRpc {

    /**
     * 通过医生id集合查询医生列表信息
     *
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param getDoctorListByIdListParam 入参
     * @return 医生列表信息
     */
    DoctorListResultDTO getDoctorListByIdList(String usageScenario, GetDoctorListByIdListParamDTO getDoctorListByIdListParam);

    /**
     * 搜索AI医生列表
     *
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param param 参数
     * @return DoctorListResultDTO
     */
    DoctorListResultDTO searchAiDoctorList(String usageScenario,SearchAiDoctorListParamDTO param);
}
