package com.jd.newnethp.diag.front.center.service.screenTool.impl;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotScreenRecordInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.param.RobotBaseParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@Slf4j
public class RobotScreenRecordInfoServiceImpl implements RobotScreenRecordInfoService {


    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Long getScreenRecordCount(RobotBaseParam param) {
        log.info("RobotScreenRecordInfoServiceImpl.getScreenRecordCount param={}", JsonUtil.toJSONString(param));
        Long screenItemId = param.getScreenItemId();
        if (Objects.isNull(screenItemId)){
            log.info("RobotScreenRecordInfoServiceImpl.getScreenRecordCount screenItemId为空");
            return 0L;
        }
        String dayTime = DateUtil.getDate("yyyyMMdd");
        String redisKey =String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_COUNT_CACHE,screenItemId,dayTime);
        String redisValue = jimRedisService.get(redisKey);
        log.info("RobotScreenRecordInfoServiceImpl.getScreenRecordCount redisKey={},redisValue={}",redisKey,redisValue);
        if (StringUtil.isBlank(redisValue)){
            return 0L;
        }
        Long recordCount= Long.valueOf(redisValue);
        return recordCount;
    }

    @Override
    public void addScreenRecordCountToCache(Long screenItemId) {
        // 写缓存
        String dayTime = DateUtil.getDate("yyyyMMdd");
        String redisKey =String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_COUNT_CACHE,screenItemId,dayTime);
        String totalRedisKey =String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_TOTAL_COUNT_CACHE,screenItemId);
        jimRedisService.incBy(redisKey,1L);
        jimRedisService.expire(redisKey,100000);
        jimRedisService.incBy(totalRedisKey,1L);
    }


}
