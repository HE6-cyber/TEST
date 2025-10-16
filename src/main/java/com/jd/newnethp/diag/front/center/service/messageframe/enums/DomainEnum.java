package com.jd.newnethp.diag.front.center.service.messageframe.enums;

import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;

/**
 * 域名枚举
 *
 * @author chenweixu3
 * @date 2021/04/08
 */
public enum DomainEnum {

    /**
     * 公域患者im
     */
    IM("https://im.healthjd.com", DomainTypeEnum.IM.name(), VenderIdEnum.JINGDONG.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.HUIAI.getId()),
    /**
     * 公域患者m端
     */
    PATIENT_M("https://m.healthjd.com", DomainTypeEnum.M.name(), VenderIdEnum.JINGDONG.getId()),
    /**
     * 私域患者m端
     */
    PRI_TJNK_PATIENT_M("https://pri-diag.healthjd.com", DomainTypeEnum.M.name(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.HUIAI.getId()),

    ;

    /**
     * Field domain
     */
    private String domain;

    /**
     * Field type
     */
    private String type;

    /**
     * Field vender
     */
    private Long[] venderId;

    /**
     * Constructor DomainEnum creates a new DomainEnum instance.
     *
     * @param domain of type String
     * @param type   of type String
     * @param venderId of type VenderIdEmum
     */
    DomainEnum(String domain, String type, Long... venderId) {
        this.domain = domain;
        this.type = type;
        this.venderId = venderId;
    }

    /**
     * Method getDomain returns the domain of this DomainEnum object.
     *
     * @return the domain (type String) of this DomainEnum object.
     */
    public String getDomain() {
        return domain;
    }

    /**
     * Method setDomain sets the domain of this DomainEnum object.
     *
     * @param domain the domain of this DomainEnum object.
     *
     * @return DomainEnum
     */
    public DomainEnum setDomain(String domain) {
        this.domain = domain;
        return this;
    }

    /**
     * Method getType returns the type of this DomainEnum object.
     *
     * @return the type (type String) of this DomainEnum object.
     */
    public String getType() {
        return type;
    }

    /**
     * Method setType sets the type of this DomainEnum object.
     *
     * @param type the type of this DomainEnum object.
     *
     * @return DomainEnum
     */
    public DomainEnum setType(String type) {
        this.type = type;
        return this;
    }

    /**
     * Method getVender returns the vender of this DomainEnum object.
     *
     * @return the vender (type VenderEmum) of this DomainEnum object.
     */
    public Long[] getVenderId() {
        return venderId;
    }

    /**
     * Method setVender sets the vender of this DomainEnum object.
     *
     * @param venderId the venderId of this DomainEnum object.
     *
     * @return DomainEnum
     */
    public DomainEnum setVenderId(Long[] venderId) {
        this.venderId = venderId;
        return this;
    }

    /**
     * Method toString
     *
     * @return String
     */
    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("DomainEnum{");
        sb.append("domain='").append(domain).append('\'');
        sb.append(", type='").append(type).append('\'');
        sb.append(", venderId=").append(venderId);
        sb.append('}');
        return sb.toString();
    }

}