package com.jd.newnethp.diag.front.center.service.patient.rights.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.inventory.export.dto.*;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.medicine.inventory.export.param.ActivityTypeQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.UserReceiveBO;
import com.jd.newnethp.diag.front.center.common.enums.BusinessModeEnum;
import com.jd.newnethp.diag.front.center.common.enums.CouponActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FollowUpCouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveNewUserRightDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveRightResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveUserRightDTO;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.rights.RightsService;
import com.jd.newnethp.diag.front.center.service.patient.rights.param.ReceiveNewUserRightsParam;
import com.jd.newnethp.diag.front.center.service.patient.rights.param.ReceiveUserRightsParam;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 权益服务
 *
 * @author dupenglun
 * @date 2022-03-11 17:02
 */
@Slf4j
@Service
public class RightsServiceImpl implements RightsService {

    private final static Logger logger = LogUtil.getLogger(RightsServiceImpl.class);

    /**
     * 权益服务
     */
    @Resource
    private RightsInfoExportRpc rightsInfoExportRpc;

    /**
     * 用户操作标记RPC
     */
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    /**
     * 活动服务
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 问诊服务rpc
     */
    @Resource
    private NethpDiagInfoRpc nethpDiagInfoRpc;

    /**
     * 消息工具
     */
    @Resource
    private MessageFrameUtil messageFrameUtil;

    @Resource
    private JimRedisService jimRedisService;

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private FirstOrderRightsRpc firstOrderRightsRpc;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private CouponInfoService couponInfoService;

    @Autowired
    private AutoUmpUtil autoUmpUtil;

    /**
     * 新用户判断服务
     */
    @Autowired
    private NewUserService newUserService;

    @Resource
    private DuccUtil duccUtil;

    private static final Integer APP_ENUM = 2;

    private static final Long SPARE = 0L;

    private static final Long MARK_RECEIVE_TYPE = 21L;

    @Deprecated
    private static final Long MARK_COUPON_TIME_TYPE = 22L;

    /**
     * 诊后
     */
    private static final Integer AFTER_DIAG_ACTIVITY_TYPE = 11;
    /**
     * 诊后-新人
     */
    private static final Integer AFTER_DIAG_ACTIVITY_TYPE_NEW_USER = 16;
    /**
     * 诊后-非新人
     */
    private static final Integer AFTER_DIAG_ACTIVITY_TYPE_OLD_USER = 15;

    /**
     * 定向新 104
     */
    private static final Integer DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER104 = 104;

    /**
     * 定向新 105
     */
    private static final Integer DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER105 = 105;

    /**
     * 定向新 106
     */
    private static final Integer DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER106 = 106;

    /**
     * 一档超时等待优惠券 110
     */
    private static final Integer DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER110 = 110;

    /**
     * 2档超时等待优惠券 111
     */
    private static final Integer DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER111 = 111;

    /**
     * 3档超时等待优惠券 112
     */
    private static final Integer DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER112 = 112;

    /**
     * 4档超时等待优惠券 113
     */
    private static final Integer DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER113 = 113;

    /**
     * 试金石
     */
    @Resource
    private GrayscaleService grayscaleService;

    /**
     * 新用户领券记录 标记  查询领取记录，领取时使用
     */
    private static final Long NEW_USER_OPERATE_TYPE = 23L;

    /**
     * 老用户领券记录 标记  查询领取记录，领取时使用
     */
    private static final Long OLD_USER_OPERATE_TYPE = 24L;

    /**
     * 新用户的领券类型
     */
    private static final Integer NEW_ACTIVITY_TYPE = 5;

    /**
     * 老用户的领券类型
     */
    private static final Integer OLD_ACTIVITY_TYPE = 6;

    /**
     * 原先逻辑
     */
    private static final Integer OLD_VERSION = 0;

    /**
     * 新逻辑
     */
    private static final Integer NEW_VERSION = 1;

    /**
     * 周期活动类型
     */
    private static final Integer PERIODIC_ACTIVITY_TYPE = 1;

    /**
     * 已经领取过优惠券编码
     */
    private static final String HAS_RECEIVE_CODE = "100";

    /**
     * 领取优惠卷全部成功编码
     */
    private static final String EXECUTE_SUCCESS_CODE = "200";

    /**
     * 领取优惠券部分成功编码
     */
    private static final String PART_SUCCESS_CODE = "300";

    /**
     * 查不到对应活动编码
     */
    private static final String NO_ACTIVITY_CODE = "600";

    /**
     * 新人活动弹窗记录（领取优惠券失败后记录，后续不触发弹窗）
     */
    private static final String NEW_USER_ACTIVITY_EXECUTE = "new_user_activity_execute_";

    /**
     * 复诊续方是否领取过key
     */
    private static final String FOLLOW_UP_RECEIVE_CACHE_KEY = "follow_up_receive_cache_key-";

    /**
     * 短信重复发送报道
     */
    private static final String SMS_REPEAT_UMP_KEY = "sms_repeat_ump_key_12081_%s";

    @Value("${ducc-env}")
    private String env;

    @Override
    public ReceiveNewUserRightDTO homeReceiveNewUserCoupon(ReceiveNewUserRightsParam param,boolean popFlag) {

        ReceiveNewUserRightDTO receiveNewUserRightDTO = new ReceiveNewUserRightDTO();
        receiveNewUserRightDTO.setPopUpFlag(false);

        // 判断是否满足发券逻辑
        Boolean judgeSendCouponResult = couponInfoService.judgeSendCoupon(param.getUserPin());
        Boolean newUserWhiteSwich = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, ConfigConstants.NEW_USER_WHITE_SWICHE, param.getUserPin());

        if (!judgeSendCouponResult && !newUserWhiteSwich) {
            return receiveNewUserRightDTO;
        }

        // 查询新人活动优惠券
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        activityQueryParam.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
        if (CollectionUtil.isEmpty(activityInfoDTOList)) {
            log.error("RightsServiceImpl -> homeReceiveNewUserCoupon, activity is null, userPin={}", param.getUserPin());
            return receiveNewUserRightDTO;
        }

        // 获取弹窗信息
        ActivityInfoDTO activityInfoDTO = activityInfoDTOList.get(0);
        if (CollectionUtil.isNotEmpty(activityInfoDTO.getPopWindowImages())) {
            receiveNewUserRightDTO.setWindowPicUrl(Objects.nonNull(activityInfoDTO.getPopWindowImages().get(0))
                    ? activityInfoDTO.getPopWindowImages().get(0).getImageUrl() : null);
            receiveNewUserRightDTO.setWindowJumpUrl(Objects.nonNull(activityInfoDTO.getPopWindowImages().get(0))
                    ? activityInfoDTO.getPopWindowImages().get(0).getH5Url() : null);
        }

        //未被标记领取失败时弹窗
        String cacheKey = NEW_USER_ACTIVITY_EXECUTE + param.getUserPin();
        // 判断是否需要判断是否弹窗，目前首页的需要，AB过来的不需要
        if(popFlag){
            if (StringUtil.isBlank(jimRedisService.get(cacheKey)) && Objects.nonNull(receiveNewUserRightDTO.getWindowJumpUrl())
                    && Objects.nonNull(receiveNewUserRightDTO.getWindowPicUrl())) {
                receiveNewUserRightDTO.setPopUpFlag(true);
            }
        }

        //根据活动领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setActivityId(activityInfoDTO.getActivityId());
        activityExecuteParam.setUserPin(param.getUserPin());
        activityExecuteParam.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
        activityExecuteParam.setClientIp(param.getIp());
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
        if (Objects.isNull(activityResultDTO) || !"200".equals(activityResultDTO.getCode())) {
            jimRedisService.set(cacheKey, "executeFailed");
            log.error("RightsServiceImpl->homeReceiveNewUserCoupon, execute error, userPin={}，activityResultDTO={}", param.getUserPin(), JsonUtil.toJSONString(activityResultDTO));
            Profiler.businessAlarm(UmpCustomKeyConstant.HOME_NEW_USER_COUPON_RECEIVE_ERROR, String.format("首页领取新用户活动优惠券异常，traceId=%s", MDC.get(SystemConstant.RX_LOGID)));
            return receiveNewUserRightDTO;
        }

        // 标记新人活动优惠券领券+发送消息
        this.markNewUserCouponAndSendMsg(param.getUserPin());

        return receiveNewUserRightDTO;
    }

    @AngelEyeInvoker(description = "强行灌券", paraDesc = "param")
    @Override
    public ReceiveNewUserRightDTO mustHomeReceiveNewUserCoupon(ReceiveNewUserRightsParam param) {

        ReceiveNewUserRightDTO receiveNewUserRightDTO = new ReceiveNewUserRightDTO();
        receiveNewUserRightDTO.setPopUpFlag(false);

        // 查询新人活动优惠券
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        activityQueryParam.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
        if (CollectionUtil.isEmpty(activityInfoDTOList)) {
            log.error("RightsServiceImpl -> homeReceiveNewUserCoupon, activity is null, userPin={}", param.getUserPin());
            return receiveNewUserRightDTO;
        }

        // 获取弹窗信息
        ActivityInfoDTO activityInfoDTO = activityInfoDTOList.get(0);

        //根据活动领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setActivityId(activityInfoDTO.getActivityId());
        activityExecuteParam.setUserPin(param.getUserPin());
        activityExecuteParam.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
        activityExecuteParam.setClientIp(param.getIp());
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);

        // 标记新人活动优惠券领券+发送消息
        this.markNewUserCouponAndSendMsg(param.getUserPin());

        return receiveNewUserRightDTO;
    }

    @Override
    public ReceiveNewUserRightDTO homeReceiveNewUserCoupon(ReceiveNewUserRightsParam param) {

        ReceiveNewUserRightDTO receiveNewUserRightDTO = new ReceiveNewUserRightDTO();
        receiveNewUserRightDTO.setPopUpFlag(false);
        // 珂瑶需求，发送定向新优惠券 https://joyspace.jd.com/pages/JkbPAsZIRiFB5RZAdckb
        sendCouponForDirectionalDiag(param);
        return sendNewUserCouponByActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType(),param,receiveNewUserRightDTO);
    }

    private ReceiveNewUserRightDTO sendNewUserCouponByActivityType(Integer activityType, ReceiveNewUserRightsParam param, ReceiveNewUserRightDTO receiveNewUserRightDTO) {
        // 判断是否满足发券逻辑
        Boolean judgeSendCouponResult = couponInfoService.judgeSendCoupon(param.getUserPin());
        Boolean newUserWhiteSwich = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, ConfigConstants.NEW_USER_WHITE_SWICHE, param.getUserPin());

        if (!judgeSendCouponResult && !newUserWhiteSwich) {
            return receiveNewUserRightDTO;
        }

        // 查询新人活动优惠券
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        activityQueryParam.setActivityType(activityType);
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
        if (CollectionUtil.isEmpty(activityInfoDTOList)) {
            log.error("RightsServiceImpl -> homeReceiveNewUserCoupon, activity is null, userPin={}", param.getUserPin());
            return receiveNewUserRightDTO;
        }
        // 获取弹窗信息
        ActivityInfoDTO activityInfoDTO = activityInfoDTOList.get(0);

        // 构建弹窗信息
        alertWindowInfo(activityInfoDTO, param.getUserPin(),receiveNewUserRightDTO);
        //未被标记领取失败时弹窗
        String cacheKey = NEW_USER_ACTIVITY_EXECUTE + param.getUserPin();

        //根据活动领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setActivityId(activityInfoDTO.getActivityId());
        activityExecuteParam.setUserPin(param.getUserPin());
        activityExecuteParam.setActivityType(activityType);
        activityExecuteParam.setClientIp(param.getIp());
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
        if (Objects.isNull(activityResultDTO) || !"200".equals(activityResultDTO.getCode())) {
            jimRedisService.set(cacheKey, "executeFailed");
            log.error("RightsServiceImpl->homeReceiveNewUserCoupon, execute error, userPin={}，activityResultDTO={}", param.getUserPin(), JsonUtil.toJSONString(activityResultDTO));
            Profiler.businessAlarm(UmpCustomKeyConstant.HOME_NEW_USER_COUPON_RECEIVE_ERROR, String.format("首页领取新用户活动优惠券异常，traceId=%s", MDC.get(SystemConstant.RX_LOGID)));
            return receiveNewUserRightDTO;
        }

        // 标记新人活动优惠券领券+发送消息
        this.markNewUserCouponAndSendMsg(param.getUserPin());
        log.info("RightsServiceImpl->homeReceiveNewUserCoupon, execute error, userPin={}，receiveNewUserRightDTO={}", param.getUserPin(), JsonUtil.toJSONString(receiveNewUserRightDTO));
        return receiveNewUserRightDTO;
    }

    private ReceiveNewUserRightDTO alertWindowInfo(ActivityInfoDTO activityInfoDTO, String userPin,ReceiveNewUserRightDTO receiveNewUserRightDTO) {

        if (CollectionUtil.isNotEmpty(activityInfoDTO.getPopWindowImages())) {
            receiveNewUserRightDTO.setWindowPicUrl(Objects.nonNull(activityInfoDTO.getPopWindowImages().get(0))
                    ? activityInfoDTO.getPopWindowImages().get(0).getImageUrl() : null);
            receiveNewUserRightDTO.setWindowJumpUrl(Objects.nonNull(activityInfoDTO.getPopWindowImages().get(0))
                    ? activityInfoDTO.getPopWindowImages().get(0).getH5Url() : null);
        }

        //未被标记领取失败时弹窗
        String cacheKey = NEW_USER_ACTIVITY_EXECUTE + userPin;
        if (StringUtil.isBlank(jimRedisService.get(cacheKey)) && Objects.nonNull(receiveNewUserRightDTO.getWindowJumpUrl())
                && Objects.nonNull(receiveNewUserRightDTO.getWindowPicUrl())) {
            receiveNewUserRightDTO.setPopUpFlag(true);
        }
        return receiveNewUserRightDTO;
    }

    private boolean sendCouponForDirectionalDiag(ReceiveNewUserRightsParam param) {
        String userPin = param.getUserPin();
        // 灌真实的优惠券
        Object object = newUserService.judgeIsNewUserAndSendCoupon( userPin,  "DirectionalDiag");
        log.error("RightsServiceImpl -> sendCouponForDirectionalDiag,userPin={},object={}", param.getUserPin(),object);
        return (boolean) object;
    }

    /**
     * 场景：医生主页展示优惠卷
     * 查询主站所有展示优惠卷，但是其中一部分卷需要指定条件展示，在运营端配置条件
     * 比如定向人群才展示
     * 技术方案：方案1：查询主站，再查询优惠卷条件进行过滤, 把不能展示给用户的排除掉，只能做排除方式 ,因为运营端一个卷配置多个活动，行不同！！！！
     * 方案2：查询主站，再查询优惠卷条件进行过滤
     * 定向人群包括：
     * ①诊后患者：有已完成的诊后管理订单的患者
     * ②诊后患者-非新：有已完成诊后管理订单的患者,且产生过以下类型问诊单的患者
     * ③诊后患者-新：有已完成诊后管理订单的患者,且未产生过以下类型问诊单的患者
     */
    @Override
    public Set<Long> getUserNotFindActivityCoupon(String userPin, String doctorPin, Long doctorId, Map<Integer, Set<Long>> batchIdMap){
        try {
            if(batchIdMap == null || batchIdMap.isEmpty()){
                logger.info("RightsServiceImpl->getUserNotFindActivityCoupon,batchIdActivityCoupon is null");
                return null;
            }
            if(doctorPin == null && doctorId != null){
                DoctorDetailClientParam clientParam = new DoctorDetailClientParam();
                clientParam.setDoctorId(doctorId);
                clientParam.setBusinessMode(BusinessModeEnum.PUBLIC_DOMAIN.getCode());
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(clientParam, new NhpClientInfo());
                doctorPin = doctorBaseInfoClientDTO.getPin();
            }
            if(StringUtil.hasBlank(doctorPin)){
                logger.info("RightsServiceImpl->getUserNotFindActivityCoupon,doctorPin is null");
                return null;
            }
            //获取所有活动的优惠卷，然后排除掉符合用户的，剩下的就是需要排除掉的优惠卷，可以解决同一个优惠卷在多个活动配置
            Set<Long> allBatchId = new HashSet<>();
            batchIdMap.forEach((key, value)->{
                if(value != null) {
                    allBatchId.addAll(value);
                }
            });
            if(StringUtil.isBlank(userPin)){
                return allBatchId;
            }
            WhetherHaveOrderRightsDTO whetherHaveOrderRightsDTO = new WhetherHaveOrderRightsDTO();
            whetherHaveOrderRightsDTO.setUserPin(userPin);
            whetherHaveOrderRightsDTO.setDoctorPin(doctorPin);
            whetherHaveOrderRightsDTO.setDiagType(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
            Boolean result = firstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(whetherHaveOrderRightsDTO);
            //如果result 是false的时候表明用户已经有诊后的单了，所有用户要展示诊后活动的优惠卷
            if(!result){
                Set<Long> afterDiagAtivityTypeSet = batchIdMap.get(AFTER_DIAG_ACTIVITY_TYPE);
                if(CollectionUtil.isNotEmpty(afterDiagAtivityTypeSet)) {
                    allBatchId.removeAll(afterDiagAtivityTypeSet);
                }
                Boolean newUser = isNewUser(userPin);
                if(newUser){
                    Set<Long> afterDiagAtivityTypeNewSet = batchIdMap.get(AFTER_DIAG_ACTIVITY_TYPE_NEW_USER);
                    if(CollectionUtil.isNotEmpty(afterDiagAtivityTypeNewSet)) {
                        allBatchId.removeAll(afterDiagAtivityTypeNewSet);
                    }
                } else {
                    Set<Long> afterDiagAtivityTypeOldSet = batchIdMap.get(AFTER_DIAG_ACTIVITY_TYPE_OLD_USER);
                    if(CollectionUtil.isNotEmpty(afterDiagAtivityTypeOldSet)) {
                        allBatchId.removeAll(afterDiagAtivityTypeOldSet);
                    }
                }
            }
            logger.info("RightsServiceImpl->getUserNotFindActivityCoupon,allBatchId={}", JsonUtil.toJSONString(allBatchId));
            return allBatchId;
        } catch (Throwable e) {
            //目前上有不需要关心异常，不能因为这个医生列表和详情页出不来
            logger.error("RightsServiceImpl->getUserNotFindActivityCoupon,error", e);
        }
        return null;
    }
    /**
     * 通过活动获取优惠卷ID
     */
    @Override
    public Map<Integer, Set<Long>> getActivityCoupon(){
        try {
            Map<Integer, Set<Long>> couponTemplateDTOMap = new HashMap<>();
            //获取当前日志ID
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String nhpTraceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            Map<Integer, CompletableFuture<Set<Long>>> futureMap = new HashMap<>();
            List<Integer> activityTypeList = new ArrayList<>();
            activityTypeList.add(AFTER_DIAG_ACTIVITY_TYPE);
            activityTypeList.add(AFTER_DIAG_ACTIVITY_TYPE_NEW_USER);
            activityTypeList.add(AFTER_DIAG_ACTIVITY_TYPE_OLD_USER);
            activityTypeList.add(DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER104);
            activityTypeList.add(DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER105);
            activityTypeList.add(DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER106);
            activityTypeList.add(DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER110);
            activityTypeList.add(DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER111);
            activityTypeList.add(DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER112);
            activityTypeList.add(DIREACTION_DIAG_ACTIVITY_TYPE_NEW_USER113);
            //本需求由于时间问题未来得及要求卓哥增加批量查询，适合时间换接口+活动ID配置化
            for (Integer type : activityTypeList) {
                CompletableFuture<Set<Long>> future = CompletableFuture.supplyAsync(() -> {
                    try {
                        if (StringUtil.isNotBlank(logId)) {
                            MDC.put(SystemConstant.RX_LOGID, logId);
                        }
                        if (StringUtil.isNotBlank(nhpTraceLogId)) {
                            MDC.put(SystemConstant.NHP_TRACE_LOGID, nhpTraceLogId);
                        }
                        //1、根据活动类型查询当前活动信息
                        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
                        activityQueryParam.setActivityType(type);
                        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
                        if(CollectionUtil.isEmpty(activityInfoDTOList)){
                            return null;
                        }
                        //2、获取优惠卷列表
                        List<CouponTemplateDTO> couponTemplateDTOList = activityInfoDTOList.get(0).getCouponTemplates();
                        if(CollectionUtil.isEmpty(couponTemplateDTOList)){
                            return null;
                        }
                        return couponTemplateDTOList.stream().map(item -> item.getBatchId()).collect(Collectors.toSet());
                    } catch (Throwable e) {
                        logger.error("RightsServiceImpl->getUserNotFindActivityCoupon,error", e);
                        return null;
                    }
                }, threadPoolTaskExecutor);
                futureMap.put(type, future);
            }
            futureMap.forEach((key, value)->{
                try {
                    Set<Long> couponTemplateDTOList = value.get();
                    if(CollectionUtil.isNotEmpty(couponTemplateDTOList)) {
                        couponTemplateDTOMap.put(key, couponTemplateDTOList);
                    }
                } catch (Throwable e) {
                    logger.error("RightsServiceImpl->getUserNotFindActivityCoupon,error", e);
                }
            });
            logger.info("RightsServiceImpl->getActivityCoupon,couponTemplateDTOMap={}", JsonUtil.toJSONString(couponTemplateDTOMap));
            return couponTemplateDTOMap;
        } catch (Throwable e) {
            logger.error("RightsServiceImpl->getActivityCoupon,error", e);
            return null;
        }
    }

    /**
     * 领取用户权益
     *
     * @param userRightsParam userRightsParam
     * @return {@link Boolean}
     */
    @Override
    public ReceiveRightResultDTO receiveUserRights(ReceiveUserRightsParam userRightsParam) {
        //1、查询用户领取信息
        UserReceiveBO userReceiveBo = queryUserReceiveBo(userRightsParam.getUserPin());
        //2、若已经领取过优惠券则返回已领取信息
        if(Boolean.TRUE.equals(userReceiveBo.getHasReceiveHistory())){
            ReceiveRightResultDTO receiveRightResultDTO = new ReceiveRightResultDTO();
            receiveRightResultDTO.setCode(HAS_RECEIVE_CODE);
            return receiveRightResultDTO;
        }
        //3、未领取领取优惠券
        ReceiveRightResultDTO receiveRightResultDTO = doReceiveRights(userReceiveBo.getNewUser(),userRightsParam);
        if(EXECUTE_SUCCESS_CODE.equals(receiveRightResultDTO.getCode())||PART_SUCCESS_CODE.equals(receiveRightResultDTO.getCode())){
            logger.info("RightsServiceImpl -> receiveUserRights  receiveCode={}",receiveRightResultDTO.getCode());
            //如果全部领券成功或部分领券成功。区分新用户标记时间、老用户标记时间
            Integer markTime = getMarkTime(userReceiveBo.getNewUser());
            markAndSendMsg(userRightsParam.getUserPin(), markTime, userReceiveBo.getNewUser(), NEW_VERSION);
            //领取成功设置 已领取 缓存
            String cacheKey = FOLLOW_UP_RECEIVE_CACHE_KEY+userRightsParam.getUserPin();
            if(FrontConstant.PRODUCTION_ENV.equals(env)) {
                jimRedisService.setEx(cacheKey, "True", markTime, TimeUnit.DAYS);
            } else {
                jimRedisService.setEx(cacheKey, "True", markTime, TimeUnit.MINUTES);
            }
        }
        return receiveRightResultDTO;
    }

    /**
     * 是否已经领取过权益，以及对应的券信息
     *
     * @param userPin 用户PIN
     * @return {@link Boolean}
     */
    @Override
    public ReceiveUserRightDTO receivedRightsHistory(String userPin) {
        //1、查询用户领取信息
        UserReceiveBO userReceiveBo = queryUserReceiveBo(userPin);
        //2、根据用户群体获取活动类型
        Integer activityType = queryActivityType(userReceiveBo.getNewUser());
        //3、根据是否领取过查询对应信息
        ReceiveUserRightDTO userRightDTO = new ReceiveUserRightDTO();
        if(userReceiveBo.getHasReceiveHistory()) {
            //领取过展示最近一次领取的礼包
            //1、根据活动类型和pin查询最近一次活动信息
            ActivityAttendDetailQueryParam activityAttendDetailQueryParam = new ActivityAttendDetailQueryParam();
            activityAttendDetailQueryParam.setActivityType(activityType);
            activityAttendDetailQueryParam.setUserPin(userPin);
            List<ActivityAttendDetailDTO> activityAttendDetailDTOList = deductionInfoRpc.getActivityAttendDetail(activityAttendDetailQueryParam);
            //2、获取活动对应优惠券信息
            List<FollowUpCouponDTO> followUpCouponDTOList = new ArrayList<>();
            if(CollectionUtil.isNotEmpty(activityAttendDetailDTOList)){
                activityAttendDetailDTOList.forEach(activityAttendDetailDTO -> {
                    //3、Json数据转换
                    List<Map<String, Object>> couponDataList = activityAttendDetailDTO.getResultData();
                    followUpCouponDTOList.addAll(buildFollowUpCouponDTO(couponDataList));
                });
            }
            userRightDTO.setFollowUpCouponDTOList(followUpCouponDTOList);
            userRightDTO.setButtonUp(Boolean.FALSE);
        }else {
            //没领取过展示可领取优惠卷信息
            //1、根据活动类型查询当前活动信息
            ActivityQueryParam activityQueryParam = new ActivityQueryParam();
            activityQueryParam.setActivityType(activityType);
            List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
            //2、获取活动对应优惠券信息
            List<FollowUpCouponDTO> followUpCouponDTOList = new ArrayList<>();
            if(CollectionUtil.isNotEmpty(activityInfoDTOList)){
                //3、获取优惠卷列表
                List<CouponTemplateDTO> couponTemplateDTOList = activityInfoDTOList.get(0).getCouponTemplates();
                followUpCouponDTOList.addAll(buildFollowUpCouponDTOList(couponTemplateDTOList));
            }
            userRightDTO.setFollowUpCouponDTOList(followUpCouponDTOList);
            userRightDTO.setButtonUp(Boolean.TRUE);
        }
        userRightDTO.setNewUser(userReceiveBo.getNewUser());
        return userRightDTO;
    }


    /**
     * 领取权益
     *
     * @param newUser         是否新用户
     * @param userRightsParam userRightsParam
     * @return {@link Boolean}
     */
    private ReceiveRightResultDTO doReceiveRights(Boolean newUser,ReceiveUserRightsParam userRightsParam){
        //1、根据用户群体获取活动类型
        Integer activityType = queryActivityType(newUser);
        //2、根据活动类型查询活动信息
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        activityQueryParam.setActivityType(activityType);
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
        logger.info("RightsServiceImpl -> doReceiveRights activityInfoDTOList:{}",activityInfoDTOList);
        if (CollectionUtils.isEmpty(activityInfoDTOList)) {
            logger.warn("RightsServiceImpl -> doReceiveRights 领取活动失败，根据活动类型：{} 没有查到对应的活动",activityType);
            ReceiveRightResultDTO receiveRightResultDTO = new ReceiveRightResultDTO();
            receiveRightResultDTO.setCode(NO_ACTIVITY_CODE);
            return receiveRightResultDTO;
        }
        ActivityInfoDTO activityInfoDTO = activityInfoDTOList.get(0);
        //3、根据活动领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setActivityId(activityInfoDTO.getActivityId());
        activityExecuteParam.setUserPin(userRightsParam.getUserPin());
        activityExecuteParam.setActivityType(activityType);
        activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
        //4、封装结果
        ReceiveRightResultDTO receiveRightResultDTO = new ReceiveRightResultDTO();
        receiveRightResultDTO.setCode(activityResultDTO.getCode());
        receiveRightResultDTO.setActivityId(activityResultDTO.getActivityId());
        receiveRightResultDTO.setActivityAttendId(activityResultDTO.getActivityAttendId());

        return receiveRightResultDTO;
    }

    /**
     * 根据新老用户查询活动类型
     *
     * @param newUser 新用户
     * @return {@link Integer}
     */
    private Integer queryActivityType(Boolean newUser) {
        return newUser ? NEW_ACTIVITY_TYPE : OLD_ACTIVITY_TYPE;
    }

    /**
     * 根据新老用户查询协议类型
     * @param newUser 新用户
     * @return {@link Integer}
     */
    private Long getOperateType(Boolean newUser){
        return newUser ? NEW_USER_OPERATE_TYPE : OLD_USER_OPERATE_TYPE ;
    }

    /**
     * 根据新老用户，获取标记再次领取时间
     *
     * @param newUser 新用户
     * @return {@link Integer}
     */
    private Integer getMarkTime(Boolean newUser) {
        Integer activityType = queryActivityType(newUser);
        ActivityTypeQueryParam activityTypeQueryParam = new ActivityTypeQueryParam();
        activityTypeQueryParam.setActivityTypeId(activityType);
        ActivityTypeDTO activityTypeDTO = deductionInfoRpc.getActivityType(activityTypeQueryParam);
        //为周期活动类型的时候获取周期时间
        if (PERIODIC_ACTIVITY_TYPE.equals(activityTypeDTO.getCyclicType())){
            return activityTypeDTO.getCyclicDays();
        }
        throw new BusinessException(AppBusinessErrorCode.NO_PERIODIC_ACTIVITY_TYPE_ERROR);
    }

    /**
     * 是否为新用户
     *
     * @param userPin userPin
     * @return {@link Boolean}
     */
    private Boolean isNewUser(String userPin){
        return rightsInfoExportRpc.isNewUser(userPin);
    }

    /**
     * 是否有过领取记录 区分新用户，老用户
     *
     * @param newUser 是否新用户
     * @param userPin userPin
     * @return {@link Boolean}
     */
    private Boolean queryIsReceive(Boolean newUser,String userPin){
        //根据新老用户获取对应协议类型
        Long operateType = getOperateType(newUser);
        //根据新老用户获取对应过期时间
        Integer activeDay = getMarkTime(newUser);
        return queryUserOperateMarkHistory(userPin, operateType, activeDay);
    }

    /**
     * 查询用户是否有曾经领过券的记录，基础查询
     *
     * @param userPin userPin
     * @param operateType     operateType
     * @param activeDays      activeDays
     * @return boolean        true - 有记录  false 没有记录
     */
    private boolean queryUserOperateMarkHistory(String userPin, Long operateType, Integer activeDays) {
        String cacheKey = FOLLOW_UP_RECEIVE_CACHE_KEY + userPin;
        //先从缓存中获取领取记录，缓存中只会保存 已领取 记录，若缓存中查到对应值，则返回领取过
        String result = jimRedisService.get(cacheKey);
        if (StringUtil.isBlank(result)) {
            //查询是否标记过，既领取过
            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setPin(userPin);
            userOperateMarkDTO.setOperateType(operateType);
            UserOperateMarkDTO operateResult = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
            if (Objects.nonNull(operateResult) && StringUtils.isNotEmpty(operateResult.getPin()) && Objects.nonNull(operateResult.getModified())) {
                //Date modifiedTime = operateResult.getModified();
                Date invalidTime = DateUtil.addDays(operateResult.getModified(), activeDays);
                if(!FrontConstant.PRODUCTION_ENV.equals(env)) {
                    //因为预发环境RPC查询出来的单位为分钟，为了方便测试
                    invalidTime = DateUtil.addMinutes(operateResult.getModified(), activeDays);
                }
                return DateUtil.compareDate(invalidTime, new Date()) > 0 ? Boolean.TRUE : Boolean.FALSE;
            }
            return Boolean.FALSE;
        }
        logger.info("RightServiceImpl -> queryUserOperateMarkHistory hit cache key,key={} result={}", cacheKey, result);
        return Boolean.TRUE;
    }

    /**
     * 标记优惠券和发送短信
     * @param userPin 用户pin
     * @param markTime 过期时间
     * @param isNewUser 是否是新用户
     */
    private void markAndSendMsg(String userPin, Integer markTime,Boolean isNewUser,Integer version) {
        //获取当前日志ID
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String nhpTraceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        List<CompletableFuture<Boolean>> futureList = new ArrayList<>();

        Boolean markAndSendMsgSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.MARK_AND_SEND_MSG_SWITCH,false);
        if(markAndSendMsgSwitch){
            //异步标记领取优惠券
            CompletableFuture<Boolean> cfMark =  CompletableFuture.supplyAsync(()-> {
                if (StringUtil.isNotBlank(logId)) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if(StringUtil.isNotBlank(nhpTraceLogId)){
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, nhpTraceLogId);
                }
                return markReceive(userPin, isNewUser, version);
            }, threadPoolTaskExecutor);
            futureList.add(cfMark);
        }

        //异步标记优惠券有效期
        CompletableFuture<Boolean> cfMarkCouponTime = CompletableFuture.supplyAsync(() -> {
            if (StringUtil.isNotBlank(logId)) {
                MDC.put(SystemConstant.RX_LOGID, logId);
            }
            if (StringUtil.isNotBlank(nhpTraceLogId)) {
                MDC.put(SystemConstant.NHP_TRACE_LOGID, nhpTraceLogId);
            }
            return markCouponTime(userPin, markTime, isNewUser, version);
        }, threadPoolTaskExecutor);
        futureList.add(cfMarkCouponTime);
        //异步发送短信
        CompletableFuture<Boolean> cfSendMsg =  CompletableFuture.supplyAsync(()-> {
            if (StringUtil.isNotBlank(logId)) {
                MDC.put(SystemConstant.RX_LOGID, logId);
            }
            if(StringUtil.isNotBlank(nhpTraceLogId)){
                MDC.put(SystemConstant.NHP_TRACE_LOGID, nhpTraceLogId);
            }
            return sendMsg(userPin);
        }, threadPoolTaskExecutor);
        futureList.add(cfSendMsg);
        futureList.forEach(future -> {
            try {
                future.get();
            } catch (BusinessException e) {
                logger.error("RightsServiceImpl -> receiveNewUserRights is businessError", e);
            } catch (Throwable e) {
                logger.error("RightsServiceImpl -> receiveNewUserRights is error", e);
            }
        });
    }

    @Override
    public void markNewUserCouponAndSendMsg(String userPin) {
        log.info("RightsServiceImpl->markNewUserCouponAndSendMsg->userPin={}", userPin);
        String whiteListStr = duccUtil.getStringConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.NEW_USER_NOT_RECEIVE_COUPON_WHITE_LIST,"{\"a\":[]}");
        Set<String> whiteList = JsonUtil.parseObject(whiteListStr, new TypeReference<Set<String>>(){});
        if(CollectionUtil.isNotEmpty(whiteList) && whiteList.contains(userPin)){
            // 表示不用走灌券逻辑
            return;
        }

        String logId = MDC.get(SystemConstant.RX_LOGID);
        String nhpTraceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        List<CompletableFuture<Boolean>> futureList = new ArrayList<>();
        //异步标记领取优惠券
        CompletableFuture<Boolean> cfMark =  CompletableFuture.supplyAsync(()-> {
            if (StringUtil.isNotBlank(logId)) {
                MDC.put(SystemConstant.RX_LOGID, logId);
            }
            if(StringUtil.isNotBlank(nhpTraceLogId)){
                MDC.put(SystemConstant.NHP_TRACE_LOGID, nhpTraceLogId);
            }
            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setPin(userPin);
            userOperateMarkDTO.setOperateType(MARK_RECEIVE_TYPE);
            userOperateMarkDTO.setAppEnum(APP_ENUM);
            userOperateMarkDTO.setSpare(SPARE);
            return userOperateMarkExportRpc.markRead(userOperateMarkDTO);
        }, threadPoolTaskExecutor);
        futureList.add(cfMark);
        //异步发送短信
        CompletableFuture<Boolean> cfSendMsg =  CompletableFuture.supplyAsync(()-> {
            if (StringUtil.isNotBlank(logId)) {
                MDC.put(SystemConstant.RX_LOGID, logId);
            }
            if(StringUtil.isNotBlank(nhpTraceLogId)){
                MDC.put(SystemConstant.NHP_TRACE_LOGID, nhpTraceLogId);
            }
            return sendMsg(userPin);
        }, threadPoolTaskExecutor);
        futureList.add(cfSendMsg);
        futureList.forEach(future -> {
            try {
                future.get();
            } catch (BusinessException e) {
                logger.error("RightsServiceImpl -> markNewUserCouponAndSendMsg is businessError", e);
            } catch (Throwable e) {
                logger.error("RightsServiceImpl -> markNewUserCouponAndSendMsg is error", e);
            }
        });
    }

    /**
     * 标记-领取优惠券
     * @param userPin
     */
    private Boolean markReceive(String userPin,Boolean isNewUser,Integer version) {
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        //兼容新老逻辑，老逻辑取21，新逻辑根据新老用户获取对应协议类型
        userOperateMarkDTO.setOperateType(OLD_VERSION.equals(version) ? MARK_RECEIVE_TYPE : getOperateType(isNewUser));
        userOperateMarkDTO.setAppEnum(APP_ENUM);
        userOperateMarkDTO.setSpare(SPARE);
        return userOperateMarkExportRpc.markRead(userOperateMarkDTO);
    }

    /**
     * 标记-优惠券有效期
     * @param userPin
     * @param markTime
     */
    private Boolean markCouponTime(String userPin, Integer markTime,Boolean isNewUser,Integer version) {
        UserOperateMarkDTO userOperateMarkTimeDTO = new UserOperateMarkDTO();
        userOperateMarkTimeDTO.setPin(userPin);
        //兼容新老逻辑，老逻辑取22，新逻辑根据新老用户获取对应协议类型
        userOperateMarkTimeDTO.setOperateType(OLD_VERSION.equals(version) ? MARK_COUPON_TIME_TYPE : getOperateType(isNewUser));
        userOperateMarkTimeDTO.setAppEnum(APP_ENUM);
        userOperateMarkTimeDTO.setSpare(SPARE);
        userOperateMarkTimeDTO.setTimeout((long) (markTime * 24 * 60 * 60));
        return userOperateMarkExportRpc.markRead(userOperateMarkTimeDTO);
    }

    /**
     * 发送短信
     * @param userPin
     */
    private Boolean sendMsg(String userPin) {
        String userPhone = nethpDiagInfoRpc.getMobileByPin(userPin);
        if (StringUtil.isNotBlank(userPhone)) {
            String cacheKey = String.format(SMS_REPEAT_UMP_KEY, userPin);
            if (Objects.nonNull(jimRedisService.get(cacheKey))) {
                logger.warn("RightsServiceImpl#sendMsg -> 短信重复发送 userPin={}, userPhone={}", userPin, userPhone);
                autoUmpUtil.businessAlarm(UmpKeyConstant.SMS_REPEAT_SEND_12081, "短信12081重复发送, userPin=" + userPin + " userPhone=" + userPhone);
            }
            Map<String, Object> param = new HashMap<>();
            param.put("userPhone", userPhone);
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("new_user");
            sendMessageData.setEventType("NEW_USER_REMIND");
            sendMessageData.setParam(param);
            sendMessageData.setBusinessId("front_msg_new_user_remind_sms");
            logger.info("RightsServiceImpl#sendMsg -> sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> smsResult = messageFrameUtil.senMsg(sendMessageData);
            logger.info("RightsServiceImpl#sendMsg -> sendResult={}", JsonUtil.toJSONString(smsResult));
            jimRedisService.setEx(cacheKey, "1", 2, TimeUnit.HOURS);
            return true;
        } else {
            logger.info("RightsServiceImpl#sendMsg -> 用户手机号未查询到 userPin={}", userPin);
            return false;
        }
    }

    /**
     * 复诊续方优惠券信息转换
     * @param couponTemplateDTOList
     * @return
     */
    private List<FollowUpCouponDTO> buildFollowUpCouponDTOList(List<CouponTemplateDTO> couponTemplateDTOList) {
        if(CollectionUtil.isEmpty(couponTemplateDTOList)){
            return new ArrayList<>();
        }
        return couponTemplateDTOList.stream().map(couponTemplateDTO -> {
            Double quota = couponTemplateDTO.getQuota();
            FollowUpCouponDTO followUpCouponDTO = new FollowUpCouponDTO();
            followUpCouponDTO.setValidityType(couponTemplateDTO.getValidityType());
            followUpCouponDTO.setEffectiveDays(couponTemplateDTO.getEffectiveDays());
            followUpCouponDTO.setValidityStartTime(couponTemplateDTO.getAbsValidityStartTime());
            followUpCouponDTO.setValidityEndTime(couponTemplateDTO.getAbsValidityEndTime());
            followUpCouponDTO.setCouponTitle(couponTemplateDTO.getCouponTitle());
            Double discount = couponTemplateDTO.getDiscount();
            followUpCouponDTO.setDiscount(discount);
            //如果是折扣类的卷，就计算出来折扣返回给前端
            if(couponTemplateDTO.getCouponStyle() != null && couponTemplateDTO.getCouponStyle().equals(3) && quota != null && discount != null && quota >0 && quota > discount){
                //计算出折扣
                double d = (quota - discount) / quota * 10;
                BigDecimal bigDecimal = new BigDecimal(d);
                d = bigDecimal.setScale(1, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().doubleValue();
                followUpCouponDTO.setDiscount(d);
            }
            followUpCouponDTO.setQuota(couponTemplateDTO.getQuota());
            followUpCouponDTO.setCouponStyle(couponTemplateDTO.getCouponStyle());
            followUpCouponDTO.setCouponType(couponTemplateDTO.getCouponType());
            followUpCouponDTO.setCouponKind(couponTemplateDTO.getCouponKind());
            followUpCouponDTO.setDelayDays(couponTemplateDTO.getDelayDays());
            return followUpCouponDTO;
        }).collect(Collectors.toList());
    }

    /**
     * 查询用户领取信息
     * @param userPin 用户pin
     * @return 新老用户、用户是否领取过优惠券
     */
    @Override
    public UserReceiveBO queryUserReceiveBo(String userPin) {
        //1、用户群体是新用户，老用户
        Boolean newUser = isNewUser(userPin);
        //2、是否有过领取记录
        Boolean hasReceiveHistory = queryIsReceive(newUser,userPin);
        //3、存储返回结果
        UserReceiveBO userReceiveBo = new UserReceiveBO();
        userReceiveBo.setNewUser(newUser);
        userReceiveBo.setHasReceiveHistory(hasReceiveHistory);
        logger.info("RightsServiceImpl -> queryUserReceiveBo newUser={} hasReceiveHistory={}",newUser,hasReceiveHistory);
        return userReceiveBo;
    }

    @Override
    public List<FollowUpCouponDTO> getCouponByActivityType(String userPin, Integer activityType) {
        ActivityAttendDetailQueryParam activityAttendDetailQueryParam = new ActivityAttendDetailQueryParam();
        activityAttendDetailQueryParam.setActivityType(activityType);
        activityAttendDetailQueryParam.setUserPin(userPin);
        List<ActivityAttendDetailDTO> activityAttendDetailDTOList = deductionInfoRpc.getActivityAttendDetail(activityAttendDetailQueryParam);
        //2、获取活动对应优惠券信息
        List<FollowUpCouponDTO> followUpCouponDTOList = new ArrayList<>();
        if(CollectionUtil.isNotEmpty(activityAttendDetailDTOList)){
            activityAttendDetailDTOList.forEach(activityAttendDetailDTO -> {
                //3、Json数据转换
                List<Map<String, Object>> couponDataList = activityAttendDetailDTO.getResultData();
                followUpCouponDTOList.addAll(buildFollowUpCouponDTO(couponDataList));
            });
        }
        return followUpCouponDTOList;
    }

    /**
     * Map转化
     * @param couponDataList 复诊续方优惠券List
     * @return 复诊续方优惠券DTO
     */
    private List<FollowUpCouponDTO> buildFollowUpCouponDTO(List<Map<String, Object>> couponDataList){
        List<FollowUpCouponDTO> followUpCouponDTOList = new ArrayList<>();
        if(CollectionUtil.isEmpty(couponDataList)){
            return followUpCouponDTOList;
        }
        //遍历List获取Map中对应字段
        couponDataList.forEach(couponData -> {
            FollowUpCouponDTO followUpCouponDTO = new FollowUpCouponDTO();
            Double quota = Double.valueOf(String.valueOf(couponData.get("quota")));
            followUpCouponDTO.setQuota(quota);
            followUpCouponDTO.setCouponKind(Integer.valueOf(String.valueOf(couponData.get("couponKind"))));
            Double discount = Double.valueOf(String.valueOf(couponData.get("discount")));
            followUpCouponDTO.setDiscount(discount);
            //如果是折扣类的卷，就计算出来折扣返回给前端
            if(couponData.get("style") != null && couponData.get("style").equals(3) && quota != null && discount != null && quota >0 && quota > discount){
                //计算出折扣
                double d = (quota - discount) / quota * 10;
                BigDecimal bigDecimal = new BigDecimal(d);
                d = bigDecimal.setScale(1, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().doubleValue();
                followUpCouponDTO.setDiscount(d);
            }
            followUpCouponDTO.setCouponStyle(Integer.valueOf(String.valueOf(couponData.get("style"))));
            followUpCouponDTO.setValidityStartTime(new Date((Long) couponData.get("beginTime")));
            followUpCouponDTO.setValidityEndTime(new Date((Long) couponData.get("endTime")));
            followUpCouponDTO.setCouponType(Integer.valueOf(String.valueOf(couponData.get("type"))));
            followUpCouponDTO.setCouponTitle(String.valueOf(couponData.get("couponTittle")));
            if(couponData.get("limitStr") != null) {
                followUpCouponDTO.setLimitStr(String.valueOf(couponData.get("limitStr")));
            }
            if(couponData.get("batchId") != null) {
                followUpCouponDTO.setBatchId(Long.valueOf(couponData.get("batchId").toString()));
            }
            if(couponData.get("couponId") != null) {
                followUpCouponDTO.setCouponId(Long.valueOf(couponData.get("couponId").toString()));
            }
            followUpCouponDTOList.add(followUpCouponDTO);
        });
        return followUpCouponDTOList;
    }

}
