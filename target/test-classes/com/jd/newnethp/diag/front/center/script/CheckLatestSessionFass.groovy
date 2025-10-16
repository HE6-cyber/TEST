package com.jd.newnethp.diag.front.center.script

import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService
import com.jd.newnethp.in.diag.export.im.dto.PidDpinNewDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.tp.common.utils.Objects
import org.springframework.beans.factory.annotation.Autowired

/**
 * IM会话页 为您推荐判断是否有会话
 * checkLatestSessionFass
 * author zhangshaodi
 * @date 2023/7/4 11:14
 */
class CheckLatestSessionFass extends SingletonScript{
    @Autowired
    private PatientHealthFileService patientHealthFileService;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    Object run(Binding binding) {
        Map resultMap = new HashMap();
        /**
         * 开关，为了便于线上控制
         */
        Boolean sfFirstOrderLimitSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "sfFirstOrderLimitSwitch",false);
        if (!sfFirstOrderLimitSwitch) {
            logger.info("CheckLatestSessionFass->checkLatestSession->doctorServiceTimeSwitch={}", sfFirstOrderLimitSwitch);
            resultMap.put("doctorServiceCheckResult",true)
            return true;
        }
        logger.info("CheckLatestSessionFass param:{}", JsonUtil.toJSONString(binding));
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
        PidDpinNewDTO pidDpinNewDTO = patientHealthFileService.queryLatestSession(doctorDetail.getDoctorId(), pin);
        logger.info("CheckLatestSessionFass->checkLatestSession->pidDpinNewDTO={}", JsonUtil.toJSONString(pidDpinNewDTO));
        /**
         * 这样做是因为会话的接口会返回对象，所以要再判断下pidDpinNewDTO.getPid()是否为null
         */
        resultMap.put("doctorServiceCheckResult",pidDpinNewDTO != null && pidDpinNewDTO.getPid() != null)
        return resultMap;
    }
}
