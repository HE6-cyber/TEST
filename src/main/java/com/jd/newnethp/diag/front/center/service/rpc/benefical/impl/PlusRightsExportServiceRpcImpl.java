package com.jd.newnethp.diag.front.center.service.rpc.benefical.impl;


import com.jd.health.management.platform.employee.export.dto.ExpectPlusBeneficialRemainDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.param.PlusRightsParam;
import com.jd.health.management.platform.employee.export.service.PlusRightsExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.PlusRightsExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * plus权益接口实现
 *
 * @author zhangyafeng1
 * @date 2025-04-15 01:03
 */
@Service
@Slf4j
public class PlusRightsExportServiceRpcImpl implements PlusRightsExportServiceRpc {
    @Autowired
    private PlusRightsExportService plusRightsExportService;

    /**
     * 查询期望次数的用户plus权益
     *
     * @param param
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.PlusRightsExportServiceRpcImpl.queryExpectPlusRights", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<UserServicePackageAllFieldDTO> queryExpectPlusRights(PlusRightsParam param) {
        log.info("PlusRightsExportServiceRpcImpl.queryExpectPlusRights|param={}", JsonUtil.toJSONString(param));
        JsfResult<List<UserServicePackageAllFieldDTO>> jsfResult = plusRightsExportService.queryExpectPlusRights(param);
        log.info("PlusRightsExportServiceRpcImpl.queryExpectPlusRights|result={}", JsonUtil.toJSONString(jsfResult));
        return jsfResult.getData();
    }

    /**
     * 查询服务部剩余次数
     *
     * @param param
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.PlusRightsExportServiceRpcImpl.queryExpectPlusRightsRemain", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public ExpectPlusBeneficialRemainDTO queryExpectPlusRightsRemain(PlusRightsParam param) {
        log.info("PlusRightsExportServiceRpcImpl.queryExpectPlusRightsRemain|param={}", JsonUtil.toJSONString(param));
        JsfResult<ExpectPlusBeneficialRemainDTO> jsfResult = plusRightsExportService.queryExpectPlusRightsRemain(param);
        log.info("PlusRightsExportServiceRpcImpl.queryExpectPlusRightsRemain|result={}", JsonUtil.toJSONString(jsfResult));
        return jsfResult.getData();
    }
}
