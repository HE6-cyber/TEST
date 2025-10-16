package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 医生查询
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryDoctorInfoScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryDoctorInfoScript.class);
    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Long skuId = paramVal.getSkuId();
        if(Objects.isNull(skuId)){
            Profiler.businessAlarm("submitCardQueryDirectedDoctorParamError","提单卡定向问诊参数错误，pin:"+paramVal.getUserPin()+",场景:"+paramVal.getBusinessScene());
            return null;
        }
        Map<String,Object> result = Maps.newConcurrentMap();
        DoctorAllInfo doctorBySkuId = doctorBaseInfoService.getDoctorBySkuId(skuId);
        if(Objects.isNull(doctorBySkuId)){
            return null;
        }
        result.put("doctorInfo",doctorBySkuId.getDoctorDiagDTO());
        result.put("doctorInfoService",doctorBySkuId.getDoctorSKUDTO());
        return result;
    }
}
