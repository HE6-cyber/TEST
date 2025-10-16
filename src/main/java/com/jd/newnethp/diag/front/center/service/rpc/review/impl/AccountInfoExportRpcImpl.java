package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.ExceptionMethodCloseService;
import com.jd.newnethp.diag.front.center.service.rpc.review.AccountInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.service.AccountInfoExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 是否内部员工
 * author zhangshaodi
 *
 * @date 2022/11/7 20:08
 */
@Service
public class AccountInfoExportRpcImpl implements AccountInfoExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private AccountInfoExport accountInfoExport;
    @Autowired
    private ExceptionMethodCloseService exceptionMethodCloseService;
    @Override
    @JProfiler(jKey = "rpc.review.accountInfoExport.queryBindAccountInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean queryBindAccountInfo(String userPin) {
        try {
            logger.info("AccountInfoExportRpcImpl-->queryBindAccountInfo userPin={}", userPin);
//            if(exceptionMethodCloseService.exceptionMethodClose("com.jd.newnethp.diag.review.center.export.service.AccountInfoExport.queryBindAccountInfo")){
//                return false;
//            }
            Result<Boolean> result = accountInfoExport.queryBindAccountInfo(ClientUtil.getRxClientDTO(null), userPin);
            logger.info("AccountInfoExportRpcImpl-->queryBindAccountInfo result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("AccountInfoExportRpcImpl-->queryBindAccountInfo exception", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.ACCOUNT_INFO_EXPORT_QUERY_BIND_ACCOUNT_INFO_ERROR, String.format("查是复诊否内部员工异常,userPin=%s,logId=%s", userPin,MDC.get(SystemConstant.RX_LOGID)));
        }
        return false;
    }
}
