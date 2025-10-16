package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.inventory.export.dto.CouponRightDTO;
import com.jd.medicine.inventory.export.param.CouponRightQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 批量查询虚拟券信息
 * @author zhangkai317
 * @data 2025年01月09日
 */
public class SubmitOrderCardBatchQueryActivityCouponScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardBatchQueryActivityCouponScript.class);

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        List<SubmitOrderCardInfo> sortedCardList = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_CONFIG,List.class);
        Set<Integer> activityTypeIds = Sets.newHashSet();
        for(SubmitOrderCardInfo s : sortedCardList){
            if(CollectionUtil.isNotEmpty(s.getActivityIdType())){
                activityTypeIds.addAll(s.getActivityIdType());
            }
        }
        if(CollectionUtil.isEmpty(activityTypeIds)){
            return null;
        }

        CouponRightQueryParam param = new CouponRightQueryParam();
        param.setUserPin(context.getUserPin());
        param.setActivityTypeIdList(Lists.newArrayList(activityTypeIds));
        List<CouponRightDTO> couponRightDTOS = deductionInfoRpc.queryCouponRights(param);
        if(CollectionUtil.isEmpty(couponRightDTOS)){
            return null;
        }
        // 当前时间
        Date date = new Date();
        // 过滤状态
        Map<Integer, List<CouponRightDTO>> couponMapList = couponRightDTOS.stream().
                filter(coupon->Objects.equals(1,coupon.getCpuponStatus()) &&
                        DateUtil.compareDate(coupon.getCouponBeginTime(),date) < 1 &&
                        DateUtil.compareDate(coupon.getCouponEndTime(),date) > -1).collect(Collectors.groupingBy(CouponRightDTO::getActivityTypeId));
        if(MapUtils.isEmpty(couponMapList)){
            return null;
        }
        Map<String,Object> result = Maps.newConcurrentMap();
        result.put("activityCouponMapList",couponMapList);
        return result;
    }

}
