package com.jd.newnethp.diag.front.center.script.doctordetail;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDescDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生详情-医生简介描述
 */
public class DoctorDetailVegaDoctorDesc extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {

        logger.info("DoctorDetailVegaDoctorDesc script binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaDoctorDesc script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }

        // 获取医生简介描述配置
        String descConfigKey = DoctorDetailConstant.DOCTOR_DETAIL_COMPONENTS_CONFIG_PREFIX+DoctorDetailConstant.DOCTOR_DESC_CONFIG_KEY;
        String descConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, descConfigKey);
        if (StringUtil.isEmpty(descConfigString)) {
            return result;
        }
        List<Map<String, Object>> doctorDescConfig = JsonUtil.parseObject(descConfigString, List.class);
        logger.info("DoctorDetailVegaDoctorDesc script->doctorDescConfig:{}", JsonUtil.toJSONString(doctorDescConfig));

        String doctorDescConfigString = JsonUtil.toJSONString(doctorDescConfig);

        //构建替换配置信息中的变量的对象
        Map<String, Object> variateParam = new HashMap<>(8);
        variateParam.put(DoctorDetailConstant.PEFER_CONFIG_KEY, originalDoctorDetail.getDoctorGoodAt().replaceAll("\"" , "'"));
        variateParam.put(DoctorDetailConstant.DESCRIPTION_CONFIG_KEY, originalDoctorDetail.getDoctorIntro().replaceAll("\"" , "'"));
        String variateParamString = JsonUtil.toJSONString(variateParam);
        logger.info("DoctorDetailVegaDoctorDesc script->variateParamString converBefore: {}", variateParamString);
        //替换配置中的变量
        String replaceResult = ParseParamterUtil.findParamAndReplace(doctorDescConfigString, variateParamString);
        replaceResult = replaceResult.replaceAll("\\\n", "\\\\n");
        logger.info("DoctorDetailVegaDoctorDesc script->replaceResult: {}", replaceResult);
        List<DoctorDescDTO> descResult = JsonUtil.parseArray(replaceResult, DoctorDescDTO.class);

        result.put("doctorDescList", descResult);

        logger.info("DoctorDetailVegaDoctorDesc script->result={}", JsonUtil.toJSONString(result));
        return result;
    }
}
