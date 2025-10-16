package com.jd.newnethp.diag.front.center.service.messageframe.filter;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.message.AIIMPageExportRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.filter.AbstractMessageSendFilter;
import com.jdh.nethp.message.frame.filter.MsgRequest;
import com.jdh.nethp.message.frame.filter.MsgResponse;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * 消息过滤器
 * @author chenweixu3
 * @date 2021-08-17 16:31
 */
@Component
@Order(value= Ordered.LOWEST_PRECEDENCE)
public class MessageCutVolumeFilter extends AbstractMessageSendFilter {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 咚咚消息
     */
    private static final String DONG_DONG = "5";
    /**
     * 短信消息
     */
    private static final String SMS = "3";
    /**
     * 订单扩展字段中国家区号码key
     */
    private static final String KEY_COUNTRY_CODE = "phoneCountryCode";
    /**
     * 订单扩展字段中国家区号码-中国区号
     */
    private static final String CHINA_COUNTRY_CODE = "86";

    @Autowired
    private AutoUmpUtil autoUmpUtil;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private AIIMPageExportRpc aiimPageExportRpc;

    @Override
    public MsgResponse invoke(MsgRequest msgRequest) throws Exception {
        logger.info("MessageCutVolumeFilter#invoke -> msgRequest={}", JsonUtil.toJSONString(msgRequest));
        try {
            Map<String, Object> stringObjectMap = msgRequest.getStringObjectMap();
            if (!CollectionUtils.isEmpty(stringObjectMap)) {
                // 前台消息迁移【消息平台】屏蔽过滤
                if (frontMsgTransferToMsgPlatformFilter(stringObjectMap, msgRequest.getMessageData(), msgRequest.getSendMessageData())) {
                    logger.info("MessageCutVolumeFilter#invoke -> frontMsgTransferToMsgPlatformFilter");
                    return MsgResponse.ignoreExecute();
                }
                // 根据问诊单上的属性进行按消息类型屏蔽操作
                if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "sendFilter_switch", false) && shieldMsgByDiagInfoFilter(stringObjectMap, msgRequest.getMessageData(), msgRequest.getSendMessageData())) {
                    logger.info("MessageCutVolumeFilter#invoke -> shieldMsgByDiagInfoFilter");
                    return MsgResponse.ignoreExecute();
                }
                // 消息体检查
                String msgType = stringObjectMap.get("msgType") + "";
                if (StringUtil.isNotBlank(msgType)) {
                    if (DONG_DONG.equals(msgType) && !dongdongMsgCheck(stringObjectMap, msgRequest.getMessageData())) {
                        logger.info("MessageCutVolumeFilter#invoke -> dongdongMsgCheck false, stringObjectMap={}", JsonUtil.toJSONString(stringObjectMap));
                        return MsgResponse.ignoreExecute();
                    } else if (SMS.equals(msgType) && !smsMsgCheck(stringObjectMap, msgRequest.getMessageData())) {
                        logger.info("MessageCutVolumeFilter#invoke -> smsMsgCheck false, stringObjectMap={}", JsonUtil.toJSONString(stringObjectMap));
                        return MsgResponse.ignoreExecute();
                    }
                }
            }
            return getNext().invoke(msgRequest);
        } catch (Exception e) {
            logger.error("MessageCutVolumeFilter#invoke -> has error, 跳过拦截器", e);
            return getNext().invoke(msgRequest);
        }
    }

    /**
     * 前台消息迁移【消息平台】屏蔽过滤
     */
    private boolean frontMsgTransferToMsgPlatformFilter(Map<String, Object> stringObjectMap, MessageDataMap messageDataMap, SendMessageData sendMessageData) {
        String msgType = stringObjectMap.get("msgType") + "";
        if (DONG_DONG.equals(msgType)) {
            String key = getDiagInfoKey(messageDataMap);
            if (StringUtil.isNotBlank(key)) {
                DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(key);
                String frontMsgTransferToMsgPlatformFilterStr = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "frontMsgTransferToMsgPlatformFilter", "");
                if (StringUtil.isNotBlank(frontMsgTransferToMsgPlatformFilterStr)) {
                    JSONObject frontMsgTransferToMsgPlatformFilterJson = JsonUtil.parseObject(frontMsgTransferToMsgPlatformFilterStr);
                    JSONObject sceneConfJson = frontMsgTransferToMsgPlatformFilterJson.getJSONObject(diagInfo.getInnerBusinessDataObj().getBusinessScene() + "");
                    if (Objects.nonNull(sceneConfJson)) {
                        String switchFlag = sceneConfJson.getString("switchFlag");
                        if (StringUtil.isNotBlank(switchFlag)) {
                            if (Objects.equals(switchFlag, "aiPreDiagCollectionSwitch")) {
                                if (!aiimPageExportRpc.aiPreDiagCollectionSwitch(diagInfo.getPlatformDiagId(), diagInfo.getUserPin())) {
                                    return false;
                                }
                            }
                        }
                        String event = sceneConfJson.getString("event");
                        String eventType = sceneConfJson.getString("eventType");
                        if (Objects.equals(sendMessageData.getEvent(), event) && Objects.equals(sendMessageData.getEventType(), eventType)) {
                            if (sceneConfJson.getBoolean("allBusinessIdFlag")) {
                                logger.info("MessageCutVolumeFilter#frontMsgTransferToMsgPlatformFilter -> 该消息已迁移至消息平台发送, diagId={}, event={}, eventType={}", diagInfo.getPlatformDiagId(), sendMessageData.getEvent(), sendMessageData.getEventType());
                                return true;
                            } else {
                                List<String> businessIdList = JsonUtil.parseObject(sceneConfJson.getString("businessIdList"), new TypeReference<List<String>>(){});
                                if (businessIdList.contains(sendMessageData.getBusinessId())) {
                                    logger.info("MessageCutVolumeFilter#frontMsgTransferToMsgPlatformFilter -> 该消息已迁移至消息平台发送, diagId={}, businessId={}, event={}, eventType={}", diagInfo.getPlatformDiagId(), sendMessageData.getBusinessId(), sendMessageData.getEvent(), sendMessageData.getEventType());
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * 根据问诊单上的属性进行按消息类型屏蔽操作
     */
    private boolean shieldMsgByDiagInfoFilter(Map<String, Object> stringObjectMap, MessageDataMap messageDataMap, SendMessageData sendMessageData) {
        String msgType = stringObjectMap.get("msgType") + "";
        if (StringUtil.isBlank(msgType)) {
            logger.info("MessageCutVolumeFilter#shieldMsgByDiagInfoFilter -> msgType is null");
            return false;
        }
        String key = getDiagInfoKey(messageDataMap);
        if (StringUtil.isBlank(key)) {
            logger.info("MessageCutVolumeFilter#shieldMsgByDiagInfoFilter -> key is null");
            return false;
        }
        DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(key);
        if (Objects.isNull(diagInfo)) {
            logger.info("MessageCutVolumeFilter#shieldMsgByDiagInfoFilter -> diagInfo is null");
            return false;
        }
        Map<String, Object> dataMap = JsonUtil.parseObject(JsonUtil.toJSONString(diagInfo), new TypeReference<Map<String, Object>>(){});
        if (MapUtil.isEmpty(dataMap)) {
            logger.info("MessageCutVolumeFilter#shieldMsgByDiagInfoFilter -> dataMap is null");
            return false;
        }
        dataMap.putAll(stringObjectMap);
        String shieldMsgByDiagInfo = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "shieldMsgByDiagInfo", "");
        if (StringUtil.isBlank(shieldMsgByDiagInfo)) {
            logger.info("MessageCutVolumeFilter#shieldMsgByDiagInfoFilter -> shieldMsgByDiagInfo is null");
            return false;
        }
        JSONObject shieldMsgByDiagInfoJson = JsonUtil.parseObject(shieldMsgByDiagInfo);
        if (Objects.isNull(shieldMsgByDiagInfoJson)) {
            logger.info("MessageCutVolumeFilter#shieldMsgByDiagInfoFilter -> shieldMsgByDiagInfoJson is null");
            return false;
        }
        for (String item : shieldMsgByDiagInfoJson.keySet()) {
            if ((boolean) AviatorEvaluator.execute(item, dataMap, true)) {
                JSONObject itemValue = shieldMsgByDiagInfoJson.getJSONObject(item);
                if (Objects.nonNull(itemValue)) {
                    String el = itemValue.getString(msgType);
                    if (StringUtil.isNotBlank(el)) {
                        if (Objects.equals(el, Boolean.TRUE.toString())) {
                            return true;
                        }
                        return (boolean) AviatorEvaluator.execute(el, dataMap, true);
                    }
                }
            }
        }
        return false;
    }

    @Nullable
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

    /**
     * 检查咚咚类型消息是否都包含会话id
     */
    private boolean dongdongMsgCheck(Map<String, Object> stringObjectMap, MessageDataMap messageData) {
        logger.debug("MessageCutVolumeFilter#dongdongMsgCheck -> stringObjectMap={}", JsonUtil.toJSONString(stringObjectMap));
        boolean result = true;
        String sid = stringObjectMap.get("sid") + "";
        if (StringUtil.isBlank(sid)) {
            sid = JsonUtil.parseObject(JsonUtil.toJSONString(stringObjectMap.get("chatinfo"))).getString("sid");
        }
        String gid = stringObjectMap.get("gid") + "";
        if (StringUtil.isBlank(gid)) {
            gid = JsonUtil.parseObject(JsonUtil.toJSONString(stringObjectMap.get("chatinfo"))).getString("sid");
        }
        if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "from_to_error_switch", true)) {
            String from = stringObjectMap.get("from") + "";
            String to = stringObjectMap.get("to") + "";
            if (StringUtil.hasBlank(from, to)) {
                logger.info("MessageCutVolumeFilter#dongdongMsgCheck -> 咚咚消息缺少from/to, 该消息被忽略发送, msg={}", stringObjectMap);
                autoUmpUtil.businessAlarm(UmpKeyConstant.MESSAGE_FRAME_FILTER_ERROR, String.format("咚咚消息缺少会话id, 该消息被忽略发送，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                result = false;
            }
        }
        if (StringUtil.isBlank(sid) && StringUtil.isBlank(gid)) {
            logger.info("MessageCutVolumeFilter#dongdongMsgCheck -> 咚咚消息缺少会话id, 该消息被忽略发送, msg={}", stringObjectMap);
            autoUmpUtil.businessAlarm(UmpKeyConstant.MESSAGE_FRAME_FILTER_ERROR, String.format("咚咚消息缺少会话id, 该消息被忽略发送，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            result = false;
        }
        return result;
    }

    /**
     * 检查短信类消息是否都包含手机号 或 手机号是否为海外手机号（仅患者会被拦截）
     */
    private boolean smsMsgCheck(Map<String, Object> stringObjectMap, MessageDataMap messageData) {
        logger.debug("MessageCutVolumeFilter#smsMsgCheck -> stringObjectMap={}, messageData={}", JsonUtil.toJSONString(stringObjectMap), JsonUtil.toJSONString(messageData));
        boolean result = true;
        String phoneNo = stringObjectMap.get("phoneNo") + "";
        if (StringUtil.isBlank(phoneNo)) {
            logger.info("MessageCutVolumeFilter#smsMsgCheck -> 短信消息缺少phoneNo, 该消息被忽略发送, msg={}", stringObjectMap);
            autoUmpUtil.businessAlarm(UmpKeyConstant.MESSAGE_FRAME_FILTER_ERROR, String.format("短信消息缺少phoneNo, 该消息被忽略发送，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            result = false;
        }
        if (Objects.nonNull(messageData) && Objects.nonNull(messageData.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey()))) {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageData.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (Objects.nonNull(diagInfo)) {
                String userPhone = StringUtil.isNotBlank(diagInfo.getUserPhone()) ? diagInfo.getUserPhone() : diagInfo.getAppointmentPhone();
                if (Objects.equals(phoneNo, userPhone)) {
                    JSONObject businessDataJson = JsonUtil.parseObject(diagInfo.getBusinessData());
                    if (Objects.nonNull(businessDataJson)) {
                        String countryCode = businessDataJson.getString(KEY_COUNTRY_CODE);
                        if (StringUtil.isNotBlank(countryCode) && !CHINA_COUNTRY_CODE.equals(countryCode)) {
                            logger.info("MessageCutVolumeFilter#smsMsgCheck -> 短信手机号为非中国区号,禁止发送, msg={}", stringObjectMap);
                            result = false;
                        }
                    }
                }
            }
        }
        return result;
    }

}