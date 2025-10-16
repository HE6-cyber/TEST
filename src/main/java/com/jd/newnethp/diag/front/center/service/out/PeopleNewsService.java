package com.jd.newnethp.diag.front.center.service.out;

import java.util.Map;

/**
 * 人民日报相关服务
 *
 * @author zhengkai5
 * @date 2019-12-17 17:38
 */
public interface PeopleNewsService {
    /**
     * 用户PIN绑定到对用accessToken
     * @param gwMap
     */
    void saveUserPinOnAccessToken(Map gwMap);
}
