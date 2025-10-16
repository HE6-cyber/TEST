package com.jd.newnethp.diag.front.center.service.patient.enhancing.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.agreeproto.rpc.DoctorUserOperateMarkExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.DiagEnhancingService;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.MsgChannelExportRpc;
import com.jd.newnethp.diag.message.center.export.constant.NhpAppSource;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.DongDongAppIdEnum;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgSubTypeEnum;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.JdPushMsgChannelDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.WeChatMsgChannelDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.servicecard.ServiceCardExport;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 问诊提效服务
 *
 * @author yinqikuo
 * @date 2020-11-05 10:44
 */
@Service
public class DiagEnhancingServiceImpl implements DiagEnhancingService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 给医生公众号推消息模板ID
     * 模板标题：订单未及时接诊提醒
     */
    private static final String DEFAULT_REMIND_RECEPTION_WECHAT_TEMPLATE_ID = "fzAE2n9bHdj17wAqf1b6SkOlbyIEUegpWS-oWGKIYCA";

    /**
     * 给医生公众号推消息模板ID
     * 模板标题：咨询超时提醒
     */
    private static final String DEFAULT_REMIND_REPLY_WECHAT_TEMPLATE_ID = "vDYN7uDS2K4TPVHfN9IPyulCVuXVKSYdvOgPR4k2CrM";

    /**
     * 提醒医生接诊响应默认提示消息内容
     */
    private static final String DEFAULT_REMIND_DONG_DONG_RESPONSE_MSG = "已为您提醒医生，医生当前较忙，请耐心等待";

    /**
     * map类型
     */
    private static final TypeReference<Map<String, String>> MAP_TYPE = new TypeReference<Map<String, String>>() {
    };

    /**
     * 时间格式
     */
    private final static String TIME_FORMAT_CN = "yyyy年MM月dd日 HH:mm";

    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    @Autowired
    private MsgChannelExportRpc msgChannelExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorUserOperateMarkExportServiceRpc doctorUserOperateMarkExportServiceRpc;

    @Autowired
    private ServiceCardExport serviceCardExport;

    /**
     * 提醒医生接诊
     *
     * @param userPin
     * @param diagId
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.enhancing.impl.DiagEnhancingServiceImpl.remindReception", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean remindReception(String userPin, Long diagId) {
        Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, userPin);

        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

        DiagInfoDTO diagInfo = result.getData();

        if (diagInfo == null) {

            logger.error("DiagEnhancingServiceImpl-->remindReception,no diag info find");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        String msgId = String.format("remind_reception_%s_%s_", userPin, diagId);
        String doctorPin = StringUtil.hasBlank(diagInfo.getReceptionDoctorPin()) ? diagInfo.getDoctorPin() : diagInfo.getReceptionDoctorPin();

        JdPushMsgChannelDTO jdPushMsgChannelDTO = new JdPushMsgChannelDTO();
        jdPushMsgChannelDTO.setMsgId(msgId + "jd_push");

        //消息模板，取值为venderId_appSource
        String templateId = String.format("%s_%s", VenderIdEnum.JINGDONG.getId(), NhpAppSource.DOCTOR.getCode());
        jdPushMsgChannelDTO.setTemplateId(templateId);
        jdPushMsgChannelDTO.setTitle("患者消息提醒");

        String doctorName = StringUtil.hasBlank(diagInfo.getReceptionDoctorName()) ? diagInfo.getDoctorName() : diagInfo.getReceptionDoctorName();
        String content = String.format("%s医生您好，%s患者已等候您多时，请尽快接诊~", doctorName, diagInfo.getPatientName());
        jdPushMsgChannelDTO.setContent(content);
        jdPushMsgChannelDTO.setToUserPin(doctorPin);

        //跳到问诊待处理
        Map<String, String> ExtrasData = new HashMap<>();
        ExtrasData.put("redirectTag", "WAIT_2REPLY_DIAG_LIST");
        ExtrasData.put("diagId", String.valueOf(diagId));
        ExtrasData.put("patientId", String.valueOf(diagInfo.getPatientId()));

        jdPushMsgChannelDTO.setExtras(ExtrasData);
        msgChannelExportRpc.sendJdPushMsg(jdPushMsgChannelDTO);

        WeChatMsgChannelDTO weChatMsgChannelDTO = new WeChatMsgChannelDTO();
        weChatMsgChannelDTO.setMsgId(msgId + "wechat");
        weChatMsgChannelDTO.setVenderId(VenderIdEnum.JINGDONG.getId());

        //消息发送公众号  3(互医公众号) 4(医生端微信公众号)
        weChatMsgChannelDTO.setType("4");
        weChatMsgChannelDTO.setToUserPin(doctorPin);
        templateId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REMIND_RECEPTION_WECHAT_TEMPLATE_ID_KEY, DEFAULT_REMIND_RECEPTION_WECHAT_TEMPLATE_ID);
        weChatMsgChannelDTO.setTemplateId(templateId);

        String templateValue = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REMIND_RECEPTION_WECHAT_TEMPLATE_VALUE_KEY);
        Map<String, String> data = JsonUtil.parseObject(templateValue, MAP_TYPE);

        if (data == null) {
            data = Maps.newHashMap();
        }

        data.put("keyword1", diagInfo.getPatientName());
        data.put("keyword2", ServiceTypeEnum.getNameFromId(diagInfo.getServiceType()));
        data.put("keyword3", String.valueOf(diagInfo.getOrderId()));
        data.put("keyword4", DateUtil.formatDate(diagInfo.getPayTime(), TIME_FORMAT_CN));
        data.put("keyword5", diagInfo.getDiseaseDesc());
        weChatMsgChannelDTO.setData(data);
        msgChannelExportRpc.sendWeChatMsg(weChatMsgChannelDTO);

        DongDongMsgChannelDTO dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
        dongDongMsgChannelDTO.setMsgId(msgId + "dong_dong");
        dongDongMsgChannelDTO.setDiagId(String.valueOf(diagInfo.getPlatformDiagId()));

        String sid = StringUtil.hasBlank(diagInfo.getSid()) ? diagInfo.getGid() : diagInfo.getSid();
        dongDongMsgChannelDTO.setSid(sid);
        dongDongMsgChannelDTO.setType(ImMsgTypeEnum.TEXT.getCode());

        //如果消息只发送给患者，则toApp和toPin为患者app和pin，fromApp为患者app，frompin为固定值@im.jd.com；
        dongDongMsgChannelDTO.setFromApp(DongDongAppIdEnum.PATIENT.getAppId());
        dongDongMsgChannelDTO.setToApp(DongDongAppIdEnum.PATIENT.getAppId());
        dongDongMsgChannelDTO.setFromPin("@im.jd.com");
        dongDongMsgChannelDTO.setToPin(userPin);
        dongDongMsgChannelDTO.setRender(ImMsgSubTypeEnum.tips.getCode());

        content = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REMIND_DONG_DONG_RESPONSE_MSG_CONTENT_KEY, DEFAULT_REMIND_DONG_DONG_RESPONSE_MSG);
        dongDongMsgChannelDTO.setContent(content);
        msgChannelExportRpc.sendDongDongMsg(dongDongMsgChannelDTO);

        markReminded(userPin, diagId, 4L);
        return Boolean.TRUE;
    }

    /**
     * 提醒医生回复
     *
     * @param userPin
     * @param diagId
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.enhancing.impl.DiagEnhancingServiceImpl.remindReply", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean remindReply(String userPin, Long diagId) {

        Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, userPin);

        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

        DiagInfoDTO diagInfo = result.getData();

        if (diagInfo == null) {

            logger.error("DiagEnhancingServiceImpl-->remindReply,no diag info find");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        String msgId = String.format("remind_reply_%s_%s_", userPin, diagId);
        String doctorPin = StringUtil.hasBlank(diagInfo.getReceptionDoctorPin()) ? diagInfo.getDoctorPin() : diagInfo.getReceptionDoctorPin();

        WeChatMsgChannelDTO weChatMsgChannelDTO = new WeChatMsgChannelDTO();
        weChatMsgChannelDTO.setMsgId(msgId + "wechat");
        weChatMsgChannelDTO.setVenderId(VenderIdEnum.JINGDONG.getId());

        //消息发送公众号  3(互医公众号) 4(医生端微信公众号)
        weChatMsgChannelDTO.setType("4");
        weChatMsgChannelDTO.setToUserPin(doctorPin);
        String templateId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REMIND_REPLY_WECHAT_TEMPLATE_ID_KEY, DEFAULT_REMIND_REPLY_WECHAT_TEMPLATE_ID);
        weChatMsgChannelDTO.setTemplateId(templateId);

        String templateValue = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REMIND_REPLY_WECHAT_TEMPLATE_VALUE_KEY);
        Map<String, String> data = JsonUtil.parseObject(templateValue, MAP_TYPE);

        if (data == null) {
            data = Maps.newHashMap();
        }

        data.put("keyword1", diagInfo.getPatientName());
        data.put("keyword2", diagInfo.getDiseaseDesc());
        data.put("keyword3", DateUtil.formatDate(new Date(), TIME_FORMAT_CN));
        weChatMsgChannelDTO.setData(data);
        msgChannelExportRpc.sendWeChatMsg(weChatMsgChannelDTO);

        DongDongMsgChannelDTO dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
        dongDongMsgChannelDTO.setMsgId(msgId + "dong_dong");
        dongDongMsgChannelDTO.setDiagId(String.valueOf(diagInfo.getPlatformDiagId()));

        String sid = StringUtil.hasBlank(diagInfo.getSid()) ? diagInfo.getGid() : diagInfo.getSid();
        dongDongMsgChannelDTO.setSid(sid);
        dongDongMsgChannelDTO.setType(ImMsgTypeEnum.TEXT.getCode());

        //如果消息只发送给医生，则toApp和toPin为医生app和pin，fromApp为医生app，frompin为固定值@im.jd.com；
        dongDongMsgChannelDTO.setFromApp(DongDongAppIdEnum.JD_DOCTOR.getAppId());
        dongDongMsgChannelDTO.setToApp(DongDongAppIdEnum.JD_DOCTOR.getAppId());
        dongDongMsgChannelDTO.setFromPin("@im.jd.com");
        dongDongMsgChannelDTO.setToPin(doctorPin);
        dongDongMsgChannelDTO.setRender(ImMsgSubTypeEnum.tips.getCode());

        String content = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REMIND_REPLY_DONG_DONG_MSG_CONTENT_KEY, "患者已等候您多时，请尽快回复");
        dongDongMsgChannelDTO.setContent(content);
        msgChannelExportRpc.sendDongDongMsg(dongDongMsgChannelDTO);

        dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
        dongDongMsgChannelDTO.setMsgId(msgId + "patient_dong_dong");
        dongDongMsgChannelDTO.setDiagId(String.valueOf(diagInfo.getPlatformDiagId()));
        dongDongMsgChannelDTO.setSid(sid);
        dongDongMsgChannelDTO.setType(ImMsgTypeEnum.TEXT.getCode());

        //如果消息只发送给患者，则toApp和toPin为患者app和pin，fromApp为患者app，frompin为固定值@im.jd.com；
        dongDongMsgChannelDTO.setFromApp(DongDongAppIdEnum.PATIENT.getAppId());
        dongDongMsgChannelDTO.setToApp(DongDongAppIdEnum.PATIENT.getAppId());
        dongDongMsgChannelDTO.setFromPin("@im.jd.com");
        dongDongMsgChannelDTO.setToPin(userPin);
        dongDongMsgChannelDTO.setRender(ImMsgSubTypeEnum.tips.getCode());

        content = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REMIND_DONG_DONG_RESPONSE_MSG_CONTENT_KEY, DEFAULT_REMIND_DONG_DONG_RESPONSE_MSG);
        dongDongMsgChannelDTO.setContent(content);
        msgChannelExportRpc.sendDongDongMsg(dongDongMsgChannelDTO);

        JdPushMsgChannelDTO jdPushMsgChannelDTO = new JdPushMsgChannelDTO();
        jdPushMsgChannelDTO.setMsgId(msgId + "jd_push");

        //消息模板，取值为venderId_appSource
        templateId = String.format("%s_%s", VenderIdEnum.JINGDONG.getId(), NhpAppSource.DOCTOR.getCode());
        jdPushMsgChannelDTO.setTemplateId(templateId);
        jdPushMsgChannelDTO.setTitle("患者消息提醒");

        String doctorName = StringUtil.hasBlank(diagInfo.getReceptionDoctorName()) ? diagInfo.getDoctorName() : diagInfo.getReceptionDoctorName();
        content = String.format("%s医生您好，%s患者已等候您多时，请尽快回复患者~", doctorName, diagInfo.getPatientName());
        jdPushMsgChannelDTO.setContent(content);
        jdPushMsgChannelDTO.setToUserPin(doctorPin);
        msgChannelExportRpc.sendJdPushMsg(jdPushMsgChannelDTO);

        markReminded(userPin, diagId, 5L);
        return Boolean.TRUE;
    }

    @Override
    public JSONArray getRecommendedCard(String userPin) {
        Result<JSONArray> daigServiceCards = serviceCardExport.getDaigServiceCards(userPin);
        logger.info("DiagEnhancingServiceImpl-->getRecommendedCard,daigServiceCards={}", JsonUtil.toJSONString(daigServiceCards));
        if (daigServiceCards != null && BusinessErrorCode.SUCCESS.getCode().equals(daigServiceCards.getCode()) && daigServiceCards.getData() != null) {
            return daigServiceCards.getData();
        }
        return null;
    }

    /**
     * 标记已提醒过
     *
     * @param userPin
     * @param diagId
     * @param operateType
     * @return
     */
    private Boolean markReminded(String userPin, Long diagId, Long operateType) {
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(String.format("%s_%s", userPin, diagId));
        userOperateMarkDTO.setAppEnum(2);
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setSpare(0L);

        return doctorUserOperateMarkExportServiceRpc.markRead(userOperateMarkDTO);

    }
}
