
package com.jd.newnethp.diag.front.center.script.screen.sse._177;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotUserHealthyRecordPatientSelectBizVega
 * @Author gaoyanguo3
 * @Description
 * @Date 20:36 2025/4/27
 **/
public class RobotUserHealthyRecordPatientSelectBizVega_177 extends SingletonScript {
    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotUserHealthyRecordPatientSelectBizVega_177.binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        try {
            //listener
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("RobotUserHealthyRecordPatientSelectBizVega_177.binding listener为空");
                return resultMap;
            }
            StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            String userPin = screenItemInfo.getPin();
            Long screenRecordId = screenItemInfo.getScreenRecordId();


            return resultMap;

        }catch (Throwable ex){
            logger.error("RobotUserHealthyRecordPatientSelectBizVega_177 run ex",ex);
            return resultMap;
        }
    }

}
