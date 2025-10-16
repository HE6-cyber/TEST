package com.jd.newnethp.diag.front.center.service.vega.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.mydiag.PatientDoctorSimpleDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.mydiag.PatientDoctorRelationExport;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 首页查询我的问诊医生
 *
 * @author zhangyafeng1
 * @date 2024-04-07 16:21
 */
public class FrontFassIndexGetMyDoctorListScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassIndexGetMyDoctorListScript.class);
    /**
     * 首页医生楼层医生数量
     */
    private static final Integer INDEX_DOCTOR_NUM = 5;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Autowired
    private PatientDoctorRelationExport patientDoctorRelationExport;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassIndexGetMyDoctorListScript->run->binding:{}", JsonUtil.toJSONString(binding));
        String userPin = (String) binding.getVariable("pin");
        String tenantType = (String) binding.getVariable("tenantType");
        Map resultMap = new HashMap();
        // 没有pin直接返回
        if (StringUtil.isBlank(userPin)) {
            return resultMap;
        }
        try {
            Result<List<PatientDoctorSimpleDTO>> result = patientDoctorRelationExport.getPatientDoctorSimpleEfficacious(RxClientUtil.getRxClientDTO(null), userPin, tenantType, INDEX_DOCTOR_NUM);
            logger.info("FrontFassIndexGetMyDoctorListScript-->run result:{}", JsonUtil.toJSONString(result));
            if (result != null && CollectionUtil.isNotEmpty(result.getData())) {
                Set<Long> hosptialIdSet = result.getData().stream().map(e -> e.getHospitalId()).filter(Objects::nonNull).collect(Collectors.toSet());
                Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hosptialIdSet);
                List<JSONObject> newList = result.getData().stream().map(e -> {
                    JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(e));
                    jsonObject.put("hospitalDescOne", hospitalDescOneMap.get(e.getHospitalId()));
                    // 医生pin置空，不返回
                    jsonObject.put("doctorPin", null);
                    return jsonObject;
                }).collect(Collectors.toList());

                for (JSONObject JSONObject : newList) {
                    hospitalBaseInfoService.replaceHospital(Arrays.asList(JSONObject), Arrays.asList("hospitalName", "hospitalDescOne"), String.valueOf(JSONObject.get("hospitalId")), Map.class);
                }

                Object finalResult = CovertResultUtil.getFinalResult(newList);
                resultMap.put("result", finalResult);
            }
        } catch (Exception e) {
            logger.error("FrontFassIndexGetMyDoctorListScript->run->业务异常, binding:{}", e);
        }
        return resultMap;
    }
}
