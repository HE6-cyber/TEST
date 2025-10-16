package com.jd.newnethp.diag.front.center.service.patient.hall.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallHandler;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.PhoneExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.VideoExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.PhoneV1Util;
import com.jd.newnethp.diag.front.center.service.utils.VideoUtil;
import com.jd.newnethp.in.diag.export.media.dto.CallRecordsDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 门诊大厅 问诊单状态取消 逻辑处理
 * https://cf.jd.com/pages/viewpage.action?pageId=777023261
 * @author liujiangshan1
 * @date 2022-04-08 10:07
 */
@Service
public class PatientHallHandlerImpl implements PatientHallHandler {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private MessageFrameUtil messageFrameUtil;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Autowired
    private PhoneExportRpc phoneExportRpc;

    @Autowired
    private VideoExportRpc videoExportRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Value("${spring.profiles.active}")
    private String env;

    /**
     * 门诊大厅-视频问诊286
     * 门诊大厅-电话问诊285
     * 门诊大厅-图文问诊309
     */
    private static final List<Integer> PATIENT_HALL_SCENE = Arrays.asList(286, 285, 309);

    /**
     * 优惠券活动类型
     */
    public static final Integer ACTIVITY_TYPE=7;

    /**
     * 2022-06-02 10:01:42
     */
    public static long INIT_SIME_STAMP=1654135302795L;

    @Override
    public boolean handlerOrderCancel(NethpDiagEventParam param) {
        logger.info("PatientHallHandlerImpl,处理门诊大厅问诊单取消事件");
        if(!Arrays.asList(FrontConstant.PATIENT_HALL_PHONE_SCENE,FrontConstant.PATIENT_HALL_VIDEO_SCENE).contains(param.getBusinessScene())){
            return true;
        }
        DiagQueryParam queryParam=new DiagQueryParam();
        queryParam.setDiagId(param.getDiagId());
        queryParam.setUserPin(param.getUserPin());
        DiagInfoDTO dto=orderServiceRpc.getNethpDiagInfoByDiagId(new NhpClientInfo(),queryParam);
        if(dto == null){
            return true;
        }
        //如果是超时未接诊
        if(!DiagOrderConstants.CANCEL_CODE_OUT_TIME_NOT_REPLY.equals(dto.getCancelReasonCode())){
            return true;
        }
        //发送优惠券 推送消息
        CouponTemplateDTO couponTemplateDTO=sendCoupon(dto);
        sendCouponMsg(dto,couponTemplateDTO);
        return false;
    }

    @Override
    public boolean handlerOrderFinish(NethpDiagEventParam param) {
        if(!Arrays.asList(FrontConstant.PATIENT_HALL_PHONE_SCENE,FrontConstant.PATIENT_HALL_VIDEO_SCENE).contains(param.getBusinessScene())){
            return true;
        }
        //是否正常结束
        JsfResult<String> checkNamalEnd=checkNormalEnd(param);
        logger.info("PatientHallHandlerImpl.handlerOrderFinish,判断的结果:{}", JsonUtil.toJSONString(checkNamalEnd));
        if(checkNamalEnd.isSuccess()){
            return true;
        }
        DiagQueryParam queryParam=new DiagQueryParam();
        queryParam.setDiagId(param.getDiagId());
        queryParam.setUserPin(param.getUserPin());
        DiagInfoDTO dto=orderServiceRpc.getNethpDiagInfoByDiagId(new NhpClientInfo(),queryParam);
        if(dto == null){
            return true;
        }
        //如果是患者 未接通，发送 退款提示，如果是医生未接通，发送优惠券和卡片
        if(AppBusinessErrorCode.VIDEO_ERROR_CALL_PATIENT.getCode().equals(checkNamalEnd.getCode())){
            sendFinishCouponMsg(dto,null,checkNamalEnd.getCode());
        }
        if(AppBusinessErrorCode.VIDEO_ERROR_CALL_DOCTOR.getCode().equals(checkNamalEnd.getCode())){
            //发送优惠券 推送消息
            CouponTemplateDTO couponTemplateDTO=sendCoupon(dto);
            if(couponTemplateDTO == null){
                return false;
            }
            sendFinishCouponMsg(dto,couponTemplateDTO,checkNamalEnd.getCode());
        }
        return true;
    }

    @Override
    public boolean cacheUserOrderScore(NethpDiagEventParam param) {
        try {
            if(!PATIENT_HALL_SCENE.contains(param.getBusinessScene())){
                return true;
            }
            String redisKey=env+RedisConstant.USER_SUBMIT_ORDER_SCORE_CACHE_KEY;
            logger.info("PatientHallHandlerImpl.cacheUserOrderScore,key:{},NethpDiagEventParam:{}",redisKey,JsonUtil.toJSONString(param));
            jimRedisService.zadd(redisKey, param.getEventTime().getTime(), JsonUtil.toJSONString(param));
            //如果超过500条，删除昨天以前的，并且防止每次大于500，都频繁删除
            Long recordCount=jimRedisService.zCard(redisKey);
            if(recordCount>500 && recordCount%500>=495 ){
                //删除超过一天的,jimRedisService 没有开放基于 分数删除的方法
                Set<String> itemList=jimRedisService.zRevRangeByScore(redisKey,INIT_SIME_STAMP,System.currentTimeMillis()-1*24*3600*1000);
                if(!CollectionUtil.isEmpty(itemList)){
                    jimRedisService.zRem(redisKey,itemList.toArray(new String[itemList.size()]));
                }
            }
        } catch (Exception e) {
            logger.error("PatientHallHandlerImpl.cacheUserOrderScore,error", e);
        }
        return true;
    }

    private boolean sendFinishCouponMsg(DiagInfoDTO dto, CouponTemplateDTO couponTemplateDTO, String callErrorCode) {
        if(couponTemplateDTO == null){
            logger.info("PatientHallHandlerImpl.sendFinishCouponMsg,优惠券模板为空");
            couponTemplateDTO=new CouponTemplateDTO();
        }
        Map<String, Object> param = new HashMap<>();
        param.put(MessageConstants.MSG_PARAM_DIAG_ID, dto.getPlatformDiagId());
        param.put(MessageConstants.MSG_PARAM_USER_PIN, dto.getUserPin());
        param.put(MessageConstants.MSG_PARAM_COUPON,couponTemplateDTO);
        param.put(MessageConstants.MSG_PARAM_CALL_ERROR,callErrorCode);
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent(MessageConstants.MSG_EVENT_DIAG);
        sendMessageData.setEventType(MessageConstants.MSG_EVENT_TYPE_FINISH_HALL);
        sendMessageData.setParam(param);
        sendMessageData.setBusinessId(MessageConstants.BUSINESS_ID_HALL_DIAG_ORDER_FINISH);
        Map<String, MessageSendResultData> ddResult = messageFrameUtil.senMsg(sendMessageData);
        return ddResult!=null && ddResult.values().size()>0;
    }

    public JsfResult<String> checkNormalEnd(NethpDiagEventParam param) {
        JsfResult<String> result=new JsfResult<>();
        result.setCode(DefaultErrorCode.SUCCESS.getCode());
        //如果有正常通话 超过1分钟的，则是正常结束。否则的话，找出 拒绝的记录，并把 pin 返回
        if(FrontConstant.PATIENT_HALL_PHONE_SCENE.equals(param.getBusinessScene())){
            //查询对应的视频接口记录
            List<CallRecordsDTO>  recordsDTOS=videoExportRpc.queryCallRecords(param.getUserPin(),param.getDiagId());
            //如果 ==null ，说明rpc有问题，如果是空EmptLit，则默认是医生原因关断
            if(recordsDTOS == null){
                logger.error("PatientHallHandlerImpl-checknamalEnd error,记录为空,diagId:{}",param.getDiagId());
                result.setCode(DefaultErrorCode.SUCCESS.getCode());
                return result;
            }
            if(recordsDTOS!=null && recordsDTOS.isEmpty()){
                result.setCode(AppBusinessErrorCode.VIDEO_ERROR_CALL_DOCTOR.getCode());
                return result;
            }
            CallRecordsDTO normalRecord=recordsDTOS.stream().filter(item->{
                return PhoneV1Util.checkRecordNormal(item) && PhoneV1Util.getPatientCallTime(item)>60000 && PhoneV1Util.getDoctorCallTime(item)>60000 ;
            }).findFirst().orElse(null);
            if(normalRecord != null){
                result.setCode(DefaultErrorCode.SUCCESS.getCode());
                return result;
            }
            //获取最后一条记录
            CallRecordsDTO errorRecord=recordsDTOS.stream().sorted((i1,i2)->{return i2.getCreated().compareTo(i1.getCreated());}).findFirst().get();
            //判断是否是未接通
            AppBusinessErrorCode businessErrorCode=PhoneV1Util.checkIsNotUp(errorRecord);
            if(businessErrorCode!=null){
                result.setCode(businessErrorCode.getCode());
                return result;
            }
            businessErrorCode=PhoneV1Util.checkWhoHangDown(errorRecord);
            if(businessErrorCode!=null){
                result.setCode(businessErrorCode.getCode());
                return result;
            }
            result.setCode(AppBusinessErrorCode.VIDEO_ERROR_CALL_PATIENT.getCode());
            return result;
        }
        if(FrontConstant.PATIENT_HALL_VIDEO_SCENE.equals(param.getBusinessScene())){
            //查询对应的视频接口记录
            List<CallRecordsDTO>  recordsDTOS=videoExportRpc.queryCallRecords(param.getUserPin(),param.getDiagId());
            //如果 ==null ，说明rpc有问题，如果是空EmptLit，则默认是医生原因关断
            if(recordsDTOS == null){
                logger.error("PatientHallHandlerImpl-checknamalEnd error,记录为空,diagId:{}",param.getDiagId());
                result.setCode(DefaultErrorCode.SUCCESS.getCode());
                return result;
            }
            if(recordsDTOS!=null && recordsDTOS.isEmpty()){
                result.setCode(AppBusinessErrorCode.VIDEO_ERROR_CALL_DOCTOR.getCode());
                return result;
            }
            CallRecordsDTO normalRecord=recordsDTOS.stream().filter(item->{
                return VideoUtil.checkRecordNormal(item) && VideoUtil.getPatientCallTime(item)>60000 && VideoUtil.getDoctorCallTime(item)>60000 ;
            }).findFirst().orElse(null);
            if(normalRecord != null){
                result.setCode(DefaultErrorCode.SUCCESS.getCode());
                return result;
            }
            //获取最后一条记录
            CallRecordsDTO errorRecord=recordsDTOS.stream().sorted((i1,i2)->{return i2.getCreated().compareTo(i1.getCreated());}).findFirst().get();
            //判断是否是未接通
            AppBusinessErrorCode businessErrorCode=VideoUtil.checkIsNotUp(errorRecord);
            if(businessErrorCode!=null){
                result.setCode(businessErrorCode.getCode());
                return result;
            }
            businessErrorCode=VideoUtil.checkWhoHangDown(errorRecord);
            if(businessErrorCode!=null){
                result.setCode(businessErrorCode.getCode());
                return result;
            }
            result.setCode(AppBusinessErrorCode.VIDEO_ERROR_CALL_PATIENT.getCode());
            return result;
        }
        return result;
    }

    /**
     * 发送消息
     * @param dto
     * @return
     */
    private boolean sendCouponMsg(DiagInfoDTO dto,CouponTemplateDTO couponTemplateDTO) {
        if(couponTemplateDTO == null){
            return true;
        }
        Map<String, Object> param = new HashMap<>();
        param.put(MessageConstants.MSG_PARAM_DIAG_ID, dto.getPlatformDiagId());
        param.put(MessageConstants.MSG_PARAM_USER_PIN, dto.getUserPin());
        param.put(MessageConstants.MSG_PARAM_COUPON,couponTemplateDTO);
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent(MessageConstants.MSG_EVENT_DIAG);
        sendMessageData.setEventType(MessageConstants.MSG_EVENT_TYPE_CANCEL_HALL);
        sendMessageData.setParam(param);
        sendMessageData.setBusinessId(MessageConstants.BUSINESS_ID_HALL_DIAG_ORDER_CANCEL);
        Map<String, MessageSendResultData> ddResult = messageFrameUtil.senMsg(sendMessageData);
        return ddResult!=null && ddResult.values().size()>0;
    }

    /**
     * 发送优惠券
     * @param dto
     */
    public CouponTemplateDTO sendCoupon(DiagInfoDTO dto) {
        //查询sku活动
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        activityQueryParam.setActivityType(ACTIVITY_TYPE);
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
        if (CollectionUtil.isEmpty(activityInfoDTOList)) {
            logger.error("PatientHallHandlerImpl -> sendCoupon error, activity is null,userPin:{}", dto.getUserPin());
            return null;
        }
        ActivityInfoDTO activityInfoDTO = activityInfoDTOList.get(0);
        //根据活动领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setUserPin(dto.getUserPin());
        activityExecuteParam.setActivityType(ACTIVITY_TYPE);
        activityExecuteParam.setClientIp(FrontConstant.EMPYT_STR);
        ActivityResultDTO activityResultDTO=deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
        if(activityResultDTO == null || !"200".equals(activityResultDTO.getCode())){
            logger.error("PatientHallHandlerImpl -> sendCoupon error, msg:{}",JsonUtil.toJSONString(activityResultDTO));
            return null;
        }
        return CollectionUtil.isEmpty(activityInfoDTO.getCouponTemplates())?null:activityInfoDTO.getCouponTemplates().get(0);
    }
}
