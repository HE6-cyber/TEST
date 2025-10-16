package com.jd.newnethp.diag.front.center.service.patient.im.recommendservice;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;

import java.util.Map;

/**
 * IM推荐医生服务规则校验
 *
 * @author pengdeman
 */
public interface CheckRuleService {

    /**
     * 校验服务是否展示
     *
     * @param doctorDetailDTO 医生详情信息
     * @param config 配置信息
     * @param pin 用户pin
     * @return 校验结果
     */
    Boolean imServiceCheckRule(DoctorDetailDTO doctorDetailDTO, Map<String, Object> config, String pin);
}
