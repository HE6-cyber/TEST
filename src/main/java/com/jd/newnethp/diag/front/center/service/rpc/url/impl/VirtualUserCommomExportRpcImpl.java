package com.jd.newnethp.diag.front.center.service.rpc.url.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.url.VirtualUserCommomExportRpc;
import com.jd.newnethp.diag.review.center.export.service.VirtualUserCommomExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 更换镁信域名服务
 *
 * @author liuxiaoye9
 * @date 2024-04-05 15:35
 */
@Service
public class VirtualUserCommomExportRpcImpl implements VirtualUserCommomExportRpc {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 空闲医生pin
     */
    @Autowired
    private VirtualUserCommomExport virtualUserCommomExport;

    /**
     * 根据原始URL替换成镁信url
     *
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.VirtualUserCommomExportRpcImpl.urlChangeDomain", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String,String> urlChangeDomain(String pin, List<String> url) {
        logger.info("VirtualUserCommomExportRpcImpl->getFastVideoAssignPinByOrderId, pin={},url={}", pin,url);
        Result<Map<String,String>> pinByOrderId = virtualUserCommomExport.urlChangeDomain(pin, url);
        logger.info("VirtualUserCommomExportRpcImpl->getFastVideoAssignPinByOrderId, result={}", JsonUtil.toJSONStringWithDateFormat(pinByOrderId));
        if (pinByOrderId != null && DefaultErrorCode.SUCCESS.getCode().equals(pinByOrderId.getCode())) {
            return pinByOrderId.getData();
        }
        return null;
    }
}
