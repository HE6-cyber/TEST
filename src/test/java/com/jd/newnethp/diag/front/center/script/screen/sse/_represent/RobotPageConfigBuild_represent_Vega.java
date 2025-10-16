package com.jd.newnethp.diag.front.center.script.screen.sse._represent;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.task.rule.center.export.marketing.dto.activity.AiAgentDoctorDTO;
import com.jd.nethp.task.rule.center.export.marketing.dto.activity.AiAgentDoctorParamDTO;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.AiAgentQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

public class RobotPageConfigBuild_represent_Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private AiAgentQueryExportServiceRpc aiAgentQueryExportServiceRpc;

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;





    @Override
    public Object run(Binding binding) {
        logger.info("RobotPageConfigBuild_represent_Vega-->inter:{}", JsonUtil.toJSONString(binding));
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object urlObj = binding.getVariable("url");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("RobotPageConfigBuild_represent_Vega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String pin = (String) userPin;
            String url = (String) urlObj;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;
            logger.info("RobotPageConfigBuild_represent_Vega dto:{}", JsonUtil.toJSONString(dto));
            logger.info("RobotPageConfigBuild_represent_Vega param:{}", JsonUtil.toJSONString(info));

            //设置前端需要的动态参数：当前角色pin、前端插槽等
            setPageConfig(info, dto, url);

        } catch (Exception e) {
            logger.error("RobotPageConfigBuild_represent_Vega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ROBOTPAGECONFIGBUILDVEGA_ERROR, String.format("RobotPageConfigBuildVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }


    private void setPageConfig(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, String url) {
        String cacheItemJson = jimRedisService.get(ScreenItemInfo.getScreenItemInfoCacheKey(itemInfo.getPin(), itemInfo.getScreenRecordId().toString()));
        ScreenItemInfo cacheItem = itemInfo;
        if (StringUtil.isNotEmpty(cacheItemJson)) {
            cacheItem = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
        }
        // 设置禁用逻辑
        AiAgentDoctorParamDTO paramDTO =new AiAgentDoctorParamDTO();
        paramDTO.setScreenItemId(itemInfo.getScreenItemId());
        paramDTO.setDoctorPin(itemInfo.getPin());
        AiAgentDoctorDTO aiAgentDoctorDTO = aiAgentQueryExportServiceRpc.queryDoctorAgentSession(paramDTO);
        Map<String,Object>  aiAgentSessionMap =new HashMap<>();
        aiAgentSessionMap.put("available",false);
        if (Objects.nonNull(aiAgentDoctorDTO)){
            aiAgentSessionMap.put("available",aiAgentDoctorDTO.getAvailable());
            aiAgentSessionMap.put("reason",aiAgentDoctorDTO.getReason());
        }
        baseInfoDTO.getExtInfo().put("aiAgentStatusInfo", aiAgentSessionMap);
        baseInfoDTO.getExtInfo().put("enterPullHistory", false);
        ChatMessage userLastMsg = getUserLastMsg(itemInfo, System.currentTimeMillis() - 60 * 30 * 1000);
        //补充副标题数据
        Map slotMap = new HashMap();
        slotMap.put("beforeMessageLayer", "BeginScreen");
        baseInfoDTO.getExtInfo().put("slot", slotMap);
        if (Objects.nonNull(userLastMsg)){
            slotMap.remove("beforeMessageLayer");
            baseInfoDTO.getExtInfo().put("enterPullHistory", true);
        }
        baseInfoDTO.getExtInfo().put("slot", slotMap);

    }



    private ChatMessage getUserLastMsg(ScreenItemInfo itemInfo, Long startTime) {
        try {
            //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(itemInfo.getPin());
            queryMsgParam.setSid(itemInfo.getSid());
            queryMsgParam.setStartTime(startTime);
            queryMsgParam.setEndTime(System.currentTimeMillis());
            logger.info("RobotPageConfigBuild_represent_Vega queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                Optional<ChatMessage> firstMsg = chatMessages.stream().filter(msg -> msg.getFrom().getPin().equals(itemInfo.getPin().toLowerCase())).findFirst();
                if (firstMsg.isPresent()) {
                    return firstMsg.get();
                }
            }
        } catch (Exception e) {
            logger.error("RobotPageConfigBuild_represent_Veg=>getUserLastMsg error", e);
        }
        return null;
    }

}
