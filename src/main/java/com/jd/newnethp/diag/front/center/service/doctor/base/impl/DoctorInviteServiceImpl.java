package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.EncodeUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorInviteService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInviteRpc;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.MessageCenterExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjAuthRpc;
import com.jd.newnethp.diag.message.center.export.dto.msgcenter.StandardJdPushMessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 请填写类的描述
 *
 * @author fanxinxin
 * @date 2020-06-01 16:14
 */
@Slf4j
@Service
public class DoctorInviteServiceImpl implements DoctorInviteService {

    /**
     * 药代邀请医生站内信，跳转地址
     */
    private static String MESSAGE_URL = "https://app.yiyaojd.com/cert/invitation-card?inviteCode=%s&msgId=%s&useNewJdDoctorCommonWebViewPlugin=1";
    /**
     * 药代邀请医生站内信，跳转地址（openApp）
     */
    private static String OPEN_APP_URL = "openApp. jdDoctor://virtual?params=%s";

    @Resource
    private DoctorInviteRpc doctorInviteRpc;
    @Resource
    private MessageCenterExportRpc messageCenterExportRpc;
    @Autowired
    private LrjAuthRpc lrjAuthRpc;


    @Override
    public Boolean sendMessage(String doctorPhone, String inviteCode) {
        log.info("DoctorInviteServiceImpl -> sendMessage, doctorPhone={},inviteCode={}", doctorPhone,inviteCode);
        if (StringUtil.isBlank(doctorPhone) || StringUtil.isBlank(inviteCode)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 根据手机号获取pin
        String doctorPin = lrjAuthRpc.getPinByMobile(doctorPhone);
        log.info("DoctorInviteServiceImpl -> sendMessage getPinByMobile, doctorPin={}", doctorPin);
        if (StringUtil.isEmpty(doctorPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_PHONE_INVALID);
        }
        // 校验医生是否可被邀请
        Boolean result = doctorInviteRpc.representInviteDoctorStatus(inviteCode, doctorPin);
        log.info("DoctorInviteServiceImpl -> sendMessage, representInviteDoctorStatus, result={}", result);
        if (!result) {
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
            throw BusinessException.asBusinessException(undefinedError);
        }
        // 发送邀请
        StandardJdPushMessageDTO messageDTO = new StandardJdPushMessageDTO();
        messageDTO.setPinStr(doctorPin);
        messageDTO.setMsgId(doctorPin + System.currentTimeMillis());
        messageDTO.setTitle("邀请函");
        messageDTO.setContent("医生您好，您收到来自京东互联网医院的一个项目邀请。");
        // 站内信跳转地址(openApp)
        String url = String.format(MESSAGE_URL, inviteCode, messageDTO.getMsgId());
        JSONObject openAppParam = new JSONObject();
        openAppParam.put("category", "jump");
        openAppParam.put("des", "m");
        openAppParam.put("url", EncodeUtil.encodeUrl(url));
        String openAppUrl = String.format(OPEN_APP_URL, openAppParam.toJSONString());
        messageDTO.setUrl(openAppUrl);
        JSONObject extras = new JSONObject();
        extras.put("landPageUrl", openAppUrl);
        messageDTO.setExtras(extras.toJSONString());
        // com.jd.newnethp.diag.message.center.common.constant.jdpush.JdPushAppEnum 公域医生端
        messageDTO.setApp("jd_nethp_doctor");
        messageDTO.setToken("79f9fe1b8d19cb4486fb0e936ad8fe5e");
        // com.jd.newnethp.diag.message.center.export.dto.msgcenter.StandardJdPushMessageDTO 0-全部 1-IOS 2-Android
        messageDTO.setPlatform(0);
        // com.jd.newnethp.diag.message.center.export.dto.msgcenter.StandardJdPushMessageDTO 1-广播 2-通知
        messageDTO.setType(2);
        // com.jd.newnethp.diag.message.center.export.constant.NhpAppSource 1-医生端
        messageDTO.setRecevierType(1);
        // com.jd.newnethp.diag.message.center.common.enums.MsgCategoryEnum 5-互动消息
        messageDTO.setMsgCategory(5);
        Boolean pushResult =  messageCenterExportRpc.sendJdPushMessage(messageDTO);
        if (!pushResult) {
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
            throw BusinessException.asBusinessException(undefinedError);
        }
        // 回调主数据，记录邀请成功
        return doctorInviteRpc.inviteDoctorSuccess(inviteCode, doctorPin);
    }

}