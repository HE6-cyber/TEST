package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.MsgChannelExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

/**
 * 心理数字人-分享增加次数脚本
 */
public class ScreenPsychologyShareAddLimitTimesVega extends SingletonScript {

    private static final Integer TOTAL_SHARE_LIMIT = 5;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private MsgChannelExportRpc msgChannelExportRpc;
    @Autowired
    private VegaService vegaService;


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPsychologyShareAddLimitTimesVega-->inter={}", JsonUtil.toJSONString(binding));
        String screenItemId = (String) binding.getVariable("screenItemId");
        String userPin = (String) binding.getVariable("pin");
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
        ScreenItemInfo screenItemInfo = JsonUtil.parseObject(config, ScreenItemInfo.class);
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String,Object>   limitTimesMap = screenDetailsExt.getOrDefault("getScreen_strategy2",new HashMap<>());
        // ducc配置的服务次数
        Integer serviceTotalNum = (Integer) limitTimesMap.getOrDefault("serviceTotalNum", 3);
        logger.info("ScreenPsychologyShareAddLimitTimesVega===> ducc配置的次数 serviceTotalNum={}",serviceTotalNum);



        String  nowDateStr = DateUtil.formatDate(new Date(),"yyyyMMdd");

        // 缓存中记录分享次数
        StringJoiner joinerShare  = new StringJoiner("_");
        String  redisShareTimesKey = "screen_record_psy_share_times";
        String  redisShareTimesCacheKey =  joinerShare.add(redisShareTimesKey).add(userPin).add(screenItemId).add(nowDateStr).toString();

        String   shareTimes = jimRedisService.get(redisShareTimesCacheKey);
        if (StringUtil.isBlank(shareTimes)){
            shareTimes = "0";
        }

        Map<String,Object> map = new HashMap<>();
        map.put("data",true);

        Integer shareTimesValue = Integer.valueOf(shareTimes);
        if (shareTimesValue>=TOTAL_SHARE_LIMIT){
            logger.error("ScreenPsychologyShareAddLimitTimesVega==>当日分享次数已经达到上限 userPin={}",userPin);
            return map;
        }
        jimRedisService.incBy(redisShareTimesCacheKey,1L);
        jimRedisService.expire(redisShareTimesCacheKey,25*60*60);


        StringJoiner joiner  = new StringJoiner("_");
        String  redisLimitKey = "screen_record_psy_limit_times";
        joiner.add(redisLimitKey).add(userPin).add(screenItemId).add(nowDateStr);
        String  redisKey = joiner.toString();
        String  limitTimesVal = jimRedisService.get(redisKey);
        logger.info("ScreenPsychologyShareAddLimitTimesVega==>redisKey={},value={}",redisKey,limitTimesVal);
        if (StringUtil.isBlank(limitTimesVal)){
            jimRedisService.setEx(redisKey,String.valueOf(serviceTotalNum+1),24, TimeUnit.HOURS);
        }else {
            jimRedisService.incBy(redisKey,1L);
        }


        try {
            // 总的次数
            Map<String,Object>  paramMap =new HashMap<>();
            paramMap.put("userPin",userPin);
            paramMap.put("screenItemId",Long.valueOf(screenItemId));
            Object  totalTimes = vegaService.executeScript("ScreenPsychologyGetTotalLimitTimesVega", paramMap);
            Integer totalServiceTime = (Integer) totalTimes;


            // 记录当天已经使用的次数到缓存中
            String  useTimesKeyPrefix = "screen_record_used_times";
            StringJoiner usedJoiner = new StringJoiner("_");
            String  todayTimesStr = DateUtil.formatDate(new Date(),"yyyyMMdd");
            usedJoiner.add(useTimesKeyPrefix).add(userPin)
                    .add(screenItemId).add(todayTimesStr);
            String usedCacheKey = usedJoiner.toString();
            String usedTimes = jimRedisService.get(usedCacheKey);
            if (StringUtil.isBlank(usedTimes)){
                usedTimes ="0";
            }
            Integer usedTotalTimes = Integer.valueOf(usedTimes);
            Integer limitTimes = totalServiceTime - usedTotalTimes;
            // 将锁框的限制打开
            String hideInputCacheKey = "psychology_robot_current_time_run_out_" + screenItemId + "_" + DateUtil.getShortDate();
            boolean hideInput = jimRedisService.exsits(hideInputCacheKey);
            if (limitTimes<=1  ||hideInput){
                logger.info("ScreenPsychologyShareAddLimitTimesVega.sendEventMessage 当前没有使用次数了，增加了一次，发送10002事件 ");
                //发送event事件
                Map<String, String> map1 = new HashMap<>();
                map1.put("sendType", "LLM");
                map1.put("scene", "psychology");
                map1.put("actionCode", "10002");
                screenItemInfo.setPin(userPin);
                msgChannelExportRpc.sendEventMessage(screenItemInfo.buildEventMessage(map1));
            }
            jimRedisService.del(hideInputCacheKey);

        }catch (Throwable ex){
            logger.error("ScreenPsychologyShareAddLimitTimesVega.sendEventMessage ex",ex);
        }

        return map;
    }
}
