package com.jd.newnethp.diag.front.center.service.screenTool.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RealtimeStreamMsgDto;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * @Classname ScreenChatManageServiceImpl
 * @Description 检测会话管理服务
 * @Date 2023/10/28 1:49 上午
 * @Created by xuheng
 */
@Slf4j
@Service
public class ScreenChatManageServiceImpl implements ScreenChatManageService {

    /**
     * log
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public String getRealTimeMsg(String key, long startTime, long endTime) {
        Set<String> strings = jimRedisService.zRevRangeByScore(key, startTime, endTime);
        if (CollectionUtil.isEmpty(strings)) {
            return null;
        }
        String s = strings.stream().findFirst().orElse(null);
        if (StringUtil.isBlank(s)) {
            return null;
        }
        return s;
    }

    @Override
    public boolean cacheRealTimeMsg(String key, double score, String msg) {
        Boolean zadd = jimRedisService.zadd(key, score, msg);
        jimRedisService.expire(key, RedisConstant.FIFTEEN_DAYS_IN_SECOND);
        return zadd;
    }

    @Override
    public boolean cacheRealTimeMsg(String key, double score, RealtimeStreamMsgDto msg) {
        String value = JsonUtil.toJSONString(msg);
        Boolean zadd = jimRedisService.zadd(key, score, value);
        jimRedisService.expire(key, RedisConstant.FIFTEEN_DAYS_IN_SECOND);
        if (msg.getIsfinish()) {
            jimRedisService.getJimClient().zRemRangeByScore(key, -1, score - 1);
            log.info("ScreenChatManageServiceImpl cacheRealTimeMsg after,count:{}", jimRedisService.zCard(key));
        }
        return zadd;
    }

    @Override
    public boolean cacheRealTimeMsg(String key, double score, JSONObject msg) {
        logger.info("ScreenChatManageServiceImpl -> cacheRealTimeMsg | cacheMsg:{}", msg.toJSONString());
        if (msg.isEmpty()) {
            return false;
        }
        Boolean zadd = jimRedisService.zadd(key, score, msg.toJSONString());
        jimRedisService.expire(key, 24 * 60 * 60L);
        return zadd;
    }
}
