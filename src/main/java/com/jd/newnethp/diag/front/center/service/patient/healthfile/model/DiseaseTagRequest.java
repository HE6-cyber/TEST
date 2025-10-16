package com.jd.newnethp.diag.front.center.service.patient.healthfile.model;

import com.jd.newnethp.diag.front.center.service.patient.healthfile.enums.OperateTypeEnum;
import lombok.Data;

@Data
public class DiseaseTagRequest {
    /**
     * 患者全局id
     */
    private Long patientId;
    /**
     * 用户Pin
     */
    private String userPin;
    /**
     * 业务方类型
     */
    private String authorityRange;
    /**
     * 业务方类型明细
     */
    private String authorityRangeDetail;
    /**
     * @see OperateTypeEnum
     */
    private int operateType;
    
    public DiseaseTagRequest(){}
}
