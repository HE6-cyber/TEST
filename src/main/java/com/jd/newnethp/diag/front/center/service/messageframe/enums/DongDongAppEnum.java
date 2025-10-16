package com.jd.newnethp.diag.front.center.service.messageframe.enums;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum;

/**
 * Enum DongDongAppEnum
 * 按租户
 *
 * @author jinxin25
 * @date  on 2019/08/01 0001
 */
public enum DongDongAppEnum {

    /**
     * 京东公域互联网医院
     */
    JD_NETHP("jd.dyf", "jd.doctor", "京东公域互联网医院", TenantTypeEnum.JD_JD),

    /**
     * 京东私域互联网医院-南开
     */
    NK_JD_NETHP("jd.dyf", "jd.doctor", "京东私域互联网医院-南开", TenantTypeEnum.POP_NK),

    /**
     * 京东互联网医院-人民日报
     */
    RMRB_JD_NETHP("jd.dyf", "jd.doctor", "京东互联网医院-人民日报", TenantTypeEnum.JD_RMRB),

    /**
     * 宠物医院
     */
    CHWYY_JD_NETHP("jd.dyf", "jd.joydoctor", "宠物医院", TenantTypeEnum.JD_CHWYY),

    ;


    /**
     * 患者端
     */
    private String patientApp;

    /** 医生端  */
    private String doctorApp;

    /**
     * app说明
     */
    private String desc;

    /**
     * Field tenant
     */
    private TenantTypeEnum tenant;

    DongDongAppEnum(String patientApp, String doctorApp, String desc, TenantTypeEnum tenant) {
        this.patientApp = patientApp;
        this.doctorApp = doctorApp;
        this.desc = desc;
        this.tenant = tenant;
    }

    /**
     * Method getPatientApp returns the patientApp of this DongDongAppEnum object.
     *
     *  患者端
     *
     * @return the patientApp (type String) of this DongDongAppEnum object.
     */
    public String getPatientApp() {
        return patientApp;
    }

    /**
     * Method setPatientApp sets the patientApp of this DongDongAppEnum object.
     *
     *  患者端
     *
     * @param patientApp the patientApp of this DongDongAppEnum object.
     *
     * @return DongDongAppEnum
     */
    public DongDongAppEnum setPatientApp(String patientApp) {
        this.patientApp = patientApp;
        return this;
    }

    /**
     * Method getDoctorApp returns the doctorApp of this DongDongAppEnum object.
     *
     * 医生端
     *
     * @return the doctorApp (type String) of this DongDongAppEnum object.
     */
    public String getDoctorApp() {
        return doctorApp;
    }

    /**
     * Method setDoctorApp sets the doctorApp of this DongDongAppEnum object.
     *
     * 医生端
     *
     * @param doctorApp the doctorApp of this DongDongAppEnum object.
     *
     * @return DongDongAppEnum
     */
    public DongDongAppEnum setDoctorApp(String doctorApp) {
        this.doctorApp = doctorApp;
        return this;
    }

    /**
     * Method getDesc returns the desc of this DongDongAppEnum object.
     *
     *  app说明
     *
     * @return the desc (type String) of this DongDongAppEnum object.
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Method setDesc sets the desc of this DongDongAppEnum object.
     *
     *  app说明
     *
     * @param desc the desc of this DongDongAppEnum object.
     *
     * @return DongDongAppEnum
     */
    public DongDongAppEnum setDesc(String desc) {
        this.desc = desc;
        return this;
    }

    public TenantTypeEnum getTenant() {
        return tenant;
    }

    public DongDongAppEnum setTenant(TenantTypeEnum tenant) {
        this.tenant = tenant;
        return this;
    }

    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("DongDongAppEnum{");
        sb.append("patientApp='").append(patientApp).append('\'');
        sb.append(", doctorApp='").append(doctorApp).append('\'');
        sb.append(", desc='").append(desc).append('\'');
        sb.append(", tenant=").append(tenant);
        sb.append('}');
        return sb.toString();
    }

    public static DongDongAppEnum fromTenant(String tenant) {
        if(StringUtil.isBlank(tenant)) {
            return JD_NETHP;
        }
        DongDongAppEnum[] dongDongAppEnums = DongDongAppEnum.values();
        for(DongDongAppEnum dongDongAppEnum : dongDongAppEnums) {
            if(dongDongAppEnum.tenant.getCode().equals(tenant)) {
                return dongDongAppEnum;
            }
        }
        return JD_NETHP;
    }
}
