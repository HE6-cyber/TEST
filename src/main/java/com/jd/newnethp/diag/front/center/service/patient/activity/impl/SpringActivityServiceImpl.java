package com.jd.newnethp.diag.front.center.service.patient.activity.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.ActivityDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.SpringWishActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.UserActivityDoctorDataDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.WishInfoDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.front.center.service.patient.activity.SpringActivityService;
import com.jd.newnethp.diag.front.center.service.patient.activity.dto.UserActivityCacheData;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.ActivityCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.PatientUserOperateMarkServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.impl.UserOperateMarkDTOBuilder;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.FirstOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-01-18 10:38
 */
@Service
public class SpringActivityServiceImpl implements SpringActivityService {
    /**
     * ducc
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 用户操作标记
     */
    @Autowired
    private PatientUserOperateMarkServiceRpc patientUserOperateMarkServiceRpc;

    /**
     * 格式化
     */
    private static final String DATE_FORMAT_STR="yyyy-MM-dd HH:mm:ss";

    /**
     * 缓存前缀
     */
    public static final String CACHE_PRIFIX_KEY="spring_wish_";

    /**
     * 默认的租户id
     */
    public static final String DEFAULT_TENT_ID="JD8888";

    /**
     * 处理的问诊单类型
     */
    public static int HANDLER_DIAG_TYPE=10001;

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private FirstOrderRightsRpc firstOrderRightsRpc;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private Map<String, ActivityCheckRuleService> activityRoute;

    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Resource
    private DeductionInfoRpc deductionInfoRpc;
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Override
    public SpringWishActivityDTO getActivityInfo(String userPin) {
        SpringWishActivityDTO springWishActivityDTO=duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.SPRING_WISH_ACTIVITY_INFO,SpringWishActivityDTO.class,null);
        if(springWishActivityDTO == null){
            return null;
        }
        logger.info("SpringWishActivityDTO#getActivityInfo 获取的springWishActivityDTO:{}",JsonUtil.toJSONString(springWishActivityDTO));
        //设置时间判断
        Date startTime = DateUtil.parseDateWishDefault(springWishActivityDTO.getActivityStartTime(),null,DATE_FORMAT_STR);
        Date endTime = DateUtil.parseDateWishDefault(springWishActivityDTO.getActivityEndTime(),null,DATE_FORMAT_STR);
        springWishActivityDTO.setActivityStartTimestamp(startTime.getTime());
        springWishActivityDTO.setActivityEndTimestamp(endTime.getTime());
        logger.info("SpringWishActivityDTO#getActivityInfo dateTime:{},endTime:{}",startTime,endTime);
        if(System.currentTimeMillis()<startTime.getTime()){
            springWishActivityDTO.setNotStartStatus();
        }
        if(System.currentTimeMillis()>endTime.getTime()){
            springWishActivityDTO.setEndStatus();
        }
        if(System.currentTimeMillis()>=startTime.getTime() && System.currentTimeMillis()<=endTime.getTime()){
            springWishActivityDTO.setStartingStatus();
        }
        if(StringUtil.isEmpty(userPin)){
            return springWishActivityDTO;
        }
        //单独设置一下用户的标记
        springWishActivityDTO.setUserIsJoin(patientUserOperateMarkServiceRpc.isRead(UserOperateMarkDTOBuilder.builderWishQuery(userPin)));
        return springWishActivityDTO;
    }

    @Override
    public UserActivityDoctorDataDTO getUserActivityData(String userPin) {
        String cacheData=jimRedisService.get(CACHE_PRIFIX_KEY+userPin);
        if(StringUtil.isNotEmpty(cacheData)){
            return JsonUtil.parseObject(cacheData, UserActivityCacheData.class).getDtoData();
        }
        //开始构造数据
        UserActivityCacheData buildData=buildCacheData(userPin,HANDLER_DIAG_TYPE);
        if(buildData == null){
            //return null,防止没有的人频繁调用数据库，给个默认返回值
            buildData=new UserActivityCacheData().setDiagIdList(Collections.emptyList());
        }
        jimRedisService.setEx(CACHE_PRIFIX_KEY+userPin,JsonUtil.toJSONString(buildData),15L, TimeUnit.MINUTES);
        return buildData.getDtoData();
    }

    private UserActivityCacheData buildCacheData(String userPin, int diagType) {
        List<FirstOrderRightsDTO> data=firstOrderRightsRpc.getFirstOrderRights(userPin,diagType);
        if(CollectionUtil.isEmpty(data)){
            return null;
        }
        UserActivityCacheData cacheData=new UserActivityCacheData();
        List<Long> diagIdList=data.stream().map(FirstOrderRightsDTO::getDiagId).collect(Collectors.toList());
        List<String> doctorPinList=data.stream().sorted((i1,i2)->{return i2.getCreateTime().compareTo(i1.getCreateTime());}).map(FirstOrderRightsDTO::getDoctorPin).distinct().collect(Collectors.toList());
        List<ActivityDoctorInfoDTO> topDoctorList=new ArrayList<>(0);
        //取前三条就是最近的医生信息
        List<DoctorInfoClientDTO> doctorList=doctorSearchRpc.queryDoctorInfoByPinList(doctorPinList.subList(0,doctorPinList.size()>3?3:doctorPinList.size()),DEFAULT_TENT_ID);
        //如果查不到,再默认查一次,如果是服务有问题，则会抛出异常
        if(CollectionUtil.isEmpty(doctorList) && doctorPinList.size()>3){
            doctorList=doctorSearchRpc.queryDoctorInfoByPinList(doctorPinList.subList(3,doctorPinList.size()>6?6:doctorPinList.size()),DEFAULT_TENT_ID);
        }
        if(!CollectionUtil.isEmpty(doctorList)){
            topDoctorList=doctorList.stream().map(item->{
                ActivityDoctorInfoDTO dto=new ActivityDoctorInfoDTO();
                dto.setDoctorId(item.getId());
                dto.setDoctorPin(item.getPin());
                dto.setName(item.getDocName());
                dto.setHospitalName(item.getHospitalName());
                dto.setImageUrl(item.getDocHeadPic());
                dto.setSecondDepartId(item.getSecondDepartId());
                dto.setSecondDepartName(item.getSecondDepartName());
                dto.setTeacherTitle(item.getDocTitleName());
                return dto;}).collect(Collectors.toList());
        }
        //
        if(CollectionUtil.isEmpty(topDoctorList)){
            topDoctorList=new ArrayList<>(0);
        }
        cacheData.setDiagIdList(diagIdList);
        cacheData.setDtoData(new UserActivityDoctorDataDTO(topDoctorList,doctorPinList));
        return cacheData;
    }

    @Override
    public List<Long> filterUserDiagData(String userPin, List<String> doctorPinList) {
        logger.info("SpringActivityServiceImpl_filterUserDiagData,userPin:{},doctorPin:{}",userPin,doctorPinList);
        List<String> doctorPinServerList=null;
        List<Long> diagList=null;
        String cacheDataStr=jimRedisService.get(CACHE_PRIFIX_KEY+userPin);
        if(StringUtil.isNotEmpty(cacheDataStr)){
            UserActivityCacheData cacheData= JsonUtil.parseObject(cacheDataStr, UserActivityCacheData.class);
            doctorPinServerList=cacheData.getDtoData().getDoctPinList();
            diagList=cacheData.getDiagIdList();
        }else{
            List<FirstOrderRightsDTO> data=firstOrderRightsRpc.getFirstOrderRights(userPin,HANDLER_DIAG_TYPE);
            if(CollectionUtil.isEmpty(data)){
                return null;
            }
            diagList=data.stream().map(FirstOrderRightsDTO::getDiagId).collect(Collectors.toList());
            doctorPinServerList=data.stream().sorted((i1,i2)->{return i2.getCreateTime().compareTo(i1.getCreateTime());}).map(FirstOrderRightsDTO::getDoctorPin).distinct().collect(Collectors.toList());
        }
        //开始过滤
        if(CollectionUtil.isEmpty(doctorPinServerList)){
            return null;
        }
        //判断权限
        doctorPinServerList.retainAll(doctorPinList);
        logger.info("SpringActivityServiceImpl_filterUserDiagData,过滤后的list:{}",doctorPinServerList);
        if(doctorPinServerList.size()>=doctorPinList.size()){
            return diagList;
        }
        return null;
    }

    @Override
    public String getWishContentById(Integer wishId) {
        if(wishId == null){
            return null;
        }
        SpringWishActivityDTO springWishActivityDTO=duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.SPRING_WISH_ACTIVITY_INFO,SpringWishActivityDTO.class,null);
        if(springWishActivityDTO == null){
            return null;
        }
        return springWishActivityDTO.getWishList().stream().filter(item->{
            if(item.getId().equals(wishId)){
                return true;
            }
            return false;
        }).findFirst().orElse(new WishInfoDTO()).getContent();
    }

    @Override
    public ActivityItemDTO getActivity(String userPin) {

        String duccConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.MEDICAL_WORKERS_DAY_CONFIG, "");
        if(StringUtil.isBlank(duccConfig)){
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        //活动总配置
        ActivityDTO activityDTO = JsonUtil.parseObject(duccConfig, ActivityDTO.class);
        logger.info("getActivity activityDTO={}",JsonUtil.toJSONString(activityDTO));
        if(activityDTO == null){
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        //活动项配置
        Map<String, ActivityItemDTO> activityItem = activityDTO.getActivityItem();
        logger.info("getActivity activityDTO={}",JsonUtil.toJSONString(activityItem));
        //活动校验规则
        List<String> checkRules = activityDTO.getCheckRules();
        ActivityRules activityRules = activityDTO.getActivityRules();
        logger.info("getActivity rules={}",JsonUtil.toJSONString(checkRules));
        ActivityItemDTO activityItemDTO = null;
        for (String rule :checkRules){
            logger.info("getActivity rule={}",rule);
            activityItemDTO = activityItem.get(rule);
            activityItemDTO.setActivityRules(activityRules);
            ActivityCheckRuleService activityCheckRuleService = this.activityRoute.get(rule);
            Boolean checkRule = activityCheckRuleService.checkRule(userPin, activityDTO, activityItemDTO);
            logger.info("getActivity rule={},checkRule={}",rule,checkRule);
            if(!checkRule){
                return activityItemDTO;
            }
        }
        logger.info("getActivity activityItemDTO={}",JsonUtil.toJSONString(activityItemDTO));
        return activityItemDTO;
    }

    @Override
    public BlessingDTO getBlessing(String userPin) {

        //活动总配置
        String activityConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.MEDICAL_WORKERS_DAY_CONFIG, "");
        if(StringUtil.isBlank(activityConfig)){
            logger.info("getBlessing activityConfig is null userPin={}",userPin);
            return null;
        }
        ActivityDTO activityDTO = JsonUtil.parseObject(activityConfig, ActivityDTO.class);

        BlessingDTO blessingDTO = activityDTO.getBlessings();
        logger.info("getBlessing userPin={},blessingDTO={}",userPin,JsonUtil.toJSONString(blessingDTO));
        return blessingDTO;
    }

    @Override
    public Boolean sendActivityWish(String userPin,Integer blessingId,Long operateType,List<Long> diagIdList) {

        if(CollectionUtil.isEmpty(diagIdList)){
            logger.info("getActivity diagIdList is null userPin={}",userPin);
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }

        //活动总配置
        String activityConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.MEDICAL_WORKERS_DAY_CONFIG, "");
        if(StringUtil.isBlank(activityConfig)){
            logger.info("getActivity activityConfig is null userPin={}",userPin);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        ActivityDTO activityDTO = JsonUtil.parseObject(activityConfig, ActivityDTO.class);

        //校验活动
        checkActivity(userPin,activityDTO);

        BlessingDTO blessingDTO = activityDTO.getBlessings();
        if(blessingDTO == null){
            logger.info("getActivity blessingDTO is null userPin={}",userPin);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        List<BlessingItemDTO> blessings = blessingDTO.getBlessings();
        if(CollectionUtil.isEmpty(blessings)){
            logger.info("getActivity blessings is null userPin={}",userPin);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        String blessingValue =blessings.stream().filter(item->{
            if(item.getBlessingId().equals(blessingId)){
                return true;
            }
            return false;
        }).findFirst().orElse(new BlessingItemDTO()).getBlessingValue();

        for (Long diagId : diagIdList){
            sendMsg(activityDTO,userPin,blessingValue,diagId);
        }

        markRead(userPin,operateType,activityDTO);
        return true;
    }
    @Override
    public Boolean sendActivityCoupon(String userPin,Long operateType) {
        //活动总配置
        String activityConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.MEDICAL_WORKERS_DAY_CONFIG, "");
        if(StringUtil.isBlank(activityConfig)){
            logger.info("sendActivityCoupon activityConfig is null userPin={}",userPin);
            return true;
        }
        ActivityDTO activityDTO = JsonUtil.parseObject(activityConfig, ActivityDTO.class);
        ActivityCouponDTO activityCoupon = activityDTO.getActivityCoupon();
        Integer activityType = activityCoupon.getActivityType();
        String tenantType = activityCoupon.getTenantType();

        //判断用户是否领取过优惠券
        if(isRead(userPin,operateType)){
            logger.info("sendActivityCoupon activityConfig 已领过 userPin={}",userPin);
            return true;
        }

        //查询活动
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        activityQueryParam.setActivityType(activityType);
        activityQueryParam.setTenement(tenantType);
        //1.先根据活动类型查询活动信息
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
        if (CollectionUtil.isEmpty(activityInfoDTOList)){
            logger.error("sendActivityCoupon->该活动类型下没有活动信息,param={}",JsonUtil.toJSONString(activityQueryParam));
            throw new BusinessException(AppBusinessErrorCode.NFD_COUPON_ACTIVITY_CLOSE);
        }

        //领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setActivityType(activityType);
        activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
        activityExecuteParam.setUserPin(userPin);
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);

        if (activityResultDTO == null || !"200".equals(activityResultDTO.getCode())) {
            logger.error("sendActivityCoupon->优惠券领取失败(可能用户以及领取过),result={}",JsonUtil.toJSONString(activityResultDTO));
            return false;
        }else{
            markRead(userPin,operateType,activityDTO);
            return true;
        }
    }
    @Override
    public Boolean sendActivityRemind(String fileName) {
        boolean result = true;

        if(jimRedisService.exsits(fileName)){
            logger.info("sendActivityRemind second times fileName={}",fileName);
            return result;
        }
        jimRedisService.set(fileName,"have value");
        try {
            String encoding = "UTF-8";
            String pathname = "/home/export/App/newnethp-front.soa.jd.com/WEB-INF/classes/";
            File file = new File(pathname+fileName);
            logger.info("sendActivityRemind isFile={}",file.isFile());
            logger.info("sendActivityRemind exists={}",file.exists());
            if (file.isFile() && file.exists()){
                InputStreamReader read = new InputStreamReader(new FileInputStream(file), encoding);
                BufferedReader bufferedReader = new BufferedReader(read);
                String lineTxt = null;
                while ((lineTxt = bufferedReader.readLine()) != null) {
                    logger.info("sendActivityCoupon lineTxt={},fileName={}",lineTxt,fileName);
                    sendRemind(lineTxt);
                }
                read.close();
            }
        } catch (Throwable t) {
            logger.error("sendActivityRemind-> 消息发送失败", t);
            result = false;
        }
        jimRedisService.del(fileName);
        return result;
    }


    @Override
    public Boolean delCatch(String key) {
        String value = jimRedisService.get(key);
        if(StringUtil.isNotBlank(value)){
            jimRedisService.del(key);
        }
        return true;
    }

    private boolean sendMsg(ActivityDTO activityDTO,String userPin,String blessingValue,Long diagId) {
        boolean result = true;
        try {
            logger.info("SpringActivityServiceImpl#sendMsg->userPin={},diagId={},blessingValue={}", userPin,diagId, blessingValue);
            Map<String, Object> param = new HashMap<>();
            param.put(MessageConstants.MSG_PARAM_DIAG_EVENT, null);
            param.put("diagId", diagId);
            param.put("userPin", userPin);
            param.put("words", blessingValue);
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent(activityDTO.getEvent());
            sendMessageData.setEventType(activityDTO.getEventType());
            sendMessageData.setParam(param);
            logger.info("SpringActivityServiceImpl#sendMsg-> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("SpringActivityServiceImpl#sendMsg-> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("SpringActivityServiceImpl#sendMsg-> 消息发送失败", t);
            result = false;
        }
        return result;
    }

    public Boolean isRead(String userPin,Long operateType){
        //判断用户是否标记过
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        return userOperateMarkExportRpc.isRead(userOperateMarkDTO);
    }

    public void markRead(String userPin,Long operateType,ActivityDTO activityDTO){
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        try {
            Long timeOut = TimeUtil.timeDifferce(activityDTO.getActivityEndTime());
            logger.info("sendActivityCoupon timeOut={},userPin={}",timeOut,userPin);
            userOperateMarkDTO.setTimeout(timeOut);
        }catch (Exception e){

        }
        userOperateMarkExportRpc.markRead(userOperateMarkDTO);
    }


   public void sendRemind(String userPin){
       logger.info("sendActivityRemind userPin={}",userPin);
       Map<String, Object> param = new HashMap<>();
       param.put(MessageConstants.MSG_PARAM_DIAG_EVENT, null);
       param.put("userPin", userPin);
       SendMessageData sendMessageData = new SendMessageData();
       sendMessageData.setEvent("nhp_front_medical_workers_day_blessing_remind");
       sendMessageData.setEventType("send_medical_workers_day_blessing_remind");
       sendMessageData.setParam(param);
       logger.info("sendActivityRemind-> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
       Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
       logger.info("sendActivityRemind-> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
   }

   public void checkActivity(String userPin,ActivityDTO activityDTO){
       //活动项配置
       Map<String, ActivityItemDTO> activityItem = activityDTO.getActivityItem();
       List<String> checkRules = activityDTO.getCheckRules();
       for (String rule :checkRules){
           logger.info("getActivity rule={}",rule);
           ActivityCheckRuleService activityCheckRuleService = this.activityRoute.get(rule);
           Boolean checkRule = activityCheckRuleService.checkRule(userPin, activityDTO, activityItem.get(rule));
           logger.info("getActivity rule={},checkRule={}",rule,checkRule);
           if(!checkRule){
               if("isInActivityTime".equals(rule)){
                   throw new BusinessException(AppBusinessErrorCode.ACTIVITY_FINISH_ERROR);
               }else if("whetherParticipates".equals(rule)){
                   throw new BusinessException(AppBusinessErrorCode.ACTIVITY_HAVE_MARK_ERROR);
               }
           }
       }
   }



    public static void main(String[] args) throws Exception{


        //活动总配置
        String activityConfig = "{\n" +
                "    \"activityStartTime\":\"2022-8-12 12:00:00\",\n" +
                "    \"activityEndTime\":\"2022-8-15 12:30:00\",\n" +
                "    \"event\":\"nhp_front_medical_workers_day_blessing\",\n" +
                "    \"eventType\":\"send_medical_workers_day_blessing\",\n" +
                "    \"activityCoupon\":{\n" +
                "        \"activityType\":79,\n" +
                "        \"tenantType\":\"JD8888\"\n" +
                "    },\n" +
                "    \"checkRules\":[\n" +
                "        \"isBeforeActivityTime\",\n" +
                "        \"isInActivityTime\",\n" +
                "        \"whetherParticipates\",\n" +
                "        \"isHaveDoctor\"\n" +
                "    ],\n" +
                "    \"activityRules\":{\n" +
                "        \"item\":[\n" +
                "            \"1 活动结束时间为 2022年8月17日-2022年8月20日\",\n" +
                "            \"2 每个人仅可发送一次祝福\",\n" +
                "            \"3 活动对想为今年来的问诊\"\n" +
                "        ],\n" +
                "        \"title\":\"活动规则\"\n" +
                "    },\n" +
                "    \"blessings\":{\n" +
                "        \"blessings\":[\n" +
                "            {\n" +
                "                \"blessingId\":1,\n" +
                "                \"blessingKey\":\"祝福语一\",\n" +
                "                \"blessingValue\":\"这是祝福语一祝福语很长\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"blessingId\":2,\n" +
                "                \"blessingKey\":\"祝福语二\",\n" +
                "                \"blessingValue\":\"这是祝福语二祝福语很长\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"blessingId\":3,\n" +
                "                \"blessingKey\":\"祝福语三\",\n" +
                "                \"blessingValue\":\"这是祝福语三祝福语很长\"\n" +
                "            }\n" +
                "        ],\n" +
                "        \"title\":\"选择一条祝福语，送上对医生的感谢\"\n" +
                "    },\n" +
                "    \"activityItem\":{\n" +
                "        \"isBeforeActivityTime\":{\n" +
                "            \"title\":\"我为医生送祝福\",\n" +
                "            \"activityDescription\":\"https://img10.360buyimg.com/imagetools/jfs/t1/2650/30/20082/72304/62f6423aEc8fc0669/5e3fb5bb21c0905e.png\",\n" +
                "            \"activeStateDTO\":{\n" +
                "                \"activeStatus\":0,\n" +
                "                \"buttonDes\":\"看看其他医生\",\n" +
                "                \"description\":\"活动尚未开始，请在8月18~8月24日期间参加\"\n" +
                "            }\n" +
                "        },\n" +
                "        \"isInActivityTime\":{\n" +
                "            \"title\":\"我为医生送祝福\",\n" +
                "            \"activityDescription\":\"https://img10.360buyimg.com/imagetools/jfs/t1/2650/30/20082/72304/62f6423aEc8fc0669/5e3fb5bb21c0905e.png\",\n" +
                "            \"activeStateDTO\":{\n" +
                "                \"activeStatus\":1,\n" +
                "                \"buttonDes\":\"看看其他医生\",\n" +
                "                \"description\":\"活动已结束，下次早点来哦\"\n" +
                "            }\n" +
                "        },\n" +
                "        \"whetherParticipates\":{\n" +
                "            \"title\":\"我为医生送祝福\",\n" +
                "            \"activityDescription\":\"https://img10.360buyimg.com/imagetools/jfs/t1/2650/30/20082/72304/62f6423aEc8fc0669/5e3fb5bb21c0905e.png\",\n" +
                "            \"activeStateDTO\":{\n" +
                "                \"activeStatus\":2,\n" +
                "                \"buttonDes\":\"查看问诊优惠券\",\n" +
                "                \"description\":\"医生已收到您的祝福\"\n" +
                "            }\n" +
                "        },\n" +
                "        \"isHaveDoctor\":{\n" +
                "            \"title\":\"我为医生送祝福\",\n" +
                "            \"activityDescription\":\"https://img10.360buyimg.com/imagetools/jfs/t1/2650/30/20082/72304/62f6423aEc8fc0669/5e3fb5bb21c0905e.png\",\n" +
                "            \"activeStateDTO\":{\n" +
                "                \"activeStatus\":4,\n" +
                "                \"buttonDes\":\"查看其他医生\",\n" +
                "                \"description\":\"抱歉，您当前没有可祝福的医生\"\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "}";

        ActivityDTO activityDTO = JsonUtil.parseObject(activityConfig, ActivityDTO.class);
        System.out.println(JsonUtil.toJSONString(activityDTO));




//        String encoding = "UTF-8";
//        String pathname = "/home/export/App/newnethp-diag-review-center-web.jd.local/WEB-INF/classes/";
//        String pathname1 = "/Users/zhangshaodi/需求文档/test.txt";
//        String skuConfigFileName = "PreDiagSkuConfig.txt";
////        File file = new File(pathname+skuConfigFileName);
//        File file = new File(pathname1);
//        System.out.println(file.isFile());
//        System.out.println(file.exists());
//        if (file.isFile() && file.exists()){
//            InputStreamReader read = new InputStreamReader(new FileInputStream(file), encoding);
//            BufferedReader bufferedReader = new BufferedReader(read);
//            String lineTxt = null;
//            while ((lineTxt = bufferedReader.readLine()) != null) {
//
//                System.out.println(lineTxt);
//
//
//            }
//            read.close();
//        }
    }
}
