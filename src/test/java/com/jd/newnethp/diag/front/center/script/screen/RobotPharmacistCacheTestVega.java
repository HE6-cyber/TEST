package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 智能药师缓存测试脚本
 */
public class RobotPharmacistCacheTestVega extends SingletonScript {



    @Autowired
    private JimRedisService jimRedisService;


    @Override
    public Object run(Binding binding) {
        Long screenItemId = (Long) binding.getVariable("screenItemId");
        logger.info("RobotPharmacistCacheTestVega -> run | screenItemId:{}", screenItemId);
        Map<String,Object>  resultMap =new HashMap<>();
        resultMap.put("success",true);
        try {
            String redisKey = "chatbot_pharmacist_open_guess_data_"+"三黄片";
            String s = jimRedisService.get(redisKey);
            logger.info("RobotPharmacistCacheTestVega -> run s={}",s);
            resultMap.put("guess",s);

            String dayTime = DateUtil.getDate("yyyyMMdd");
            String screenRecordCountKey =String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_COUNT_CACHE,screenItemId,dayTime);
            jimRedisService.setEx(screenRecordCountKey,String.valueOf(300),2, TimeUnit.DAYS);
            return resultMap;
        }catch (Throwable ex){
            logger.error("RobotPharmacistCacheTestVega -> run result error",ex);
            resultMap.put("success",false);
            return resultMap;
        }
    }






}
