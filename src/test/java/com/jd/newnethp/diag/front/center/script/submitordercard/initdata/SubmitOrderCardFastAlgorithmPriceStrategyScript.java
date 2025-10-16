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
 * 极速算法调价策略
 * @author zhangkai317
 * @data 2024年08月13日
 */
public class SubmitOrderCardFastAlgorithmPriceStrategyScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardFastAlgorithmPriceStrategyScript.class);
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        String scene = context.getScene();
        Map<String,String> algorithmExperimentMap = Maps.newHashMap();
        Map<String,String> directedAlgorithmExperimentMap = Maps.newHashMap();
        Map<String,Object> result = Maps.newConcurrentMap();
        // 默认
        algorithmExperimentMap.put("platformDiscountChainName","predictBatch_40");
        directedAlgorithmExperimentMap.put("platformDiscountChainName","predictBatch_00");
        result.put("algorithmExperimentMap",algorithmExperimentMap);
        result.put("directedAlgorithmExperimentMap",directedAlgorithmExperimentMap);
        return result;
    }
}
