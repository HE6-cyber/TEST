package com.jd.newnethp.diag.front.center.service.patient.hall.bo;

import lombok.Builder;
import lombok.Data;

/**
 * 请填写类的描述
 * 医生是否活跃
 * @author liujiangshan1
 * @date 2022-07-22 14:23
 */
@Data
@Builder
public class DoctorActiveBO {
    /**
     * 是否活跃
     */
    private boolean isActive;

    /**
     * 排班类型
     */
    private Integer scheduleService;
    /**
     * scheduleType
     * Integer
     * 排班类型(1-普通 2-专家 3-特需)
     *
     * scheduleService
     * Integer
     * 排班服务（0-图文问诊 1-电话问诊 2-视屏问诊 3-电话+视屏）
     */
    private Integer scheduleType;
}
