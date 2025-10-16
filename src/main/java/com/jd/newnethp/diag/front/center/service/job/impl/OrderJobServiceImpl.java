package com.jd.newnethp.diag.front.center.service.job.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.front.center.service.job.OrderJobService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 订单相关定时任务
 *
 * @author dupenglun
 * @date 2022-02-10 10:19
 */
@Slf4j
@Service
public class OrderJobServiceImpl implements OrderJobService {

    /**
     * 查询订单服务
     */
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private JimRedisService jimRedisService;

    private static final Integer pageIndex = 1;

    private static final Integer pageSize = 1;

    private static final Integer cacheTime = 3;



    /**
     * 统计前一天极速问诊单量
     * @return
     */
    @Override
    public Boolean saveFastDiagCountCache() {
        QueryEsListParam queryEsListParam = buildQueryEsListParam();
        Pagination<QueryDiagListDTO> pagination =  diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
        if (pagination == null || !(pagination.getTotalCount() > 0)) {
            return false;
        }
        LocalDate beforeDay = LocalDate.now().plusDays(-1);
        String beforeDayStr = beforeDay.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String cacheKey = RedisConstant.FAST_DIAG_COUNT_CACHE_KEY + beforeDayStr;
        log.info("OrderJobServiceImpl-->saveFastDiagCountCache, cacheKey:{}, fastDiagCount:{}", cacheKey, pagination.getTotalCount());
        jimRedisService.setEx(cacheKey, String.valueOf(pagination.getTotalCount()), cacheTime, TimeUnit.DAYS);
        return true;
    }

    private QueryEsListParam buildQueryEsListParam() {
        QueryEsListParam queryEsListParam = new QueryEsListParam();
        queryEsListParam.setPageIndex(pageIndex);
        queryEsListParam.setPageSize(pageSize);
        queryEsListParam.setBusinessType(Arrays.asList(BusinessTypeEnum.FAST_DIAG.getType()));
        queryEsListParam.setTenantType(Arrays.asList(TenantTypeEnum.JD_JD.getCode()));
        LocalDateTime beforeDayStart = LocalDateTime.of(LocalDate.now().plusDays(-1), LocalTime.MIN);
        Date dateStart = Date.from(beforeDayStart.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime beforeDayEnd = LocalDateTime.of(LocalDate.now().plusDays(-1), LocalTime.MAX);
        Date dateEnd = Date.from(beforeDayEnd.atZone(ZoneId.systemDefault()).toInstant());
        queryEsListParam.setMinCreated(dateStart);
        queryEsListParam.setMaxCreated(dateEnd);
        return queryEsListParam;
    }
}
