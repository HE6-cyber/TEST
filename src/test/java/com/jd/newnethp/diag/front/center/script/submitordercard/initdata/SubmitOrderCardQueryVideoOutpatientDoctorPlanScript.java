package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.SimpleSchedulePlanCacheDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.param.VideoOutpatientPlanCacheParam;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.scheduleplan.DoctorStoreExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 查询视频门诊的医生和排班信息
 * @author zhangkai317
 * @data 2025年01月09日
 */
public class SubmitOrderCardQueryVideoOutpatientDoctorPlanScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryVideoOutpatientDoctorPlanScript.class);
    @Autowired
    private DoctorStoreExportRpc doctorStoreExportRpc;

    // 两小时的毫秒数
    private static final long DIFF_MAX_TIMESTAMP = 2*60*60*1000;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Long skuId = paramVal.getSkuId();
        if(Objects.isNull(paramVal.getFirstDepartmentCode())){
            return null;
        }
        if(Objects.nonNull(skuId)){
            return null;
        }

        Map<String,Object> result = Maps.newConcurrentMap();

        try{
            VideoOutpatientPlanCacheParam videoOutpatientPlanCacheParam = new VideoOutpatientPlanCacheParam();
            videoOutpatientPlanCacheParam.setUserPin(paramVal.getUserPin());
            videoOutpatientPlanCacheParam.setTenantType(paramVal.getTenantType());
            videoOutpatientPlanCacheParam.setFirstDepartmentId(Integer.valueOf(String.valueOf(paramVal.getFirstDepartmentCode())));
            videoOutpatientPlanCacheParam.setSecondDepartmentId(Integer.valueOf(String.valueOf(paramVal.getDepartmentCode())));
            LocalDateTime startLocal = LocalDateTime.now();
            long nowTimestamp = startLocal.atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
            // 由于排班是按小时的，处理跨天的场景，所以当前时间加一小时为入参的结束日期
            LocalDateTime endLocal = startLocal.plusHours(1);
            String startDay = FrontDateUtil.localDateTimeFormat(startLocal, "yyyy-MM-dd");
            String endDay = FrontDateUtil.localDateTimeFormat(endLocal, "yyyy-MM-dd");
            videoOutpatientPlanCacheParam.setStartDay(startDay);
            videoOutpatientPlanCacheParam.setEndDay(endDay);
            List<SimpleSchedulePlanCacheDTO> videoOutpatientPlanCacheList = doctorStoreExportRpc.getVideoOutpatientPlanCache(videoOutpatientPlanCacheParam);
            if(CollectionUtil.isEmpty(videoOutpatientPlanCacheList)){
                return null;
            }
            SimpleSchedulePlanCacheDTO finalPlan = null;
            for(SimpleSchedulePlanCacheDTO v : videoOutpatientPlanCacheList){
                if(v.getCurrStock() > 0 && v.getTimeEnd().getTime() > nowTimestamp
                        && Objects.equals(12,v.getItemType()) && Objects.equals(1,v.getStatus())){
                    // 先计算一下与当前时间的差值
                    long diff = v.getTimeEnd().getTime()- nowTimestamp;
                    // 如果差值大于等于两个小时就是超出范围的，不需要
                    if(diff >= DIFF_MAX_TIMESTAMP){
                        continue;
                    }
                    // 如果暂存对象为空，赋值后跳过
                    if(Objects.isNull(finalPlan)){
                        finalPlan = v;
                        continue;
                    }
                    // 如果暂存对象的结束时间大于循环中的时间，证明暂存对象的可约时间不是最近，需要替换
                    if(finalPlan.getTimeEnd().getTime() > v.getTimeEnd().getTime()){
                        finalPlan = v;
                    }
                }
            }
            if(Objects.isNull(finalPlan)){
                return null;
            }
            result.put("recommendVideoDoctor",finalPlan);
        }catch (Exception e){
            logger.info("SubmitOrderCardQueryVideoOutpatientDoctorPlanScript-->error",e);
        }
        return result;
    }
}
