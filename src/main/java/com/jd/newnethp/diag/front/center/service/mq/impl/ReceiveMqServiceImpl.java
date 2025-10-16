package com.jd.newnethp.diag.front.center.service.mq.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.health.management.platform.employee.export.dto.UserServiceInfoDTO;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.SelectSubsequentVisitDataParam;
import com.jd.newnethp.diag.front.center.export.message.dto.*;
import com.jd.newnethp.diag.front.center.export.mq.dto.ReplyDiagSessionDTO;
import com.jd.newnethp.diag.front.center.service.diag.NethpDiagInfoService;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.message.MessageService;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongMessageEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.OpLogStatusEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DiagEventConversionUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MedicineOpLogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.front.center.service.mq.CouponByActivityService;
import com.jd.newnethp.diag.front.center.service.mq.ReceiveMqService;
import com.jd.newnethp.diag.front.center.service.mq.dto.FulfilFinishRuleConfig;
import com.jd.newnethp.diag.front.center.service.order.cache.CacheContext;
import com.jd.newnethp.diag.front.center.service.order.cache.CacheTypeEnum;
import com.jd.newnethp.diag.front.center.service.order.cache.DiagOrderCacheManager;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallHandler;
import com.jd.newnethp.diag.front.center.service.patient.healthmanagement.OrderFulfilApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.limiting.TokenLimitingManager;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.rights.param.CouponByActivityDTO;
import com.jd.newnethp.diag.front.center.service.rpc.immeeting.ImMeetingServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.SessionMemberTenantExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientAuthorizeInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoCommandExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserMessageStorage;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import com.jd.newnethp.diag.front.center.service.wechatmsg.MiniProgramMsgService;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagUpdateStatusExportService;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jd.newnethp.diag.review.center.export.dto.NethpDiagEvent;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserMessageStorageDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalCheckDiseaseDTO;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalEvent;
import com.jd.newnethp.diag.review.center.export.enums.FollowUpPackageSendTypeEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.BusinessSceneEnum;
import com.jd.newnethp.trade.center.export.core.enums.NethpDaigEventTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.DiagnoseEndParam;
import com.jd.newnethp.vega.core.VegaEngine;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import com.jd.pop.patient.client.domain.authorize.PatientAuthorizeInfoClientDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoClientParam;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.hopen.im.sdk.vo.ImInMeetingVO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.trade.person.biz.sdk.dto.im.UserInfo;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Duration;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.jd.newnethp.diag.front.center.common.constants.FrontConstant.BUY_DRUG_RECOMMEND_DOCTOR_SCENE;

/**
 * MQ项目所需接口服务
 *
 * @author yinqikuo
 * @date 2021-01-18 11:26
 */
@Service
public class ReceiveMqServiceImpl implements ReceiveMqService {

    private final Logger logger = LogUtil.getLogger(getClass());
    /**
     * 夜间速诊超时未接诊自动取消退款cancelReasonCode
     */
    private final static Integer NIGHT_FAST_DIAG_TIME_OUT_CANCEL_REASON_CODE = 54;
    @Value("${spring.profiles.active}")
    private String env;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Autowired
    private MessageService messageService;
    @Autowired
    private DiagOrderCacheManager diagOrderCacheManager;
    @Resource
    private NethpDiagUpdateStatusExportService nethpDiagUpdateStatusExportService;
    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Autowired
    private MiniProgramMsgService miniProgramMsgService;
    @Autowired
    private OrderFulfilApiServiceRpc orderFulfilApiServiceRpc;
    @Resource
    private UserMessageStorage userMessageStorage;
    @Resource
    private TenantCommon tenantCommon;
    @Autowired
    private MedicineOpLogUtil medicineOpLogUtil;
    @Autowired
    private DiagEventConversionUtil diagEventConversionUtil;
    @Autowired
    private PatientHallHandler patientHallHandler;
    @Autowired
    private CouponByActivityService couponByActivityService;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private TokenLimitingManager tokenLimitingManager;
    @Autowired
    PatientDiagRecordInfoCommandExportServiceRpc patientDiagRecordInfoCommandExportServiceRpc;
    @Resource
    private PatientAuthorizeInfoQueryExportServiceRpc patientAuthorizeInfoQueryExportServiceRpc;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Resource
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;
    @Autowired
    private PatientDiagRecordInfoQueryExportServiceRpc patientDiagRecordInfoQueryExportServiceRpc;
    @Autowired
    private AutoUmpUtil autoUmpUtil;
    @Autowired
    private ImMeetingServiceRpc imMeetingServiceRpc;
    @Autowired
    private RightsPackageExportRpc rightsPackageExportRpc;
    @Autowired
    private VegaEngine vegaEngine;
    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;
    @Autowired
    private SessionMemberTenantExportRpc sessionMemberTenantExportRpc;
    @Autowired
    private NethpDiagInfoService nethpDiagInfoService;

    @Override
    public Boolean nethpDiagStatusChangeEvent(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl-->nethpDiagStatusChangeEvent,diagId={},nethpDiagEventParam={}", nethpDiagEventParam.getDiagId(), JsonUtil.toJSONString(nethpDiagEventParam));
        NethpDaigEventTypeEnum nethpDaigEventTypeEnum = NethpDaigEventTypeEnum.fromType(nethpDiagEventParam.getEventType());
        logger.info("ReceiveMqServiceImpl-->nethpDiagStatusChangeEvent,nethpDaigEventTypeEnum={}", nethpDaigEventTypeEnum != null ? nethpDaigEventTypeEnum.getCode() : null);
        if (null == nethpDaigEventTypeEnum) {
            return true;
        }
        switch (nethpDaigEventTypeEnum) {
            case CREATE:
                //FIXME 建议改成监听者模式
                //this.removeToken(nethpDiagEventParam);
                //先医后药关联处方单
                beLinkedDrugRx(nethpDiagEventParam);
                //订单创建事件
                return diagCreate(nethpDiagEventParam);
            case PAY_FINISH:
                //兼容小鸟快眼检验单支付完成后接诊逻辑
                doctorReply(nethpDiagEventParam);
                //支付完成
                return payFinish(nethpDiagEventParam);
            case REPLY:
                //接诊
                // 先医后药场景下，用户暂存消息有医生端进行发送
                if (!duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.XYHY_BUSINESS_SCENE_LIST, nethpDiagEventParam.getBusinessScene() + "")) {
                    sendUserMessageStorage(nethpDaigEventTypeEnum,nethpDiagEventParam);
                }
                return replyEventProcess(nethpDiagEventParam);
            case CANCALED:
                //取消
                // 夜间速诊场景，判断为超时未接诊，发送优惠券
                try {
                    if (com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NIGHT_FAST_DIAG.getType().equals(nethpDiagEventParam.getBusinessScene())) {
                        DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(nethpDiagEventParam.getDiagId(), nethpDiagEventParam.getUserPin());
                        if (diagDetailDTO != null &&
                                diagDetailDTO.getDiagInfoDTO() != null &&
                                NIGHT_FAST_DIAG_TIME_OUT_CANCEL_REASON_CODE.equals(diagDetailDTO.getDiagInfoDTO().getCancelReasonCode())
                        ) {
                            CouponByActivityDTO couponByActivityDTO = new CouponByActivityDTO();
                            couponByActivityDTO.setUserPin(diagDetailDTO.getDiagInfoDTO().getUserPin());
                            couponByActivityDTO.setPlatformDiagId(diagDetailDTO.getDiagInfoDTO().getPlatformDiagId());
                            couponByActivityDTO.setActivityType(8);
                            couponByActivityDTO.setNeedPrevent(new Short("1"));
                            couponByActivityService.sendCouponByActivityType(couponByActivityDTO);
                        }
                    }
                } catch (Exception e) {
                    // 发送失败不影响主流程
                    logger.error("ReceiveMqServiceImpl-->nethpDiagStatusChangeEvent sendCouponByActivityType has error", e);
                }
                return cancelDiag(nethpDiagEventParam);
            case CANCALED_FAIL:
                //取消失败
                return cancelDiagFail(nethpDiagEventParam);
            case FINISH:
                markFinishDiag(nethpDiagEventParam);
                return diagFinish(nethpDiagEventParam);
            case UPDATE_PAY_REFUND:
                return payRefund(nethpDiagEventParam);
            case AFTER_SALE:
                return delAppointFollowUpPackage(nethpDiagEventParam);
            default:
                return true;
        }
    }

    /**
     * 已完成订单标记
     * @param nethpDiagEventParam
     */
    private void markFinishDiag(NethpDiagEventParam nethpDiagEventParam) {
        DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(nethpDiagEventParam.getDiagId(), nethpDiagEventParam.getUserPin());
        markRequstionnaier(nethpDiagEventParam,diagDetailDTO.getDiagInfoDTO());
    }

    /**
     * 订单创建事件处理
     */
    private Boolean diagCreate(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->diagCreate, entry");
        if (nethpDiagEventParam == null) {
            return true;
        }
        patientHallHandler.cacheUserOrderScore(nethpDiagEventParam);
        if (BUY_DRUG_RECOMMEND_DOCTOR_SCENE.equals(nethpDiagEventParam.getBusinessScene())) {
            CacheContext<Long> cacheContext = new <Long>CacheContext();
            cacheContext.setCacheTypeEnum(CacheTypeEnum.UnFinishedOrder);
            cacheContext.setUserPin(nethpDiagEventParam.getUserPin());
            cacheContext.setOrderData(nethpDiagEventParam.getDiagId());
            diagOrderCacheManager.cacheOrderByBusinessScene(cacheContext, nethpDiagEventParam.getBusinessScene());
        }
        return true;
    }

    /**
     * 医生接诊
     */
    private void doctorReply(NethpDiagEventParam nethpDiagEventParam){
        logger.info("ReceiveMqServiceImpl->doctorReply:{}",BusinessSceneEnum.INSPECTION_DIRECTIVE.getType().equals(nethpDiagEventParam.getBusinessScene()));
        //需要自动接诊的场景值
        String bussinessSence = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AUTO_REPLY_BUSSINESS_SENCE,"");
        if(StringUtil.hasBlank(bussinessSence)){
            return;
        }
        logger.info("NethpDiagInfoServiceImpl-->buildEnterDiagDetailDTO-->bussinessSence:{}", bussinessSence);
        JSONObject jsonObject = JsonUtil.parseObject(bussinessSence);
        String bussinessSenceDucc=jsonObject.getString(nethpDiagEventParam.getBusinessScene()+"");
        if(!StringUtil.hasBlank(bussinessSenceDucc)){
            Result<Boolean> booleanResult = nethpDiagUpdateStatusExportService.doctorReply(nethpDiagEventParam.getDiagId(), nethpDiagEventParam.getDoctorPin());
            logger.info("ReceiveMqServiceImpl->doctorReply, booleanResult:{}",JsonUtil.toJSONString(booleanResult));
        }
    }

    /**
     * 支付完成事件处理
     */
    private Boolean payFinish(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->payFinish, entry");
        return true;
    }

    /**
     * 问诊单状态变更-发送用户暂存消息
     */
    private void sendUserMessageStorage(NethpDaigEventTypeEnum nethpDaigEventTypeEnum, NethpDiagEventParam nethpDiagEventParam) {
        try {
            logger.info("ReceiveMqServiceImpl#sendUserMessageStorage -> 准备发送消息, diagId={}, diagEvent={}", nethpDiagEventParam.getDiagId(), nethpDaigEventTypeEnum.getCode());
            UserMessageStorageDTO userMessageStorageDTO = new UserMessageStorageDTO();
            userMessageStorageDTO.setDiagId(nethpDiagEventParam.getDiagId());
            List<UserMessageStorageDTO> listUserMessage = userMessageStorage.getListUserMessage(userMessageStorageDTO);
            logger.info("ReceiveMqServiceImpl#sendUserMessageStorage ->listUserMessage={}", JsonUtil.toJSONString(listUserMessage));
            if (CollectionUtil.isNotEmpty(listUserMessage)) {
                for (UserMessageStorageDTO userMessageStorage1 : listUserMessage) {
                    Map<String, Object> param = new HashMap<>();
                    param.put("diagEventParam", nethpDiagEventParam);
                    param.put("diagId", nethpDiagEventParam.getDiagId());
                    param.put("userPin", nethpDiagEventParam.getUserPin());
                    param.put("mesValue", userMessageStorage1.getMesValue());
                    param.put("mesType", userMessageStorage1.getMesType());
                    param.put("id", userMessageStorage1.getId());
                    SendMessageData sendMessageData = new SendMessageData();
                    sendMessageData.setEvent("diag");
                    sendMessageData.setEventType("DIAG_REPLY_MESSAGE_STORAGE");
                    sendMessageData.setParam(param);
                    boolean result = true;
                    try {
                        logger.info("ReceiveMqServiceImpl#sendUserMessageStorage -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                        Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
                        logger.info("ReceiveMqServiceImpl#sendUserMessageStorage -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
                    } catch (Exception e) {
                        logger.error("ReceiveMqServiceImpl#sendUserMessageStorage -> sendMessageByEvent has error", e);
                        result = false;
                    }
                    if (result) {
                        userMessageStorageDTO.setId(userMessageStorage1.getId());
                        userMessageStorage.updateUserMessage(userMessageStorageDTO);
                    } else {
                        logger.error("ReceiveMqServiceImpl#sendUserMessageStorage -> 消息发送失败, sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                    }
                }
            } else {
                logger.info("ReceiveMqServiceImpl#sendUserMessageStorage data is null diagId={}", nethpDiagEventParam.getDiagId());
            }
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl#sendUserMessageStorage -> 消息发送失败, nethpDiagEventParam={}", JsonUtil.toJSONString(nethpDiagEventParam), t);
        }
    }

    /**
     * 接诊事件处理
     */
    private Boolean replyEventProcess(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->replyEventProcess, entry");
        if (nethpDiagEventParam == null) {
            return true;
        }
        if (BUY_DRUG_RECOMMEND_DOCTOR_SCENE.equals(nethpDiagEventParam.getBusinessScene())) {
            return messageService.sendDoctorDongDongDefaultMsg(nethpDiagEventParam);
        }
        return true;
    }

    /**
     * 订单取消事件处理
     */
    private Boolean cancelDiag(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->cancelDiag, entry");
        if (nethpDiagEventParam == null) {
            return true;
        }
        DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(nethpDiagEventParam.getDiagId(), nethpDiagEventParam.getUserPin());
        if (diagDetailDTO == null) {
            return true;
        }
        if (diagDetailDTO.getDiagInfoDTO() != null){
            //支付后 后取消的订单，需要标记，并推nps
            DiagInfoDTO diagInfoDTO = diagDetailDTO.getDiagInfoDTO();
            boolean isWaitPay = PayStatusEnum.WAIT_PAY.getPayStatus().equals(diagInfoDTO.getPayStatus());
            if (!isWaitPay){
                markRequstionnaier(nethpDiagEventParam,diagInfoDTO);
            }
        }


        if (BUY_DRUG_RECOMMEND_DOCTOR_SCENE.equals(nethpDiagEventParam.getBusinessScene())) {
            diagOrderCacheManager.removeCacheOrderByBusinessScene(CacheTypeEnum.UnFinishedOrder, nethpDiagEventParam.getUserPin(), nethpDiagEventParam.getBusinessScene());
        }
        patientHallHandler.handlerOrderCancel(nethpDiagEventParam);
        return true;
    }

    /**
     * 取消失败件处理
     */
    private Boolean cancelDiagFail(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->cancelDiagFail, entry");
        if (nethpDiagEventParam == null) {
            return true;
        }
        if (BUY_DRUG_RECOMMEND_DOCTOR_SCENE.equals(nethpDiagEventParam.getBusinessScene())) {
            diagOrderCacheManager.removeCacheOrderByBusinessScene(CacheTypeEnum.UnFinishedOrder, nethpDiagEventParam.getUserPin(), nethpDiagEventParam.getBusinessScene());
        }
        return true;
    }

    /**
     * 订单完成事件处理
     */
    private Boolean diagFinish(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->diagFinish, entry");
        if (nethpDiagEventParam == null) {
            return true;
        }
        if (BUY_DRUG_RECOMMEND_DOCTOR_SCENE.equals(nethpDiagEventParam.getBusinessScene())) {
            diagOrderCacheManager.removeCacheOrderByBusinessScene(CacheTypeEnum.UnFinishedOrder, nethpDiagEventParam.getUserPin(), nethpDiagEventParam.getBusinessScene());
        }
        patientHallHandler.handlerOrderFinish(nethpDiagEventParam);
        return true;
    }

    /**
     * 校验订单是否是外部订单
     * @param diagInfoDTO
     * @return true：外部订单  false：不是
     */
    private Boolean judgeOutOrder(DiagInfoDTO diagInfoDTO){
        if (diagInfoDTO != null){
            String innerBusinessDataStr = diagInfoDTO.getInnerBusinessData();
            // 是否为外部订单
            if (StringUtil.isNotBlank(innerBusinessDataStr)) {
                JSONObject innerBusinessData = JsonUtil.parseObject(innerBusinessDataStr);
                if (Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getInteger("sceneModel"))) {
                    logger.info("ReceiveMqServiceImpl#judgeOutOrder -> 是站外订单");
                    return true;
                }
            }
        }
        return false;
    }

    private  boolean checkIsBlackItem(Long value,String type){
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_MARK_BLACKLIST);
        if (StringUtil.isEmpty(stringConfig)){
            return true;
        }
        JSONObject jsonObject = JsonUtil.parseObject(stringConfig);
        if (jsonObject.containsKey(type)) {
            String config = jsonObject.getString(type);
            String[] uccValues = config.split(",");
            boolean result = ArrayUtils.contains(uccValues, value.toString());
            logger.info("ReceiveMqServiceImpl->checkIsBlackItem,config={},result={},type={},value={}",config,result,type,value);
            return result;
        }
        return false;
    }

    private void markRequstionnaier(NethpDiagEventParam nethpDiagEventParam,DiagInfoDTO diagInfoDTO){
        logger.info("ReceiveMqServiceImpl->markRequstionnaier userPin={},diagId={},diagType={}",nethpDiagEventParam.getUserPin(),nethpDiagEventParam.getDiagId(),nethpDiagEventParam.getDiagType());
        if (nethpDiagEventParam == null || !Objects.equals(diagInfoDTO.getTenantType(),FrontConstant.JD_TENANT_TYPE)) {
            logger.info("ReceiveMqServiceImpl->markRequstionnaier not appoint tenantType不是JD8888(互医) return");
            return;
        }
        Long diagType = nethpDiagEventParam.getDiagType();
        //true代表：开启使用黑名单方式校验问诊类型，
        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_MARK_DIAG_TYPE_SWITCH,false)){
            //如果问诊单在黑名单中，则不处理
            if(checkIsBlackItem(diagType,"diagType")){
                logger.info("ReceiveMqServiceImpl->markRequstionnaier not appoint diagType(blackList) return");
                return;
            }
            if(Objects.nonNull(nethpDiagEventParam.getBusinessScene())
                    && checkIsBlackItem(Long.valueOf(nethpDiagEventParam.getBusinessScene()),"businessScene")){
                logger.info("ReceiveMqServiceImpl->markRequstionnaier not appoint businessScene(blackList) return");
                return;
            }
            //站外订单屏蔽
            if (judgeOutOrder(diagInfoDTO)){
                logger.info("ReceiveMqServiceImpl->markRequstionnaier not appoint diagType（outOrder） return");
                return;
            }
        }else {
            if(!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_MARK_DIAG_TYPE,String.valueOf(diagType))){
                logger.info("ReceiveMqServiceImpl->markRequstionnaier not appoint diagType return");
                return;
            }
        }
        // 取DUCC配置
        String userQuestionnaire = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_QUESTIONNAIRE_V2,"");
        if(StringUtil.isBlank(userQuestionnaire)){
            logger.info("ReceiveMqServiceImpl->markRequstionnaier-->questionnaire ducc conf is null userPin={}",nethpDiagEventParam.getUserPin());
            return;
        }

        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(nethpDiagEventParam.getUserPin());
        //26 nps标记用户下的问诊单  如果查不到，说明用户还没下过对应的问诊单，不弹窗
        userOperateMarkDTO.setOperateType(26L);
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        UserOperateMarkDTO userOperateMarkDTOReturn = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
        if(userOperateMarkDTOReturn != null){
            QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);
            Integer cycleLength = questionnaireDTO.getCycleLength();

            //判断是否测试用户
            List<String> testPinList = questionnaireDTO.getTestPinList();
            if(CollectionUtil.isNotEmpty(testPinList) && testPinList.contains(nethpDiagEventParam.getUserPin())){
                cycleLength = questionnaireDTO.getCycleLengthTest();
            }

            Date startDate = TimeUtil.addMinute(userOperateMarkDTOReturn.getModified(),cycleLength);
            Boolean isBefore = TimeUtil.isBefore(new Date(),startDate);
            if(isBefore){
                logger.info("ReceiveMqServiceImpl->markRequstionnaier inCycle return");
                return;
            }
        }

        userOperateMarkDTO.setDiagId(nethpDiagEventParam.getDiagId());
        userOperateMarkExportRpc.markRead(userOperateMarkDTO);
    }

    /**
     * 退款事件处理
     */
    private Boolean payRefund(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->payRefund, entry");
        return true;
    }

    @Override
    public Boolean nethpDiagStatusChangeEventForMsg(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl-->nethpDiagStatusChangeEventForMsg,diagId={},nethpDiagEventParam={}", nethpDiagEventParam.getDiagId(), JsonUtil.toJSONString(nethpDiagEventParam));
        NethpDaigEventTypeEnum nethpDaigEventTypeEnum = NethpDaigEventTypeEnum.fromType(nethpDiagEventParam.getEventType());
        logger.info("ReceiveMqServiceImpl-->nethpDiagStatusChangeEventForMsg,nethpDaigEventTypeEnum={}", nethpDaigEventTypeEnum != null ? nethpDaigEventTypeEnum.getCode() : null);
        if (null == nethpDaigEventTypeEnum) {
            logger.error("ReceiveMqServiceImpl-->nethpDiagStatusChangeEventForMsg,nethpDaigEventTypeEnum is null");
            return true;
        }
        // 记录消息归档初始化日志
        medicineOpLogUtil.addLog(nethpDiagEventParam.getDiagId() + "", "diag", nethpDaigEventTypeEnum.getCode(), OpLogStatusEnum.INIT, nethpDiagEventParam);
        // 公私域打通消息单独处理
        Boolean isPublicPrivateBusinessScene = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PUBLIC_PRIVATE_BUSINESS_SCENE, nethpDiagEventParam.getBusinessScene() + "");
        if (tenantCommon.enablePublicPrivateTenant() && isPublicPrivateBusinessScene) {
            return sendMsgByDiagStatusForPublicPrivateForMsg(nethpDaigEventTypeEnum, nethpDiagEventParam);
        } else {
            return sendMsgByDiagStatusForMsg(nethpDaigEventTypeEnum, nethpDiagEventParam);
        }
    }

    /**
     * 问诊单状态变更-用户消息触达
     */
    private boolean sendMsgByDiagStatusForMsg(NethpDaigEventTypeEnum nethpDaigEventTypeEnum, NethpDiagEventParam nethpDiagEventParam) {
        boolean result = true;
        try {
            logger.info("ReceiveMqServiceImpl#sendMsgByDiagStatusForMsg -> 准备发送消息, diagId={}, diagEvent={}", nethpDiagEventParam.getDiagId(), nethpDaigEventTypeEnum.getCode());
            Map<String, Object> param = new HashMap<>();
            param.put(MessageConstants.MSG_PARAM_DIAG_EVENT, nethpDiagEventParam);
            param.put("diagId", nethpDiagEventParam.getDiagId());
            param.put("userPin", nethpDiagEventParam.getUserPin());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("diag");
            sendMessageData.setEventType(diagEventConversionUtil.diagEventConversion(nethpDaigEventTypeEnum, nethpDiagEventParam));
            sendMessageData.setParam(param);
            logger.info("ReceiveMqServiceImpl#sendMsgByDiagStatusForMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#sendMsgByDiagStatusForMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl#sendMsgByDiagStatusForMsg -> 消息发送失败, nethpDiagEventParam={}", JsonUtil.toJSONString(nethpDiagEventParam), t);
            result = false;
        }
        return result;
    }

    /**
     * 问诊单状态变更-用户消息触达 公私域打通
     */
    private boolean sendMsgByDiagStatusForPublicPrivateForMsg(NethpDaigEventTypeEnum nethpDaigEventTypeEnum, NethpDiagEventParam nethpDiagEventParam) {
        boolean result = true;
        try {
            logger.info("ReceiveMqServiceImpl#sendMsgByDiagStatusForPublicPrivateForMsg -> 准备发送消息, diagId={}, diagEvent={}", nethpDiagEventParam.getDiagId(), nethpDaigEventTypeEnum.getCode());
            Map<String, Object> param = new HashMap<>();
            param.put("diagEventParam", nethpDiagEventParam);
            param.put("diagId", nethpDiagEventParam.getDiagId());
            param.put("userPin", nethpDiagEventParam.getUserPin());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("publicPrivate");
            sendMessageData.setEventType(nethpDaigEventTypeEnum.getCode());
            sendMessageData.setParam(param);
            logger.info("ReceiveMqServiceImpl#sendMsgByDiagStatusForPublicPrivateForMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#sendMsgByDiagStatusForPublicPrivateForMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl#sendMsgByDiagStatusForPublicPrivateForMsg -> 消息发送失败, nethpDiagEventParam={}", JsonUtil.toJSONString(nethpDiagEventParam), t);
            result = false;
        }
        return result;
    }

    @Override
    public Boolean diagnoseEnd(DiagEndParam diagEndParam) {
        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        DiagnoseEndParam diagnoseEndParam = new DiagnoseEndParam();
        BeanUtils.copyProperties(diagEndParam,diagnoseEndParam);
        logger.info("ReceiveMqServiceImpl.diagnoseEnd diagnoseEndParam{}",JsonUtil.toJSONString(diagnoseEndParam));
        return orderServiceRpc.diagnoseEnd(nhpClientInfo,diagnoseEndParam);
    }

    @Override
    public Boolean miniProgramMsgProcessor(JSONObject jsonObject) {
        return miniProgramMsgService.miniProgramMsgProcessor(jsonObject);
    }

    @Override
    public Boolean fulfilFinishEventProcessor(JSONObject jsonObject) {
        logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> 入参 jsonObject={}", jsonObject.toJSONString());
        // 解析报文并校验关键参数
        Long packageId = jsonObject.getLong("packageId");
        Long equityPackageId = jsonObject.getLong("equityPackageId");
        String equityPackageName = jsonObject.getString("equityPackageName");
        Integer beneficialProvider = jsonObject.getInteger("beneficialProvider");
        String ownerPin = jsonObject.getString("ownerPin");
        Long skuId = jsonObject.getLong("skuId");
        Long orderId = jsonObject.getLong("orderId");
        // 健管：因为用户维度的有效期也是和配置维度的有效期保持一致，配置的权益包的有效期是绝对时间类型而不是相对时间类型，所以此处只能取orderStartTime的值
        Long effectiveDate = jsonObject.getDate("orderStartTime").getTime();
        Long expiryDate = jsonObject.getDate("expiryDate").getTime();
        if (packageId == null || StringUtil.isBlank(equityPackageName) || beneficialProvider == null || StringUtil.isBlank(ownerPin) || skuId == null || orderId == null || effectiveDate == null || expiryDate == null) {
            logger.error("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> 参数错误 jsonObject={}", jsonObject.toJSONString());
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 订单级别消息黑名单过滤，缓存若存在跟新缓存过期为15天，并返回成功
        if (jimRedisService.exsits(genRedisKey(RedisConstant.FULFILFINISH_MSG_ORDER_BLACK_LIST_KEY, orderId))) {
            logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> orderId={} is in messageOrderIdBlackList", orderId);
            addToMessageOrderBlackList(orderId);
            return true;
        }
        // sku日免打扰过滤，当未通过校验，返回成功（为方便测试，只在yfb配置上增加开关，生产使用default）
        if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.FULFILFINISH_MESSAGE_BOTHER_SWITCH, true)) {
            if (jimRedisService.exsits(genRedisKey(RedisConstant.FULFILFINISH_MSG_SKU_NO_BOTHER_KEY, skuId, ownerPin))) {
                logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> skuId={}, ownerPin={} is in skuNoBotherBlackList", skuId, ownerPin);
                return true;
            }
        }
        // sku级别消息黑名单过滤，缓存若存在跟新缓存过期为15天，并返回成功
        if (jimRedisService.exsits(genRedisKey(RedisConstant.FULFILFINISH_MSG_SKU_BLACK_LIST_KEY, skuId, orderId))) {
            logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> skuId={}, orderId={} is in messageMsgIdBlackList", skuId, orderId);
            addToMessageMsgIdBlackList(skuId, orderId);
            return true;
        }
        // 获取DUCC配置并校验关键参数
        FulfilFinishRuleConfig fulfilFinishRuleConfig;
        try {
            fulfilFinishRuleConfig = new FulfilFinishRuleConfig(JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.FULFILFINISH_MESSAGE_RULE_CONFIG)));
        } catch (Exception e) {
            logger.error("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> fulfilFinishRuleConfig 获取异常，请检查配置！");
            throw new BusinessException(AppBusinessErrorCode.FULFILFINISH_MESSAGE_RULE_CONFIG_ERROR);
        }
        // 业务场景值过滤（主站极速权益卡（原家庭服务卡权益）128、主站定向服务包（原通用业务类型）10），当未通过校验加入sku级别消息黑名单，缓存若存在跟新缓存过期为15天，并返回失败
        if (!fulfilFinishRuleConfig.beneficialProviderInWhiteList(beneficialProvider)) {
            logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> beneficialProvider={} is not in beneficialProviderWhiteList", beneficialProvider);
            addToMessageMsgIdBlackList(skuId, orderId);
            return true;
        }
        // DUCC-SKU黑名单过滤（有一次sku处于黑名单，就全屏蔽，不发送消息（黑名单sku见附件）），当未通过校验加入订单级别消息黑名单，缓存若存在跟新缓存过期为15天，并返回失败
        if (fulfilFinishRuleConfig.skuInBlackList(skuId)) {
            logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> skuId={} is in skuBlackList", skuId);
            addToMessageOrderBlackList(orderId);
            return true;
        }
        // 根据orderId&ownerPin获取问诊单，填充订单支付金额与订单支付时间字段
        BigDecimal orderSum = new BigDecimal("0.00");
        String payTime = null;
        DiagInfoDTO diagInfoDTO = orderServiceRpc.getNethpDiagInfoByOrderId(orderId, ownerPin);
        if (diagInfoDTO != null) {
            BigDecimal diagOrderSum = diagInfoDTO.getOrderSum();
            Date diagPayTime = diagInfoDTO.getPayTime();
            if (diagOrderSum != null) {
                orderSum = diagOrderSum;
            }
            if (diagPayTime != null) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                payTime = format.format(diagPayTime);
            }
        }
        // 根据DUCC配置，判断是否需要订单问诊单过滤（根据orderId未能查询出问诊单信息，就全屏蔽，不发送消息），当未通过校验加入orderId消息黑名单，缓存若存在跟新缓存过期为15天，并返回成功
        if (fulfilFinishRuleConfig.validDiagInfo()) {
            if (diagInfoDTO == null) {
                logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> orderId={}, ownerPin={} get diagInfo is null", orderId, ownerPin);
                addToMessageOrderBlackList(orderId);
                return true;
            }
        }
        // 当健管接口返回为空（理论上不应出现）返回失败，进入重试
        List<UserServiceInfoDTO> userServiceInfoDTOList;
        try {
            userServiceInfoDTOList = orderFulfilApiServiceRpc.queryServiceListByOrder(ownerPin, orderId);
        } catch (Exception e) {
            logger.error("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> userServiceInfoDTOList rpc 调用异常！");
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if (CollectionUtils.isEmpty(userServiceInfoDTOList)) {
            logger.error("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> 健管接口查询返回为空 ownerPin={}， orderId={}", ownerPin, orderId);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        // SKU级别权益属性过滤，逐个遍历所有SKU，每一个SKU有任意一个细项通过diagType校验，则视为通过校验
        // 当未通过校验加入sku级别消息黑名单，缓存若存在跟新缓存过期为15天；
        // 当通过校验continue;
//        boolean currentSkuResult = false;
//        for (UserServiceInfoDTO userServiceInfoDTO : userServiceInfoDTOList) {
//            if (!CollectionUtils.isEmpty(userServiceInfoDTO.getRightInfo())) {
//                List<Integer> diagTypeList = new ArrayList<>(userServiceInfoDTO.getRightInfo().size());
//                for (UserRightInfoDTO userRightInfoDTO : userServiceInfoDTO.getRightInfo()) {
//                    diagTypeList.add(userRightInfoDTO.getExtendDiagType());
//                }
//                if (fulfilFinishRuleConfig.diagTypeInWhiteList(diagTypeList)) {
//                    if (userServiceInfoDTO.getSkuNo().equals(skuId)) {
//                        currentSkuResult = true;
//                    }
//                } else {
//                    addToMessageMsgIdBlackList(userServiceInfoDTO.getSkuNo(), userServiceInfoDTO.getOrderId());
//                }
//            }
//        }
//        // 当所有SKU遍历完成后，判断此次MQ报文所属SKU是否通过校验，通过则进入后续逻辑，未通过返回成功；
//        if (!currentSkuResult) {
//            logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> skuId={}, orderId={}, ownerPin={} not pass diagType check", skuId, orderId, ownerPin);
//            return true;
//        }
        // 发送服务包履约成功即时消息 & 服务包履约xx天后、过期前xx天延时消息
        Map<String, Object> param = new HashMap<>();
        param.put("packageId", packageId);
        param.put("equityPackageId", equityPackageId);
        param.put("equityPackageName", equityPackageName);
        param.put("beneficialProvider", beneficialProvider);
        param.put("ownerPin", ownerPin);
        param.put("skuId", skuId);
        param.put("orderId", orderId);
        param.put("orderSum", orderSum);
        param.put("payTime", payTime);
        param.put("userPin", diagInfoDTO == null ? "" : diagInfoDTO.getUserPin());
        param.put("lastDays", expiryDate - System.currentTimeMillis() / 1000 / 60 / 60 / 24);
//        param.put("diagInfoDTO", diagInfoDTO);
//        param.put("userServiceInfoDTOList", userServiceInfoDTOList);
//        param.put("fulfilFinishRuleConfig", fulfilFinishRuleConfig);
        param.put("effectiveDate", effectiveDate);
        param.put("expiryDate", expiryDate);
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("hm_fulfil");
        sendMessageData.setEventType("fulfilFinish");
        sendMessageData.setParam(param);
        boolean result = true;
        try {
            // 记录消息归档初始化日志
            medicineOpLogUtil.addLog(orderId + "", "hm_fulfil", "fulfilFinish", OpLogStatusEnum.INIT, jsonObject);
            logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Exception e) {
            logger.error("ReceiveMqServiceImpl#fulfilFinishEventProcessor -> sendMessageByEvent has error", e);
            result = false;
        }
        if (result) {
            // 消息发送成功加入sku日免打扰黑名单
            addToSkuNoBotherBlackList(skuId, ownerPin);
        }
        return result;
    }

    @Override
    public Boolean rightStatusChangeEvent(String text) {
        logger.info("ReceiveMqServiceImpl#rightStatusChangeEvent -> text:{}", text);
        VegaEngineRequest vegaRequest = new VegaEngineRequest.Builder()
                .scriptId("SendRightsStatusChangeEventMsgFass")
                .addVariable("text", text)
                .addVariable("env", env)
                .build();
        return (Boolean) getVegaData(vegaRequest);
    }

    @Override
    public Boolean userServiceStatusChangeEvent(String text) {
        logger.info("ReceiveMqServiceImpl#userServiceStatusChangeEvent -> text:{}", text);
        VegaEngineRequest vegaRequest = new VegaEngineRequest.Builder()
                .scriptId("SendUserServiceStatusChangeEventMsgFass")
                .addVariable("text", text)
                .addVariable("env", env)
                .build();
        return (Boolean) getVegaData(vegaRequest);
    }

    public Object getVegaData(VegaEngineRequest vegaEngineRequest) {
        Object result = null;
        if (Objects.isNull(vegaEngineRequest)) {
            return result;
        }
        try {
            result = vegaEngine.evaluate(vegaEngineRequest);
            logger.info("ReceiveMqServiceImpl#getVegaData -> faasBeanName={}, result={}", vegaEngineRequest.getScriptId(), JsonUtil.toJSONString(result));
        } catch (Throwable t) {
            Profiler.businessAlarm(UmpCustomKeyConstant.FASS_EXECUTE_ERROR, "私人医生权益到账提醒消息fass执行异常,fassBean=" + vegaEngineRequest.getScriptId() + ",logId=" + MDC.get(SystemConstant.RX_LOGID));
            BusinessException businessException = getBusinessException(t);
            if (Objects.nonNull(businessException)) {
                logger.error("ReceiveMqServiceImpl#getVegaData -> has business error", t);
                throw businessException;
            }
            logger.error("ReceiveMqServiceImpl#getVegaData -> has unknown error", t);
            throw t;
        }
        return result;
    }

    private BusinessException getBusinessException(Throwable throwable) {
        if (Objects.isNull(throwable)) {
            return null;
        }
        if (throwable instanceof BusinessException) {
            return (BusinessException) throwable;
        } else {
            return getBusinessException(throwable.getCause());
        }
    }

    @Override
    public Boolean nethpReviewTopicForMsg(ReviewCallParam reviewCallParam) {
        logger.info("ReceiveMqServiceImpl-->nethpReviewTopicForMsg,diagId={},nethpDiagEventParam={}", reviewCallParam.getDiagId(), JsonUtil.toJSONString(reviewCallParam));
        if (null == reviewCallParam) {
            logger.error("ReceiveMqServiceImpl-->nethpReviewTopicForMsg,nethpDaigEventTypeEnum is null");
            return true;
        }
        // 记录消息归档初始化日志
        medicineOpLogUtil.addLog(String.valueOf(reviewCallParam.getDiagId()), MessageConstants.MSG_EVENT_REVIEW, MessageConstants.MSG_EVENT_TYPE_RE_DIAG_REMIND, OpLogStatusEnum.INIT, reviewCallParam);
        return sendMsgByReviewTopic(reviewCallParam);
    }

    private Boolean sendMsgByReviewTopic(ReviewCallParam reviewCallParam) {
        boolean result = true;
        try {
            Map<String, Object> param = new HashMap<>();
            param.put(MessageConstants.MSG_PARAM_REVIEW_CALL, reviewCallParam);
            //param.put(MessageConstants.MSG_PARAM_USER_PIN, reviewCallParam.getUserPin());
            param.put(MessageConstants.MSG_PARAM_DIAG_ID, reviewCallParam.getDiagId());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent(MessageConstants.MSG_EVENT_REVIEW);
            sendMessageData.setEventType(MessageConstants.MSG_EVENT_TYPE_RE_DIAG_REMIND);
            sendMessageData.setParam(param);
            logger.info("ReceiveMqServiceImpl#sendMsgByDiagStatusForMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#sendMsgByDiagStatusForMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl#sendMsgByDiagStatusForMsg -> 消息发送失败, reviewCallParam={}", JsonUtil.toJSONString(reviewCallParam), t);
            result = false;
        }
        return result;
    }

    /**
     * sku级别消息黑名单
     * 不存在则加入消息黑名单，设置15天过期
     * 存在则更新过期时间为15天
     */
    private void addToMessageMsgIdBlackList(Long skuId, Long orderId) {
        String key = genRedisKey(RedisConstant.FULFILFINISH_MSG_SKU_BLACK_LIST_KEY, skuId, orderId);
        if (jimRedisService.exsits(key)) {
            jimRedisService.expire(key, RedisConstant.FIFTEEN_DAYS_IN_SECOND);
        } else {
            if (!jimRedisService.exsits(key)) {
                jimRedisService.setEx(key, RedisConstant.COMMON_VALUE, RedisConstant.FIFTEEN_DAYS_IN_SECOND, TimeUnit.SECONDS);
            }
        }
    }

    /**
     * 订单级别消息黑名单
     * 不存在则加入消息黑名单，设置15天过期
     * 存在则更新过期时间为15天
     */
    private void addToMessageOrderBlackList(Long orderId) {
        String key = genRedisKey(RedisConstant.FULFILFINISH_MSG_ORDER_BLACK_LIST_KEY, orderId);
        if (jimRedisService.exsits(key)) {
            jimRedisService.expire(key, RedisConstant.FIFTEEN_DAYS_IN_SECOND);
        } else {
            if (!jimRedisService.exsits(key)) {
                jimRedisService.setEx(key, RedisConstant.COMMON_VALUE, RedisConstant.FIFTEEN_DAYS_IN_SECOND, TimeUnit.SECONDS);
            }
        }
    }

    /**
     * sku日免打扰黑名单
     * 加入免打扰黑名单
     */
    private void addToSkuNoBotherBlackList(Long skuId, String userPin) {
        String key = genRedisKey(RedisConstant.FULFILFINISH_MSG_SKU_NO_BOTHER_KEY, skuId, userPin);
        jimRedisService.setEx(key, RedisConstant.COMMON_VALUE, getLastTimeOfSecondForDay(), TimeUnit.SECONDS);
    }

    /**
     * 获取今日剩余时间分钟级
     */
    private Long getLastTimeOfSecondForDay() {
        return new Duration(new DateTime(), new DateTime().secondOfDay().withMaximumValue()).getStandardSeconds();
    }

    /**
     * 生成redisKey
     */
    private String genRedisKey(String fix, Object... params) {
        return String.format(fix, params);
    }


    /**
     * 删除token
     * @param nethpDiagEventParam
     */
    @Override
    public void removeToken(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->removeToken, nethpDiagEventParam:{}", JsonUtil.toJSONString(nethpDiagEventParam));
        if (nethpDiagEventParam == null || nethpDiagEventParam.getDiagType() == null) {
            return;
        }

        if("JD8888".equalsIgnoreCase(nethpDiagEventParam.getTenantType()) &&
                (long)DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId() == nethpDiagEventParam.getDiagType()){
            //红包只关心 10003的订单
            tokenLimitingManager.releaseToken();
        }
    }

    @Override
    public Boolean buttonSynOperate(JSONObject param) {
        logger.info("ReceiveMqServiceImpl->buttonSynOperate,param={}", JsonUtil.toJSONString(param));
        boolean result = true;
        try {
            String buttonId = param.get("businessId").toString();
            param.put("businessType", OfflineMedicalBusinessTypeEnum.PURCHASE_MEDICINE_DURING_DIAGNOSIS.getType());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent(MessageConstants.MSG_EVENT_BUTTON);
            sendMessageData.setEventType(MessageConstants.MSG_EVENT_TYPE_RE_DIAG_BUTTON + buttonId);
            sendMessageData.setParam(param);
            logger.info("ReceiveMqServiceImpl->buttonSynOperate,sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl->buttonSynOperate,sendResult={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl->buttonSynOperate,error", t);
            result = false;
        }
        logger.info("ReceiveMqServiceImpl->buttonSynOperate,result={}", result);
        return result;
    }

    @Override
    public Boolean offlineMedicalStatus(OfflineMedicalEvent offlineMedicalEvent) {
        logger.info("ReceiveMqServiceImpl->offlineMedicalStatus,param={}", JsonUtil.toJSONString(offlineMedicalEvent));
        boolean result = true;
        try {
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent(MessageConstants.MSG_EVENT_OFFLINE_MEDICAL_STATUS);
            sendMessageData.setEventType(MessageConstants.MSG_EVENT_TYPE_RE_OFFLINE_STSTUS + offlineMedicalEvent.getEventType());
            sendMessageData.setParam(JsonUtil.parseObject(JsonUtil.toJSONString(offlineMedicalEvent)));
            logger.info("ReceiveMqServiceImpl->offlineMedicalStatus,sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl->offlineMedicalStatus,sendResult={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl->offlineMedicalStatus,error", t);
            result = false;
        }
        logger.info("ReceiveMqServiceImpl->offlineMedicalStatus,result={}", result);
        return result;
    }

    @Override
    public Boolean officialAccountChangeToSubscription(ChatMessage chatMessage) {
        logger.info("ReceiveMqServiceImpl->officialAccountChangeToSubscription,chatMessage={}", JsonUtil.toJSONString(chatMessage));
        boolean result = true;
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("chatMessage", chatMessage);
            param.put("showMsgContent", getShowMsgContent(chatMessage));
            param.put("diagId", chatMessage.getBody().getChatinfo().getDiagId());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent(DongDongMessageEnum.OFFLINE.getEvent());
            sendMessageData.setEventType(DongDongMessageEnum.OFFLINE.getEventType());
            sendMessageData.setParam(param);
            logger.info("ReceiveMqServiceImpl->officialAccountChangeToSubscription,sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl->officialAccountChangeToSubscription,sendResult={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl->officialAccountChangeToSubscription,error", t);
            result = false;
        }
        logger.info("ReceiveMqServiceImpl->officialAccountChangeToSubscription,result={}", result);
        return result;
    }

    /**
     * 获取咚咚离线消息展示内容
     * 文本消息截取17字加...
     * 其他类型消息展示固定文案
     */
    public String getShowMsgContent(ChatMessage chatMessage) {
        String defaultStr = "此信息为语音图片类消息，点击查看";
        if (Objects.isNull(chatMessage)) {
            return defaultStr;
        }
        String type = chatMessage.getBody().getType();
        if (!Objects.equals("text", type)) {
            return defaultStr;
        }
        String content = chatMessage.getBody().getContent();
        if (Objects.nonNull(content) && content.length() > 20) {
            content = content.substring(0, 17) + "...";
        }
        return content;
    }

    @Override
    public boolean subsequentVisitDataStatus(SubsequentVisitDataStatusEvent event) {
        logger.info("ReceiveMqServiceImpl->subsequentVisitDataStatus, param={}", JsonUtil.toJSONString(event));
        try {
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent(MessageConstants.MSG_EVENT_SUBSEQUENT_VISIT_DATA_STATUS);
            sendMessageData.setEventType(MessageConstants.MSG_EVENT_SUBSEQUENT_VISIT_DATA_STATUS_PREFIX + event.getEventType());
            Map<String, Object> contextMap = JsonUtil.parseObject(JsonUtil.toJSONString(event));
            // 家医多医多患特殊逻辑处理开关
            if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "subsequentVisitDataStatus_switch", true)) {
                buildFamilyDoctorData(event, sendMessageData, contextMap);
            }
            if (contextMap != null && contextMap.get("extInfo") != null ) {
                JSONObject json = JsonUtil.parseObject(contextMap.get("extInfo").toString());
                String s = json.getString("confirmType");
                contextMap.put("confirmType", s);
            }
            sendMessageData.setParam(contextMap);
            logger.info("ReceiveMqServiceImpl->subsequentVisitDataStatus, sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl->subsequentVisitDataStatus, sendResult={}", JsonUtil.toJSONString(sendResult));
            return true;
        } catch (Exception e) {
            logger.error("ReceiveMqServiceImpl->subsequentVisitDataStatus, error", e);
        }
        return false;
    }

    @Override
    public Boolean selectSubsequentVisitData(SelectSubsequentVisitDataParam param) {
        logger.info("ReceiveMqServiceImpl->selectSubsequentVisitData, param={}", JsonUtil.toJSONString(param));
        try {
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent(MessageConstants.MSG_EVENT_SUBSEQUENT_VISIT_DATA);
            sendMessageData.setEventType(MessageConstants.MSG_EVENT_SELECT_SUBSEQUENT_VISIT_DATA);
            sendMessageData.setParam(JsonUtil.parseObject(JsonUtil.toJSONString(param)));
            logger.info("ReceiveMqServiceImpl->selectSubsequentVisitData,sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl->selectSubsequentVisitData,sendResult={}", JsonUtil.toJSONString(sendResult));
            return true;
        } catch (Exception e) {
            logger.error("ReceiveMqServiceImpl->selectSubsequentVisitData, error", e);
        }
        Profiler.businessAlarm(UmpCustomKeyConstant.SELECT_SUBSEQUENT_VISIT_DATA_SEND_CARD_ERROR, "选择复诊资料发送复诊资料卡片失败");
        return false;
    }

    @Override
    public Boolean diagSynRecords(NethpDiagEvent nethpDiagEvent) {
        logger.info("ReceiveMqServiceImpl->diagSynRecords,diagId={},nethpDiagEvent={}", nethpDiagEvent.getDiagId(), JsonUtil.toJSONString(nethpDiagEvent));
        String businessData = nethpDiagEvent.getBusinessData();
        if(StringUtil.isBlank(businessData)){
            return true;
        }
        JSONObject businessJson = JsonUtil.parseObject(businessData);
        JSONArray medicalRecords = businessJson.getJSONArray("medicalRecords");
        List<OfflineMedicalCheckDiseaseDTO> patientCheckDiseases = businessJson.getObject("patientCheckDiseases", new TypeReference<List<OfflineMedicalCheckDiseaseDTO>>(){});
        if(CollectionUtil.isEmpty(medicalRecords) && CollectionUtil.isEmpty(patientCheckDiseases)){
            return true;
        }
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(nethpDiagEvent.getDiagId(), nethpDiagEvent.getUserPin());
        if(diagInfoDTO == null){
            logger.error("ReceiveMqServiceImpl->diagSynRecords,diagInfoDTO is null");
            return true;
        }
        if(CollectionUtil.isNotEmpty(patientCheckDiseases) && NethpDaigEventTypeEnum.PAY_FINISH.getCode().equals(nethpDiagEvent.getEventType())) {
            //诊后或开药门诊同步复诊资料
            return saveRecord(diagInfoDTO, patientCheckDiseases);
        }
        if(CollectionUtil.isNotEmpty(medicalRecords) && NethpDaigEventTypeEnum.REPLY.getCode().equals(nethpDiagEvent.getEventType())) {
            //监听大药房类型问诊单，对复诊资料回填问诊单ID
            return updateRecord(diagInfoDTO, medicalRecords, businessJson);
        }
        return true;
    }

    /**
     * 问诊单超时回复事件
     * @param param
     * @return
     */
    @Override
    public Boolean diagOutTimeRelyEvent(ContentChangeMsgParam param) {
        logger.info("ReceiveMqServiceImpl-->diagOutTimeRelyEvent,param={}",JsonUtil.toJSONString(param));
        if (Objects.isNull(param)) {
            logger.error("ReceiveMqServiceImpl-->diagOutTimeRelyEvent,param is null");
            return true;
        }
        // 发送消息
        return sendDiagOutTimeRelyEvenMsg(param);
    }

    @Override
    public Boolean replyDiagSessionSendMsg(ReplyDiagSessionDTO replyDiagSessionDTO) {
        logger.info("ReceiveMqServiceImpl#replyDiagSessionSendMsg -> replyDiagSessionDTO={}", JsonUtil.toJSONString(replyDiagSessionDTO));
        boolean result = true;
        try {
            boolean b = Objects.isNull(replyDiagSessionDTO) ||
                    replyDiagSessionDTO.getDiagId() == null ||
                    replyDiagSessionDTO.getType() == null ||
                    StringUtil.hasBlank(replyDiagSessionDTO.getSid(), replyDiagSessionDTO.getContent()) ||
                    replyDiagSessionDTO.getMid() == null ||
                    replyDiagSessionDTO.getReplyTime() == null;
            if (b) {
                logger.info("ReceiveMqServiceImpl#replyDiagSessionSendMsg -> 参数错误, return true");
                autoUmpUtil.businessAlarm(UmpKeyConstant.REPLY_DIAG_SESSION_SEND_MSG_ILLEGAL_ARGS, "replyDiagSessionSendMsg消息体参数错误, logId=" + MDC.get(SystemConstant.RX_LOGID));
                return result;
            }
            if (!Objects.equals(1, replyDiagSessionDTO.getType())) {
                logger.info("ReceiveMqServiceImpl#replyDiagSessionSendMsg -> 非医生首回, return true");
                return result;
            }
            SimpleDateFormat format = new SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss");
            replyDiagSessionDTO.setReplyTimeStr(format.format(new Date(replyDiagSessionDTO.getReplyTime())));
            logger.info("ReceiveMqServiceImpl#replyDiagSessionSendMsg -> 准备发送消息, diagId={}", replyDiagSessionDTO.getDiagId());
            Map<String, Object> param = new HashMap<>();
            param.put("diagId", replyDiagSessionDTO.getDiagId());
            param.put("replyDiagSession", replyDiagSessionDTO);
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("replyDiagSession");
            sendMessageData.setEventType("doctorFirstAnswer");
            sendMessageData.setParam(param);
            logger.info("ReceiveMqServiceImpl#replyDiagSessionSendMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#replyDiagSessionSendMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl#replyDiagSessionSendMsg -> 消息发送失败, replyDiagSessionDTO={}", JsonUtil.toJSONString(replyDiagSessionDTO), t);
            result = false;
        }
        return result;
    }

    @Override
    public Boolean rxReviewSubLayerEventSendMsg(String text) {
        logger.info("ReceiveMqServiceImpl#rxReviewSubLayerEventSendMsg -> text={}", text);
        boolean result = true;
        try {
            JSONObject textJson = JsonUtil.parseObject(text);
            Long diagId = textJson.getLong("diagId");
            Long rxId = textJson.getLong("rxId");
            String userPin = textJson.getString("userPin");
            if (Objects.isNull(diagId) || Objects.isNull(rxId) || StringUtil.isBlank(userPin)) {
                logger.info("ReceiveMqServiceImpl#rxReviewSubLayerEventSendMsg -> 参数错误, return true");
                return result;
            }
            logger.info("ReceiveMqServiceImpl#replyDiagSessionSendMsg -> 准备发送消息, diagId={}", diagId);
            Map<String, Object> param = new HashMap<>();
            param.put("diagId", diagId);
            param.put("userPin", userPin);
            param.put("rxReviewSubLayerEventSendMsgText", textJson);
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("RX");
            sendMessageData.setEventType("RX_REVIEW_SUB");
            sendMessageData.setParam(param);
            logger.info("ReceiveMqServiceImpl#rxReviewSubLayerEventSendMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#rxReviewSubLayerEventSendMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl#rxReviewSubLayerEventSendMsg -> 消息发送失败, text={}", text, t);
            result = false;
        }
        return result;
    }

    @Override
    public Boolean dealHopenMeetingMsg(String text) {
        // 参数校验
        logger.info("ReceiveMqServiceImpl#dealHopenMeetingMsg -> text={}", text);
        JSONObject textJson = JsonUtil.parseObject(text);
        if (StringUtil.isBlank(text) || Objects.isNull(textJson)) {
            logger.info("ReceiveMqServiceImpl#dealHopenMeetingMsg -> 消息体参数错误");
            autoUmpUtil.businessAlarm(UmpKeyConstant.DEAL_HOPEN_MEETING_MSG_PARAM_ERROR, "消息体参数错误");
            return true;
        }
        // 消息过滤
        String tenantId = textJson.getString("tenantId");
        String extJsonStr = textJson.getString("extJson");
        boolean filterCheck = Objects.equals("JD8888", tenantId) && StringUtil.isNotBlank(extJsonStr);
        if (!filterCheck) {
            logger.info("ReceiveMqServiceImpl#dealHopenMeetingMsg -> extJson数据解析后不是本次业务关注的事件");
            return true;
        }
        // 消息解析并校验
        String msgType = textJson.getString("msgType");
        Long meetingId = textJson.getLong("meetingId");
        String businessId = textJson.getString("businessId");
        String pin = textJson.getString("pin");
        JSONObject extJson = JsonUtil.parseObject(extJsonStr);
        String businessCode = extJson.getString("businessCode");
        Long diagId = extJson.getLong("diagId");
        boolean paramCheck = StringUtil.isNotBlank(msgType)
                && Objects.nonNull(meetingId)
                && StringUtil.isNotBlank(businessId)
                && Objects.equals("KY_OLD_MAN_VIDEO", businessCode)
                && Objects.nonNull(diagId);
        if (!paramCheck) {
            logger.info("ReceiveMqServiceImpl#dealHopenMeetingMsg -> 解析消息体参数错误");
            autoUmpUtil.businessAlarm(UmpKeyConstant.DEAL_HOPEN_MEETING_MSG_PARAM_ERROR, "解析消息体参数错误");
            return true;
        }
        // 事件处理
        // 成员离会事件：查询当前会议中的人数小于1时，调用结会接口
        if (HopenMeetingMsgTypeEnum.MEMBER_DEL.getMsgType().equals(msgType)) {
            ImInMeetingVO imInMeetingVO = imMeetingServiceRpc.queryInMeeting(meetingId);
            boolean needEndMeeting = Objects.nonNull(imInMeetingVO)
                    && StringUtil.isNotBlank(imInMeetingVO.getCreatePin())
                    && Objects.equals(pin, imInMeetingVO.getCreatePin());
            if (needEndMeeting) {
                Boolean endResult = imMeetingServiceRpc.endMeeting(meetingId);
                return Objects.equals(Boolean.TRUE, endResult);
            } else {
                return true;
            }
        }
        // 会议结束事件：发送对应咚咚消息
        else if (HopenMeetingMsgTypeEnum.MEETING_TERMINATED.getMsgType().equals(msgType)) {
            boolean result = true;
            try {
                logger.info("ReceiveMqServiceImpl#dealHopenMeetingMsg -> 准备发送消息, diagId={}", diagId);
                Map<String, Object> param = new HashMap<>();
                param.put("diagId", diagId);
                param.put("hopenMeetingMsgText", textJson);
                SendMessageData sendMessageData = new SendMessageData();
                sendMessageData.setEvent("hopenMeetingMsg");
                sendMessageData.setEventType("meeting_terminated");
                sendMessageData.setParam(param);
                logger.info("ReceiveMqServiceImpl#dealHopenMeetingMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
                logger.info("ReceiveMqServiceImpl#dealHopenMeetingMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
            } catch (Throwable t) {
                logger.error("ReceiveMqServiceImpl#dealHopenMeetingMsg -> 消息发送失败, text={}", text, t);
                result = false;
            }
            return result;
        }
        // 其他事件：暂不处理
        else {
            return true;
        }
    }

    @Override
    @AngelEyeInvoker(description = "监听心理报告发送事件", paraDesc = "psyCaseRecord")
    public Boolean dealSendPsyCaseRecordSendMsg(PsyCaseRecord psyCaseRecord) {
        logger.info("ReceiveMqServiceImpl#dealSendPsyCaseRecordSendMsg,psyCaseRecord:{}", JsonUtil.toJSONString(psyCaseRecord));
        boolean result = true;

        // 参数校验
        if (Objects.isNull(psyCaseRecord.getRecordType())
                || Objects.isNull(psyCaseRecord.getPsyCaseRecordId())
                || Objects.isNull(psyCaseRecord.getDiagId())
                || Objects.isNull(psyCaseRecord.getPatientName())) {
            return Boolean.TRUE;
        }

        // 发送消息
        try {
            logger.info("ReceiveMqServiceImpl#dealSendPsyCaseRecordSendMsg -> 准备发送消息, psyCaseRecord:{}", JsonUtil.toJSONString(psyCaseRecord));
            DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(psyCaseRecord.getDiagId(), null);
            if (Objects.isNull(diagDetailDTO) || Objects.isNull(diagDetailDTO.getDiagInfoDTO())) {
                logger.info("ReceiveMqServiceImpl#dealSendPsyCaseRecordSendMsg -> 查询问诊单信息为空, diagId={}", psyCaseRecord.getDiagId());
                return Boolean.TRUE;
            }
            DiagInfoDTO diagInfoDTO = diagDetailDTO.getDiagInfoDTO();

            Map<String, Object> map = new HashMap<>();
            map.put("diagId", psyCaseRecord.getDiagId());
            map.put("userPin", diagInfoDTO.getUserPin());
            map.put("doctorName", diagInfoDTO.getDoctorName());

            JSONObject psyCaseRecordJson = new JSONObject();
            psyCaseRecordJson.put("recordType", psyCaseRecord.getRecordType());
            psyCaseRecordJson.put("patientName", psyCaseRecord.getPatientName());
            psyCaseRecordJson.put("psyCaseRecordId", psyCaseRecord.getPsyCaseRecordId());
            map.put("psyCaseRecordJson", psyCaseRecordJson);

            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("PSY");
            sendMessageData.setEventType("SEND_PSY_CASE_RECORD");
            sendMessageData.setParam(map);
            logger.info("ReceiveMqServiceImpl#dealSendPsyCaseRecordSendMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}",
                    JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#dealSendPsyCaseRecordSendMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}",
                    JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl#dealSendPsyCaseRecordSendMsg -> 消息发送失败, psyCaseRecord={},err={}",
                    JsonUtil.toJSONString(psyCaseRecord), t.getMessage());
            result = false;
        }

        return result;
    }

    /**
     * 权益临期发送消息处理
     * @param rightInfoParam
     * @return
     */
    @Override
    @AngelEyeInvoker(description = "权益临期信息处理", paraDesc = "rightExpireEvent")
    public Boolean rightExpireEvent(RightInfoParam rightInfoParam) {
        Map<String, Object> param = new HashMap<>();
        ServicePackageParam servicePackage = rightInfoParam.getEmployeeServicePackageRecordMqBO();
        rightInfoParam.setStatus(servicePackage.getStatus());
        rightInfoParam.setPackageName(servicePackage.getServicePackageName());
        rightInfoParam.setServiceEnd(servicePackage.getServiceEnd());
        //处理手机号
        String userPhone = nethpDiagInfoRpc.getMobileByPin(rightInfoParam.getUserPin());
        rightInfoParam.setUserPhone(userPhone);
        param.put(MessageDataInitEnum.COMMON_RIGHT_DATA_INIT.getKey(),rightInfoParam);
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("right_expire");
        sendMessageData.setEventType("rightExpire");
        sendMessageData.setParam(param);
        boolean result = true;
        try {
            logger.info("ReceiveMqServiceImpl#rightExpireEvent -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#rightExpireEvent -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Exception e) {
            logger.error("ReceiveMqServiceImpl#rightExpireEvent -> sendMessageByEvent has error", e);
            result = false;
        }
        return result;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.RECEIVE_MQ_SERVICE_USER_DIAG_CACHE_FOR_MQ, mState = {JProEnum.TP, JProEnum.FunctionError})
    public Result<Boolean> userDiagCacheForMq(NethpDiagEvent nethpDiagEvent) {
        Map<String,Object> map = new HashMap<>(8);
        try {
            LogSDKUtil.addEventMonitor(nethpDiagEvent,"com.jd.newnethp.diag.front.center.service.mq.impl.ReceiveMqServiceImpl.userDiagCacheForMq",
                    "MQ消费_用户的问诊单缓存操作_入参",
                    map);
            Boolean res = this.cacheDiagDataByUserPin(nethpDiagEvent);
            if (res) {
                map.put("isSuccess",true);
                LogSDKUtil.addEventMonitor(nethpDiagEvent,"com.jd.newnethp.diag.front.center.service.mq.impl.ReceiveMqServiceImpl.userDiagCacheForMq",
                        "MQ消费_用户的问诊单缓存操作_成功",
                        map);
            } else {
                map.put("isSuccess",false);
                LogSDKUtil.addEventMonitor(nethpDiagEvent,"com.jd.newnethp.diag.front.center.service.mq.impl.ReceiveMqServiceImpl.userDiagCacheForMq",
                        "MQ消费_用户的问诊单缓存操作_失败",
                        map);
            }
            return JsfResultUtil.buildSuccessJsfResult(res);
        } catch (Throwable e) {
            map.put("isSuccess",false);
            map.put("error",e.getMessage());
            LogSDKUtil.addEventMonitor(nethpDiagEvent,"com.jd.newnethp.diag.front.center.service.mq.impl.ReceiveMqServiceImpl.userDiagCacheForMq",
                    "MQ消费_用户的问诊单缓存操作_异常",
                    map);
            logger.error("ReceiveMqServiceImpl->userDiagCacheForMq->error!", e);
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.SERVER_ERROR);
        }
    }

    /**
     * 通过userPin缓存问诊单信息
     *
     * @param nethpDiagEvent
     * @return
     */
    private Boolean cacheDiagDataByUserPin(NethpDiagEvent nethpDiagEvent) {
        NethpDaigEventTypeEnum nethpDaigEventTypeEnum = NethpDaigEventTypeEnum.fromType(nethpDiagEvent.getEventType());
        if (null == nethpDaigEventTypeEnum) {
            return true;
        }
        logger.info("NethpDiagInfoServiceImpl->cacheDiagDataByUserPin,nethpDaigEventTypeEnum={}", nethpDaigEventTypeEnum.getCode());
        NethpDiagInfo diagInfo = nethpDiagInfoService.queryNethpDiagInfo(nethpDiagEvent.getDiagId(), nethpDiagEvent.getUserPin());
        Boolean elResult = false;
        try {
            //黑名单方式，如果 elResult= true时表明要不写入缓存。
            String diagInfoIsNull = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "cache_diag_data_el_expression", "");
            Map context = new HashMap();
            context.put("diagInfo", diagInfo);
            context.put("innerBusinessData", JsonUtil.parseObject(diagInfo.getInnerBusinessData()));
            context.put("businessData", JsonUtil.parseObject(diagInfo.getBusinessData()));
            elResult = (Boolean) AviatorEvaluator.execute(diagInfoIsNull, context, true);
            logger.info("NethpDiagInfoServiceImpl->cacheDiagDataByUserPin->elResult={}", elResult);
        } catch (Exception e) {
            logger.error("NethpDiagInfoServiceImpl->cacheDiagDataByUserPin,error", e);
        }
        String cacheKey = this.getCacheKey(diagInfo);
        Long num = 0L;
        switch (nethpDaigEventTypeEnum) {
            //添加问诊单缓存
            case PAY_FINISH:
                if (!Objects.equals(DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId(), diagInfo.getDiagType()) && !elResult) {
                    num = jimRedisService.sAdd(cacheKey, diagInfo.getPlatformDiagId().toString());
                    logger.info("NethpDiagInfoServiceImpl->cacheDiagDataByUserPin,key={},成功写入{}个,diagInfoid:{}", cacheKey, num, diagInfo.getPlatformDiagId());
                }
                return true;
            //删除问诊单缓存
            case CANCALED:
            case FINISH:
                if (!Objects.equals(DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId(), diagInfo.getDiagType()) && !elResult) {
                    num = jimRedisService.sRem(cacheKey, diagInfo.getPlatformDiagId().toString());
                    if (num > 0) {
                        logger.info("NethpDiagInfoServiceImpl->cacheDiagDataByUserPin,key={},成功删除{}个，删除的数据体={}", cacheKey, num, diagInfo.getPlatformDiagId());
                    } else {
                        logger.info("NethpDiagInfoServiceImpl->cacheDiagDataByUserPin,key={},没有找到对应的缓存对象，问诊单id={}", cacheKey, diagInfo.getPlatformDiagId());
                    }
                }
                return true;
            default:
                return true;
        }
    }

    /**
     * 获取缓存key
     *
     * @param diagInfo
     * @return
     */
    public String getCacheKey(NethpDiagInfo diagInfo) {
        String userPin = diagInfo.getUserPin();
        String cacheKey = RedisConstant.USER_DIAG_CACHE + userPin;
        String innerBusinessData = diagInfo.getInnerBusinessData();
        if (StringUtil.isNotBlank(innerBusinessData)) {
            JSONObject innerBusinessDataJsonObject = JsonUtil.parseObject(innerBusinessData);
            Integer businessScene = innerBusinessDataJsonObject.getInteger("businessScene");
            if (businessScene != null) {
                // 判断业务场景值是否家医
                if (duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DiagOrderConstants.FAMILY_DOCTOR_BUSINESS_SCENE, businessScene + "")) {
                    cacheKey = RedisConstant.USER_FAMILY_DIAG_CACHE + userPin;
                }
            }
        }
        return cacheKey;
    }

    /**
     * 发送医生超时回复消息
     * @param param
     * @return
     */
    private Boolean sendDiagOutTimeRelyEvenMsg(ContentChangeMsgParam param) {
        boolean result = true;
        try {
            logger.info("ReceiveMqServiceImpl#sendDiagOutTimeRelyEvenMsg -> 准备发送消息, diagId={}, diagEvent={}", param.getDiagIds().get(0),"DiagOutTimeRely");
            DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(param.getDiagIds().get(0), null);
            if (
                    Objects.isNull(diagDetailDTO) ||
                    Objects.isNull(diagDetailDTO.getDiagInfoDTO()) ||
                    !DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagDetailDTO.getDiagInfoDTO().getDiagType())
            ) {
                logger.info("ReceiveMqServiceImpl#sendDiagOutTimeRelyEvenMsg -> 查询问诊单信息为空 或 问诊单不是40025类型, diagId={}", param.getDiagIds().get(0));
                return Boolean.TRUE;
            }

            DiagInfoDTO diagInfoDTO = diagDetailDTO.getDiagInfoDTO();
            logger.info("ReceiveMqServiceImpl#sendDiagOutTimeRelyEvenMsg->diagInfoDTO:{}", JsonUtil.toJSONString(diagInfoDTO));
            Map<String, Object> map = new HashMap<>();
            map.put("diagId", diagInfoDTO.getPlatformDiagId());
            map.put("userPin", diagInfoDTO.getUserPin());
            map.put("doctorName",diagInfoDTO.getDoctorName());
            //问答详情页 地址
            String skipUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DiagOrderConstants.DIAG_SKIP_URL, "");
            JSONObject skipUrlJsonObject = JSONObject.parseObject(skipUrl);
            if (Objects.nonNull(skipUrlJsonObject)) {
//                Long parentDiagid = diagInfoDTO.getParentDiagid()==null?diagInfoDTO.getPlatformDiagId():diagInfoDTO.getParentDiagid();
//                Long orderId = diagInfoDTO.getOrderId();
//                if (StringUtil.isNotEmpty(diagInfoDTO.getInnerBusinessData())){
//                    JSONObject jsonObject = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData());
//                    Long parentOrderId = jsonObject.getLong("parentOrderId");
//                    if (parentOrderId != null){
//                        orderId = parentOrderId;
//                    }
//                }
                //配置url地址
                Long parentDiagid = diagInfoDTO.getParentDiagid()==null?diagInfoDTO.getPlatformDiagId():diagInfoDTO.getParentDiagid();
                Long orderId = diagInfoDTO.getOrderId();
                if (StringUtil.isNotEmpty(diagInfoDTO.getInnerBusinessData())){
                    InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
                    orderId = innerBusinessData.getParentOrderId() == null ? orderId : innerBusinessData.getParentOrderId();
                }
                map.put("answerDetailUrl", String.format(skipUrlJsonObject.getString("answerDetailUrl"),parentDiagid,orderId));
            }
            logger.info("ReceiveMqServiceImpl#sendDiagOutTimeRelyEvenMsg->MAP:{}",JsonUtil.toJSONString(map));
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("DIAG_OUT_TIME_REPLY_EVENT");
            sendMessageData.setEventType("DIAG_OUT_TIME");
            sendMessageData.setParam(map);
            logger.info("ReceiveMqServiceImpl#sendDiagOutTimeRelyEvenMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ReceiveMqServiceImpl#sendDiagOutTimeRelyEvenMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("ReceiveMqServiceImpl#sendDiagOutTimeRelyEvenMsg -> 消息发送失败, nethpDiagEventParam={},{}", JsonUtil.toJSONString(param), t.getMessage());
            result = false;
        }
        return result;
    }

    /**
     * 诊后同步复诊资料
     * @return
     */
    private boolean saveRecord(com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO, List<OfflineMedicalCheckDiseaseDTO> patientCheckDiseases){
        // 2022/08/03 非医诊后合规需求修改
        try {
            DoctorDetailClientParam queryDoctorBaseInfo = new DoctorDetailClientParam();
            queryDoctorBaseInfo.setDoctorId(diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId());
            queryDoctorBaseInfo.setTenantId(diagInfoDTO.getTenantType());
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(queryDoctorBaseInfo);
            if (doctorBaseInfoClientDTO != null) {
                Integer professionType = doctorBaseInfoClientDTO.getProfessionType();
                if (professionType != null && professionType != 1) {
                    logger.info("ReceiveMqServiceImpl->diagSynRecords,诊后非医屏蔽");
                    return true;
                }
            }
        } catch (Exception e) {
            logger.error("ReceiveMqServiceImpl->diagSynRecords,诊后非医屏蔽 has error", e);
        }
        if(CollectionUtil.isNotEmpty(patientCheckDiseases)) {
            List<PatientDiagRecordInfoDTO> patientDiagRecordInfoDTOList = buildPatientDiagRecordInfoDTOList(patientCheckDiseases, diagInfoDTO);
            if(CollectionUtil.isEmpty(patientDiagRecordInfoDTOList)){
                return true;
            }
            patientDiagRecordInfoCommandExportServiceRpc.addOrUpdatePatientDiagRecord(patientDiagRecordInfoDTOList);
            PatientAuthorizeInfoClientDTO patientAuthorizeInfoClientDTO = new PatientAuthorizeInfoClientDTO();
            patientAuthorizeInfoClientDTO.setPatientId(diagInfoDTO.getPatientId());
            patientAuthorizeInfoClientDTO.setPatientPin(diagInfoDTO.getUserPin());
            patientAuthorizeInfoClientDTO.setDoctorId(diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId());
            patientAuthorizeInfoClientDTO.setAuthorizeType(1);
            patientAuthorizeInfoQueryExportServiceRpc.addAuthorizeRelationInfo(patientAuthorizeInfoClientDTO);
        }
        logger.info("ReceiveMqServiceImpl->diagSynRecords,修改成功");
        return true;
    }

    /**
     * 更新复诊资料
     * @return
     */
    private boolean updateRecord(com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO, JSONArray medicalRecords, JSONObject businessJson){
        //如果recordsList  不为空时，medicalRecords里面肯定没疾病ID，所以要走反查的机制进行回填
        JSONArray recordsList = businessJson.getJSONArray("recordsList");
        List<PatientDiagRecordInfoDTO> patientDiagRecordInfoDTOList = new ArrayList<>();
        if(CollectionUtil.isEmpty(recordsList)){
            if(CollectionUtil.isEmpty(medicalRecords)){
                return true;
            }
            for (Object medicalRecord : medicalRecords) {
                JSONObject medicalRecordJson = JsonUtil.parseObject(medicalRecord.toString());
                if (medicalRecordJson.getLong("diseaseId") != null) {
                    PatientDiagRecordInfoDTO patientDiagRecordInfoDTO = new PatientDiagRecordInfoDTO();
                    patientDiagRecordInfoDTO.setPatientId(diagInfoDTO.getPatientId());
                    patientDiagRecordInfoDTO.setPatientPin(diagInfoDTO.getUserPin());
                    patientDiagRecordInfoDTO.setDiseaseId(medicalRecordJson.getLong("diseaseId"));
                    patientDiagRecordInfoDTO.setDiseaseName(medicalRecordJson.getString("disease"));
                    patientDiagRecordInfoDTO.setRelationType(1);
                    patientDiagRecordInfoDTO.setUpdateFlag(0);
                    patientDiagRecordInfoDTO.setRelationId(diagInfoDTO.getPlatformDiagId());
                    patientDiagRecordInfoDTO.setDataSource(4);
                    patientDiagRecordInfoDTOList.add(patientDiagRecordInfoDTO);
                }
            }
        } else {
            PatientDiagRecordInfoClientParam patientDiagRecordInfoClientParam = new PatientDiagRecordInfoClientParam();
            Set recordsSet = new HashSet();
            recordsSet.addAll(recordsList);
            patientDiagRecordInfoClientParam.setDiagRecordIdSet(recordsSet);
            patientDiagRecordInfoClientParam.setPatientId(diagInfoDTO.getPatientId());
            List<PatientDiagRecordInfoDTO> result = patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfo(patientDiagRecordInfoClientParam);
            if(CollectionUtil.isEmpty(result)){
                return true;
            }
            for (PatientDiagRecordInfoDTO patientDiagRecordInfoDTO : result) {
                if(!recordsList.contains(patientDiagRecordInfoDTO.getDiagRecordId())){
                    continue;
                }
                PatientDiagRecordInfoDTO patientDiagRecordInfoDTO1 = new PatientDiagRecordInfoDTO();
                patientDiagRecordInfoDTO1.setPatientId(diagInfoDTO.getPatientId());
                patientDiagRecordInfoDTO1.setPatientPin(diagInfoDTO.getUserPin());
                patientDiagRecordInfoDTO1.setDiseaseId(patientDiagRecordInfoDTO.getDiseaseId());
                patientDiagRecordInfoDTO1.setDiseaseName(patientDiagRecordInfoDTO.getDiseaseName());
                patientDiagRecordInfoDTO1.setRelationType(1);
                patientDiagRecordInfoDTO1.setUpdateFlag(0);
                patientDiagRecordInfoDTO1.setRelationId(diagInfoDTO.getPlatformDiagId());
                patientDiagRecordInfoDTO1.setDataSource(4);
                patientDiagRecordInfoDTOList.add(patientDiagRecordInfoDTO1);
            }

        }
        if(CollectionUtil.isNotEmpty(patientDiagRecordInfoDTOList)) {
            patientDiagRecordInfoCommandExportServiceRpc.addOrUpdatePatientDiagRecord(patientDiagRecordInfoDTOList);
            PatientAuthorizeInfoClientDTO patientAuthorizeInfoClientDTO = new PatientAuthorizeInfoClientDTO();
            patientAuthorizeInfoClientDTO.setPatientId(diagInfoDTO.getPatientId());
            patientAuthorizeInfoClientDTO.setPatientPin(diagInfoDTO.getUserPin());
            patientAuthorizeInfoClientDTO.setDoctorId(diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId());
            patientAuthorizeInfoClientDTO.setAuthorizeType(1);
            patientAuthorizeInfoQueryExportServiceRpc.addAuthorizeRelationInfo(patientAuthorizeInfoClientDTO);
        }
        return true;
    }

    /**
     * 拼接疾病参数
     * @param patientCheckDiseases
     * @param diagInfoDTO
     * @return
     */
    private List<PatientDiagRecordInfoDTO> buildPatientDiagRecordInfoDTOList(List<OfflineMedicalCheckDiseaseDTO> patientCheckDiseases, com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO){
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = getDoctorBaseInfoClientDTO(diagInfoDTO.getDoctorId());
        List<PatientDiagRecordInfoDTO> patientDiagRecordInfoDTOList = new ArrayList<>();
        for (OfflineMedicalCheckDiseaseDTO offlineMedicalCheckDiseaseDTO : patientCheckDiseases) {
            if(offlineMedicalCheckDiseaseDTO.getMark() != null && !offlineMedicalCheckDiseaseDTO.getMark()){
                continue;
            }
            PatientDiagRecordInfoDTO patientDiagRecordInfoDTO = new PatientDiagRecordInfoDTO();
            patientDiagRecordInfoDTO.setHospitalId(doctorBaseInfoClientDTO.getHospitalId());
            patientDiagRecordInfoDTO.setHospitalName(doctorBaseInfoClientDTO.getHospitalName());
            patientDiagRecordInfoDTO.setPatientId(diagInfoDTO.getPatientId());
            patientDiagRecordInfoDTO.setPatientPin(diagInfoDTO.getUserPin());
            patientDiagRecordInfoDTO.setDataSource(OfflineMedicalBusinessTypeEnum.POST_DIAGNOSIS_REPORT.getType());
            patientDiagRecordInfoDTO.setDiseaseId(offlineMedicalCheckDiseaseDTO.getDiseaseId());
            patientDiagRecordInfoDTO.setDiseaseName(offlineMedicalCheckDiseaseDTO.getDiseaseName());
            patientDiagRecordInfoDTO.setRelationType(1);
            patientDiagRecordInfoDTO.setRelationId(diagInfoDTO.getPlatformDiagId());
            Long secondDepartId = diagInfoDTO.getReceptionSecondDepartmentCode() != null ? diagInfoDTO.getReceptionSecondDepartmentCode() : diagInfoDTO.getSecondDepartmentCode();
            patientDiagRecordInfoDTO.setSecondDepartId(secondDepartId);
            patientDiagRecordInfoDTO.setDiagTime(new Date());
            patientDiagRecordInfoDTO.setUpdateFlag(0);
            patientDiagRecordInfoDTOList.add(patientDiagRecordInfoDTO);
        }
        return patientDiagRecordInfoDTOList;
    }

    /**
     * @return
     */
    private DoctorBaseInfoClientDTO getDoctorBaseInfoClientDTO(Long doctordId) {

        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(doctordId);
        NhpClientInfo nhpClientInfo = new NhpClientInfo();

        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam,nhpClientInfo);
        if (doctorBaseInfoClientDTO == null){
            throw new BusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
        }
        return doctorBaseInfoClientDTO;
    }


    /**
     * 先医后药关联处方单
     * @param nethpDiagEventParam
     */
    private void beLinkedDrugRx(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->beLinkedDrugRx, nethpDiagEventParam:{}", JsonUtil.toJSONString(nethpDiagEventParam));
        if (nethpDiagEventParam == null) {
            return;
        }
        JSONObject eventContent = JsonUtil.parseObject(nethpDiagEventParam.getEventContent());
        logger.info("ReceiveMqServiceImpl->beLinkedDrugRx, eventContent:{}", JsonUtil.toJSONString(eventContent));
        if (eventContent == null || eventContent.getJSONObject("businessData") == null || eventContent.getJSONObject("businessData").isEmpty()) {
            logger.info("ReceiveMqServiceImpl->beLinkedDrugRx, businessData为空");
            return;
        }
        JSONObject businessData = eventContent.getJSONObject("businessData");
        if (null == businessData.getLong("drugRxId")) {
            logger.info("ReceiveMqServiceImpl->beLinkedDrugRx, drugRxId为空");
            return;
        }
        String key = genRedisKey(RedisConstant.RXREFDIAG_PIN_DRUGRXID_KEY, businessData.getString("userPin"), businessData.getLong("drugRxId"));
        if (jimRedisService.exsits(key)) {
            logger.info("ReceiveMqServiceImpl->beLinkedDrugRx, 已存在key:{}", key);
            jimRedisService.expire(key, RedisConstant.TEN_DAYS_IN_SECOND);
        } else {
            if (!jimRedisService.exsits(key)) {
                // 问诊单id
                String diagId = nethpDiagEventParam.getDiagId() == null ? "" : nethpDiagEventParam.getDiagId().toString();
                jimRedisService.setEx(key, diagId, RedisConstant.TEN_DAYS_IN_SECOND, TimeUnit.SECONDS);
                logger.info("ReceiveMqServiceImpl->beLinkedDrugRx, 已存入key:{}", key);
            }
        }
    }
    /**
     * 已售后事件删除对应的追问包
     */
    private Boolean delAppointFollowUpPackage(NethpDiagEventParam nethpDiagEventParam) {
        logger.info("ReceiveMqServiceImpl->delAppointFollowUpPackage");

        // 极速接诊体验优化 用户申请退款后 需要删除对应追问包的场景值
        if (duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.RAPID_RECEPTION_BUSINESS_SCENE, nethpDiagEventParam.getBusinessScene() + "")) {
            RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
            rightsPackageDTO.setDiagId(nethpDiagEventParam.getDiagId());
            rightsPackageDTO.setSendRole("system");
            rightsPackageDTO.setSendType(FollowUpPackageSendTypeEnum.RAPID_RECEPTION_SEND.getSendType());
            Boolean result = rightsPackageExportRpc.delAppointFollowUpPackage(rightsPackageDTO);
            return result;
        }
        return true;
    }

    /**
     * 补充家医需要的数据
     */
    private void buildFamilyDoctorData(SubsequentVisitDataStatusEvent event, SendMessageData sendMessageData, Map<String, Object> contextMap) {
        // 处理家医畅聊 屏蔽多医生多患者问题
        if (event.getDiagId() != null && event.getDiagId() > 0 && StringUtils.isNotBlank(event.getUserPin())) {
            DiagDetailDTO nethpDiagDetailByDiagId = orderServiceRpc.getNethpDiagDetailByDiagId(event.getDiagId(), null);
            // 属于家医的群聊
            if (nethpDiagDetailByDiagId != null && nethpDiagDetailByDiagId.getDiagInfoDTO() != null && getSceneCodeAndGraySignByDiagInfo(nethpDiagDetailByDiagId.getDiagInfoDTO())) {
                sendMessageData.setEventType(MessageConstants.MSG_EVENT_SUBSEQUENT_VISIT_DATA_STATUS_PREFIX + event.getEventType() + "_for_jiayi");
                String gid = nethpDiagDetailByDiagId.getDiagInfoDTO().getGid();
                // 查到群聊内usePin的合集
                List<UserInfo> groupMember = sessionMemberTenantExportRpc.queryGroupMembers(gid);
                List<String> userPinByMember = getUserPinByMember(nethpDiagDetailByDiagId.getDiagInfoDTO().getUserPin(), groupMember);
                // 都患者可见pin 消息框架无法处理，目前家医最多存在8人包，拼接10个参数备用
                if (CollectionUtil.isNotEmpty(userPinByMember)) {
                    for (int i = 0; i < userPinByMember.size(); i++) {
                        if (i == 0) {
                            contextMap.put("visiblePin", userPinByMember.get(i));
                        } else {
                            contextMap.put("visiblePin" + i, userPinByMember.get(i));
                        }
                    }
                }
            }
        }
    }

    /**
     * 放回群聊中患者成员pin 需要个数组
     * @return
     */
    public List<String> getUserPinByMember(String userPin, List<UserInfo> groupMember){
        List<String> userPins = new ArrayList<>();
        if (CollectionUtil.isEmpty(groupMember)) {
            //无成员默认返回开方患者
            userPins.add(userPin);
            return userPins;
        }
        for (UserInfo userInfo : groupMember) {
            if (StringUtils.isNotBlank(userInfo.getPin()) && StringUtils.isNotBlank(userInfo.getBizRole()) && userInfo.getValid() != null) {
                //有效用户
                if ("3".equals(userInfo.getBizRole()) && userInfo.getValid() == 0) {
                    userPins.add(userInfo.getPin());
                }
            }
        }
        if (CollectionUtil.isEmpty(userPins)) {
            //无成员默认返回开方患者
            userPins.add(userPin);
            return userPins;
        }
        return userPins;
    }

    /**
     * 获取问诊单场景 businessScene
     * @return
     */
    public boolean getSceneCodeAndGraySignByDiagInfo(DiagInfoDTO diagInfoDTO){
        if (StringUtils.isBlank(diagInfoDTO.getBusinessData())) {
            return false;
        }
        if (diagInfoDTO.getBusinessData().contains("businessScene") && diagInfoDTO.getBusinessData().contains("graySign")){
            JSONObject jsonObject = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
            String businessScene = jsonObject.getString("businessScene");
            String graySign = jsonObject.getString("graySign");
            List<String> businessScenes = Arrays.asList("120","121","122","123","124","295","296","250","251","252");
            return StringUtils.isNotBlank(businessScene) && StringUtils.isNotBlank(graySign) && businessScenes.contains(businessScene) && Objects.equals("3", graySign);
        }
        return false;
    }

}
