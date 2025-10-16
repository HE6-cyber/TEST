package com.jd.newnethp.diag.front.center.script.screen.sse._178;

import com.alibaba.fastjson.JSON;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;

public class FrontFassRobotOpenScreenHeadData_178Vega extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("RobotOpenScreenHeadData_178Vega -> run | binding:{}", JSON.toJSONString(binding));
        Map<String, Object> map = new HashMap<>();
        map.put("welcomeText", "您好，我是中医大夫大仁，很高兴为您提供滋补品咨询、私人养生调理服务。");
        logger.info("RobotOpenScreenHeadData_178Vega -> result map:{}", JSON.toJSONString(map));
        return map;
    }
}
