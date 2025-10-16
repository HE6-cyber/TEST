package com.jd.newnethp.diag.front.center.service.patient.color.impl;


import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.dto.CouponRightDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.medicine.inventory.export.param.CouponRightQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.UserIdentityEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.CouponActivityDTO;
import com.jd.newnethp.diag.front.center.export.dto.CouponReceiveDTO;
import com.jd.newnethp.diag.front.center.export.dto.CouponRightInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.FictitiousActivityDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.CouponActivityParam;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.color.CouponActivityService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponMappingConfigVO;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jdh.rights.core.common.errorcode.BaseErrorCode;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Description: 优惠券活动处理
 * @Author liliting1
 * @Date 2022/8/22 2:07 下午
 */
@Service
public class CouponActivityServiceImpl implements CouponActivityService {

    @Resource
    private PatientPlusService patientPlusService;

    @Autowired
    private OrderRightsExportRpc orderRightsExportRpc;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(CouponActivityServiceImpl.class);

    /**
     * 判断用户身份
     * @param userPin
     * @return
     */
    private UserIdentityEnum judgeUserIdentity(String userPin){
        final Boolean plus = patientPlusService.isPlus(userPin);
        if (plus){
            return UserIdentityEnum.PLUS;
        }
        final Boolean newUser = orderRightsExportRpc.isNewUser(userPin);
        if(newUser){
            return  UserIdentityEnum.NEW_USER;
        }
        return UserIdentityEnum.OTHER;
    }

    @Override
    public CouponActivityDTO getCouponPopInfo(CouponActivityParam couponActivityParam) {
        CouponActivityDTO couponActivityDTO = new CouponActivityDTO();
         //1.获得用户身份
         UserIdentityEnum userIdentityEnum = judgeUserIdentity(couponActivityParam.getUserPin());
         //2.根据页面来源+租户+用户身份 从ducc获取活动类型等信息
        String jsonConfig =  duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USERIDENTITY_AND_COUPON_ACTIVITY_MAPPING);
        JSONObject jsonObject = JsonUtil.parseObject(jsonConfig);
        String key = userIdentityEnum.getType() + FrontConstant.UNDER_LINE +
                 couponActivityParam.getPageSource() + FrontConstant.UNDER_LINE + couponActivityParam.getTenantType();
        CouponMappingConfigVO couponMappingConfigVO = jsonObject.getObject(key,CouponMappingConfigVO.class);
        //3.判断用户是否操作过领取优惠券，操作过不再领取
        // 判断是否已领取过
        UserOperateMarkDTO query = new UserOperateMarkDTO();
        query.setPin(couponActivityParam.getUserPin());
        //1:医生 2:患者
        query.setAppEnum(2);
        query.setOperateType(couponMappingConfigVO.getOperatorType());
        query.setSpare(0L);
        if (userOperateMarkExportRpc.isRead(query)) {
            logger.info("CouponActivityServiceImpl-->getCouponPopInfo, 已领取过不再重复执行, query={}", JsonUtil.toJSONString(query));
            couponActivityDTO.setIsPop(false);
            return  couponActivityDTO;
        }
        //4.根据第2步获取的活动类型 获取 优惠券信息
        ActivityQueryParam param = new ActivityQueryParam();
        param.setTenement(couponActivityParam.getTenantType());
        param.setActivityType(couponMappingConfigVO.getActivityType());
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(param);
        if (CollectionUtils.isEmpty(activityInfoDTOList)) {
            logger.error("CouponActivityServiceImpl->getCouponPopInfo|活动未开启或者过期,param={}",param);
            throw new BusinessException(AppBusinessErrorCode.NFD_COUPON_ACTIVITY_CLOSE);
        }
        //5.领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setUserPin(couponActivityParam.getUserPin());
        activityExecuteParam.setActivityType(couponMappingConfigVO.getActivityType());
        activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
        logger.info("CouponActivityServiceImpl->getCouponPopInfo, executeMarketingActivity, executeResult={}", JsonUtil.toJSONString(activityResultDTO));
        if (activityResultDTO == null || !"200".equals(activityResultDTO.getCode())) {
            logger.error("CouponActivityServiceImpl->getCouponPopInfo,用户领取过优惠券！");
            couponActivityDTO.setIsPop(false);
            return  couponActivityDTO;
        }
        ActivityInfoDTO activityInfoDTO = activityInfoDTOList.get(0);
        final List<CouponTemplateDTO> couponTemplates = activityInfoDTO.getCouponTemplates();
        if (CollectionUtil.isEmpty(couponTemplates)){
            logger.error("CouponActivityServiceImpl->getCouponPopInfo|该活动类型没有优惠券信息,activityInfoDTO={}",JsonUtil.toJSONString(activityInfoDTO));
            throw new BusinessException(AppBusinessErrorCode.NFD_COUPON_ACTIVITY_CLOSE);
        }
        final CouponTemplateDTO couponTemplateDTO = couponTemplates.get(0);
        couponActivityDTO.setIsPop(true);
        couponActivityDTO.setValidityType(couponTemplateDTO.getValidityType());
        couponActivityDTO.setEffectiveDays(couponTemplateDTO.getEffectiveDays());
        couponActivityDTO.setActivityStartTime(couponTemplateDTO.getAbsValidityStartTime());
        couponActivityDTO.setActivityEndTime(couponTemplateDTO.getAbsValidityEndTime());
        couponActivityDTO.setTitle(couponTemplateDTO.getCouponTitle());
        Double discount = couponTemplateDTO.getDiscount();
        couponActivityDTO.setDiscount(discount);
        Double quota = couponTemplateDTO.getQuota();
        //6.如果是折扣券，就计算出来折扣
        if(couponTemplateDTO.getCouponStyle() != null && couponTemplateDTO.getCouponStyle().equals(3) && quota != null && discount != null && quota >0 && quota > discount){
            //计算出折扣
            double d = (quota - discount) / quota * 10;
            BigDecimal bigDecimal = new BigDecimal(d);
            d = bigDecimal.setScale(1, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().doubleValue();
            couponActivityDTO.setDiscount(d);
        }
        couponActivityDTO.setQuota(couponTemplateDTO.getQuota());
        couponActivityDTO.setCouponStyle(couponTemplateDTO.getCouponStyle());
        couponActivityDTO.setCouponType(couponTemplateDTO.getCouponType());
        couponActivityDTO.setCouponKind(couponTemplateDTO.getCouponKind());
        couponActivityDTO.setDelayDays(couponTemplateDTO.getDelayDays());
        couponActivityDTO.setBackGroundImageUrl(couponMappingConfigVO.getBackGroundImageUrl());
        //7.标记为已经领取
        markReceive(couponActivityParam.getUserPin(),couponMappingConfigVO.getOperatorType(),couponTemplateDTO);
        return couponActivityDTO;
    }

    /**
     * 根据活动ID查询活动详情并计算优惠券信息。(虚拟的)
     * @param couponActivityParam 活动参数，包括用户pin和活动ID。
     * @return FictitiousActivityDTO，包含优惠券的详细信息。
     */
    @Override
    public FictitiousActivityDTO queryActivityDetailByActivityId(CouponActivityParam couponActivityParam) {
        FictitiousActivityDTO fictitiousActivityDTO = new FictitiousActivityDTO();
        com.jd.medicine.inventory.export.dto.FictitiousActivityDTO fictitiousActivityDTO1 = deductionInfoRpc.queryActivityDetailByActivityId(couponActivityParam);
        if (null == fictitiousActivityDTO1) {
            logger.error("CouponActivityServiceImpl->queryActivityDetailByActivityId|活动未开启或者过期,couponActivityParam={}",JSONObject.toJSONString(couponActivityParam));
            throw new BusinessException(AppBusinessErrorCode.ACTIVITY_NO_THIS_DOCTOR_ERROR);
        }
        BeanUtil.copyProperties(fictitiousActivityDTO1,fictitiousActivityDTO);
        // 赋值提示信息和优惠券状态
        if(StringUtil.isNotBlank(fictitiousActivityDTO.getUserGroupLimitDesc()) && null!=fictitiousActivityDTO.getThresholdAmount() && CollectionUtil.isNotEmpty(fictitiousActivityDTO.getCanBeUsedDiagTypeStr())){
            List<String> activityWarmInfoList = new ArrayList<>();
            activityWarmInfoList.add(0,fictitiousActivityDTO.getUserGroupLimitDesc()+"，服务满"+fictitiousActivityDTO.getThresholdAmount()+"元可使用");
            activityWarmInfoList.add(1,"可使用服务类型包括："+String.join("、", fictitiousActivityDTO.getCanBeUsedDiagTypeStr())+"。在医生主页选择您需要的服务，下单时将会直接扣减，不支持与其他优惠券同时使用。");
            fictitiousActivityDTO.setActivityWarmInfoList(activityWarmInfoList);
        }

        // 赋值优惠券状态
        // 先判断活动是否过期
        if(null!=fictitiousActivityDTO.getDeadTime() && fictitiousActivityDTO.getDeadTime().compareTo(new Date())<0){
            fictitiousActivityDTO.setActivityStatus(3);
        }else{
            // 没过期
            fictitiousActivityDTO.setActivityStatus(2);
            if(null!=fictitiousActivityDTO.getLimitNum() && null!=fictitiousActivityDTO.getRecipientNum()){
                if(fictitiousActivityDTO.getLimitNum()>fictitiousActivityDTO.getRecipientNum()){
                    fictitiousActivityDTO.setActivityStatus(1);
                }
            }
        }
        // 如果用户PIN不为空  根据用户PIN查询该用户是否已经领取优惠券，返回给前端，用来判断是否弹窗
        if(fictitiousActivityDTO.getActivityStatus()==1 && StringUtil.isNotBlank(couponActivityParam.getUserPin()) && null!=couponActivityParam.getActivityId() ){
            CouponRightQueryParam param1 = new CouponRightQueryParam();
            param1.setUserPin(couponActivityParam.getUserPin());
            param1.setActivityId(couponActivityParam.getActivityId());
            List<CouponRightDTO> couponRightDTOS1 = deductionInfoRpc.queryCouponRights(param1);
            if (CollectionUtil.isNotEmpty(couponRightDTOS1)) {
                // 已领取了此活动类型的优惠券
                fictitiousActivityDTO.setActivityStatus(4);
            }
        }
        return fictitiousActivityDTO;
    }

    @Override
    public CouponReceiveDTO receiveVirtualCoupon(CouponActivityParam param) {
        if (Objects.isNull(param) || Objects.isNull(param.getDoctorId()) || Objects.isNull(param.getActivityId())){
            logger.error("CouponActivityServiceImpl.receiveVirtualCoupon|请求入参错误:{}",JsonUtil.toJSONString(param));
            throw new BusinessException(BaseErrorCode.ILLEGAL_ARG_ERROR);
        }
        ActivityExecuteParam executeParam = new ActivityExecuteParam();
        executeParam.setActivityId(param.getActivityId());
        executeParam.setUserPin(param.getUserPin());
        executeParam.setDoctorId(param.getDoctorId());
        //5.领取优惠券
        ActivityResultDTO dto = deductionInfoRpc.receiveVirtualCoupon(executeParam);
        CouponReceiveDTO couponReceiveDTO = new CouponReceiveDTO();
        if (Objects.nonNull(dto)){
            BeanUtil.copyProperties(dto,couponReceiveDTO);
        }
        return couponReceiveDTO;
    }

    /**
     * 查询优惠权益详情
     * @param param
     * @return
     */
    @Override
    public CouponRightInfoDTO queryCouponRightDetail(CouponActivityParam param) {
        if (Objects.isNull(param) || Objects.isNull(param.getCouponId())){
            logger.error("CouponActivityServiceImpl.queryCouponRightDetail|请求入参错误:{}",JsonUtil.toJSONString(param));
            throw new BusinessException(BaseErrorCode.ILLEGAL_ARG_ERROR);
        }
        CouponRightQueryParam queryParam = new CouponRightQueryParam();
        queryParam.setUserPin(param.getUserPin());
        queryParam.setCouponId(param.getCouponId());
        CouponRightDTO dto = deductionInfoRpc.queryCouponRightDetail(queryParam);
        if (Objects.nonNull(dto)){
            CouponRightInfoDTO infoDTO = new CouponRightInfoDTO();
            BeanUtil.copyProperties(dto,infoDTO);
            return infoDTO;
        }
        return null;
    }

    /**
     * 1-相对时间(取有效天数effectiveDays),0-绝对结束时间(到....时间为止，取absValidityEndTime),5-绝对时间(取开始时间absValidityStartTime和结束时间absValidityEndTime),
     * 6-相对开始时间（validityType=6，表示这张券是相对时间，取effectiveDays，但是相对时间存在延迟，即领到券后要间隔delayDays长度后才开始相对时间，因此要配合delayDays使用）
     * @param userPin
     * @param operateType
     * @param couponTemplateDTO
     * @return
     */
    private Boolean markReceive(String userPin,Long operateType,CouponTemplateDTO couponTemplateDTO) {
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setAppEnum(2);
        userOperateMarkDTO.setSpare(0l);
        long timeout = 0;
        try {
            if (1 == couponTemplateDTO.getValidityType()){
                //影响天数转成秒
                timeout = couponTemplateDTO.getEffectiveDays() * 24 * 60 * 60;
            }else if(0 == couponTemplateDTO.getValidityType() || 5 == couponTemplateDTO.getValidityType()){
                //影响天数转成秒
                timeout = TimeUtil.timeDifferce(couponTemplateDTO.getAbsValidityEndTime());
            }else if(6 == couponTemplateDTO.getValidityType() || 5 == couponTemplateDTO.getValidityType()) {
                timeout = couponTemplateDTO.getEffectiveDays() * 24 * 60 * 60 + couponTemplateDTO.getDelayDays() * 24 * 60 * 60;
            }
        }catch (Exception e){
            timeout = couponTemplateDTO.getEffectiveDays() * 24 * 60 * 60;
            logger.error("CouponActivityServiceImpl->markReceive|处理时间异常",e);
        }
        userOperateMarkDTO.setTimeout(timeout);
        return userOperateMarkExportRpc.markRead(userOperateMarkDTO);
    }

}