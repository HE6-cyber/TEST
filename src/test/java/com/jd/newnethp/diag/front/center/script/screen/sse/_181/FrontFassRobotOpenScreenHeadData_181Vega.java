package com.jd.newnethp.diag.front.center.script.screen.sse._181;

import com.alibaba.fastjson.JSON;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;

public class FrontFassRobotOpenScreenHeadData_181Vega extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotOpenScreenHeadData_181Vega -> run | binding:{}", JSON.toJSONString(binding));
        Map<String, Object> map = new HashMap<>();
        map.put("welcomeText", "您好，我是您的AI助理，我可以帮您检索任何医学相关知识，以及疾病指南等待。。");
        logger.info("FrontFassRobotOpenScreenHeadData_181Vega -> result map:{}", JSON.toJSONString(map));
        return map;
    }
}
