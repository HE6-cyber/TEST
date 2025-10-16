package com.jd.newnethp.diag.front.center.script;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.dto.ExchangeableResourcesParam;
import com.jd.newnethp.diag.front.center.export.dto.DiagCardDTO;
import com.jd.newnethp.diag.front.center.service.patient.order.SubmitOrderPageService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

public class FrontFassGetSubmitOrderActivity extends SingletonScript {

    @Resource
    private SubmitOrderPageService submitOrderPageService;
    @Override
    public Object run(Binding binding) {
        String userPin = (String) binding.getVariable("pin");
        logger.info("FrontFassGetSubmitOrderActivity-->run:{}",JsonUtil.toJSONString(binding.getVariables()));
        ExchangeableResourcesParam param = JsonUtil.parseObject(JsonUtil.toJSONString(binding.getVariables()), ExchangeableResourcesParam.class);
        param.setUserPin(userPin);
        List<DiagCardDTO> submitOrderActivity = submitOrderPageService.getSubmitOrderActivity(param);

        Map<String,Object> result = Maps.newHashMap();
        result.put("result",JsonUtil.toJSONString(submitOrderActivity));
        return result;
    }
}
