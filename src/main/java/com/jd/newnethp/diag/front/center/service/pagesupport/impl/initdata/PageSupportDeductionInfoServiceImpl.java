package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @Author zhangqi1011
 * @Date 2022/9/5 17:15
 * @PackageName:com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata
 * @ClassName: PageSupportDeductionInfoServiceImpl
 * @Description: 活动信息
 * @Version 1.0
 */
@Slf4j
@Service("pageSupportDeductionInfo")
public class PageSupportDeductionInfoServiceImpl implements PageSupportInitData {

    /**
     * beneficialJdPlusExportServiceRpc
     * 获取jd-plus 权益次数rpc
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * taskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private DuccUtil duccUtil;

    /**
     * 初始化数据
     *
     * @param pageSupportContext
     */
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        List<Integer> listConfig = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PLUS_BENEFITS_CENTER_ACTIVITY_TYPE_CONFIGURATION, Integer.class);
        log.info("PageSupportDeductionInfoServiceImpl -> initData, listConfig={}", JSON.toJSONString(listConfig));
        //线程去查看对应活动类型下是否存在有效活动
        List<CompletableFuture<Map<Integer/*活动类型*/, Boolean/*是否存在有效活动*/>>> futureList = new ArrayList<>();
        Map<Integer, Boolean> resultMap = new ConcurrentHashMap<>(4);
        listConfig.forEach(integer -> {
            ActivityQueryParam activityQueryParam = new ActivityQueryParam();
            activityQueryParam.setTenement(VenderIdEnum.JINGDONG.getTenantType());
            activityQueryParam.setActivityType(integer);
            CompletableFuture<Map<Integer, Boolean>> cf = CompletableFuture.supplyAsync(()-> getActivityMap(activityQueryParam), threadPoolTaskExecutor);
            futureList.add(cf);
        });

        //执行子线程
        futureList.forEach(future -> {
            try {
                Map<Integer, Boolean> result = future.get(500, TimeUnit.MILLISECONDS);
                resultMap.putAll(result);
            } catch (BusinessException e) {
                log.error("PageSupportDeductionInfoServiceImpl.initData is businessError", e);
            } catch (Throwable e) {
                log.error("PageSupportDeductionInfoServiceImpl.initData is error", e);
            }
        });

        log.info("PageSupportDeductionInfoServiceImpl -> initData, activityMap={}", JSON.toJSONString(resultMap));
        if (MapUtils.isEmpty(resultMap)){
            return;
        }
        for (Entry<Integer, Boolean> integerBooleanEntry : resultMap.entrySet()) {
            pageSupportContext.put(PageSupportConstant.EFFECTIVE_ACTIVITY + integerBooleanEntry.getKey(), integerBooleanEntry.getValue());
        }
        log.info("PageSupportDeductionInfoServiceImpl -> initData, pageSupportContext={}", JSON.toJSONString(pageSupportContext));

    }

    /**
     * 获取对应活动类型下 的活动id信息
     *
     * @param activityQueryParam
     * @return
     */
    private Map<Integer, Boolean> getActivityMap(ActivityQueryParam activityQueryParam) {
        MDC.put(SystemConstant.RX_LOGID, null);
        MDC.put(SystemConstant.NHP_TRACE_LOGID,null);
        Map<Integer, Boolean> resultMap = new HashMap<>(4);
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
        if (CollectionUtil.isEmpty(activityInfoDTOList)){
            // 方便测试
            resultMap.put(activityQueryParam.getActivityType(), Boolean.FALSE);
            return resultMap;
        }
        // 当前类型下-存在有效活动
        // 活动校验逻辑，plus权益活动一个活动类型只能配置一张券
        if (CollectionUtil.isEmpty(activityInfoDTOList) || Objects.isNull(activityInfoDTOList.get(0))
                || CollectionUtil.isEmpty(activityInfoDTOList.get(0).getCouponTemplates()) || activityInfoDTOList.get(0).getCouponTemplates().size() > 1) {
            log.info("PlusExchangeCheckRuleImpl->exchangeRule->activityInfo not satisfy requirement");
            resultMap.put(activityQueryParam.getActivityType(), Boolean.FALSE);
            return resultMap;
        }
        // 校验活动是否过期
        ActivityInfoDTO activityInfo = activityInfoDTOList.get(0);
        if (Objects.isNull(activityInfo.getDeadTime()) || activityInfo.getDeadTime() < System.currentTimeMillis()) {
            log.info("PlusExchangeCheckRuleImpl->exchangeRule->The activity has expired");
            resultMap.put(activityQueryParam.getActivityType(), Boolean.FALSE);
            return resultMap;
        }
        resultMap.put(activityQueryParam.getActivityType(), Boolean.TRUE);
        return resultMap;
    }

}
