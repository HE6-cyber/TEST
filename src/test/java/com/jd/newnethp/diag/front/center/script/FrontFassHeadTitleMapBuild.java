package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import org.apache.commons.collections.MapUtils;
import org.apache.lucene.analysis.CharArrayMap;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author lijingyi30
 * @date 2023-07-05 15:41
 * 主站订单详情页拓展信息 头部标题
 * 注意：目前主站订单详情页的店铺名与联系客服仍然由前端控制，如果需要使用此脚本，需要重新测试
 */
public class FrontFassHeadTitleMapBuild extends SingletonScript {
    private String storeConfig = "{\"JD1000\":{\"hospitalButton\":{\"text\":\"JD 银发通·脑健康中心\",\"url\":\"https://m.healthjd.com/?requestIsvToken=true&utm_source=appordercenterdetail\"},\"serviceButton\":{\"text\":\"联系客服\",\"url\":\"https://jdcs.m.jd.com/pop/MTA1NDQ1MzA1\"}},\"JD8888\":{\"hospitalButton\":{\"text\":\"JD 京东互联网医院\",\"url\":\"https://hospital.healthjd.com/smk/first/index\"},\"serviceButton\":{\"text\":\"联系客服\",\"url\":\"https://jdcs.m.jd.com/chat/index.action?venderId=1&appId=jd.waiter&customerAppId=im.customer&entry=jd_m_internethospital_patient&orderId=\"}}}";
    @Override
    public Object run(Binding binding){
        logger.info("FrontFassHeadTitleMapBuild -> run");
        Map<String, Object> param = (HashMap<String, Object>) binding.getVariable("param");
        if (MapUtils.isEmpty(param)) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 组件缺少上下文信息param");
            return null;
        }
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) param.get("orderDetailContextDTO");
        if (Objects.isNull(orderDetailContextDTO)
                || Objects.isNull(orderDetailContextDTO.getNethpDiagInfo())
                || Objects.isNull(orderDetailContextDTO.getResult())
                || Objects.isNull(orderDetailContextDTO.getOrderDetailParam())
        ) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 组件缺少上下文信息orderDetailContextDTO");
            return null;
        }
        logger.info("FrontFassDiagInfoInMain -> run,orderDetailContextDTO={}", JsonUtil.toJSONString(orderDetailContextDTO));
        Map<String,Object> storeInfo = new HashMap<>();
        Map<String,Object> configMap = JsonUtil.parseObject(storeConfig, new TypeReference<Map<String,Object>>(){});
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        for(Map.Entry<String,Object> config:configMap.entrySet()){
            if(config.getKey().equals(nethpDiagInfo.getTenantType())){
                logger.info("FrontFassDiagInfoInMain -> 已命中租户");
                storeInfo = (Map<String, Object>) config.getValue();
                logger.info("FrontFassDiagInfoInMain -> storeInfo",storeInfo);
                Map<String,String> serviceButton = (Map<String,String>) storeInfo.get("serviceButton");
                if(Objects.nonNull(serviceButton)&&Objects.nonNull(serviceButton.get("url"))&&serviceButton.get("url").contains("orderId")){
                    String url = serviceButton.get("url")+orderDetailContextDTO.getNethpDiagInfo().getOrderId();
                    serviceButton.put("url",url);
                }
            }
        }
        logger.info("FrontFassHeadTitleMapBuild,storeInfo={}",JsonUtil.toJSONString(storeInfo));
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
        Map<String, Object> resultExtendMap = result.getExtendMap();
        Map<String,Object> store = new HashMap<>();
        for (Map.Entry<String,Object> entry : storeInfo.entrySet()){
            store.put(entry.getKey(), entry.getValue());
        }
        resultExtendMap.put("storeInfo",store);
        return null;
    }
}
