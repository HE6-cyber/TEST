package com.jd.newnethp.diag.front.center.service.patient.cmppit.rpc;

import com.jd.newnethp.diag.patient.center.export.core.dto.CmpPictureDTO;
import java.util.List;

/**
 * 坑位相关rpc调用接口
 *
 * @author pengdeman
 * @date 2021-04-22 17:10
 */
public interface CmpPitJsfServiceRpc {

    /**
     * 根据坑位id查询素材
     * @param pitId 坑位id
     * @return 坑位信息
     */
    List<CmpPictureDTO> getPicturesByPitId(Integer pitId);
}
