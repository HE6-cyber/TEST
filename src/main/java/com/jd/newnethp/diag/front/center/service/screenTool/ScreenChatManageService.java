package com.jd.newnethp.diag.front.center.service.screenTool;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RealtimeStreamMsgDto;

/**
 * @Classname ScreenChatManageService
 * @Description 检测会话管理服务
 * @Date 2023/8/14 4:09 下午
 * @Created by xuheng
 */
public interface ScreenChatManageService {

    /**
     * 获取指定key,时间区间的最新消息
     *
     * @param key
     * @param startTime
     * @param endTime
     * @return
     */
    String getRealTimeMsg(String key, long startTime, long endTime);

    /**
     * 缓存实时消息
     *
     * @param key
     * @param score
     * @param msg
     * @return
     */
    boolean cacheRealTimeMsg(String key, double score, String msg);

    /**
     * 重构方法，缓存消息对象; isFinish时，清除缓存zset中的其他数据
     *
     * @param key
     * @param score
     * @param msg
     * @return
     */
    boolean cacheRealTimeMsg(String key, double score, RealtimeStreamMsgDto msg);

    boolean cacheRealTimeMsg(String key, double score, JSONObject msg);
}
