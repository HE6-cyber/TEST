package com.jd.newnethp.diag.front.center.service.rpc.benefical.impl;

import com.jd.health.management.platform.employee.export.dto.DiagInfoDTO;
import com.jd.health.management.platform.employee.export.param.DiagInfoParam;
import com.jd.health.management.platform.employee.export.service.DiagInfoExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemDiagInfoExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import groovy.util.logging.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author lijingyi30
 * @date 2022-10-24 20:52
 */
@Slf4j
@Service
public class RightItemDiagInfoExportServiceRpcImpl implements RightItemDiagInfoExportServiceRpc {
    private static final Logger logger = LogUtil.getLogger(RightItemDiagInfoExportServiceRpcImpl.class);

    @Autowired
    private DiagInfoExportService diagInfoExportService;
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.RightItemDiagInfoExportServiceRpcImpl.queryLastDiagInfoByBeneficialId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO queryLastDiagInfoByBeneficialId(String userPin, Long benefitId) {
        DiagInfoParam param = new DiagInfoParam();
        param.setUserPin(userPin);
        param.setBusinessUserRightItemId(benefitId);
        logger.info("RightItemDiagInfoExportServiceRpcImpl.queryLastDiagInfoByBeneficialId |userPin={},benefitId={}",userPin,benefitId);
        JsfResult<DiagInfoDTO> jsfResult = diagInfoExportService.queryLastDiagInfoByBeneficialId(param);
        logger.info("RightItemDiagInfoExportServiceRpcImpl.queryLastDiagInfoByBeneficialId |result={}", JsonUtil.toJSONString(jsfResult));
        return jsfResult.getData();
    }
}
