package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagStatusChangeExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.TradeCancelDiagParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotChatbotHandlerCancelDiagBusinessVega
 * @Author gaoyanguo3
 * @Description  取消问诊单
 * @Date 15:05 2025/4/27
 **/
public class RobotChatbotHandlerCancelDiagBusinessVega extends SingletonScript {

    @Autowired
    private TradeDiagStatusChangeExportRpc tradeDiagStatusChangeExportRpc;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;



    @Override
    public Object run(Binding binding) {
        Map<String,Object>  resMap =new HashMap<>();
        logger.info("RobotChatbotHandlerCancelDiagBusinessVega.binding={}", JsonUtil.toJSONString(binding));
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        ChatBotDetailQaInfo chatBotDetailQaInfo = (ChatBotDetailQaInfo) binding.getVariable("chatBotDetailQaInfo");
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("listener");
        Long screenRecordId = (Long) binding.getVariable("screenRecordId");

        try {
            if (Objects.isNull(chatBotDetailQaInfo)){
                logger.info("RobotChatbotHandlerCancelDiagBusinessVega 没有查询到详细问诊的缓存");
                return resMap;
            }
            Map<String, Object> extInfo = chatBotDetailQaInfo.getExtInfo();
            boolean diagEnd = (boolean) extInfo.getOrDefault("diagEnd", false);
            if (diagEnd){
                logger.info("RobotChatbotHandlerCancelDiagBusinessVega 已经结束 detailedId={}",chatBotDetailQaInfo.getDetailedQaId());
                return resMap;
            }
            String  userPin = screenItemInfo.getPin();
            if (Objects.isNull(screenRecordId)){
                screenRecordId = screenItemInfo.getScreenRecordId();
            }
            // 取消问诊单
            try {
                if (Objects.nonNull(chatBotDetailQaInfo.getDiagId())){
                    TradeCancelDiagParam tradeCancelDiagParam =new TradeCancelDiagParam();
                    tradeCancelDiagParam.setCancelCode(17);
                    tradeCancelDiagParam.setDiagId(chatBotDetailQaInfo.getDiagId());
                    tradeCancelDiagParam.setCancelReasonCode(147);
                    tradeCancelDiagParam.setDiagEventSourceCode("USER");
                    tradeCancelDiagParam.setCancelOperatorCode("USER");
                    Boolean cancelDiag = tradeDiagStatusChangeExportRpc.cancelDiag(tradeCancelDiagParam);
                    logger.info("RobotChatbotHandlerCancelDiagBusinessVega.binding diagId={}, cancelDiag={}",chatBotDetailQaInfo.getDiagId(),cancelDiag);
                    if (cancelDiag){
                        chatBotDetailQaInfo.setDiagEndTime(System.currentTimeMillis());
                        extInfo.put("diagEndCode","1");
                        extInfo.put("diagEndCodeDesc","1-取消成功");
                        extInfo.put("diagEnd",true);
                    }
                }
            }catch (Throwable ex){
                logger.error("RobotChatbotHandlerCancelDiagBusinessVega.binding.cancelDiag   ex",ex);
                Profiler.businessAlarm("UmpCustom_detailed_cancelDiag_Error", String.format("UmpCustom_detailed_cancelDiag_Error error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), ex.getMessage()));
            }
            boolean diagEndFlag = (boolean) extInfo.getOrDefault("diagEnd", false);
            if (!diagEndFlag){
                extInfo.put("diagEndCode","2");
                extInfo.put("diagEndCodeDesc","2-取消失败,详细问诊结束");
            }
            chatBotDetailQaInfo.setDetailedEndTime(System.currentTimeMillis());

            chatBotDetailQaInfo.setExtInfo(extInfo);
            robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,chatBotDetailQaInfo);
            // 取消问诊单
            Map<String,Object>  faasMap = new HashMap<>();
            faasMap.put("screenItemInfo",screenItemInfo);
            faasMap.put("chatBotDetailQaInfo",chatBotDetailQaInfo);
            faasMap.put("listener",listener);
            faasMap.put("screenRecordId",screenRecordId);
            Object object = vegaService.executeScript("RobotChatbotHandlerDetailedQaMonitorInfoVega", faasMap);
            logger.info("RobotChatbotHandlerCancelDiagBusinessVega.binding run object={}",JsonUtil.toJSONString(object));
            return resMap;
        }catch (Throwable ex){
            logger.error("RobotChatbotHandlerCancelDiagBusinessVega.binding ex",ex);
            return resMap;
        }finally {
            logger.error("RobotChatbotHandlerCancelDiagBusinessVega.binding end");


        }
    }
}
