package com.jd.newnethp.diag.front.center.service.script.imrecommendservice;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

/**
 * 检验便捷复诊服务展示规则
 * @author pengdeman
 */
public class CheckExamineMinutelyScript extends SingletonScript {

    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;

    @Override
    public Object run(Binding binding) {
        Map<String, Boolean> result = new HashMap<>();
        result.put("doctorServiceCheckResult", true);
        try {
            logger.info("CheckExamineMinutelyScript binding={}", JsonUtil.toJSONString(binding));
            String pin;
            DoctorDetailDTO doctorDetail;
            if (Objects.nonNull(binding.getVariable("param"))) {
                Map<String, Object> param = (Map<String, Object>) binding.getVariable("param");
                doctorDetail = (DoctorDetailDTO) param.get("doctorDetail");
                pin = (String) param.get("pin");
            } else {
                doctorDetail = (DoctorDetailDTO) binding.getVariable("doctorDetail");
                pin = (String) binding.getVariable("pin");
            }
            result.put("doctorServiceCheckResult", doctorBaseInfoService.checkDoctorShowFastService(doctorDetail.getDoctorId(), pin));
            logger.info("CheckExamineMinutelyScript -> examineMinutelyBl={}", result.get("doctorServiceCheckResult"));
        } catch (Exception e) {
            logger.error("CheckExamineMinutelyScript error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_CheckExamineMinutelyScript_error, String.format("IM推荐服务便捷复诊服务展示规则脚本异常, pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
        }
        return result;
    }
}
