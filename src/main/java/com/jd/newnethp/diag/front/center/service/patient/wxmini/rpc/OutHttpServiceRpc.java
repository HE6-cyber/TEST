package com.jd.newnethp.diag.front.center.service.patient.wxmini.rpc;

import com.jd.hub.export.param.HttpParam;

/**
 * 访问外网服务
 */
public interface OutHttpServiceRpc {

    /**
     * 请求外网http
     * @param httpParam
     * @return
     */
    String outHttpRequest(HttpParam httpParam);
}
