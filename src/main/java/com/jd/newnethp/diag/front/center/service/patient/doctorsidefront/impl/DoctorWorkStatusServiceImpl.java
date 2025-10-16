package com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.side.front.export.doctorworkstatus.dto.DoctorWorkStatusDTO;
import com.jd.nethp.doctor.side.front.export.doctorworkstatus.service.jsf.DoctorWorkStatusExportService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.DoctorWorkStatusService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户（医生）状态相关接口
 *
 * @author dupenglun
 * @date 2020-08-27 10:28
 */
@Service
public class DoctorWorkStatusServiceImpl implements DoctorWorkStatusService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DoctorWorkStatusExportService doctorWorkStatusExportService;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.impl.DoctorWorkStatusServiceImpl.queryDoctorWorkStatus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Integer queryDoctorWorkStatus(String doctorPin) {
        logger.info("DoctorWorkStatusServiceImpl-->queryDoctorWorkStatus,doctorPin={}", doctorPin);
        try {
            JsfResult<DoctorWorkStatusDTO> result = doctorWorkStatusExportService.queryDoctorWorkStatus(doctorPin);
            logger.info("DoctorWorkStatusServiceImpl-->queryDoctorWorkStatus,,result={}", JsonUtil.toJSONString(result));
            if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                return result.getData().getWorkStatus();
            }
            logger.info("DoctorWorkStatusServiceImpl-->queryDoctorWorkStatus,workStatus={}", result.getData().getStatus());
        } catch (Throwable e) {
            logger.error("DoctorWorkStatusServiceImpl-->queryDoctorWorkStatus,error", e.getMessage());
        }
        //默认返回“关诊”
        return FrontConstant.DOCTOR_WORK_STATUS_CLOSE_CLINICAL;
    }
}