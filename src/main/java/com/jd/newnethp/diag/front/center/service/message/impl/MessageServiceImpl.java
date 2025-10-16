package com.jd.newnethp.diag.front.center.service.message.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.hub.export.param.MiniProgramSchemeParam;
import com.jd.hub.export.service.WechatService;
import com.jd.jdh.doctor.message.export.param.TemplateMessageParam;
import com.jd.jmq.client.producer.MessageProducer;
import com.jd.jmq.common.message.Message;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.oplog.center.export.dto.OperationLogInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OperationLogInfoQueryDTO;
import com.jd.nethp.rx.doctor.export.param.QuerySaveRxParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.JmqTopicEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.*;
import com.jd.newnethp.diag.front.center.service.message.MessageService;
import com.jd.newnethp.diag.front.center.service.message.MsgChannelExportService;
import com.jd.newnethp.diag.front.center.service.message.NethpDiagInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DiagEventConversionUtil;
import com.jd.newnethp.diag.front.center.service.mq.dto.SpringWishParam;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection.CardTypeEnum;
import com.jd.newnethp.diag.front.center.service.patient.activity.SpringActivityService;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.PatientUserOperateMarkServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.impl.UserOperateMarkDTOBuilder;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.MsgChannelExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctormessage.DoctorCommonMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medical.LogExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserMessageStorage;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.DongDongAppIdEnum;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgSubTypeEnum;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongKefuMsgDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.review.center.export.dto.UserMessageStorageDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceConfigDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceSkuDTO;
import com.jd.newnethp.trade.center.export.core.enums.NethpDaigEventTypeEnum;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.message.frame.domain.BuildMsgResult;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.jd.newnethp.trade.center.export.core.enums.NethpDaigEventTypeEnum.REPLY;

/**
 * 调用com.jd.newnethp.diag.message.center发送消息
 *
 * @author fengshuo15
 * @date 2021-01-08 14:12
 */
@Service
@Slf4j
public class MessageServiceImpl implements MessageService {

    private Logger logger = LogUtil.getLogger(getClass());

    private static final String CHANNEL_TYPE = "template2";
    private static final String CHANNEL_FROM_APP = "jd.doctor";
    private static final String CHANNEL_TO_APP = "jd.dyf";
    private static final String CHANNEL_FROM_PIN = "@im.jd.com";
    private static final String CHANNEL_RENDER = "sys";
    private static final String TEXT_TYPE = "text";
    private static final String  TEXT_CONTENT="您的处方不符合临床用药标准，药师已为您免费转诊医生，请点击卡片咨询，获取合规的处方。";
    private final static String EVENT = "send_spring_wish";
    private final static String PATIENT_NAME = "--";
    private final static String TENANT_TYPE = "JD8888";


    @Autowired
    private MsgChannelExportRpc msgChannelExportRpc;
    @Autowired
    private NethpDiagInfoExportServiceRpc nethpDiagInfoExportServiceRpc;
    @Autowired
    private LogExportServiceRpc logExportServiceRpc;
    @Autowired
    private WechatService wechatService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserMessageStorage userMessageStorage;
    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Autowired
    private DiagEventConversionUtil diagEventConversionUtil;
    @Resource
    private MessageProducer messageProducerNHPFCoreMsg;
    @Resource
    private SpringActivityService springActivityService;
    @Resource
    private PatientUserOperateMarkServiceRpc patientUserOperateMarkServiceRpc;
    @Resource
    private RedisLock redisLock;
    @Autowired
    private MsgChannelExportService msgChannelExportService;
    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;
    @Autowired
    private DoctorCommonMessageExportRpc doctorCommonMessageExportRpc;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    /**
     * 医生接诊卡片推送
     *
     * @param doctorTreatmentCardMessageDTO
     * @return
     */
    @Override
    public Boolean sendMessage(RxClientDTO rxClientDTO, DoctorTreatmentCardMessageDTO doctorTreatmentCardMessageDTO) {
        log.info("MessageServiceImpl->sendMessage,doctorTreatmentCardMessageDTO:{},rxClientDTO:{}", doctorTreatmentCardMessageDTO, rxClientDTO);
        //查询问诊单信息
        DiagInfoDTO diagInfoDTO = nethpDiagInfoExportServiceRpc.getNethpDiagInfoByDiagId(doctorTreatmentCardMessageDTO.getDiagId(), null);
        if (null == diagInfoDTO) {
            log.info("MessageServiceImpl->sendMessage diagInfoDTO is null");
            return false;
        }else{
            log.info("MessageServiceImpl->sendMessage 查询问诊单信息成功");
        }
        DiagInfoDTO diagInfoParam = null;
        //如果业务是根据第一单查询第二单，那么进入if条件，条件体待扩展
        if (true) {
            //根据InnerBusinessData中的RelevanceDiagId查询第一单数据
            String businessData = diagInfoDTO.getInnerBusinessData();
            if (StringUtil.isBlank(businessData)) {
                log.info("MessageServiceImpl->sendMessage businessData is null");
                return false;
            }
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(businessData, InnerBusinessData.class);
            //如果businessScene不为100直接返回true，后续逻辑只处理businessScene为100的
            if (!Integer.valueOf(100).equals(innerBusinessData.getBusinessScene()) && !Integer.valueOf(176).equals(innerBusinessData.getBusinessScene())) {
                log.info("MessageServiceImpl->sendMessage businessScene is :{}", innerBusinessData.getBusinessScene());
                return true;
            }
            if (null == innerBusinessData.getRelevanceDiagId()) {
                log.info("MessageServiceImpl->sendMessage relevanceDiagId is null");
                return false;
            }
            //查询第一单信息
            DiagInfoDTO firstDiagInfoDTO = nethpDiagInfoExportServiceRpc.getNethpDiagInfoByDiagId(innerBusinessData.getRelevanceDiagId(), null);
            if (null == firstDiagInfoDTO) {
                log.info("MessageServiceImpl->sendMessage firstDiagInfoDTO is null");
                return false;
            }
            log.info("查询第一单问诊单信息成功");
            diagInfoParam = firstDiagInfoDTO;
        } else {
            diagInfoParam = diagInfoDTO;
        }
        //组装咚咚文本消息
        DongDongMsgChannelDTO dongDongMsgTextDTO = assembleTextMessage(diagInfoParam);
        //发送咚咚文本消息
        Boolean textResult = msgChannelExportRpc.sendDongDongMsgNew(dongDongMsgTextDTO);
        if(textResult){
            log.info("MessageServiceImpl->sendMessage 发送文本消息成功");
        }else{
            log.info("MessageServiceImpl->sendMessage 发送文本消息失败");
            return false;
        }
        //组装卡片消息
        DongDongMsgChannelDTO dongDongMsgCardDTO = assembleCardMessage(doctorTreatmentCardMessageDTO, diagInfoParam,diagInfoDTO);
        //发送卡片消息
        Boolean cardResult = msgChannelExportRpc.sendDongDongMsgNew(dongDongMsgCardDTO);
        if(cardResult){
            log.info("MessageServiceImpl->sendMessage 发送卡片消息成功");
            return true;
        }else{
            log.info("MessageServiceImpl->sendMessage 发送卡片消息失败");
            return false;
        }
    }

    /**
     * 接单后发送默认消息
     *
     * @param nethpDiagEventParam
     * @return
     */
    @Override
    public Boolean sendDoctorDongDongDefaultMsg(NethpDiagEventParam nethpDiagEventParam) {
        if (nethpDiagEventParam == null) {
            return true;
        }

        //查询问诊单信息
        DiagInfoDTO diagInfo = nethpDiagInfoExportServiceRpc.getNethpDiagInfoByDiagId(nethpDiagEventParam.getDiagId(), nethpDiagEventParam.getUserPin());
        log.info("MessageServiceImpl->sendDoctorDongDongDefaultMsg, diagInfo value={}", JsonUtil.toJSONString(diagInfo));

        if (null == diagInfo) {
            log.info("MessageServiceImpl->sendDoctorDongDongDefaultMsg, diagInfo is null");
            return true;
        }

        String doctorPin = StringUtil.hasBlank(diagInfo.getReceptionDoctorPin()) ? diagInfo.getDoctorPin() : diagInfo.getReceptionDoctorPin();
        String msgId = String.format("doctor_default_reply_%s_%s_", diagInfo.getUserPin(), diagInfo.getPlatformDiagId());
        DongDongMsgChannelDTO dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
        dongDongMsgChannelDTO.setMsgId(msgId + "doctor_system_reception");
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

        String content = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUY_MEDICINE_REPLY_DONG_DONG_MSG_CONTENT_KEY, "该用户主要诉求为购买药品，可重点提供用药建议");
        dongDongMsgChannelDTO.setContent(content);
        return msgChannelExportRpc.sendDongDongMsg(dongDongMsgChannelDTO);
    }

    /**
     * 查询前台消息归档
     * @param operationLogInfoQueryDTO
     * @return
     */
    @Override
    public Pagination<OperationLogInfoDTO> getMsgLog(OperationLogInfoQueryDTO operationLogInfoQueryDTO) {
        return logExportServiceRpc.getOpLogByQueryPage(operationLogInfoQueryDTO);
    }

    private DongDongMsgChannelDTO assembleTextMessage(DiagInfoDTO firstDiagInfoDTO) {
        assembleTextParamCheck(firstDiagInfoDTO);
        DongDongMsgChannelDTO dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
        dongDongMsgChannelDTO.setMsgId(firstDiagInfoDTO.getUserPin() + "-" + firstDiagInfoDTO.getPlatformDiagId().toString()+"-text");
        dongDongMsgChannelDTO.setDiagId(firstDiagInfoDTO.getPlatformDiagId().toString());
        dongDongMsgChannelDTO.setSid(firstDiagInfoDTO.getSid());
        dongDongMsgChannelDTO.setType(TEXT_TYPE);
        //消息发送者医生端
        dongDongMsgChannelDTO.setFromApp(CHANNEL_FROM_APP);
        //消息接收者患者端
        dongDongMsgChannelDTO.setToApp(CHANNEL_TO_APP);
        //固定值
        dongDongMsgChannelDTO.setFromPin(CHANNEL_FROM_PIN);
        //userPin即为patientPin
        dongDongMsgChannelDTO.setToPin(firstDiagInfoDTO.getUserPin());
        //系统消息
        dongDongMsgChannelDTO.setRender(CHANNEL_RENDER);
        //content
        dongDongMsgChannelDTO.setContent(TEXT_CONTENT);
        //chatInfo
        JSONObject chatInfo = new JSONObject();
        chatInfo.put("diagId", firstDiagInfoDTO.getPlatformDiagId().toString());
        chatInfo.put("sid", firstDiagInfoDTO.getSid());
        chatInfo.put("doctorPin", firstDiagInfoDTO.getReceptionDoctorPin());
        chatInfo.put("tenantType", firstDiagInfoDTO.getTenantType());
        dongDongMsgChannelDTO.setChatinfo(chatInfo.toJSONString());
        return dongDongMsgChannelDTO;
    }

    /**
     * 组装消息
     */
    private DongDongMsgChannelDTO assembleCardMessage(DoctorTreatmentCardMessageDTO doctorTreatmentCardMessageDTO, DiagInfoDTO firstDiagInfoDTO,DiagInfoDTO twoDiagInfoDTO) {
        assembleCardParamCheck(doctorTreatmentCardMessageDTO, firstDiagInfoDTO,twoDiagInfoDTO);
        DongDongMsgChannelDTO dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
        dongDongMsgChannelDTO.setMsgId(firstDiagInfoDTO.getUserPin() + "-" + firstDiagInfoDTO.getPlatformDiagId().toString()+"-card");
        dongDongMsgChannelDTO.setDiagId(firstDiagInfoDTO.getPlatformDiagId().toString());
        dongDongMsgChannelDTO.setSid(firstDiagInfoDTO.getSid());
        dongDongMsgChannelDTO.setType(CHANNEL_TYPE);
        //消息发送者医生端
        dongDongMsgChannelDTO.setFromApp(CHANNEL_FROM_APP);
        //消息接收者患者端
        dongDongMsgChannelDTO.setToApp(CHANNEL_TO_APP);
        //固定值
        dongDongMsgChannelDTO.setFromPin(CHANNEL_FROM_PIN);
        //userPin即为patientPin
        dongDongMsgChannelDTO.setToPin(firstDiagInfoDTO.getUserPin());
        //系统消息
        dongDongMsgChannelDTO.setRender(CHANNEL_RENDER);
        //nativeId为message定义
        dongDongMsgChannelDTO.setNativeId(doctorTreatmentCardMessageDTO.getNativeId());

        //chatInfo
        JSONObject chatInfo = new JSONObject();
        chatInfo.put("diagId", firstDiagInfoDTO.getPlatformDiagId().toString());
        chatInfo.put("sid", firstDiagInfoDTO.getSid());
        chatInfo.put("doctorPin", firstDiagInfoDTO.getReceptionDoctorPin());
        chatInfo.put("tenantType", firstDiagInfoDTO.getTenantType());

        //透传字符串
        JSONObject customJsonData = new JSONObject();
        customJsonData.put("doctorName", twoDiagInfoDTO.getDoctorName());
        customJsonData.put("secondDepartName", twoDiagInfoDTO.getSecondDepartmentName());
        //跳转用diagId
        customJsonData.put("diagId", twoDiagInfoDTO.getPlatformDiagId().toString());
        chatInfo.put("customJsonData", customJsonData);
        dongDongMsgChannelDTO.setChatinfo(chatInfo.toJSONString());
        return dongDongMsgChannelDTO;
    }

    private void assembleCardParamCheck(DoctorTreatmentCardMessageDTO doctorTreatmentCardMessageDTO, DiagInfoDTO firstDiagInfoDTO, DiagInfoDTO twoDiagInfoDTO) {
        if (StringUtils.isBlank(doctorTreatmentCardMessageDTO.getNativeId())) {
            throw new BusinessException(AppBusinessErrorCode.LOSE_MESSAGE_PARAM);
        }
        if (StringUtil.isBlank(firstDiagInfoDTO.getUserPin()) || firstDiagInfoDTO.getPlatformDiagId() == null || StringUtil.isBlank(firstDiagInfoDTO.getSid())
                || StringUtil.isBlank(firstDiagInfoDTO.getReceptionDoctorPin()) || StringUtil.isBlank(firstDiagInfoDTO.getTenantType())) {
            throw new BusinessException(AppBusinessErrorCode.LOSE_MESSAGE_PARAM);
        }
        if(StringUtil.isBlank(twoDiagInfoDTO.getDoctorName()) || StringUtil.isBlank(twoDiagInfoDTO.getSecondDepartmentName())){
            throw new BusinessException(AppBusinessErrorCode.LOSE_MESSAGE_PARAM);
        }
    }

    private void assembleTextParamCheck(DiagInfoDTO firstDiagInfoDTO) {
        if (StringUtil.isBlank(firstDiagInfoDTO.getUserPin()) || firstDiagInfoDTO.getPlatformDiagId() == null || StringUtil.isBlank(firstDiagInfoDTO.getSid())
                || StringUtil.isBlank(firstDiagInfoDTO.getReceptionDoctorPin()) || StringUtil.isBlank(firstDiagInfoDTO.getTenantType())) {
            throw new BusinessException(AppBusinessErrorCode.LOSE_MESSAGE_PARAM);
        }
    }

    @Override
    public String getMiniProgramSchemeCode(String appId, String query, String path) {
        logger.info("MessageServiceImpl#getMiniProgramSchemeCode -> 入参 appId={}, query={}, path={}", appId, query, path);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.WECHATSERVICE_GETMINIPROGRAMSCHEMECODE);
        try {
            MiniProgramSchemeParam param = new MiniProgramSchemeParam();
            param.setAppId(appId);
            param.setQuery(query);
            param.setPath(path);
            logger.info("MessageServiceImpl#getMiniProgramSchemeCode -> wechatService.getMiniProgramSchemeCode 入参 param={}", JsonUtil.toJSONString(param));
            JsfResult<String> jsfResult = wechatService.getMiniProgramSchemeCode(param);
            logger.info("MessageServiceImpl#getMiniProgramSchemeCode -> wechatService.getMiniProgramSchemeCode 返回 jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && StringUtil.isNotBlank(jsfResult.getData())) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("MessageServiceImpl#getMiniProgramSchemeCode -> has error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw new BusinessException(AppBusinessErrorCode.WECHATSERVICE_ERROR);
    }

    @Override
    public Map<String, Object> collectMsg(CollectMsgParam collectMsgParam) {
        if (
                collectMsgParam == null ||
                collectMsgParam.getNethpDiagEventParam().getDiagId() == null ||
                collectMsgParam.getNethpDiagEventParam().getBusinessScene() == null ||
                StringUtil.isBlank(collectMsgParam.getNethpDiagEventParam().getUserPin()) ||
                StringUtil.isBlank(collectMsgParam.getNethpDiagEventParam().getEventType())
        ) {
            logger.info("MessageServiceImpl#collectMsg -> 参数错误");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Map<String, Object> result = new HashMap<>();
        List<CollectMsgDTO> collectMsgDTOList = new ArrayList<>();
        // 获取问诊单事件实体
        NethpDiagEventParam nethpDiagEventParam = collectMsgParam.getNethpDiagEventParam();
        // 获取问诊单事件枚举
        NethpDaigEventTypeEnum nethpDaigEventTypeEnum = NethpDaigEventTypeEnum.fromType(nethpDiagEventParam.getEventType());
        // 先医后药场景下，用户暂存消息有医生端进行发送
        if (REPLY.equals(nethpDaigEventTypeEnum) && duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.XYHY_BUSINESS_SCENE_LIST, nethpDiagEventParam.getBusinessScene() + "")) {
            result.put("userMessageStorageDTOList", getUserMessageStorage(collectMsgDTOList, nethpDiagEventParam));
        }
        // 收集消息
        getCollectMsg(collectMsgDTOList, nethpDaigEventTypeEnum, nethpDiagEventParam);
        result.put("collectMsgDTOList", collectMsgDTOList);
        return result;
    }

    @Override
    public void asyncConfirmUserMessageStorage(List<UserMessageStorageDTO> userMessageStorageDTOList) {
        if (!CollectionUtils.isEmpty(userMessageStorageDTOList)) {
            for (UserMessageStorageDTO item : userMessageStorageDTOList) {
                userMessageStorage.updateUserMessage(item);
            }
        }
    }

    @Override
    public Boolean sendDLPBlessingWords(String userPin, Integer wordsId, List<String> doctorPinList) {
        logger.info("MessageServiceImpl#sendDLPBlessingWords -> 入参 userPin={}, wordsId={}, doctorPinList={}", userPin, wordsId, JsonUtil.toJSONString(doctorPinList));
        if (StringUtils.isBlank(userPin) || wordsId == null || CollectionUtils.isEmpty(doctorPinList)) {
            logger.info("MessageServiceImpl#sendDLPBlessingWords -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String redisLockKey = genRedisKey(RedisConstant.SEND_DLP_BLESSING_WORDS_LOCK_KEY, userPin);
        String requestId = UUID.randomUUID().toString();
        boolean islock = false;
        try {
            islock = redisLock.tryLock(redisLockKey, requestId, 10, TimeUnit.SECONDS);
            if (islock) {
                UserOperateMarkDTO userOperateMarkDTO = UserOperateMarkDTOBuilder.builderWishQuery(userPin);
                logger.debug("MessageServiceImpl#sendDLPBlessingWords -> isRead param={}", JsonUtil.toJSONString(userOperateMarkDTO));
                Boolean read = patientUserOperateMarkServiceRpc.isRead(userOperateMarkDTO);
                if (read) {
                    logger.info("MessageServiceImpl#sendDLPBlessingWords -> 重复参与活动 userPin={}", userPin);
                    throw new BusinessException(AppBusinessErrorCode.SPRING_WISH_REPETITION_FAILED);
                }
                String words = springActivityService.getWishContentById(wordsId);
                List<Long> diagIdList = springActivityService.filterUserDiagData(userPin, doctorPinList);
                if (StringUtils.isBlank(words) || CollectionUtils.isEmpty(diagIdList)) {
                    logger.info("MessageServiceImpl#sendDLPBlessingWords -> 春节祝福语没有权限无法发送");
                    throw new BusinessException(AppBusinessErrorCode.SPRING_WISH_HAS_NO_RIGHTS);
                }
                SpringWishParam springWishParam = new SpringWishParam();
                springWishParam.setEvent(EVENT);
                springWishParam.setEventTime(new Date());
                springWishParam.setUserPin(userPin);
                springWishParam.setWords(words);
                springWishParam.setDiagIdList(diagIdList);
                springWishParam.setTenantType(TENANT_TYPE);
                springWishParam.setPatientName(PATIENT_NAME);
                Message message = new Message();
                message.setTopic(JmqTopicEnum.NHP_FRONT_SPRING_WISH.getTopic());
                message.setBusinessId(generateBusinessId(userPin));
                message.setText(JsonUtil.toJSONString(springWishParam));
                messageProducerNHPFCoreMsg.send(message);
                patientUserOperateMarkServiceRpc.markRead(userOperateMarkDTO);
                return true;
            } else {
                logger.info("MessageServiceImpl#sendDLPBlessingWords -> 获取分布式锁失败 userPin={}", userPin);
                throw new BusinessException(AppBusinessErrorCode.SPRING_WISH_GET_REDIS_LOCK_FAILED);
            }
        } catch (BusinessException b) {
            logger.error("MessageServiceImpl#sendDLPBlessingWords -> has business error", b);
            throw b;
        } catch (Throwable t) {
            logger.error("MessageServiceImpl#sendDLPBlessingWords -> has error", t);
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        } finally {
            if (islock) {
                redisLock.unLock(redisLockKey, requestId);
            }
        }
    }


    /**
     * 向客服咚咚发送非医消息
     *
     * @param param
     * @return
     */
    @Override
    public Boolean sendKefuDongDongMessageForNonMedical(KefuDongDongMsgParam param) {
        // 咚咚客服转接卡片 点击后跳转的链接
        String imgUrl = "";
        // 咚咚客服转接卡片的文案
        String message = "https://img10.360buyimg.com/imagetools/";
        // 调用复诊运营端接口，获取配置
        AdviceSkuDTO skuParamDTO = this.buildQueryAdviceSkuDTO(param);
        AdviceConfigDTO associateDTO = adviceConfigQueryExportRpc.queryAdviceConfigBySkuId(skuParamDTO);

        if (Objects.isNull(associateDTO) || CollectionUtil.isEmpty(associateDTO.getCardDTOList())){
            logger.error("MessageServiceImpl->sendKefuDongDongMessageForNonMedical|该sku没有配置咚咚客服转接,skuId={},param={}",param.getSkuId(),JsonUtil.toJSONString(param));
            Profiler.businessAlarm(UmpKeyConstant.SEND_DONGDONG_KEFU_MESSAGE_FAIL,
                    String.format("该sku没有配置咚咚自动转接非医,skuId:%d,logId:%s",param.getSkuId(),MDC.get(SystemConstant.RX_LOGID)));
            return false;
        }

        if (CollectionUtil.isEmpty(associateDTO.getCardDTOList())){
            logger.error("MessageServiceImpl->sendKefuDongDongMessageForNonMedical|该sku没有配置咚咚客服转接卡片信息,skuId={},param={}",param.getSkuId(),JsonUtil.toJSONString(param));
            Profiler.businessAlarm(UmpKeyConstant.SEND_DONGDONG_KEFU_MESSAGE_FAIL,
                    String.format("该sku没有配置咚咚自动转接非医卡片信息,skuId:%d,logId:%s",param.getSkuId(),MDC.get(SystemConstant.RX_LOGID)));
            return false;
        }

        Integer realCardType = this.mappingRealCardType(param);
        Optional<AdviceCardDTO> first = associateDTO.getCardDTOList().stream().filter(e -> Objects.equals(e.getCardType(), realCardType)).findFirst();

        Map<String, Object> tplDataMap = new HashMap<>();
        if (first.isPresent()) {
            AdviceCardDTO adviceCardDTO = first.get();
            imgUrl = new StringBuilder().append(message).append(adviceCardDTO.getImgUrl()).toString();
            message = adviceCardDTO.getTitle();
            //兼容老数据
            if (StringUtil.isEmpty(message)){
                //老数据的标题在复诊是存储到CopyWriting 字段中的
                message = adviceCardDTO.getCopyWriting();
            }
            Boolean useTitleSwitch = duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.DONGDONG_TRANSFER_USE_TITLE_SWITCH, false);
            if (useTitleSwitch) {
                String subTitle = adviceCardDTO.getSubTitle();
                if (StringUtil.isEmpty(subTitle)){
                    subTitle = "免费咨询药师";
                }
                tplDataMap.put("title", subTitle);
            }
        }
        // 构造消息中心的入参
        DongDongKefuMsgDTO dongDongKefuMsgDTO = new DongDongKefuMsgDTO();
        BeanUtils.copyProperties(param, dongDongKefuMsgDTO);
        Map<String, Object> dataMap = new HashMap<>();
        tplDataMap.put("message", message);
        // 不传title了，否则message和title都会展示出来，两个是一样的
//        tplDataMap.put("title", "点击进行药师咨询");
        tplDataMap.put("imgUrl", imgUrl);

        Map<String, Object> btnMap = new HashMap<>();
        btnMap.put("btnText", "点此咨询");
        String transferUrl = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.DONGDONG_TRANSFER_CARD_URL, "https://m.healthjd.com/s/preInquiryNew?pageFrom=dongDongCustomer");
        transferUrl = transferUrl+"&cardType="+realCardType;
        btnMap.put("btnUrl", transferUrl);
        btnMap.put("autoOpen", 1);
        btnMap.put("addUrlInfos", new String[] {"ddKeFuSid", "drugskuId"});
        tplDataMap.put("btn", btnMap);

        dataMap.put("tplData", tplDataMap);
        dongDongKefuMsgDTO.setData(JsonUtil.toJSONString(dataMap));

        logger.info("|MessageServiceImpl->sendKefuDongDongMessageForNonMedical|param:{}, dongDongKefuMsgDTO:{}", JsonUtil.toJSONString(param), JsonUtil.toJSONString(dongDongKefuMsgDTO));
        // 调用消息中心的rpc
        Boolean reslut = msgChannelExportService.sendKefuDongDongMsg(RxClientUtil.getRxClientDTO(null), dongDongKefuMsgDTO);
        return reslut;
    }

    @Override
    public Boolean sendUrgeDocRxMessage(Long diagId, String userPin) {
        logger.info("MessageServiceImpl#sendUrgeDocRxMessage -> 入参 diagId={}, userPin={}", diagId, userPin);
        if (Objects.isNull(diagId) || StringUtil.isBlank(userPin)) {
            logger.info("MessageServiceImpl#sendUrgeDocRxMessage -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String redisLockKey = genRedisKey(RedisConstant.SEND_URGE_DOC_RX_MESSAGE_LOCK_KEY, userPin);
        String requestId = UUID.randomUUID().toString();
        boolean islock = false;
        try {
            islock = redisLock.tryLock(redisLockKey, requestId, 10, TimeUnit.SECONDS);
            if (!islock) {
                return true;
            }
            // 查询问诊单信息
            com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, diagId);
            if (Objects.isNull(diagInfoDTO)) {
                logger.info("ReceiveMqServiceImpl#sendMessageToDoctor -> 问诊单信息查询失败");
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            // 问诊单上医生信息为空，代表未接诊或已转诊
            String doctorPin = StringUtil.isNotBlank(diagInfoDTO.getReceptionDoctorPin()) ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin();
            if (StringUtil.isBlank(doctorPin)) {
                throw new BusinessException(AppBusinessErrorCode.DIAG_DOC_PIN_IS_BLANK);
            }
            // 判断问诊单是否已开方
            QuerySaveRxParam querySaveRxParam = new QuerySaveRxParam();
            querySaveRxParam.setDiagId(diagInfoDTO.getPlatformDiagId());
            querySaveRxParam.setDoctorPin(doctorPin);
            Boolean isOpenRx = rxCenterDoctorExportServiceRpc.querySaveRxInfoByDiagId(querySaveRxParam);
            if (Objects.equals(Boolean.TRUE, isOpenRx)) {
                throw new BusinessException(AppBusinessErrorCode.DIAG_DOC_HAS_RX);
            }
            // 给患者发送消息
            sendMessageToPatient(diagId, userPin, diagInfoDTO);
            // 给医生发送消息
            sendMessageToDoctor(diagId, userPin, diagInfoDTO);
            return true;
        } catch (BusinessException b) {
            logger.error("MessageServiceImpl#sendUrgeDocRxMessage -> has business error", b);
            throw b;
        } catch (Throwable t) {
            logger.error("MessageServiceImpl#sendUrgeDocRxMessage -> has error", t);
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        } finally {
            if (islock) {
                redisLock.unLock(redisLockKey, requestId);
            }
        }
    }

    @Override
    public MessageSendResultData checkTransferMsg(SendMessageData sendMessageData) {
        sendMessageData.setElSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElSwitch", false));
        sendMessageData.setElCheckSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElCheckSwitch", false));
        logger.info("MessageServiceImpl#checkTransferMsg -> messageFrameUtil.buildMsgBodyByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
        MessageSendResultData messageSendResultData = messageFrameUtil.buildMsgBodyByBusinessIdAndMsgId(sendMessageData);
        logger.info("MessageServiceImpl#checkTransferMsg -> messageFrameUtil.buildMsgBodyByEvent 返回 messageSendResultData={}", JsonUtil.toJSONString(messageSendResultData));
        return messageSendResultData;
    }

    private void sendMessageToPatient(Long diagId, String userPin, com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO) {
        Map<String, Object> param = new HashMap<>();
        param.put("diagId", diagId);
        param.put("userPin", userPin);
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("button");
        sendMessageData.setEventType("urgeDocRxMessage");
        sendMessageData.setParam(param);
        logger.info("ReceiveMqServiceImpl#sendMessageToPatient -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
        Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
        logger.info("ReceiveMqServiceImpl#sendMessageToPatient -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
    }

    private void sendMessageToDoctor(Long diagId, String userPin, com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO) {
        UserOperateMarkDTO userOperateMarkDTO = UserOperateMarkDTOBuilder.builderUrgeDocRxQuery(diagId, userPin);
        logger.debug("MessageServiceImpl#sendMessageToDoctor -> isRead param={}", JsonUtil.toJSONString(userOperateMarkDTO));
        Boolean read = patientUserOperateMarkServiceRpc.isRead(userOperateMarkDTO);
        logger.debug("MessageServiceImpl#sendMessageToDoctor -> isRead result={}", read);
        if (read) {
            return;
        }
        // 补充问诊单信息中sid（医生端需要）
        JSONObject innerBusinessDataJson = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData());
        String sid = StringUtil.isNotBlank(innerBusinessDataJson.getString("sid")) ? innerBusinessDataJson.getString("sid") : innerBusinessDataJson.getString("gid");
        String gid = innerBusinessDataJson.getString("gid");
        diagInfoDTO.setSid(sid);
        diagInfoDTO.setGid(gid);
        // 发送
        TemplateMessageParam templateMessageParam_301 = new TemplateMessageParam();
        templateMessageParam_301.setMsgCode("32000301");
        templateMessageParam_301.setBusinessKey(diagInfoDTO.getPlatformDiagId() + "_32000301");
        templateMessageParam_301.setToUserPin(StringUtil.isNotBlank(diagInfoDTO.getReceptionDoctorPin()) ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin());
        templateMessageParam_301.setDynamicData(diagInfoToMap(diagInfoDTO));
        Boolean pushResult = doctorCommonMessageExportRpc.sendTemplateMessage(templateMessageParam_301);
        if (!Objects.equals(Boolean.TRUE, pushResult)) {
            logger.info("ReceiveMqServiceImpl#sendMessageToDoctor -> 调用医生端发送消息32000301接口失败");
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        TemplateMessageParam templateMessageParam_302 = new TemplateMessageParam();
        templateMessageParam_302.setMsgCode("32000302");
        templateMessageParam_302.setBusinessKey(diagInfoDTO.getPlatformDiagId() + "_32000302");
        templateMessageParam_302.setToUserPin(StringUtil.isNotBlank(diagInfoDTO.getReceptionDoctorPin()) ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin());
        Map<String, Object> map = new HashMap<>();
        map.put("diagInfo", diagInfoDTO);
        templateMessageParam_302.setDynamicData(map);
        Boolean sysResult = doctorCommonMessageExportRpc.sendTemplateMessage(templateMessageParam_302);
        if (!Objects.equals(Boolean.TRUE, sysResult)) {
            logger.info("ReceiveMqServiceImpl#sendMessageToDoctor -> 调用医生端发送消息32000302接口失败");
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    private AdviceSkuDTO buildQueryAdviceSkuDTO(KefuDongDongMsgParam param) {
        AdviceSkuDTO skuParamDTO = new AdviceSkuDTO();
        skuParamDTO.setSkuId(param.getSkuId());
        skuParamDTO.setTenantId("JD8888");
        // 渠道4代表咚咚客服自动转接
        skuParamDTO.setChannel(4);
        return skuParamDTO;
    }

    private Integer mappingRealCardType(KefuDongDongMsgParam param) {
        // 找到cardType=4的数据，cardType=4代表咚咚客服转接卡片
        Integer realCardType = null;
        if (CardTypeEnum.DONGDONG_KEFU_TRANSFER_PLUGIN.getType().equals(param.getCardType())){
            realCardType =CardTypeEnum.DONGDONG_KEFU_TRANSFER_CARD.getType();
        }else if (CardTypeEnum.DONGDONG_KEFU_TRANSFER_DOCTOR_PLUGIN.getType().equals(param.getCardType())){
            realCardType =CardTypeEnum.DONGDONG_KEFU_TRANSFER_DOCTOR_CARD.getType();
        }else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        return realCardType;
    }

    private List<UserMessageStorageDTO> getUserMessageStorage(List<CollectMsgDTO> collectMsgDTOList, NethpDiagEventParam nethpDiagEventParam) {
        List<UserMessageStorageDTO> listUserMessage = null;
        try {
            UserMessageStorageDTO userMessageStorageDTO = new UserMessageStorageDTO();
            userMessageStorageDTO.setDiagId(nethpDiagEventParam.getDiagId());
            listUserMessage = userMessageStorage.getListUserMessage(userMessageStorageDTO);
            logger.info("MessageServiceImpl#getUserMessageStorage -> listUserMessage={}", JsonUtil.toJSONString(listUserMessage));
            if (!CollectionUtils.isEmpty(listUserMessage)) {
                List<String> msgInfoList = new ArrayList<>();
                for (UserMessageStorageDTO item : listUserMessage) {
                    // build暂存消息
                    Map<String, Object> param = new HashMap<>();
                    param.put("diagEventParam", nethpDiagEventParam);
                    param.put("diagId", nethpDiagEventParam.getDiagId());
                    param.put("userPin", nethpDiagEventParam.getUserPin());
                    param.put("mesValue", item.getMesValue());
                    param.put("mesType", item.getMesType());
                    param.put("id", item.getId());
                    SendMessageData sendMessageData = new SendMessageData();
                    sendMessageData.setEvent("diag");
                    sendMessageData.setEventType("DIAG_REPLY_MESSAGE_STORAGE_BUILD");
                    sendMessageData.setParam(param);
                    logger.info("MessageServiceImpl#getUserMessageStorage -> messageFrameUtil.buildMsgBodyByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                    BuildMsgResult buildMsgResult = messageFrameUtil.buildMsgBodyByEvent(sendMessageData);
                    logger.info("MessageServiceImpl#getUserMessageStorage -> messageFrameUtil.buildMsgBodyByEvent 返回 buildMsgResult={}", JsonUtil.toJSONString(buildMsgResult));
                    if (buildMsgResult != null && !CollectionUtils.isEmpty(buildMsgResult.getSuccessList())) {
                        msgInfoList.addAll(buildMsgResult.getSuccessList());
                    }
                }
                // 将build结果增加到result中
                CollectMsgDTO collectMsgDTO = new CollectMsgDTO();
                collectMsgDTO.setTagId("67b43846-44ea-5a70-8501-91dd9e098cc3");
                collectMsgDTO.setMsgInfo(msgInfoList);
                collectMsgDTOList.add(collectMsgDTO);
            } else {
                logger.info("MessageServiceImpl#getUserMessageStorage data is null diagId={}", nethpDiagEventParam.getDiagId());
            }
        } catch (Throwable t) {
            logger.error("MessageServiceImpl#getUserMessageStorage -> has error", t);
        }
        return listUserMessage;
    }

    private void getCollectMsg(List<CollectMsgDTO> collectMsgDTOList, NethpDaigEventTypeEnum nethpDaigEventTypeEnum, NethpDiagEventParam nethpDiagEventParam) {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("diagEventParam", nethpDiagEventParam);
            param.put("diagId", nethpDiagEventParam.getDiagId());
            param.put("userPin", nethpDiagEventParam.getUserPin());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("diag");
            sendMessageData.setEventType(diagEventConversionUtil.diagEventConversion(nethpDaigEventTypeEnum, nethpDiagEventParam) + "_BUILD");
            sendMessageData.setParam(param);
            sendMessageData.setElSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElSwitch", false));
            sendMessageData.setElCheckSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElCheckSwitch", false));
            logger.info("MessageServiceImpl#getCollectMsg -> messageFrameUtil.buildMsgBodyByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            BuildMsgResult buildMsgResult = messageFrameUtil.buildMsgBodyByEvent(sendMessageData);
            logger.info("MessageServiceImpl#getCollectMsg -> messageFrameUtil.buildMsgBodyByEvent 返回 buildMsgResult={}", JsonUtil.toJSONString(buildMsgResult));
            // 将build结果增加到result中
            if (buildMsgResult != null && !CollectionUtils.isEmpty(buildMsgResult.getSuccessList())) {
                for (String msg : buildMsgResult.getSuccessList()) {
                    // 解析消息体中的的tagId
                    String tagId = null;
                    JSONObject msgJson = JsonUtil.parseObject(msg);
                    if (msgJson != null) {
                        tagId = msgJson.getString("tagId");
                    }
                    if (StringUtil.isBlank(tagId)) {
                        logger.info("MessageServiceImpl#getCollectMsg -> 收集消息中没有tagId，已忽略该消息发送 msg={}", msg);
                        Profiler.businessAlarm(UmpKeyConstant.COLLECT_MSG_HAS_NO_TAG_ID, (new Date()).getTime(), String.format("收集消息中没有tagId，已忽略该消息发送，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                        continue;
                    }
                    List<String> msgInfo = new ArrayList<>(1);
                    msgInfo.add(msg);
                    CollectMsgDTO collectMsgDTO = new CollectMsgDTO();
                    collectMsgDTO.setTagId(tagId);
                    collectMsgDTO.setMsgInfo(msgInfo);
                    collectMsgDTOList.add(collectMsgDTO);
                }
            }
        } catch (Throwable t) {
            logger.error("MessageServiceImpl#getCollectMsg -> has error", t);
        }
    }

    private String genRedisKey(String fix, Object... params) {
        return String.format(fix, params);
    }

    private String generateBusinessId(String pin) {
        String businessId = pin + DateUtil.getDate("HHmmss");
        return businessId.length() > 15 ? businessId.substring(0, 15) : businessId;
    }

    private Map<String, Object> diagInfoToMap(com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO) {
        if (Objects.isNull(diagInfoDTO)) {
            return null;
        }
        Map<String, Object> result = new HashMap<>();
        com.jd.common.util.bean.BeanUtils.getInstance().beanToMap(result, diagInfoDTO, "");
        return result;
    }

}