package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 便捷复诊漏出
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryDoctorShowFastServiceScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryDoctorShowFastServiceScript.class);

    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        DoctorInfoDetailClientDTO doctorInfo = context.findContextVal("doctorInfoDetail",DoctorInfoDetailClientDTO.class);
        Map<String, DoctorServiceInfoClientDTO> doctorInfoDetailServiceMap = context.findContextVal("doctorInfoDetailServiceMap",Map.class);
        if(Objects.isNull(doctorInfo) || MapUtils.isEmpty(doctorInfoDetailServiceMap)){
            return null;
        }
        if(doctorInfoDetailServiceMap.containsKey("1_0_examineMinutely")){
            Boolean examineMinutelyBl = doctorBaseInfoService.checkDoctorShowFastService(doctorInfo.getDoctorId(), paramVal.getUserPin());
            Map<String,Object> result = Maps.newConcurrentMap();
            result.put("examineMinutely",Objects.equals(Boolean.TRUE,examineMinutelyBl));
            return result;
        }
        return null;
    }
}
