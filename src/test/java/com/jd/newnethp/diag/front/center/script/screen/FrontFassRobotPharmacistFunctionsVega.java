package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class FrontFassRobotPharmacistFunctionsVega extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotNutritionistFunctionsVega -> run | binding:{}", JSON.toJSONString(binding));
        Map<String, Object> map = new HashMap<>();

        map.put("headImg", "https://img10.360buyimg.com/imagetools/jfs/t1/284362/29/276/102937/67cfa0f8F0cf11420/187b8e0afef406f0.png");
        map.put("welcomeText", "嗨，我是AI药师小方，您可以随时向我提问！");
        map.put("description", "已服务" + getNumber(108) + "万+用户，解答" + getNumber(324) + "万+问题");
        logger.info("FrontFassRobotNutritionistFunctionsVega -> result map:{}", JSON.toJSONString(map));
        return map;
    }

    /**
     * 每天增长2.81%
     * @param initNum
     * @return
     */
    private long getNumber(Integer initNum) {
        try {
            Date startDay = DateUtil.parseDate("2024/12/31","yyyy/MM/dd");
            long pastDay = DateUtil.pastDays(startDay)/2+1;
            logger.info("FrontFassRobotNutritionistFunctionsVega -> getNumber pastDay:{}", pastDay);
            double ratio = 1.0281;
            double userCount = initNum * Math.pow(ratio, pastDay);
            logger.info("FrontFassRobotNutritionistFunctionsVega -> getNumber userCount:{}", userCount);
            return Math.round(userCount);
        } catch (ParseException e) {
            logger.info("FrontFassRobotNutritionistFunctionsVega -> error,", e);
            return initNum;
        }
    }
}
