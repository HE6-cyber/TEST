package com.jd.newnethp.diag.front.center.service.screenTool.strategy;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;

/**
 * @author lijinzhao6
 * @description: 创建会话策略
 * @date 2024/5/22 15:35
 */
public interface RobotCreateSessionStrategy {

    /**
     * 创建会话
     *
     * @param screenItemInfo
     * @return
     */
    JSONObject create(ScreenItemInfo screenItemInfo);

}
