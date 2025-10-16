package com.jd.newnethp.diag.front.center.script.screen.sse._165;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotChatbotCreateScreenServiceCallBack_165Vega
 * @Author gaoyanguo3
 * @Description  创建服务后的回调脚本
 * @Date 11:11 2025/5/22
 **/
public class RobotChatbotCreateScreenServiceCallBack_165Vega extends SingletonScript {

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        Map<String,Object>  resMap = new HashMap<>();
        logger.info("RobotChatbotCreateScreenServiceCallBack_165Vega.run binding={}", ChatbotJsonUtils.toJSONString(binding));
        try {
            ScreenRecordDTO forwardScreenRecordDTO = (ScreenRecordDTO) binding.getVariable("forwardScreenRecordDTO");
            String userPin = (String) binding.getVariable("userPin");
            Long screenItemId = (Long) binding.getVariable("screenItemId");
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            if (Objects.nonNull(forwardScreenRecordDTO)){
                Long screenRecordId = forwardScreenRecordDTO.getScreenRecordId();
                ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
                logger.info("RobotChatbotCreateScreenServiceCallBack_165Vega.binding run detailedQaInfoCache={}",JsonUtil.toJSONString(detailedQaInfoCache));
                if (Objects.nonNull(detailedQaInfoCache)){
                    // 取消问诊单
                    String detailedAaStatus = detailedQaInfoCache.getDetailedAaStatus();
                    if (!Objects.equals(detailedAaStatus,"-1")){
                        detailedQaInfoCache.setDetailedAaStatus("-1");
                        detailedQaInfoCache.setUserStopScene("newRecord");
                    }

                    Map<String,Object>  faasMap = new HashMap<>();
                    faasMap.put("screenItemInfo",screenItemInfo);
                    faasMap.put("screenRecordId",screenRecordId);
                    faasMap.put("chatBotDetailQaInfo",detailedQaInfoCache);
                    Object object = vegaService.executeScript("RobotChatbotHandlerCancelDiagBusinessVega", faasMap);
                    logger.info("RobotChatbotCreateScreenServiceCallBack_165Vega.binding run object={}", JsonUtil.toJSONString(object));
                }
            }
            resMap.put("success",true);
        }catch (Throwable ex){
            logger.error("RobotChatbotCreateScreenServiceCallBack_165Vega.run  ex",ex);
        }
        return resMap;
    }
}
