package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 *
 * 定向算法调价策略
 * @author zhangkai317
 * @data 2024年08月13日
 */
public class SubmitOrderCardDirectedAlgorithmPriceStrategyScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardDirectedAlgorithmPriceStrategyScript.class);
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        String scene = context.getScene();
        Map<String,String> algorithmExperimentMap = Maps.newHashMap();
        Map<String,Object> result = Maps.newConcurrentMap();
        // 默认
        algorithmExperimentMap.put("platformDiscountChainName","predictBatch_00");
//        if(Objects.equals("164_new3",scene) || Objects.equals("200_new3",scene)){
//            algorithmExperimentMap.put("platformDiscountChainName","predictBatch_7");
//        }
//        if(Objects.equals("164_new4",scene) || Objects.equals("200_new4",scene)){
//            algorithmExperimentMap.put("platformDiscountChainName","predictBatch_80");
//        }
//        if(Objects.equals("164",scene) ||Objects.equals("164_discount",scene)
//                ||Objects.equals("164_new1",scene)||Objects.equals("164_new2",scene)){
//            algorithmExperimentMap.put("platformDiscountChainName","predictBatch_6");
//        }else if(Objects.equals("164_new3",scene)){
//            algorithmExperimentMap.put("platformDiscountChainName","predictBatch_3");
//        }
        result.put("algorithmExperimentMap",algorithmExperimentMap);
        return result;
    }
}
