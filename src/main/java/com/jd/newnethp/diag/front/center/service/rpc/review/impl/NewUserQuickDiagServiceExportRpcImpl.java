package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserQuickDiagServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.QuickDiagNewUserDataDTO;
import com.jd.newnethp.diag.review.center.export.service.NewUserQuickDiagServiceExport;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 查询极速新人黑名单RPC实现
 *
 * @author pengdeman
 * @date 2025/04/27 16:29
 */
@Slf4j
@Service
public class NewUserQuickDiagServiceExportRpcImpl implements NewUserQuickDiagServiceExportRpc {

    @Autowired
    private NewUserQuickDiagServiceExport newUserQuickDiagServiceExport;

    @Override
    public QuickDiagNewUserDataDTO queryNotQuickDiagNewUserInfo(String usageScenario, QuickDiagNewUserDataDTO param) {
        if (Objects.isNull(usageScenario)) {
            log.error("NewUserQuickDiagServiceExportRpcImpl->queryNotQuickDiagNewUserInfo->调用场景必传！");
            return null;
        }
        try {
            UmpUtil.getInstance().startAndEnd("RPC_newUserQuickDiagServiceExport.queryNotQuickDiagNewUserInfo_"+usageScenario);
            log.info("NewUserQuickDiagServiceExportRpcImpl->queryNotQuickDiagNewUserInfo->param={}", JsonUtil.toJSONString(param));
            Result<QuickDiagNewUserDataDTO> rpcResult = newUserQuickDiagServiceExport.queryNotQuickDiagNewUserInfo(param);
            log.info("NewUserQuickDiagServiceExportRpcImpl->queryNotQuickDiagNewUserInfo->rpcResult={}", JsonUtil.toJSONString(rpcResult));
            if (Objects.nonNull(rpcResult) && BusinessErrorCode.SUCCESS.getCode().equals(rpcResult.getCode()) && Objects.nonNull(rpcResult.getData())) {
                return rpcResult.getData();
            }
        } catch (Exception e) {
            log.error("NewUserQuickDiagServiceExportRpcImpl->queryNotQuickDiagNewUserInfo->error=", e);
            Profiler.businessAlarm("front.rpc.NewUserQuickDiagServiceExportRpcImpl.queryNotQuickDiagNewUserInfo", String.format("根据用户pin查询是否是下过极速新人单异常!!！，logId=%s，param=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(param)));
        }
        QuickDiagNewUserDataDTO qquickDiagNewUserDataDTO = new QuickDiagNewUserDataDTO();
        qquickDiagNewUserDataDTO.setDiagId(999999999999999L);
        return qquickDiagNewUserDataDTO;
    }
}
