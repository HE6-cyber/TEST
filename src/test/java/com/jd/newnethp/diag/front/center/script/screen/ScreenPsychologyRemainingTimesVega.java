package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 心理数字人剩余次数获取脚本
 */
public class ScreenPsychologyRemainingTimesVega extends SingletonScript {

    /**
     * 总分享次数上限
     */
    private static final Integer TOTAL_SHARE_LIMIT = 5;

    /**
     * 展示分享提示的剩余次数阀值
     */
    private static final Integer SHOW_SHARE_TIPS_LIMIT = 1;

    /**
     * 分享到达上线的提示文案
     */
    private static final String SHOW_SHARE_MSG_LIMIT = "今天分享获得次数已达上限，您可以继续分享海报呦！";


    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private VegaService vegaService;


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPsychologyRemainingTimesVega-->inter={}", JsonUtil.toJSONString(binding));
        Long screenItemId = (Long) binding.getVariable("screenItemId");
        String userPin = (String) binding.getVariable("pin");
        if (StringUtil.isBlank(userPin) || Objects.isNull(screenItemId)){
            logger.error("ScreenPsychologyRemainingTimesVega  参数异常 ");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String,Object>  paramMap =new HashMap<>();
        paramMap.put("userPin",userPin);
        paramMap.put("screenItemId",screenItemId);
        Object  totalTimes = vegaService.executeScript("ScreenPsychologyGetTotalLimitTimesVega", paramMap);

        Integer totalServiceTime = (Integer) totalTimes;
        logger.info("ScreenPsychologyLimitTimesVega==>totalTimes={}",totalTimes);
        // 记录当天已经使用的次数到缓存中
        String  useTimesKeyPrefix = "screen_record_used_times";
        StringJoiner joiner = new StringJoiner("_");
        String  todayTimesStr = DateUtil.formatDate(new Date(),"yyyyMMdd");
        joiner.add(useTimesKeyPrefix).add(userPin)
                .add(String.valueOf(screenItemId)).add(todayTimesStr);
        String usedCacheKey = joiner.toString();

        String usedTimes = jimRedisService.get(usedCacheKey);
        logger.info("ScreenPsychologyLimitTimesVega==>usedCacheKey={},s={}",usedCacheKey,usedTimes);

        // 计算剩余分享次数
        StringJoiner joinerShare  = new StringJoiner("_");
        String  redisShareTimesKey = "screen_record_psy_share_times";
        String  redisShareTimesCacheKey =  joinerShare.add(redisShareTimesKey).add(userPin).add(String.valueOf(screenItemId)).add(todayTimesStr).toString();

        String   shareTimes = jimRedisService.get(redisShareTimesCacheKey);
        logger.info("ScreenPsychologyLimitTimesVega==>redisShareTimesCacheKey={},shareTimes={}",redisShareTimesCacheKey,shareTimes);
        if (StringUtil.isBlank(shareTimes)){
            shareTimes = "0";
        }
        Integer totalShareTimes = Integer.valueOf(shareTimes);
        boolean canShare= true;
        if (totalShareTimes>=TOTAL_SHARE_LIMIT){
            canShare =false;
        }
        Map<String,Object>  resultMap = new HashMap<>(32);
        resultMap.put("canShare",canShare);
        resultMap.put("shareTimesLimitTip",SHOW_SHARE_MSG_LIMIT);
        resultMap.put("showShareMsgTipTimes",SHOW_SHARE_TIPS_LIMIT);
        if (StringUtil.isBlank(usedTimes)){
            resultMap.put("limitTimes",totalServiceTime);
            return resultMap;
        }

        Integer usedTotalTimes = Integer.valueOf(usedTimes);
        Integer limitTimes = totalServiceTime - usedTotalTimes;
        if (limitTimes<0){
            limitTimes =0;
        }
        resultMap.put("limitTimes",limitTimes);
        return resultMap;

    }
}
