package com.jd.newnethp.diag.front.center.script

import cn.hutool.core.map.MapUtil
import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.nethp.log.core.busilog.BusinessMonitor
import com.jd.nethp.log.core.domain.BusiTagMonitor
import com.jd.nethp.log.core.factory.BusiLoggerFactory
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.CallerInfo
import com.jdh.nethp.message.frame.domain.MessageDataMap
import com.jdh.nethp.message.frame.filter.MsgRequest
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC

/**
 * 问诊单列表数据加工-构建样式信息（依赖：diagListCalculateDiagOrderStatus）
 * @author chenweixu3
 * @date 2023/5/4 6:12 PM
 **/
class FrontFassMonitorLog extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());
    private static final BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    Object run(Binding binding) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.service.messageframe.FrontFassMonitorLog");
        try {
            MsgRequest msgRequest = binding.getVariable("msgRequest") as MsgRequest;
            if (Objects.isNull(msgRequest) || Objects.isNull(msgRequest.getMessageData()) || MapUtil.isEmpty(msgRequest.getStringObjectMap())) {
                logger.info("FrontFassMonitorLog#run -> 参数错误, msgRequest={}", JsonUtil.toJSONString(msgRequest))
                return null;
            }
            MessageDataMap messageData = msgRequest.getMessageData();
            Map<String, Object> stringObjectMap = msgRequest.getStringObjectMap();
            DiagInfoTransferDTO diagInfo = null;
            JSONObject innerBusinessDataJson = null;
            JSONObject businessDataJson = null;
            String diagInfoKey = getDiagInfoKey(messageData);
            if (StringUtil.isNotBlank(diagInfoKey)) {
                diagInfo = (DiagInfoTransferDTO) messageData.get(diagInfoKey);
                if (Objects.nonNull(diagInfo)) {
                    if (StringUtil.isNotBlank(diagInfo.getInnerBusinessData())) {
                        innerBusinessDataJson = JsonUtil.parseObject(diagInfo.getInnerBusinessData());
                    }
                    if (StringUtil.isNotBlank(diagInfo.getBusinessData())) {
                        businessDataJson = JsonUtil.parseObject(diagInfo.getBusinessData());
                    }
                }
            }
            String content = null;
            String userPin = null;
            String msgType = stringObjectMap.get("msgType") + "";
            switch (msgType) {
                case "1" :
                    content = (String) stringObjectMap.get("tittle");
                    userPin = (String) stringObjectMap.get("toUserPin");
                    break;
                case "2" :
                case "17" :
                    content = (String) stringObjectMap.get("templateId");
                    userPin = (String) stringObjectMap.get("toUserPin");
                    break;
                case "3" :
                    content = (String) stringObjectMap.get("templateId");
                    userPin = (String) stringObjectMap.get("phoneNo");
                    break;
                case "4" :
                    content = (String) stringObjectMap.get("msgId");
                    userPin = (String) stringObjectMap.get("userPin");
                    break;
                case "5" :
                    if (Objects.nonNull(stringObjectMap.get("template"))) {
                        JSONObject template = JsonUtil.parseObject(JsonUtil.toJSONString(stringObjectMap.get("template")));
                        content = template.getString("nativeId");
                    }
                    if (Objects.nonNull(stringObjectMap.get("actionCode"))) {
                        content = content + "_" + stringObjectMap.get("actionCode");
                    }
                    if (Objects.nonNull(stringObjectMap.get("content"))) {
                        content = content + "_" + stringObjectMap.get("content");
                    }
                    JSONObject to = JsonUtil.parseObject(JsonUtil.toJSONString(stringObjectMap.get("to")));
                    if (Objects.nonNull(to)) {
                        userPin = to.getString("pin");
                        break;
                    }
                    JSONObject from = JsonUtil.parseObject(JsonUtil.toJSONString(stringObjectMap.get("from")));
                    if (Objects.nonNull(from)) {
                        userPin = from.getString("pin");
                        break;
                    }
                    break;
                case "9" :
                    content = (String) stringObjectMap.get("title");
                    userPin = (String) stringObjectMap.get("toUserPin");
                    break;
                case "12" :
                    JSONObject data = JsonUtil.parseObject(JsonUtil.toJSONString(stringObjectMap.get("data")));
                    JSONObject text = data.getJSONObject("text");
                    content = data.getString("topic") + "_" + text.getString("title");
                    userPin = text.getString("pin");
                    break;
                case "14" :
                    content = (String) stringObjectMap.get("title");
                    userPin = (String) stringObjectMap.get("openId");
                    break;
                case "20" :
                    content = (String) stringObjectMap.get("content");
                    userPin = JsonUtil.toJSONString(stringObjectMap.get("phoneNo"));
                    break;
                default :
                    content = "未知的消息类型";
                    userPin = Objects.nonNull(diagInfo) ?
                            diagInfo.getUserPin() :
                            Objects.nonNull(messageData.get("userPin")) ? String.valueOf(messageData.get("userPin")) : null;
                    break;
            }
            Map<String, Object> businessData = new HashMap<>();
            businessData.put("appId", FrontConstant.JDOS_APP_NAME);
            businessData.put("trigger", stringObjectMap.get("event"));
            businessData.put("triggerPoint", stringObjectMap.get("eventType"));
            businessData.put("tenantType", Objects.nonNull(diagInfo) ? diagInfo.getTenantType() : null);
            businessData.put("scheme", Objects.nonNull(businessDataJson) ? businessDataJson.getString("studioSolutionId") : null);
            businessData.put("msgId", stringObjectMap.get("msgId"));
            businessData.put("msgType", msgType);
            businessData.put("content", content);
            businessData.put("result", 1);
            businessData.put("resultMsg", "异步发送无返回结果");
            businessData.put("userPinExt", userPin);
            businessData.put("businessId", stringObjectMap.get("businessId"));
            businessData.put("businessType", 2);
            businessData.put("logId", MDC.get(SystemConstant.RX_LOGID));
            // 患者前台-统计消息上报
            BusiTagMonitor<Object> build = BusiTagMonitor.builder().
                businessQuota("nethp_msg_business_statistics").
                diagId(Objects.nonNull(diagInfo) ? String.valueOf(diagInfo.getPlatformDiagId()) : null).
                orderId(Objects.nonNull(diagInfo) ? String.valueOf(diagInfo.getDiagType()) : null).
                classMethods(Objects.nonNull(innerBusinessDataJson) ? innerBusinessDataJson.getString("businessScene") : null).
                userPin(userPin).
                businessData(businessData).
                businessTime(System.currentTimeMillis()).
                level("1").
                traceId(null).
                extendExt(null).
                build();
            monitor.infoBusiness(build);
        } catch (Exception e) {
            logger.error("FrontFassMonitorLog#run -> has error", e);
            UmpUtil.getInstance().error(callerInfo);
            throw e;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    private static String getDiagInfoKey(MessageDataMap messageDataMap) {
        String key = null;
        if (messageDataMap.containsKey(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey())) {
            key = MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey();
        } else if (messageDataMap.containsKey(MessageDataInitEnum.COMMON_RELATIONDIAGINFO_OF_MESSAGE_DATA_INIT.getKey())) {
            key = MessageDataInitEnum.COMMON_RELATIONDIAGINFO_OF_MESSAGE_DATA_INIT.getKey();
        } else if (messageDataMap.containsKey(MessageDataInitEnum.COMMON_BASEDIAGINFODTO_OF_MESSAGE_DATA_INIT.getKey())) {
            key = MessageDataInitEnum.COMMON_BASEDIAGINFODTO_OF_MESSAGE_DATA_INIT.getKey();
        } else if (messageDataMap.containsKey(MessageDataInitEnum.COMMON_DIAGINFOOFFLINE_OF_MESSAGE_DATA_INIT.getKey())) {
            key = MessageDataInitEnum.COMMON_DIAGINFOOFFLINE_OF_MESSAGE_DATA_INIT.getKey();
        } else if (messageDataMap.containsKey(MessageDataInitEnum.PRI_DIAGFINISHDDBUILDFDOCTORMSGLIST_OF_MESSAGE_DATA_INIT.getKey())) {
            key = MessageDataInitEnum.PRI_DIAGFINISHDDBUILDFDOCTORMSGLIST_OF_MESSAGE_DATA_INIT.getKey();
        } else if (messageDataMap.containsKey(MessageDataInitEnum.PRI_SINGLEDIAGINFODTO_OF_MESSAGE_DATA_INIT.getKey())) {
            key = MessageDataInitEnum.PRI_SINGLEDIAGINFODTO_OF_MESSAGE_DATA_INIT.getKey();
        }
        return key;
    }

}