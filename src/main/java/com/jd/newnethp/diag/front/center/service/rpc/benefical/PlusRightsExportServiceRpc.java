package com.jd.newnethp.diag.front.center.service.rpc.benefical;


import com.jd.health.management.platform.employee.export.dto.ExpectPlusBeneficialRemainDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.param.PlusRightsParam;

import java.util.List;

/**
 * plus权益接口
 *
 * @author zhangyafeng1
 * @date 2025-04-15 01:01
 */
public interface PlusRightsExportServiceRpc {
    /**
     * 查询期望次数的用户plus权益
     *
     * @param param
     * @return
     */
    List<UserServicePackageAllFieldDTO> queryExpectPlusRights(PlusRightsParam param);

    /**
     * 查询服务部剩余次数
     * @param param
     * @return
     */
    ExpectPlusBeneficialRemainDTO queryExpectPlusRightsRemain(PlusRightsParam param);
}
