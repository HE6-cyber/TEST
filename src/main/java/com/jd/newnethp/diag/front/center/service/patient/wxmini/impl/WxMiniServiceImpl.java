package com.jd.newnethp.diag.front.center.service.patient.wxmini.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.hub.export.param.HttpParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.service.patient.wxmini.WxMiniService;
import com.jd.newnethp.diag.front.center.service.patient.wxmini.rpc.OutHttpServiceRpc;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2021-01-27 16:28
 */
@Service
public class WxMiniServiceImpl implements WxMiniService {

    /**
     * 日志
     */
    private Logger log = LogUtil.getLogger(getClass());


    /**
     * 访问外网服务
     */
    @Autowired
    private OutHttpServiceRpc outHttpServiceRpc;

    /**
     * Redis服务
     */
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public String getOpenId(Map httpBody) {
        String openId = null;
        String requestUrl = "https://api.weixin.qq.com/sns/jscode2session";
        requestUrl += "?appid=" + DuccConstant.NEWNETHP_WX_MINI_APPID;
        requestUrl += "&secret=" + DuccConstant.NEWNETHP_WX_MINI_SECRET;
        requestUrl += "&js_code=" + httpBody.get("code");
        requestUrl += "&grant_type=authorization_code";
        requestUrl += "&connect_redirect=1";
        HttpParam httpParam = new HttpParam();
        httpParam.setUrl(requestUrl);
        httpParam.setRequestType("GET");
        httpBody.put("appid",DuccConstant.NEWNETHP_WX_MINI_APPID);
        httpParam.setBody(httpBody);
        try {
            String result = outHttpServiceRpc.outHttpRequest(httpParam);
            JSONObject json = JSONObject.parseObject(result);
            openId = json.getString("openid");
        } catch (Exception e) {
            log.error("WxMiniServiceImpl.getOpenId is error", e);
            Profiler.businessAlarm(UmpKeyConstant.WX_MINI_GET_OPENID, (new Date()).getTime(),
                    String.format("调用外部http-获取小程序openId，请求失败，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return openId;
    }


}
