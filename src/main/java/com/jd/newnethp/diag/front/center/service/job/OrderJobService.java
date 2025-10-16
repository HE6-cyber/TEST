package com.jd.newnethp.diag.front.center.service.job;

/**
 * 订单相关定时任务
 *
 * @author dupenglun
 * @date 2022-02-10 10:16
 */
public interface OrderJobService {

    /**
     * 统计前一天极速问诊单量
     * @return
     */
    Boolean saveFastDiagCountCache();
}
