package com.jd.newnethp.diag.front.center.service.rpc.teamquery;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamQueryParam;

/**
 * 专家团队RPC
 *
 * @author pengdeman
 */
public interface NethpTeamQueryClientRpc {

    /**
     * 获取专家团队列表
     *
     * @param param 入参
     * @return 专家团队列表
     */
    Pagination<NethpTeamDTO> getDoctorPageList(NethpTeamListQueryParam param);

    /**
     * 获取专家团队信息
     *
     * @param param 入参
     * @return 专家团队信息
     */
    NethpTeamDTO getDoctorTeamBaseInfo(NethpTeamQueryParam param);

}
