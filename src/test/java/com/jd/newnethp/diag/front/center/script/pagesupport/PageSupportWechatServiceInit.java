package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 患者关注公众号
 * @author ：zhangna12
 * @date : 2024/9/13 21:14
 **/
public class PageSupportWechatServiceInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @JsfActuator(export = "com.jd.hub.export.service.WechatService", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy wechatServiceYf;

    @JsfActuator(export = "com.jd.hub.export.service.WechatService", alias = "wechatService_online", token = "8wx8d2db")
    private JsfActuatorProxy wechatServiceOl;

    @Autowired
    private EnvUtil envUtil;

    @Override
    public Object run(Binding binding) {
        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);

        JSONObject init = new JSONObject();
        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.RxClientDTO", "com.jd.hub.export.param.ValidBindParam"};
        // 参数对象
        Map checkRequest = new HashMap();
        // 互联网医院公众号
        checkRequest.put("appid", "wx405077c71110dad9");
        checkRequest.put("userPin", pageSupportContext.getUserPin());
        Object[] args = new Object[]{ClientUtil.getRxClientDTO(""), checkRequest};
        logger.info("PageSupportWechatServiceInit->run,互联网医院公众号,checkRequest={}", JsonUtil.toJSONString(checkRequest));
        JsfActuatorProxy jsfActuatorProxy = this.envUtil.isYfb() ? wechatServiceYf : wechatServiceOl;
        Object jsfResultObj = jsfActuatorProxy.generalizationInvoke("getWeChatUserInfoByUserPin", parameterTypes, args);
        logger.info("PageSupportWechatServiceInit->run end,互联网医院公众号,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
        if (Objects.nonNull(jsfResultObj)) {
            JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
            JSONObject data = jsonObject.getJSONObject("data");
            if (Objects.nonNull(data) && Objects.nonNull(data.getInteger("isSubscribed")) && (data.getInteger("isSubscribed") == 1)) {
                init.put("focusNethpWeChatAccount", true);
            }
        }

        // 诊后公众号
        checkRequest.put("appid", "wx13ea7f0bc6505ca1");
        logger.info("PageSupportWechatServiceInit->run,诊后公众号,checkRequest={}", JsonUtil.toJSONString(checkRequest));
        Object resultObj = jsfActuatorProxy.generalizationInvoke("getWeChatUserInfoByUserPin", parameterTypes, args);
        logger.info("PageSupportWechatServiceInit -> run end,诊后公众号, binding={}", JsonUtil.toJSONString(resultObj));
        if (Objects.nonNull(resultObj)) {
            JSONObject jsonObj = JsonUtil.parseObject(JsonUtil.toJSONString(resultObj));
            JSONObject jsonData = jsonObj.getJSONObject("data");
            if (Objects.nonNull(jsonData) && Objects.nonNull(jsonData.getInteger("isSubscribed")) && (jsonData.getInteger("isSubscribed") == 1)) {
                init.put("focusAfterDiagWeChatAccount", true);
            }
        }

        return null;
    }
}
