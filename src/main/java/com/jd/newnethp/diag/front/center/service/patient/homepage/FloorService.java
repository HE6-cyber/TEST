package com.jd.newnethp.diag.front.center.service.patient.homepage;

import java.util.Map;

/**
 * 获取页面楼层服务
 *
 * @author dupenglun
 * @date 2021-06-30 14:30
 */
public interface FloorService {

    /**
     * 获取楼层信息
     * @param map 接口入参
     * @return
     */
    Object getFloor(Map map);
}
