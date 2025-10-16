package com.jd.newnethp.diag.front.center.service.rpc.ai;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jdh.nethp.doctor.diag.client.aiavatar.dto.JDHDoctorAiAvatarInfoDTO;
import com.jdh.nethp.doctor.diag.client.aiavatar.param.DoctorAiAvatarInQueryParam;

import java.util.List;

/**
 * AI医生相关接口
 *
 * @author pengdeman
 */
public interface JDHDoctorAiAvatarClientRpc {

    /**
     * 获取有效AI医生列表
     *
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param param 入参
     * @return 医生列表
     */
    List<JDHDoctorAiAvatarInfoDTO> queryAiAvatarDataByPageInfo(String usageScenario, DoctorAiAvatarInQueryParam param);

    /**
     * 根据医生id或医生pin集合获取AI医生信息
     *
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param param
     * @return
     */
    List<JDHDoctorAiAvatarInfoDTO> queryDoctorAiAvatarInfoListByIdOrPin(String usageScenario, DoctorAiAvatarInQueryParam param);

    /**
     * 查询AI医生信息
     * @param usageScenario
     * @param doctorAiAvatarInQueryParam
     * @return
     */
    JDHDoctorAiAvatarInfoDTO queryDoctorAiAvatarInfo(String usageScenario, DoctorAiAvatarInQueryParam doctorAiAvatarInQueryParam);

}
