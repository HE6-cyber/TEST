package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderCountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 查询订单统计数量
 *
 * @author dupenglun
 * @date 2022-02-10 14:37
 */
@Slf4j
@Service
public class OrderCountServiceImpl implements OrderCountService {

    @Resource
    private JimRedisService jimRedisService;

    @Override
    public Integer getBeforeDayFastDiagCount() {
        LocalDate beforeDay = LocalDate.now().plusDays(-1);
        String cacheKey = getCacheKey(beforeDay);
        String diagCountStr = jimRedisService.get(cacheKey);
        if (StringUtil.isBlank(diagCountStr)) {
            cacheKey = getCacheKey(beforeDay.plusDays(-1));
        }
        diagCountStr = jimRedisService.get(cacheKey);
        log.info("OrderCountServiceImpl-->getBeforeDayFastDiagCount, cacheKey:{}, count:{}", cacheKey, diagCountStr);
        if (StringUtil.isBlank(diagCountStr)) {
            return null;
        }
        return Integer.valueOf(diagCountStr);
    }

    private String getCacheKey(LocalDate beforeDay) {
        String beforeDayStr = beforeDay.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String cacheKey = RedisConstant.FAST_DIAG_COUNT_CACHE_KEY + beforeDayStr;
        return cacheKey;
    }
}
