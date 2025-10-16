package com.jd.newnethp.diag.front.center.service.patient.base;


import java.util.Map;

/**
 * 患者端首页service接口
 *
 * @author jinxin25
 * @date 2018-11-13 10:45:15
 */
public interface HotSearchService {

    /**
     * 获取患者端搜索热搜词
     * @param map
     * @return String
     */
    String getHotSearchWord(Map map);
}
