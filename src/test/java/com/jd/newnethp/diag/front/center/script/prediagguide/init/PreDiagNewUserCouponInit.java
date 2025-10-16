package com.jd.newnethp.diag.front.center.script.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.front.center.common.enums.CouponActivityTypeEnum;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.rights.RightsService;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentMap;

public class PreDiagNewUserCouponInit extends SingletonScript {

    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;
    @Autowired
    private CouponInfoService couponInfoService;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    /**
     * 活动服务
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    @Resource
    private RightsService rightsService;

    /**
     * 是否标记过新人类型
     */
    private static final Long MARK_RECEIVE_TYPE = 21L;

    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        String pin = (String) binding.getVariable("userPin");
        PreDiagGuideBaseParam param = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_INIT_PARAM_KEY);
        if (Objects.isNull(pin)) {
            logger.info("PreDiagNewUserReceiveCouponInit userPin is null");
            return null;
        }

        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,false);
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON_RECEVIE_MARK,true);
        // 是新人
        Boolean newUser = rightsInfoExportRpc.isNewUser(pin);

        if(!newUser){
            return null;
        }
        Map<String, Object> dayParam = new HashMap<>();
        dayParam.put("tenantId", "JD8888");
        // 检查当前时间是否处于夜间时段内
        dayParam.put("type", "chechCurrentTimeAtNight");
        Map map = (Map) vegaService.executeScript("GetNightTimePeriod", dayParam);
        Boolean checked = (Boolean) map.get("result");
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_CHECK_NIGHT,checked);
        // 查询是否标记过领取新人券
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(pin);
        userOperateMarkDTO.setOperateType(MARK_RECEIVE_TYPE);
        UserOperateMarkDTO operateResult = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
        Map<String,Object> discountData = Maps.newHashMap();
        // 有过标记的，表示已经发过券了，这时候，不管白天黑夜都要看是不是新人
        if(Objects.nonNull(operateResult)){
            List<CouponTemplateDTO> newUserCouponList = couponInfoService.queryUsedNewUserCouponList(pin, "JD8888");
            if(CollectionUtil.isEmpty(newUserCouponList)){
                return context;
            }
            Date nowDate = new Date();
            // 判断10元的券和展示周期
            for(CouponTemplateDTO couponTemplateDTO : newUserCouponList){
                // 10元
                if(Objects.equals(couponTemplateDTO.getCouponKind(),1) // 限品类
                        && Objects.equals(couponTemplateDTO.getDiscount(),10D) // 减10元
                        && Objects.equals(couponTemplateDTO.getQuota(),19.9D)
                        && Objects.equals(couponTemplateDTO.getCouponStyle(),0) // 满减
                        && Objects.equals(couponTemplateDTO.getCouponType(),1) // 京券
                        && nowDate.getTime() < couponTemplateDTO.getAbsValidityEndTime().getTime()
                ){
                    discountData.put("couponKind",couponTemplateDTO.getCouponKind());
                    discountData.put("quota",couponTemplateDTO.getQuota());
                    discountData.put("discount",couponTemplateDTO.getDiscount());
                    discountData.put("couponStyle",couponTemplateDTO.getCouponStyle());
                    discountData.put("couponType",couponTemplateDTO.getCouponType());
                    discountData.put("date",couponTemplateDTO.getAbsValidityEndTime());
                    context.put(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,true);
                    break;
                }
            }
        }else{
            // 没有标记过的，夜间暂时不灌券，只有白天灌
            if(!checked){
                context.put(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON_RECEVIE_MARK,false);
                // 查询新人活动优惠券
                ActivityQueryParam activityQueryParam = new ActivityQueryParam();
                activityQueryParam.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
                List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
                //无新人活动直接返回
                if (CollectionUtil.isEmpty(activityInfoDTOList)) {
                    return context;
                }
                ActivityInfoDTO activityInfoDTO = activityInfoDTOList.get(0);
                //根据活动领取优惠券
                ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
                activityExecuteParam.setActivityId(activityInfoDTO.getActivityId());
                activityExecuteParam.setUserPin(pin);
                activityExecuteParam.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
                activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
                try{
                    ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
                    if (Objects.nonNull(activityResultDTO) && "200".equals(activityResultDTO.getCode())) {
                        // 标记新人活动优惠券领券+发送消息
                        rightsService.markNewUserCouponAndSendMsg(pin);
                        context.put(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,true);
                    }
                    List<CouponTemplateDTO> couponTemplates = activityInfoDTO.getCouponTemplates();
                    for(CouponTemplateDTO couponTemplateDTO : couponTemplates){
                        // 10元
                        if(Objects.equals(couponTemplateDTO.getCouponKind(),1) // 限品类
                                && Objects.equals(couponTemplateDTO.getDiscount(),10D) // 减10元
                                && Objects.equals(couponTemplateDTO.getQuota(),19.9D)
                                && Objects.equals(couponTemplateDTO.getCouponStyle(),0) // 满减
                                && Objects.equals(couponTemplateDTO.getCouponType(),1) // 京券
                        ){
                            discountData.put("couponKind",couponTemplateDTO.getCouponKind());
                            discountData.put("quota",couponTemplateDTO.getQuota());
                            discountData.put("discount",couponTemplateDTO.getDiscount());
                            discountData.put("couponStyle",couponTemplateDTO.getCouponStyle());
                            discountData.put("couponType",couponTemplateDTO.getCouponType());
                            discountData.put("date",couponTemplateDTO.getAbsValidityEndTime());
                            break;
                        }
                    }
                }catch (Exception e){

                }
            }
        }
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_JD_DOCTOR_NEW_USER_COUPON,discountData);
        return context;
    }
}
