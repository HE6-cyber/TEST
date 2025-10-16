package com.jd.newnethp.diag.front.center.service.vega.faas

import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
/**
 *
 * FrontFassQueryHasPlusOrderInSameTime
 *
 * 查询时间段的加号订单
 * @author yangqije* @date 2023-05-16 19:25
 */
class QueryHasPlusOrderInSameTimeScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(QueryHasPlusOrderInSameTimeScript.class);

    @JsfActuator(export = "com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport", isDynamicAlias = true, alias = '${com.jd.newnethp.trade.center.export.alias}${com.jd.newnethp.trade.center.export.suffix}', isDynamicToken = true, token = '${com.jd.newnethp.trade.center.export.token}')
    private JsfActuatorProxy diagInfoQueryExport;

    @Override
    Object run(Binding binding) {
        String userPin = (String) binding.getVariable("pin")
        String skuId = (String) binding.getVariable("skuId")
        String appointmentTime = (String) binding.getVariable("appointmentTime")
        String segment = (String) binding.getVariable("segment")

        Map<String, Object> result = this.hasPlusOrderInSameTime(userPin, skuId, appointmentTime, segment)
        logger.info("QueryHasPlusOrderInSameTimeScript->run,result:{}", JsonUtil.toJSONString(result))
        return result;
    }

    private Map<String, Object> hasPlusOrderInSameTime(String userPin, String skuId, String appointmentTime, String segment) {
        // 参数类型
        // 参数对象
        Map<String, Object> hasPlusOrderInSameTimeParam = new HashMap();
        hasPlusOrderInSameTimeParam.put("userPin", userPin)
        hasPlusOrderInSameTimeParam.put("skuId", skuId)
        hasPlusOrderInSameTimeParam.put("appointmentTime", appointmentTime)
        hasPlusOrderInSameTimeParam.put("segment", segment)


        Object[] args = new Object[]{RxClientUtil.getNhpClientInfo(), hasPlusOrderInSameTimeParam};

        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.NhpClientInfo", "com.jd.newnethp.trade.center.export.core.param.HasPlusOrderInSameTimeParam"};
        //泛化调用
        Map<String, Object> invokeResult = (Map<String, Object>) diagInfoQueryExport.generalizationInvoke("hasPlusOrderInSameTime", parameterTypes, args);
        logger.info("QueryHasPlusOrderInSameTimeScript->run,jsfResultObj:{}", JsonUtil.toJSONString(invokeResult))
        String code = invokeResult.get("code")
        String msg = invokeResult.get("msg")
        if (!"0000".equalsIgnoreCase(code)) {
            //error
            RpcResultErrorCode tost = new RpcResultErrorCode("200010","该医生加号服务暂不可用");
            throw new BusinessException(tost);
        }

        Map<String, Object> data = invokeResult.get("data");
        return data;
    }
}
