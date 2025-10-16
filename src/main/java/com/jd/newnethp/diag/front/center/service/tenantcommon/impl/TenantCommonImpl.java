package com.jd.newnethp.diag.front.center.service.tenantcommon.impl;

import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class TenantCommonImpl implements TenantCommon {
    
    @Resource
    private DuccUtil duccUtil;
    
    @Override
    public Boolean enablePublicPrivateTenant() {
        return duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENABLE_PRIVATE_DOMAIN_SWITCH, false);
    }
    
}
