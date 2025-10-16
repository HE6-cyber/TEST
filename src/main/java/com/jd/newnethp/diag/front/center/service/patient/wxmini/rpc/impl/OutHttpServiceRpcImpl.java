package com.jd.newnethp.diag.front.center.service.patient.wxmini.rpc.impl;

import com.jd.hub.export.nethp.OutHttpService;
import com.jd.hub.export.param.HttpParam;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.wxmini.rpc.OutHttpServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 访问外网服务
 *
 * @author xuheng21
 * @date 2019-12-20 14:34
 */
@Service
public class OutHttpServiceRpcImpl implements OutHttpServiceRpc {
    /**
     * 日志
     */
    private Logger log = LogUtil.getLogger(getClass());
    /**
     * 访问外网http
     */
    @Autowired
    private OutHttpService outHttpService;

    /**
     * 请求外网http
     *
     * @param httpParam
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.wxmini.rpc.impl.OutHttpServiceRpcImpl.outHttpRequest", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String outHttpRequest(HttpParam httpParam) {
        Result<String> jsfResult = null;
        try {
            log.info("OutHttpServiceRpcImpl-->outHttpRequest,before,httpParam={}", JsonUtil.toJSONString(httpParam));
            if (httpParam == null || StringUtil.hasBlank(httpParam.getUrl(), httpParam.getRequestType())){
                return null;
            }
            jsfResult = outHttpService.outHttpRequest(httpParam);
            log.info("OutHttpServiceRpcImpl-->outHttpRequest,after,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        } catch (Throwable t) {
            log.error("OutHttpServiceRpcImpl-->cancelTriageCOmplaint,error=", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
            return null;
        }
        return jsfResult.getData();
    }
}
