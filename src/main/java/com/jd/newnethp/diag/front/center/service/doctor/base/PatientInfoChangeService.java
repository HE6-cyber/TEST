package com.jd.newnethp.diag.front.center.service.doctor.base;

import com.jd.newnethp.diag.front.center.export.message.dto.PatientInfoChangeParam;

/**
 * 患者主数据信息变更处理
 *
 * @author zhangzengke
 * @date 2022-04-22 16:14
 */
public interface PatientInfoChangeService {

    /**
     * 患者主数据信息变更处理
     * @param  param
     * @return Boolean
     */
    Boolean doBusiness(PatientInfoChangeParam param);

}
