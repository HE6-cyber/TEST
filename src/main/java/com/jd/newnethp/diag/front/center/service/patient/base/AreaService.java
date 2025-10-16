package com.jd.newnethp.diag.front.center.service.patient.base;


import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AreaDTO;

import java.util.List;

/**
 * 区域 remote service
 *
 * @author jinxin25
 * @date 2019-01-02 10:03
 */
public interface AreaService {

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

    /**
     * 根据经纬度获取具体位置信息
     * @param lng
     * @param lat
     * @return
     */
    Division getDivison(Object lng, Object lat);

    }
