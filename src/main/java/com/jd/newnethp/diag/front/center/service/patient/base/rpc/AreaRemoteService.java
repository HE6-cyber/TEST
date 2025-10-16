package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.pop.nethp.base.export.dto.AreaDTO;

import java.util.List;

/**
 * 区域 remote service
 *
 * @author jinxin25
 * @date 2019-01-02 10:03
 */
public interface AreaRemoteService {

    /**
     * 获取热门城市
     *
     * @return List<AreaDTO>
     */
    List<AreaDTO> getHotCityList();

    /**
     * 获取全国省份
     *
     * @return List<AreaDTO>
     */
    List<AreaDTO> getAllProvinces();

    /**
     * 根据省id获取该省全部市
     *
     * @param provinceId
     * @return List<AreaDTO>
     */
    List<AreaDTO> getCityListByProvince(Integer provinceId);
}
