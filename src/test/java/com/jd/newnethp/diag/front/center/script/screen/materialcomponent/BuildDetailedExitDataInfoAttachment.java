package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagStatusChangeExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.TradeDiagEndParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName BuildDetailedEntryDataInfoAttachment
 * @Author gaoyanguo3
 * @Description 详细问诊 退出卡片
 * @Date 14:39 2025/4/17
 **/
public class BuildDetailedExitDataInfoAttachment extends SingletonScript {


    @Autowired
    private TradeDiagStatusChangeExportRpc tradeDiagStatusChangeExportRpc;

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;


    private static final Map<String,String>   TEXT_FLAG_MAP = new HashMap<>();

    private static final List<Long> showDetailedItemIds  = Arrays.asList(165L,177L);

    static {
        TEXT_FLAG_MAP.put("exit","详细问答已结束");
    }


    @Override
    public Object run(Binding binding) {
        String dataFlag = (String) binding.getVariable("dataFlag");
        StreamEventSourceListener  listener = (StreamEventSourceListener) binding.getVariable("listener");
        ChatBotDetailQaInfo chatBotDetailQaInfo = (ChatBotDetailQaInfo) binding.getVariable("chatBotDetailQaInfo");
        try {
            logger.info("BuildDetailedExitDataInfoAttachment.run binding={}", JsonUtil.toJSONString(binding));

            if (!binding.hasVariable("dataFlag")){
                logger.error("BuildDetailedExitDataInfoAttachment.run  dataFlag为空");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (!TEXT_FLAG_MAP.containsKey(dataFlag)){
                logger.error("BuildDetailedExitDataInfoAttachment.run  dataFlag值不正确");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (Objects.isNull(listener)){
                logger.error("BuildDetailedExitDataInfoAttachment.run  listener为空");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (Objects.isNull(chatBotDetailQaInfo)){
                logger.error("BuildDetailedExitDataInfoAttachment.run  chatBotDetailQaInfo为空");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            if (Objects.isNull(chatBotDetailQaInfo.getUserStopScene())){
                chatBotDetailQaInfo.setUserStopScene("end");
            }

            // 结束问诊单
            Map<String, Object> extInfo = chatBotDetailQaInfo.getExtInfo();
            handlerDiagIdEnd(chatBotDetailQaInfo,extInfo);

            chatBotDetailQaInfo.setDetailedEndTime(System.currentTimeMillis());
            boolean diagEndFlag = (boolean) extInfo.getOrDefault("diagEnd", false);
            if (!diagEndFlag){
                extInfo.put("diagEndCode","4");
                extInfo.put("diagEndCodeDesc","4-结束失败,详细问诊结束");
            }
            chatBotDetailQaInfo.setExtInfo(extInfo);
            robotDetailedQaCacheUtils.updateDetailedQaInfoCache(listener.getScreenItemInfo().getPin(),listener.getScreenItemInfo().getScreenRecordId(),chatBotDetailQaInfo);


            Long screenItemId = listener.getScreenItemInfo().getScreenItemId();
            if (!showDetailedItemIds.contains(screenItemId)){
                logger.info("BuildDetailedEntryDataInfoAttachment.run 该流程不需要展示详细问诊退出卡片 itemId={}",screenItemId);
                return null;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("data",buildEntryOrExitDetailedQaCard(dataFlag));
            jsonObject.put("code", "00010264");
            jsonObject.put("position", "suffix");
            return jsonObject;
        }catch (Throwable ex){
            logger.error("BuildDetailedExitDataInfoAttachment.run ex",ex);
            return  null;
        }finally {
            logger.info("BuildDetailedExitDataInfoAttachment.run finished");
        }

    }

    private void handlerDiagIdEnd(ChatBotDetailQaInfo chatBotDetailQaInfo,Map<String,Object> extInfo) {
        try {
            if (Objects.nonNull(chatBotDetailQaInfo.getDiagId())){
                TradeDiagEndParam tradeDiagEndParam =new TradeDiagEndParam();
                tradeDiagEndParam.setDiagEndCode(101);
                tradeDiagEndParam.setDiagId(chatBotDetailQaInfo.getDiagId());
                tradeDiagEndParam.setDiagEventSourceCode("THIRTPARTY");
                Boolean diagEnd = tradeDiagStatusChangeExportRpc.diagEnd(tradeDiagEndParam);
                logger.info("BuildDetailedExitDataInfoAttachment.run diagId={}-结束={}", chatBotDetailQaInfo.getDiagId(),diagEnd);
                if (diagEnd){
                    chatBotDetailQaInfo.setDiagEndTime(System.currentTimeMillis());
                    extInfo.put("diagEndCodeDesc","3-结束成功");
                    extInfo.put("diagEndCode","3");
                    extInfo.put("diagEnd",true);
                }
            }
        }catch (Throwable ex){
            logger.info("BuildDetailedExitDataInfoAttachment.run diagId={},ex", chatBotDetailQaInfo.getDiagId(),ex);
            Profiler.businessAlarm("UmpCustom_detailed_diagIdEnd_Error", String.format("UmpCustom_detailed_diagEnd_Error error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), ex.getMessage()));
        }
    }


    private JSONObject  buildEntryOrExitDetailedQaCard(String dataFlag){
        String text = TEXT_FLAG_MAP.get(dataFlag);
        JSONObject  jsonObject =new JSONObject();
        jsonObject.put("text",text);
        jsonObject.put("dataFlag",dataFlag);
        return jsonObject;
    }







}
