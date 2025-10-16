package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.text.ParseException;
import java.util.*;

/**
 * 168器械助手首屏顶部楼层数据脚本
 */
public class FrontFassRobotQiXieFunctions_168Vega extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotQiXieFunctions_168Vega -> run | binding:{}", JSON.toJSONString(binding));
        Map<String, Object> map = new HashMap<>();
        map.put("welcomeText", "您好，我是AI医生小微，我可以帮您解答任何健康问题，快来问问我吧");
        logger.info("FrontFassRobotQiXieFunctions_168Vega -> result map:{}", JSON.toJSONString(map));
        return map;
    }
}
