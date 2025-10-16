package com.jd.newnethp.diag.front.center.service.patient.base.param;

import com.jd.newnethp.diag.front.center.common.enums.DiagServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.ioc.ServiceLocator;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDiagnoseService;
import lombok.Data;

import java.util.Date;

@Data
public class DoctorServiceParam {
    /**
     * 医生id
     */
    private Long doctorId;

    private String businessScene;

    /**
     * 日期
     */
    private Date appointDate;

    /**
     * 服务类型
     */
    private Integer serviceTypeId;

    /**
     * 医生号源id
     */
    private Long storeId;

    /**
     * 租户id,兼容医生服务查询
     */
    private String tenantId;

    private String userPin;

    private Long beneficialId;

    private Long skuId;

    /**
     * 业务类型 1:私人医生
     */
    private Integer businessType;
    /**
     * 用户所在渠道，查优惠券使用
     */
    private Integer channel;

    public DoctorDiagnoseService getQueryHandler() {
        //权益通用问诊
        DoctorDiagnoseService serviceHandler = null;
        if ("44".equals(this.businessScene)) {
            serviceHandler = ServiceLocator.current().getInstance(DiagServiceTypeEnum.STORE.getBean(), DoctorDiagnoseService.class);
        } else {
            serviceHandler = ServiceLocator.current().getInstance(DiagServiceTypeEnum.getBean(this.serviceTypeId), DoctorDiagnoseService.class);
        }
        return serviceHandler;
    }

}
