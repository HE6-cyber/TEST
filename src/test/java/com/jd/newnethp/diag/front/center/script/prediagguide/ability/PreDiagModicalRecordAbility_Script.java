package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.apache.commons.collections.MapUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagModicalRecordAbility_Script extends SingletonScript {

    private static final List<Long> depIdList = Lists.newArrayList(7300015L,7300016L,7300018L,7300041L,7300061L,7300121L,7300203L,7300204L,7300205L,7300206L,7300207L,7300208L,7300209L,7300210L,7300211L,7300212L,7300213L,7300214L,7300215L,7300219L,7300220L,7300239L);
    private static final List<Long> doctorIdList = Lists.newArrayList(4358124582502L,382213760944L,4337124483629L,4338124494433L,4265121108109L,4262121145271L,382213760944L,326512372292L,309912113636L,306512040426L,271111234159L,272811250381L,299511921028L,292811781201L,326512372292L,412014324082L,380513746149L,350612767440L,306512040426L,309912113636L,382213760944L,413417914113L,412815797719L,412014324082L,407313977011L,383613762033L,380513746149L,371713703628L,356613248925L,350612767440L,317512233626L,288311692415L,285911631615L,421655608083L);


    @Override
    public Object run(Binding binding){
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        DoctorBaseInfoClientDTO doctorInfo = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO, DoctorBaseInfoClientDTO.class);
        if(Objects.isNull(doctorInfo)){
            return abilityMap;
        }
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        if(MapUtils.isNotEmpty(nodeConfig)){
            abilityMap.putAll(nodeConfig);
        }
        Map<String,String> doctor = Maps.newHashMap();
        if(Objects.nonNull(doctorInfo.getSecondDepartId())){
            abilityMap.put("secondDepartId",String.valueOf(doctorInfo.getSecondDepartId()));
        }
        abilityMap.put("robotPic","jfs/t1/163865/8/27974/7175/63258704Efae6df47/476c30e6f4397d71.png");
        // 医生数据
        doctor.put("pic",doctorInfo.getDoctorHeadPic());
        doctor.put("doctorId",String.valueOf(doctorInfo.getDoctorId()));
        doctor.put("doctorName",doctorInfo.getDocName());
        doctor.put("professionTypeName",doctorInfo.getProfessionTypeName());
        doctor.put("hospitalId",String.valueOf(doctorInfo.getHospitalId()));
        doctor.put("hospitalName",doctorInfo.getHospitalName());
        doctor.put("isPediatrics",(depIdList.contains(doctorInfo.getSecondDepartId()) || doctorIdList.contains(doctorInfo.getDoctorId()))? "1":"0");
        abilityMap.put("doctor",doctor);
        return abilityMap;
    }

}