package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 判定是否发送满意度调查问卷
 * @date 2024/7/26 15:32
 */
public class RobotSatisfySurveyVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    private final List<String> userPins = Arrays.asList("jd_71016da8d4de3", "hyxinren036", "jd_4ab71bc0f6df8", "jd_731212a8977ce", "hyxinren024");

    @Override
    public Object run(Binding binding) {
        logger.info("RobotSatisfySurveyVega -> run:{}", JSON.toJSONString(binding));

        final ScreenItemInfo itemInfo = (ScreenItemInfo) binding.getVariable("itemInfo");

        try {

            //判定流程ID是否发送调查
            if (!itemInfo.getScreenDetailsExt().containsKey("sendSurvey")) {
                return null;
            }

//            if (!userPins.contains(itemInfo.getPin())) {
//                return null;
//            }

            //如果用户当前流程id已经填过问卷，则30天内不推出
            if (jimRedisService.exsits(RobotRedisKeyUtil.getHasFillSatisfySurveyUserRedisKey(itemInfo.getScreenItemId().toString(), itemInfo.getPin()))) {
                return null;
            }

            //如果用户已经推出过满意度卡片，3天内不再重复推送
            if (jimRedisService.exsits(RobotRedisKeyUtil.getHasSendSatisfySurveyUserRedisKey(itemInfo))) {
                return null;
            }

            //判断对话轮次是否已满足
            final String countRedisKey = RobotRedisKeyUtil.getUserDialogRoundCountRedisKey(itemInfo);

            //对用户的对话轮次进行计数
            if (jimRedisService.exsits(countRedisKey)) {
                Long counter = jimRedisService.inc(countRedisKey);
                logger.info("RobotSatisfySurveyVega -> run | pin:{},counter:{}", itemInfo.getPin(), counter);
            } else {
                jimRedisService.setEx(countRedisKey, "1", itemInfo.getSessionStrategyDurationSecond(), TimeUnit.SECONDS);
                logger.info("RobotSatisfySurveyVega -> run | pin:{},counter:{}", itemInfo.getPin(), 1);
            }

        } catch (Throwable throwable) {
            logger.error("RobotSatisfySurveyVega -> run | throwable", throwable);
        }


        return null;
    }

}
