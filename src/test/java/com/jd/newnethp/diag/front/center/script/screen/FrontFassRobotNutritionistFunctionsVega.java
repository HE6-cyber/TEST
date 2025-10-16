package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * @author lijinzhao6
 * @description: 智能营养师开屏常驻功能脚本
 * @date 2024/11/25 14:55
 */
public class FrontFassRobotNutritionistFunctionsVega extends SingletonScript {


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotNutritionistFunctionsVega -> run | binding:{}", JSON.toJSONString(binding));

        Map<String, Object> map = new HashMap<>();

        map.put("headImg", "https://img11.360buyimg.com/imagetools/jfs/t1/230645/32/32437/74710/676287c5F426ea97b/04d5464f4c649cbe.png");
        map.put("welcomeText", "Hi，我是智能营养师，您可以随时向我提问");
        map.put("description", "已服务" + getNumber(103) + "万+用户，解答" + getNumber(820) + "万+问题");
        return map;
    }

    private Integer getNumber(Integer initNum) {
        double result = initNum;
        // 初始值和开始日期
        double initialValue = initNum;
        LocalDate startDate = LocalDate.of(2024, 12, 27);

        long daysBetween = ChronoUnit.DAYS.between(startDate, LocalDate.now());

        List<Double> values = new ArrayList<>();
        values.add(initialValue);

        // 计算每天的值
        for (int day = 1; day <= daysBetween; day++) {
            // 根据当天日期生成1.01到1.05之间的随机浮点数
            double randomMultiplier = generateMultiplier(day);
            // 计算新值
            double newValue = values.get(values.size() - 1) * randomMultiplier;
            values.add(newValue);
            result = newValue;
        }
        return (int) result;
    }

    private double generateMultiplier(int day) {
        // 将日期映射到1.01到1.05之间
        int baseDay = day % 5; // 取余5得到0到4之间的一个数
        return 1.01 + 0.01 * baseDay; // 映射到1.01到1.05之间
    }

}
