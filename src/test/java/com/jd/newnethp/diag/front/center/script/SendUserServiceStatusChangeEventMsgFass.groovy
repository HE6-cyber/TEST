package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.CorpChannelLiveCodeServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import com.jdh.nethp.message.frame.domain.MessageSendResultData
import com.jdh.nethp.message.frame.domain.SendMessageData
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource
import java.text.SimpleDateFormat
import java.util.stream.Collectors

/**
 * 健管服务包变更事件（私人医生到期提醒）
 * @author chenweixu3
 * 权益mq topic：user_service_status_change_topic/user_service_status_change_topic_yfb
 * 文档：https://cf.jd.com/pages/viewpage.action?pageId=656561212
 * @date 2023/5/13 4:06 PM
 **/
class SendUserServiceStatusChangeEventMsgFass extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Autowired
    private CorpChannelLiveCodeServiceRpc corpChannelLiveCodeServiceRpc;
    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;


    @Override
    Object run(Binding binding) {
        boolean result = true;
        String text = (String) binding.getVariable("text");
        String env = (String) binding.getVariable("env");
        logger.info("SendUserServiceStatusChangeEventMsgFass#run -> text:{}", text);
        // 参数解析
        if (StringUtil.isEmpty(text)) {
            logger.info("SendUserServiceStatusChangeEventMsgFass#run -> 参数错误");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_ERROR, "参数错误,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return result;
        }
        JSONObject textJson = JsonUtil.parseObject(text);
        if (Objects.isNull(textJson)) {
            logger.info("SendUserServiceStatusChangeEventMsgFass#run -> 参数错误-json转换异常");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_ERROR, "参数错误-json转换异常,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return result;
        }
        Long orderId = textJson.getLong("orderId");
        String userPin = textJson.getString("userPin");
        Integer rightProvider = textJson.getInteger("rightProvider");
        Integer flag = textJson.getInteger("flag");
        Integer messageType = textJson.getInteger("messageType");
        Integer eventType = textJson.getInteger("eventType");
        Long packageId = textJson.getLong("packageId");
        if (Objects.isNull(orderId)
                || StringUtil.isBlank(userPin)
                || Objects.isNull(rightProvider)
                || Objects.isNull(flag)
                || Objects.isNull(messageType)
                || Objects.isNull(eventType)
                || Objects.isNull(packageId)
        ) {
            logger.info("SendUserServiceStatusChangeEventMsgFass#run -> 参数错误-必要参数缺失");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_ERROR, "参数错误-必要参数缺失,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return result;
        }
        // 事件过滤
        // 1. 权益私人医生的服务到期事件
        boolean expirationReminderFlag = Objects.equals(208, rightProvider)
                && Objects.equals(1, flag)
                && Objects.equals(2, messageType)
                && Objects.equals(2, eventType);
        if (expirationReminderFlag) {
            return sendExpirationReminderMsg(textJson, userPin, orderId, env);
        }

        // 2. 糖尿病服务包履约事件
        Integer sugarFulfilBusinessType = getSugarFulfilBusinessType(textJson, rightProvider, flag, messageType, eventType);
        if (Objects.nonNull(sugarFulfilBusinessType)) {
            logger.info("糖尿病服务包履约事件execute...")
            // 向患者发送履约短信
           return sendSugarFulfilEventMsg(userPin, orderId, sugarFulfilBusinessType);
        }
        return result;
    }

    /**
     * 判断是否是糖尿病服务包履约事件,获取相应参数
     * @param textJson
     * @param rightProvider
     * @param flag
     * @param messageType
     * @param eventType
     * @return
     */
    private Integer getSugarFulfilBusinessType(JSONObject textJson, Integer rightProvider, Integer flag, Integer messageType, Integer eventType) {
        Integer businessType = null;
        JSONObject employeeServicePackageRecordMqBO = textJson.getJSONObject("employeeServicePackageRecordMqBO");
        if(Objects.isNull(employeeServicePackageRecordMqBO)){
            logger.info("当前服务包数据异常")
            return businessType;
        }
        JSONArray items = employeeServicePackageRecordMqBO.getJSONArray("items");
        if(Objects.isNull(items)){
            logger.info("当前服务包权益项数据为空")
            return businessType;
        }
        List<Integer> businessTypeList = new ArrayList<>();
        businessTypeList.add(2701)
        businessTypeList.add(2702)
        businessTypeList.add(2703)
        boolean sugarFlag = false;
        for (int i = 0; i < items.size(); i++) {
            JSONObject employeeRightItemRecordMqBO = items.getJSONObject(i);
            if (!Objects.isNull(employeeRightItemRecordMqBO) && businessTypeList.contains(employeeRightItemRecordMqBO.getInteger("businessType"))) {
                sugarFlag = true;
                businessType = employeeRightItemRecordMqBO.getInteger("businessType");
                break;
            }
        }
        boolean sugarFulfilEventFlag = sugarFlag
                && Objects.equals(213, rightProvider)
                && Objects.equals(1, flag)
                && Objects.equals(1, messageType)
                && Objects.equals(1, eventType);
        if (sugarFulfilEventFlag) {
            return businessType;
        }
        return null;
    }

    /**
     *
     * @param userPin
     * @param orderId
     * @param businessBeneficialAttributeId
     * @return
     */
    private boolean sendSugarFulfilEventMsg(String userPin, Long orderId, Integer sugarFulfilBusinessType) {
        // 1. 查询患者用户手机号
        String userPhone = nethpDiagInfoRpc.getMobileByPin(userPin);
//        // 2. 根据 businessBeneficialAttributeId 获取链接
//        QueryCorpChannelLiveCodeReqDTO reqDTO = new QueryCorpChannelLiveCodeReqDTO();
//        reqDTO.setBusinessSceneId(String.valueOf(businessBeneficialAttributeId))
//        CorpChannelLiveCodeResDto corpChannelLiveCodeResDto = corpChannelLiveCodeServiceRpc.queryCorpChannelLiveCodeByCondition(reqDTO);
//        if(Objects.isNull(corpChannelLiveCodeResDto)){
//            logger.error("根据businessBeneficialAttributeId:{},查询黄码链接异常",businessBeneficialAttributeId)
//            return false;
//        }
        // 3. 构造消息参数
        Map<String, Object> param = new HashMap<>();
        param.put("sugarUserPhone", userPhone);
        param.put("sugarOrderId", orderId);
        param.put("sugarFulfilBusinessType", sugarFulfilBusinessType);
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("rights_status_change");
        sendMessageData.setEventType("server_start_beneficial_sugar");
        sendMessageData.setParam(param);
        // 4. 消息发送
        logger.info("SendUserServiceStatusChangeEventMsgFass#sendSugarFulfilEventMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
        Map<String, MessageSendResultData> stringMessageSendResultDataMap = messageFrameUtil.sendMessageByEvent(sendMessageData);
        logger.info("SendUserServiceStatusChangeEventMsgFass#sendSugarFulfilEventMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(stringMessageSendResultDataMap));
        if (Objects.isNull(stringMessageSendResultDataMap)) {
            return false;
        }
        for (Map.Entry<String, MessageSendResultData> dataEntry : stringMessageSendResultDataMap.entrySet()) {
            MessageSendResultData messageSendResultData = dataEntry.getValue();
            Boolean retry = messageSendResultData.getRetry();
            if (!Objects.isNull(retry) && retry) {
                return false;
            }
        }
        return true;
    }

    private boolean sendExpirationReminderMsg(JSONObject textJson, String userPin, Long orderId, String env) {
        boolean result = true;
        DiagDetailDTO diagDetailDTO = diagDetailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
        if (Objects.isNull(diagDetailDTO) || Objects.isNull(diagDetailDTO.getDiagInfoDTO())) {
            logger.info("SendUserServiceStatusChangeEventMsgFass#sendExpirationReminderMsg -> 问诊单信息查询失败");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_SEND_MSG_ERROR, "权益私人医生服务到期提醒消息发送失败,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return false;
        }
        // 查询医生服务
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorPin(diagDetailDTO.getDiagInfoDTO().getDoctorPin());
        doctorDetailClientParam.setTenantId(diagDetailDTO.getDiagInfoDTO().getTenantType());
        DoctorInfoDetailClientDTO doctorDetailInfo = doctorSearchRpc.queryDoctorInfoByDocPin(doctorDetailClientParam);
        if (Objects.isNull(doctorDetailInfo)) {
            logger.info("SendUserServiceStatusChangeEventMsgFass#sendExpirationReminderMsg -> 医生信息查询失败");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_SEND_MSG_ERROR, "权益私人医生服务到期提醒消息发送失败,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return false;
        }
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("diagInfoForRightsChange", diagDetailDTO.getDiagInfoDTO());
            param.put("doctorDetailInfo", doctorDetailInfo);
            param.put("professionType", doctorDetailInfo.getProfessionInfoList().get(0).getProfessionType());
            param.put("professionTypeName", doctorDetailInfo.getProfessionInfoList().get(0).getProfessionName());
            JSONObject employeeServicePackageRecordMqBO = textJson.getJSONObject("employeeServicePackageRecordMqBO");
            if (Objects.nonNull(employeeServicePackageRecordMqBO)) {
                Date serviceEnd = employeeServicePackageRecordMqBO.getDate("serviceEnd");
                if (Objects.nonNull(serviceEnd)) {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String serviceEndStr = simpleDateFormat.format(serviceEnd);
                    param.put("serviceEndStr", serviceEndStr);
                }
            }
            // 处理跳转链接
            // 若新、老私人医生服务医生都上架了，则跳转到新私人医生落地页；
            // 若新、老私人医生服务医生仅上架了一种，则跳转到该落地页；
            // 若医生服务没有新、老私人医生，则跳转到医生主页；
            String reBuyUrl;
            if (hasService(doctorDetailInfo.getDoctorServiceInfoClientDTO(), 1, 30)) {
                if ("yfb".equals(env)) {
                    reBuyUrl = "https://laputa-yf.healthjd.com/private-doctor/privateDoctor/home?doctorId=" + doctorDetailInfo.getDoctorId();
                } else {
                    reBuyUrl = "https://laputa.healthjd.com/private-doctor/privateDoctor/home?doctorId=" + doctorDetailInfo.getDoctorId();
                }
            } else if (hasService(doctorDetailInfo.getDoctorServiceInfoClientDTO(), 1, 8)) {
                reBuyUrl = "https://m.healthjd.com/s/doctor/vipService?doctorId=" + doctorDetailInfo.getDoctorId();
            } else {
                if ("yfb".equals(env)) {
                    reBuyUrl = "https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=" + doctorDetailInfo.getDoctorId();
                } else {
                    reBuyUrl = "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=" + doctorDetailInfo.getDoctorId();
                }
            }
            param.put("reBuyUrl", reBuyUrl);
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("rights_status_change");
            sendMessageData.setEventType("server_end_beneficial_private_doctor");
            sendMessageData.setParam(param);
            logger.info("SendUserServiceStatusChangeEventMsgFass#sendExpirationReminderMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("SendUserServiceStatusChangeEventMsgFass#sendExpirationReminderMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("SendUserServiceStatusChangeEventMsgFass#sendExpirationReminderMsg -> 消息发送失败", t);
            result = false;
        }
        return result;
    }

    private static boolean hasService(List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO, Integer serviceTypeId, Integer businessTypeId) {
        if (CollectionUtil.isEmpty(doctorServiceInfoClientDTO)) {
            return false;
        }
        return doctorServiceInfoClientDTO.stream().filter(doctorService -> (
                serviceTypeId.equals(doctorService.getServiceTypeId())
                && businessTypeId.equals(doctorService.getBusinessTypeId())
                && Objects.nonNull(doctorService.getOnSellStatus()) && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorService.getOnSellStatus()))
        ).collect(Collectors.toList()).size() > 0;
    }

}