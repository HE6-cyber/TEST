package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jdh.nethp.doctor.base.client.dto.baseinfo.AreaDTO;

import java.util.List;

/**
 * 获取省市县
 * author zhangshaodi
 *
 * @date 2022/1/14 18:33
 */
public interface AreaExportClientRpc {
    /**
     * 获取省市县
     * @param areaId
     * @return
     */
    List<AreaDTO> searchAreaByParam(Long areaId);

}
