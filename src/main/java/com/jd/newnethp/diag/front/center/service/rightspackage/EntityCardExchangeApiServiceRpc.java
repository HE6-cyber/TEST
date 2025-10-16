package com.jd.newnethp.diag.front.center.service.rightspackage;

import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;

/**
 * @Author liliting1
 * @Date 2025/8/21
 * @Description:
 * @Version 1.0
 */
public interface EntityCardExchangeApiServiceRpc {

    UserServicePackageDTO queryServicePackageDetail(Long packageId,String userPin);

}
