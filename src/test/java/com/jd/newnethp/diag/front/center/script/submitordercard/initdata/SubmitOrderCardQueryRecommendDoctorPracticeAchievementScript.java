package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorPracticeAchievementClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 查询医生接诊量
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryRecommendDoctorPracticeAchievementScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryRecommendDoctorPracticeAchievementScript.class);
    @Resource
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        Map<String, Object> recommendDoctor = context.findContextVal("recommendDoctor",Map.class);
        if(Objects.isNull(recommendDoctor)){
            return null;
        }
        Long doctorId = Long.valueOf(recommendDoctor.get("doctorId").toString());

        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(doctorId);
        try{
            List<DoctorPracticeAchievementClientDTO> doctorPracticeAchievementClientDTOS = doctorInfoSearchExportClientRpc.queryDoctorPracticeAchievement(doctorDetailClientParam);
            if(CollectionUtil.isEmpty(doctorPracticeAchievementClientDTOS)){
                return null;
            }
            DoctorPracticeAchievementClientDTO firstDTO = doctorPracticeAchievementClientDTOS.stream()
                    .filter(dto -> Objects.equals(dto.getScoreType(),11))
                    .findFirst()
                    .orElse(null);
            if(Objects.isNull(firstDTO)){
                return null;
            }
            Map<String,Object> result = Maps.newConcurrentMap();
            result.put("recommendDoctorAcceptsTotalNum",firstDTO);
            return result;
        }catch (Exception e){
            logger.info("SubmitOrderCardQueryDoctorPracticeAchievementScript-->error,doctorId:{}",doctorId,e);
        }
        return null;
    }
}
