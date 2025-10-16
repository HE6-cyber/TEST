package com.jd.newnethp.diag.front.center.service.mq.async;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorFollowDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.patient.follow.DoctorFollowService;
import com.jd.newnethp.diag.front.center.service.rpc.patient.DoctorPatientInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.dto.PdRelationDTO;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 异步发送医生动态提醒
 *
 * @author xuhongxia18
 * @date 2022/9/13
 */
@Component
public class AsyncSendMsg {

    private final static Logger logger = LogUtil.getLogger(AsyncSendMsg.class);

    @Autowired
    private DoctorFollowService doctorFollowService;
    @Autowired
    private DoctorPatientInfoExportRpc doctorPatientInfoExportRpc;
    @Autowired
    private MessageFrameUtil messageFrameUtil;

    @Async
    public void asyncSendMsg(Long doctorId, String doctorPin, List<String> userPinList, JSONObject jsonObject, JSONObject doctorJsonObject, String logId) {
        MDC.put(SystemConstant.RX_LOGID, logId);
        Set<String> sendUsers = new HashSet<>();
        // 查询关注医生的患者列表，并发送消息
        int index = 1;
        int pageIndex = 100;
        int resultCount = 0;
        Pagination<DoctorFollowDTO> result = new Pagination<>();
        while (resultCount == 0 || resultCount < result.getTotalCount()) {
            // 组装参数
            DoctorFollowQueryDTO doctorFollowQueryDTO = new DoctorFollowQueryDTO();
            doctorFollowQueryDTO.setIndex(index);
            doctorFollowQueryDTO.setPageSize(pageIndex);
            doctorFollowQueryDTO.setDoctorId(doctorId);
            // 查询关注医生的患者列表
            result = doctorFollowService.getDoctorFollowUserList(doctorFollowQueryDTO);
            if (CollectionUtils.isNotEmpty(result.getData())) {
                for (DoctorFollowDTO followDto : result.getData()) {
                    String userPin = followDto.getUserPin();
                    if (userPinList.contains(userPin)) {
                        continue;
                    }
                    sendUsers.add(userPin);
                    // 发送消息开始
                    send(userPin, jsonObject, doctorJsonObject);
                }
            } else {
                break;
            }
            index++;
            resultCount += result.getData().size();
        }
        logger.info("HealthCmsContentChangeServiceImpl#sendCmsContentChangeMsg 关注发送 {}", sendUsers);
        Set<String> sendUsers10001 = new HashSet<>();
        // 查询报道成功的患者
        List<PdRelationDTO> pdRelationDTOS = doctorPatientInfoExportRpc.queryPaginationPdRelationDtoAllList(doctorPin);
        if (CollectionUtils.isNotEmpty(pdRelationDTOS)) {
            for (PdRelationDTO pdRelationDTO : pdRelationDTOS) {
                String userPin = pdRelationDTO.getUserPin();
                if (StringUtil.isEmpty(userPin) || sendUsers.contains(userPin)) {
                    continue;
                }
                sendUsers10001.add(userPin);
                //构建发送
                send(userPin, jsonObject, doctorJsonObject);

            }
        }
        logger.info("HealthCmsContentChangeServiceImpl#sendCmsContentChangeMsg 报道发送 {}", sendUsers10001);
        sendUsers.clear();
        sendUsers10001.clear();
    }

    private Map<String, MessageSendResultData> send(String userPin, JSONObject jsonObject, JSONObject doctorJsonObject) {
        // 发送消息开始
        jsonObject.put("userPin", userPin);
        Map<String, Object> param = new HashMap<>();
        param.put("doctorContentChange", jsonObject);
        param.put("doctorInfo", doctorJsonObject);
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("doctor");
        sendMessageData.setEventType("DOCTOR_CONTET_CHANGE");
        sendMessageData.setParam(param);
        logger.info("HealthCmsContentChangeServiceImpl#sendCmsContentChangeMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
        Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
        logger.info("HealthCmsContentChangeServiceImpl#sendCmsContentChangeMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        return sendResult;
    }
}