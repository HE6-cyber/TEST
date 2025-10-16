package com.jd.newnethp.diag.front.center.service.messageframe.util;

import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.trade.center.export.core.enums.NethpDaigEventTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 问诊单事件转换工具
 *
 * @author chenweixu3
 */
@Component
public class DiagEventConversionUtil {

    @Autowired
    private DuccUtil duccUtil;

    public String diagEventConversion(NethpDaigEventTypeEnum nethpDaigEventTypeEnum, NethpDiagEventParam nethpDiagEventParam) {
        if (NethpDaigEventTypeEnum.UPDATE_DIAG_FINISH.getCode().equals(nethpDaigEventTypeEnum.getCode())) {
            if ("update_diag_time".equals(nethpDiagEventParam.getUpdateDiagDataType())) {
                return nethpDaigEventTypeEnum.getCode() + "_UPDATE_DIAG_TIME";
            } else if ("update_patient_info".equals(nethpDiagEventParam.getUpdateDiagDataType())) {
                return nethpDaigEventTypeEnum.getCode() + "_UPDATE_PATIENT_INFO";
            } else if ("apply_appointment_time".equals(nethpDiagEventParam.getUpdateDiagDataType())) {
                // 患者修改预约时间
                return nethpDaigEventTypeEnum.getCode() + "_APPLY_APPOINTMENT_TIME";
            } else if ("update_appointment_time".equals(nethpDiagEventParam.getUpdateDiagDataType())) {
                // 医生确认患者修改预约时间
                return nethpDaigEventTypeEnum.getCode() + "_UPDATE_APPOINTMENT_TIME";
            };
        }
        return nethpDaigEventTypeEnum.getCode();
    }

}