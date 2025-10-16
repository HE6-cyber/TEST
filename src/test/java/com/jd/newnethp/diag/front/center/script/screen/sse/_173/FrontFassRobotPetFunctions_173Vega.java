package com.jd.newnethp.diag.front.center.script.screen.sse._173;

import com.alibaba.fastjson.JSON;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;

/**
 * 173宠医助手首屏顶部楼层数据脚本
 */
public class FrontFassRobotPetFunctions_173Vega extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotPetFunctions_173Vega -> run | binding:{}", JSON.toJSONString(binding));
        Map<String, Object> map = new HashMap<>();
        map.put("welcomeText", "Hi，我是宠物医生小牧，有任何宠物健康、喂养问题，都可以和我聊聊哦~");
        logger.info("FrontFassRobotPetFunctions_173Vega -> result map:{}", JSON.toJSONString(map));
        return map;
    }
}
