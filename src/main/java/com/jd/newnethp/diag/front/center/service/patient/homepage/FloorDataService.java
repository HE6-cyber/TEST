package com.jd.newnethp.diag.front.center.service.patient.homepage;

import java.util.Map;

/**
 * 获取页面楼层数据服务
 *
 * @author dupenglun
 * @date 2021-06-30 14:30
 */
public interface FloorDataService {

    boolean isAccept(Map map);

    /**
     * 获取楼层信息
     * @param map 接口入参
     */
    Object getFloorData(Map map);
}
