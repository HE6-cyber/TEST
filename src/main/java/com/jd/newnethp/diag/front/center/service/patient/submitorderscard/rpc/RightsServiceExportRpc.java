package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.VenderInfoDTO;

/**
 * 权益相关
 *
 * @author pengdeman
 */
public interface RightsServiceExportRpc {

    /**
     * 根据店铺会员服务包id获取店铺信息
     *
     * @param servicePackId 服务包id
     * @return 店铺信息
     */
    VenderInfoDTO getVenderInfoByServicePackId(Long servicePackId);

    /**
     * 是否有权益
     *
     * @param occupyDTO 入参对象
     * @return 是否有权益
     */
    boolean haveRights(OccupyDTO occupyDTO);
}
