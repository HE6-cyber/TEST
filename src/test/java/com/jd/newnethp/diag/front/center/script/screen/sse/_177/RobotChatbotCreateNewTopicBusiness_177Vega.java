package com.jd.newnethp.diag.front.center.script.screen.sse._177;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotChatbotCreateNewTopicBusiness_165Vega
 * @Author gaoyanguo3
 * @Description
 * @Date 15:05 2025/4/27
 **/
public class RobotChatbotCreateNewTopicBusiness_177Vega extends SingletonScript {
    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private VegaService vegaService;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        Map<String,Object>  resMap =new HashMap<>();
        logger.info("RobotChatbotCreateNewTopicBusiness_177Vega.binding={}", JsonUtil.toJSONString(binding));
        try {
            String userPin = (String) binding.getVariable("userPin");
            Long screenRecordId = (Long) binding.getVariable("screenRecordId");
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "chatCode");
            String userContentListKey = RobotRedisKeyUtil.getUserContentListKey(chatCode, screenItemInfo.getPin());
            jimRedisService.del(userContentListKey);

            ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
            if (Objects.isNull(detailedQaInfoCache)){
                logger.info("RobotChatbotCreateNewTopicBusiness_177Vega 没有查询到详细问诊的缓存");
                return resMap;
            }
            Map<String, Object> extInfo = detailedQaInfoCache.getExtInfo();
            boolean diagIsEnd = (boolean) extInfo.getOrDefault("diagEnd",false);
            if (diagIsEnd){
                logger.info("RobotChatbotCreateNewTopicBusiness_177Vega 该详细问诊已经结束 detailedId={}",detailedQaInfoCache.getDetailedQaId());
                return resMap;
            }
            detailedQaInfoCache.setDetailedAaStatus("-1");
            detailedQaInfoCache.setUserStopScene("newTopic");
            robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,detailedQaInfoCache);


            // 取消问诊单
            Map<String,Object>  faasMap = new HashMap<>();
            faasMap.put("screenItemInfo",screenItemInfo);
            faasMap.put("chatBotDetailQaInfo",detailedQaInfoCache);
            Object object = vegaService.executeScript("RobotChatbotHandlerCancelDiagBusinessVega", faasMap);
            logger.info("RobotChatbotCreateNewTopicBusiness_177Vega.binding run object={}",JsonUtil.toJSONString(object));

            return resMap;
        }catch (Throwable ex){
            logger.error("RobotChatbotCreateNewTopicBusiness_165Vega.binding ex",ex);
            return resMap;
        }

    }
}
