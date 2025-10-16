package com.jd.newnethp.diag.front.center.service.newuser;

import com.alibaba.fastjson.JSONObject;

/**
 * 新用户服务
 *
 * @author liuxiaoye9
 */
public interface NewUserService {

    /**
     * 判断用户是否为新用户。并按要求执行是否灌券逻辑
     * @param userPin 用户PIN码
     * @param sceneCode 场景代码
     * @return true表示是新用户，false表示不是新用户
     */
    boolean judgeIsNewUserAndSendCoupon(String userPin, String sceneCode);

    /**
     * 判断用户是否为新用户。并按要求执行是否灌券逻辑
     * @param userPin 用户PIN码
     * @param sceneCode 场景代码
     * @return true表示是新用户，false表示不是新用户
     */
    Object sendCouponAndPop(String userPin, String sceneCode, Integer sendType);

    /**
     * 获取新人标签
     * @param bodyJson 请求参数
     * @return 新人标签
     */
    Object getNewUserLabel(JSONObject bodyJson);
}
