package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelParam;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 查询推荐医生病历
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryRecommendDoctorDiseaseCasesScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryRecommendDoctorDiseaseCasesScript.class);
    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        Map<String, Object> recommendDoctor = context.findContextVal("recommendDoctor",Map.class);
        if(Objects.isNull(recommendDoctor)){
            return null;
        }
        Long doctorId = Long.valueOf(recommendDoctor.get("doctorId").toString());

        List<DoctorDiseaseLabelParam> paramList = Lists.newArrayList();
        DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
        doctorDiseaseLabelParam.setDoctorId(doctorId);
        doctorDiseaseLabelParam.setTenantId("JD8888");
        paramList.add(doctorDiseaseLabelParam);
        Map<String,Object> result = Maps.newConcurrentMap();
        List<DoctorDiseaseLabelClientDTO> diseaseLabelClientDTOS = doctorEvaluationRemoteService.queryDoctorDiseaseLabel(paramList);
        if(CollectionUtil.isNotEmpty(diseaseLabelClientDTOS)){
            result.put("recommendDoctorDiseaseCases",diseaseLabelClientDTOS);
            return result;
        }
        return null;
    }
}
