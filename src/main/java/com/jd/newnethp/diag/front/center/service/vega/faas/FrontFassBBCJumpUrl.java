package com.jd.newnethp.diag.front.center.service.vega.faas;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author xuheng
 * @Classname BBCJumpUrl
 * @Description BBC购物车跳转url
 * @Date 2025/4/28 10:00
 */
public class FrontFassBBCJumpUrl extends SingletonScript {
    static InvokeMeta bbcCartApiExportServiceJsf = new InvokeMeta();
    static {
        //生产别名：bbc_mall_online    token:siue89dbuy5vte1du2f
        //预发别名：jdhyf    token:123456
        bbcCartApiExportServiceJsf.setAlias("bbc_mall_online");
        bbcCartApiExportServiceJsf.setTimeout(500);
        bbcCartApiExportServiceJsf.setToken("siue89dbuy5vte1du2f");
        bbcCartApiExportServiceJsf.setInterfaceId("com.jdh.enterprise.business.bbc.mall.export.cart.service.BbcCartApi");
    }
    @Override
    public Object run(Binding binding) {
        boolean b = binding.hasVariable("pin") &&( binding.hasVariable("bbcShopId") || binding.hasVariable("channelId")) && binding.hasVariable("lineType") && binding.hasVariable("cartSource");
        if (!b) {
            logger.info("FrontFassBBCJumpUrl-param={}",JsonUtil.toJSONString(binding));
            return null;

        }
        com.jd.newnethp.vega.actuator.jsf.JsfActuator actuator = (com.jd.newnethp.vega.actuator.jsf.JsfActuator) binding.getVariable("vega-actuator-jsf");
        String userPin = (String) binding.getVariable("pin");
        Long bbcShopId = (Long) binding.getVariable("bbcShopId");
        String channelId = (String) binding.getVariable("channelId");
        Integer lineType = (Integer) binding.getVariable("lineType");
        Integer cartSource = (Integer) binding.getVariable("cartSource");
        String s = BBCqueryCartButton(userPin,bbcShopId,cartSource,channelId,lineType,actuator);
        HashMap<String,String> map = new HashMap<>();
        if (StringUtil.isNotBlank(s)){
            map.put("bbcCartUrl",s);
        }
        return map;
    }

    private String BBCqueryCartButton(String userPin, Long bbcShopId, Integer cartSource, String channelId, Integer lineType, JsfActuator actuator) {
        // 参数类型
        // 参数对象
        Map<String, Object> param = new HashMap();
        param.put("bbcShopId", bbcShopId);
        param.put("channelId", channelId);
        param.put("userPin", userPin);
        param.put("lineType", lineType);
        param.put("cartSource", cartSource);
        Object[] args = new Object[]{param};
        String[] parameterTypes = new String[]{"com.jdh.enterprise.business.bbc.mall.export.cart.cmd.BbcOperateCartParam"};
        //泛化调用

        try {
            Map<String, Object> jsfRes = (Map<String, Object>) actuator.invoke(bbcCartApiExportServiceJsf,"queryCartButton",parameterTypes,args);
            logger.info("BBCJumpUrl->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfRes));
            //{"traceId":"3537764.56593.17458964024358867","msg":"OK","code":"0000","data":[{"buttonValue":"去购物车","source":1,"class":"com.jdh.enterprise.business.bbc.mall.export.common.dto.BbcButtonDTO","buttonUrl":"https://laputa-yf.jd.com/bbcShop/ShoppingMall/shopCartList?126149696421958"}],"success":true,"class":"com.jd.medicine.b2c.base.export.domain.JsfResult"}
            if (Objects.nonNull(jsfRes) && jsfRes.containsKey("data")) {
                Object o = jsfRes.get("data");
                List<JSONObject> jsons = JsonUtil.parseArray(JsonUtil.toJSONString(o), JSONObject.class);
                String s = (String) jsons.get(0).get("buttonUrl");
                return s;

            }
        } catch (Exception e) {
        }
        return null;
    }
}
