package com.jd.newnethp.diag.front.center.script.screen.sse._179;


import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Collections;

/**
 * ai医生智能体开屏接口
 *
 * @author zhangyafeng1
 * @date 2025-07-02 14:26
 */
public class FrontFassRobotAiDoctorOpenScreenCard_179Vega extends SingletonScript {
    private static final String WELCOME_TEXT = "若无合适选项（%s），也可以打字直接告诉我";

    @Override
    public Object run(Binding binding) {
        // 医生id
        String doctorId = (String) binding.getVariable("doctorId");
        


        return Collections.emptyMap();
    }
}
