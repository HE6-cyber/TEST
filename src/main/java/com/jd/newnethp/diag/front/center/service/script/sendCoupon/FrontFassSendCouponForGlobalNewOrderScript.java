package com.jd.newnethp.diag.front.center.service.script.sendCoupon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.*;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.medicine.inventory.export.param.CouponRightQueryParam;
import com.jd.newnethp.diag.common.exchange.rpc.DeductionInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckRequirementDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 根据sceneCode调用灌全站新优惠券的脚本 activityType=101
 * 新人判断底数大数据给推，是黑名单，不灌券的，然后实时监听问诊单事件，如果是视频问诊单的进行中已完成事件就写入黑名单
 * 新人服务：视频问诊判断是否是新人的脚本
 * @author liuxiaoye9
 */
public class FrontFassSendCouponForGlobalNewOrderScript extends SingletonScript {

    /**
     * 领取优惠券活动
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 根据活动类型查询活动信息
     */
    @Resource
    private DeductionInfoExportServiceRpc deductionInfoExportServiceRpc;

    /**
     * 缓存
     */
    @Resource
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSendCouponForGlobalNewOrderScript->入参为={}", JsonUtil.toJSONString(binding));
        // 判断场景和用户PIN是否为空
        if (Objects.isNull(binding.getVariable("sceneCode")) || Objects.isNull(binding.getVariable("userPin"))) {
            logger.error("FrontFassSendCouponForGlobalNewOrderScript->没有传sceneCode业务新人场景，不处理！");
            return null;
        }
        // 根据活动类型查询活动信息
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        Object object =  binding.getVariable("newUserCheckRequirementDTO");
        if (object instanceof String) {
            NewUserCheckRequirementDTO newUserCheckRequirementDTO = JSONObject.parseObject((String) object,NewUserCheckRequirementDTO.class);
            activityQueryParam.setActivityType(newUserCheckRequirementDTO.getActivityType());
        }
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoExportServiceRpc.getActivityByType(activityQueryParam);
        if(CollectionUtil.isEmpty(activityInfoDTOList)){
            return null;
        }
        // 增加每日发送的总数限制
        String cacheCountKey = "cacheCountForGlobalNewOrderKey_"+ FrontDateUtil.getStringFromDate(new Date());
        String cacheCount = jimRedisService.get(cacheCountKey);
        logger.info("FrontFassSendCouponForGlobalNewOrderScript-cacheCountKey={},->cacheCount={}",cacheCountKey,cacheCount);
        CouponRightQueryParam param1 = new CouponRightQueryParam();
        param1.setUserPin((String) binding.getVariable("userPin"));
        param1.setActivityTypeId(101);
        List<CouponRightDTO> couponRightDTOS = deductionInfoRpc.queryCouponRights(param1);
        logger.info("FrontFassSendCouponForGlobalNewOrderScript->用户={},,couponRightDTOS{}",(String) binding.getVariable("userPin"),JsonUtil.toJSONString(couponRightDTOS));
        if (CollectionUtil.isNotEmpty(couponRightDTOS)){
            // 当前时间
            Date date = new Date();
            // 过滤状态
            Map<Integer, List<CouponRightDTO>> couponMapList = couponRightDTOS.stream().
                    filter(coupon->Objects.equals(1,coupon.getCpuponStatus()) &&
                            DateUtil.compareDate(coupon.getCouponBeginTime(),date) < 1 &&
                            DateUtil.compareDate(coupon.getCouponEndTime(),date) > -1).collect(Collectors.groupingBy(CouponRightDTO::getActivityTypeId));
            if(MapUtils.isNotEmpty(couponMapList)){
                return null;
            }
        }
        if (StringUtil.isNotEmpty(cacheCount) && Integer.parseInt(cacheCount)>=500) {
            logger.warn("FrontFassSendCouponForGlobalNewOrderScript->今日发送优惠券数量超过500，不处理！");
            throw new BusinessException(AppBusinessErrorCode.MAX_SEND_COUPON_ERROR);
        }

        // 根据活动ID查relation参与活动的人
        ActivityRelationQueryDTO param = new ActivityRelationQueryDTO();
        param.setActivityId(activityInfoDTOList.get(0).getActivityId());
        Pagination<DeductionRelationDTO> deductionRelationDTOPagination = deductionInfoExportServiceRpc.getRelationByActivityId(param);
        Long spuId=null;
        if(null!=deductionRelationDTOPagination && CollectionUtil.isNotEmpty(deductionRelationDTOPagination.getData())){
            List<DeductionRelationDTO> deductionRelationDTOS = deductionRelationDTOPagination.getData();
            spuId = deductionRelationDTOS.get(0).getSpuId();
        }
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setUserPin((String) binding.getVariable("userPin"));
        activityExecuteParam.setActivityId(activityInfoDTOList.get(0).getActivityId());
        activityExecuteParam.setPatientId(spuId);
        // 不是医生创建的活动传2
        activityExecuteParam.setType(2);
        // 调用发送优惠券接口
        ActivityResultDTO activityResultDTO = deductionInfoRpc.receiveVirtualCoupon(activityExecuteParam);
        logger.info("FrontFassSendCouponForGlobalNewOrderScript-receiveVirtualCoupon->activityResultDTO={}", JsonUtil.toJSONString(activityResultDTO));
        if(null!=activityResultDTO && null!=activityResultDTO.getCode() && "0000".equals(activityResultDTO.getCode()) ){
            if (StringUtil.isNotEmpty(cacheCount)) {
                jimRedisService.incBy(cacheCountKey,1L) ;
            }else{
                jimRedisService.setEx(cacheCountKey,"1",30, TimeUnit.DAYS) ;
            }
            logger.info("FrontFassSendCouponForGlobalNewOrderScript-cacheCountKey={},->cacheCount1={}",cacheCountKey,cacheCount);
        }
        return activityResultDTO;
    }

}
