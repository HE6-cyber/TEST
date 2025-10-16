package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpDoctorTagQueryParam;

import java.util.List;
import java.util.Map;

/**
 * @Classname NethpDoctorTagRpc
 * @Description 医生标签Rpc
 * @Date 2024/2/23 6:11 下午
 * @Created by xuheng
 */
public interface NethpDoctorTagRpc {

    /**
     * 批量获取医生标签
     * @param var1
     * @return
     */
    Map<Long, List<EntityTagRelationDTO>> queryDoctorTagAggList(NethpDoctorTagQueryParam var1);

}
