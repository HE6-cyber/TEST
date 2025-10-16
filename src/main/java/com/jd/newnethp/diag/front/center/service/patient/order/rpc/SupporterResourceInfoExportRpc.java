package com.jd.newnethp.diag.front.center.service.patient.order.rpc;

import com.jdh.nethp.triage.export.param.SupporterResourceUsageParam;

/**
 * 服务提供者资源处理
 *
 * @author yinqikuo
 * @date 2021-01-14 20:15
 */
public interface SupporterResourceInfoExportRpc {

    /**
     * 查询部门下医生是否可进行服务
     *
     * @param supporterResourceUsageParam
     * @return
     */
    Boolean getSupporterResourceUsageByDepartment(SupporterResourceUsageParam supporterResourceUsageParam);
}
