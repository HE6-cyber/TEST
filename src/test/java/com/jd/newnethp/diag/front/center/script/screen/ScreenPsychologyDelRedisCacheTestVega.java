package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * 心理数字人-清楚数据的时候删除相关缓存脚本
 */
public class ScreenPsychologyDelRedisCacheTestVega extends SingletonScript {


    @Autowired
    private JimRedisService jimRedisService;


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPsychologyDelRedisCacheTestVega-->inter={}", JsonUtil.toJSONString(binding));
        Long screenItemId = (Long) binding.getVariable("screenItemId");
        String userPin = (String) binding.getVariable("pin");


        String  nowDateStr = DateUtil.formatDate(new Date(),"yyyyMMdd");
        StringJoiner joiner  = new StringJoiner("_");

        // 总次数
        String  redisLimitKey = "screen_record_psy_limit_times";
        String  redisKey = joiner.add(redisLimitKey).add(userPin).add(String.valueOf(screenItemId)).add(nowDateStr).toString();

        logger.info("ScreenPsychologyDelRedisCacheTestVega redisKey={}",redisKey);
        jimRedisService.del(redisKey);

        // 剩余次数
        String  useTimesKeyPrefix = "screen_record_used_times";
        StringJoiner usedJoiner = new StringJoiner("_");
        usedJoiner.add(useTimesKeyPrefix).add(userPin)
                .add(String.valueOf(screenItemId)).add(nowDateStr);
        String usedCacheKey = usedJoiner.toString();
        logger.info("ScreenPsychologyDelRedisCacheTestVega usedCacheKey={}",usedCacheKey);
        jimRedisService.del(usedCacheKey);


        // 缓存中记录分享次数
        StringJoiner joinerShare  = new StringJoiner("_");
        String  redisShareTimesKey = "screen_record_psy_share_times";
        String  redisShareTimesCacheKey =  joinerShare.add(redisShareTimesKey).add(userPin).add(String.valueOf(screenItemId)).add(nowDateStr).toString();
        logger.info("ScreenPsychologyDelRedisCacheTestVega redisShareTimesCacheKey={}",redisShareTimesCacheKey);
        jimRedisService.del(redisShareTimesCacheKey);


        Map<String,Object> result =new HashMap<>(32);
        result.put("data",true);
        return result;

    }
}
