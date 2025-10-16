package com.jd.newnethp.diag.front.center.script.screen.sse;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName RobotChatbotHandlerCustomBeforeVega
 * @Author gaoyanguo3
 * @Description
 * @Date 19:52 2025/6/27
 **/
public class RobotChatbotHandlerCustomBeforeVega extends SingletonScript {
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotHandlerCustomBeforeVega binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> resultMap = new HashMap<>();
        try {
            StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("chatbotSseListener");
            String  finalText = (String) binding.getVariable("finalText");
            Long screenItemId = listener.getScreenItemInfo().getScreenItemId();
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_not_evaluate_text_list_config", "");
            if (StringUtil.isBlank(config)){
                logger.info("RobotChatbotHandlerCustomBeforeVega run流程没有配置文案信息");
                return resultMap;
            }
            Map<String, List<String>>  configMap = JsonUtil.parseObject(config, new TypeReference<Map<String, List<String>>>() {});
            if (configMap.containsKey(screenItemId.toString())){
                List<String>  textList = configMap.get(screenItemId.toString());
                if (CollectionUtil.isNotEmpty(textList)&&textList.contains(finalText)){
                    listener.putVariable("isEvaluate",false);
                    listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool,true);
                    logger.info("RobotChatbotHandlerCustomBeforeVega run 不评价的文案");
                    return resultMap;
                }
            }
        }catch (Throwable ex){
            logger.info("RobotChatbotHandlerCustomBeforeVega ex", ex);
        }
        return resultMap;
    }
}
