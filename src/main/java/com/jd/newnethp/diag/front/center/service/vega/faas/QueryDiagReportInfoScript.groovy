package com.jd.newnethp.diag.front.center.service.vega.faas


import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger

/**
 * IM - 咨询报告查询
 * @author zhangyafeng1
 * @date 2023-05-16 19:25
 */
class QueryDiagReportInfoScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(QueryDiagReportInfoScript.class);

    @JsfActuator(export = "com.jd.jdh.wishplat.center.outer.api.service.WishImReportApiService", isDynamicAlias = false, alias = 'wishplat-center-yfb')
    private JsfActuatorProxy wishImReportApiServiceJsfActuator;

    @Override
    Object run(Binding binding) {
        def pin = binding.getVariable("pin") as String
        def reportId = binding.getVariable("reportId") as Long
        logger.info("QueryDiagReportInfoScript->run,pin:{}, reportId:{}", pin, reportId);
        try {
            JSONObject result = callRpc(pin, reportId);
            logger.info("QueryDiagReportInfoScript->run,result:{}", JsonUtil.toJSONString(result));
            return result;
        } catch(Exception e) {
            logger.error("QueryDiagReportInfoScript->run,发生错误,pin:{}, reportId:{}, error:{}", pin, reportId, e);
        }
        logger.info("QueryDiagReportInfoScript->run,result:{null}");
        return null;
    }

    private JSONObject callRpc(String pin, Long reportId) {
        // 参数类型
        String[] parameterTypes = new String[]{"java.util.Map"};
        // 参数对象
        Map param = new HashMap();
        param.put("pin", pin);
        Map body = new HashMap();
        body.put("reportId", reportId);
        param.put("body", JsonUtil.toJSONString(body));
        Object[] args = new Object[]{param};
        logger.info("QueryDiagReportInfoScript->run,param:{}", JsonUtil.toJSONString(param))
        //泛化调用
        Object jsfResultObj = wishImReportApiServiceJsfActuator.generalizationInvoke("queryDiagReportInfo", parameterTypes, args);
        logger.info("QueryDiagReportInfoScript->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj))
        if (Objects.isNull(jsfResultObj)) {
            logger.error("QueryDiagReportInfoScript->run,发生错误,rpc未返回结果,pin:{}, reportId:{}, error:{}", pin, jsfResultObj, jsonObject.get("msg"));
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        if (Objects.equals(jsonObject.getString("code"), "0000")) {
//            return JsonUtil.toJSONString(jsonObject.get("data"));
            return jsonObject.get("data");
        } else {
            logger.error("QueryDiagReportInfoScript->run,发生错误,pin:{}, reportId:{}, error:{}", pin, reportId, jsonObject.get("msg"));
            return null;
        }
    }
}
