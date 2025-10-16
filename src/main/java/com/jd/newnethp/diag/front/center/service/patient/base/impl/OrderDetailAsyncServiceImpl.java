package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.OrderDetailAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.OrderDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Future;

/**
 * 异步查询订单详情模块数据
 * author zhangshaodi
 *
 * @date 2022/12/26 14:55
 */
@Slf4j
@Service
public class OrderDetailAsyncServiceImpl implements OrderDetailAsyncService {
    @Resource
    private VegaService vegaService;
    @Autowired
    private Map<String, OrderDetailServiceUnit> orderDetailServiceUnitMap;
    @Override
    @Async("orderDetailThreadPoolTaskExecutor")
    public Future<Boolean> queryOrderDetailScheduling(String module,OrderDetailContextDTO orderDetailContextDTO) {
        try {
            //设置logId traceId
            LogSDKUtil.setTraceId(orderDetailContextDTO.getLogId(), orderDetailContextDTO.getTraceId());
            //根据配置获取不同的数据组件
            OrderDetailServiceUnit orderDetailServiceUnit = orderDetailServiceUnitMap.get(module);
            if(Objects.nonNull(orderDetailServiceUnit)){
                orderDetailServiceUnit.buildOrderDetailInfo(orderDetailContextDTO);
            }else {
                orderDetailFass(module,orderDetailContextDTO);
            }
            return new AsyncResult<>(true);
        }catch (Exception e){
            log.error("queryOrderDetailScheduling error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERYORDERDETAILSCHEDULING_ERROR, String.format("异步查询订单详情模块 module=%s error, logId=%s, error=%s",module, MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
            return new AsyncResult<>(false);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }

    /**
     * 主站订单详情页接fass
     * @param module
     * @param orderDetailContextDTO
     * @return
     */
    private void orderDetailFass(String module,OrderDetailContextDTO orderDetailContextDTO) {
        log.info("OrderDetailAsyncServiceImpl orderDetailFass model={}",module);
        Map<String, Object> param = new HashMap<>();
        param.put("orderDetailContextDTO", orderDetailContextDTO);
        vegaService.getData(module, param);
    }
}
