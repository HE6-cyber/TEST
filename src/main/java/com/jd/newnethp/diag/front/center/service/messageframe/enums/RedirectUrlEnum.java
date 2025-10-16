package com.jd.newnethp.diag.front.center.service.messageframe.enums;

import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;

import java.util.Arrays;

/**
 * url枚举
 *
 * @author chenweixu3
 * @date 2021/04/08
 */
public enum RedirectUrlEnum {

    IM("/im/?diagId=%s&venderId=%s&productCode=%s", DomainTypeEnum.IM.name(), LandPageEnum.IM.name(), VenderIdEnum.JINGDONG.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    IM_WITHOUT_DIAG("/im/?relationId=%s&venderId=%s&productCode=%s", DomainTypeEnum.IM.name(), LandPageEnum.IM_WITHOUT_DIAG.name(), VenderIdEnum.JINGDONG.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    RX_DETAIL("/s/my/prescribe/detail?rxId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.RX_DETAIL.name(), VenderIdEnum.JINGDONG.getId()),

    PRI_RX_DETAIL("/pri_prescription/prescription/detail?rxId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.RX_DETAIL.name(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    MULTI_RX_DETAIL("/s/my/multiplePres?rxId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.MULTI_RX_DETAIL.name(), VenderIdEnum.JINGDONG.getId()),

    PRI_MULTI_RX_DETAIL("/pri_s/multiplePres?rxId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.MULTI_RX_DETAIL.name(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    ORDER_EVALUATION("/s/EvaluationManage/EvaluationDetail?orderId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.ORDER_EVALUATION.name(), VenderIdEnum.JINGDONG.getId()),

    PRI_ORDER_EVALUATION("/pri_evaluation/evaluate?orderId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.ORDER_EVALUATION.name(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    DIAG_LIST("/s/inquiry/history?venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.DIAG_LIST.name(), VenderIdEnum.JINGDONG.getId()),

    PRI_DIAG_LIST("/pri_inquiry/inquiryList?venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.DIAG_LIST.name(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.NANKAI.getId()),

    PRI_DIAG_LIST_ARUISI("/syhuiai/consult/inquirylist/?queryChannel=3&patientName=&statusFiltering=&pageIndex=1&pageSize=20&venderId=%s&productCode=%s&tenantType=%s", DomainTypeEnum.M.name(), LandPageEnum.DIAG_LIST.name(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    DEPARTMENT_LIST("/s/departmentList?venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.DEPARTMENT_LIST.name(), VenderIdEnum.JINGDONG.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.HUIAI.getId()),

    DIAG_DETAIL("/s/inquiry/detail?orderId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.DIAG_DETAIL.name(), VenderIdEnum.JINGDONG.getId(), VenderIdEnum.CZHYY.getId()),

    PRI_DIAG_DETAIL("/pri_s/inquiry/detail?orderId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.DIAG_DETAIL.name(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    ZXZJ("/s/summary?rxId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.ZXZJ.name(), VenderIdEnum.JINGDONG.getId()),

    PRI_ZXZJ("/pri_s/summary?rxId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.ZXZJ.name(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    SUMMARY("/s/inquiry/summary?diagId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.SUMMARY.name(), VenderIdEnum.JINGDONG.getId()),

    PRI_SUMMARY("/pri_s/inquiry/summary?diagId=%s&venderId=%s&productCode=%s", DomainTypeEnum.M.name(), LandPageEnum.SUMMARY.name(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    QUESTIONNAIRE("/s/questionnaire/start?toolId=%s&ticketId=%s", DomainTypeEnum.M.name(), LandPageEnum.QUESTIONNAIRE.name(), VenderIdEnum.JINGDONG.getId()),

    PRI_QUESTIONNAIRE("/pri_inquiry/questionnaire/start?toolId=%s&ticketId=%s", DomainTypeEnum.M.name(), LandPageEnum.QUESTIONNAIRE.name(), VenderIdEnum.NANKAI.getId(), VenderIdEnum.ANDING.getId(), VenderIdEnum.HNZYY.getId(), VenderIdEnum.HUIAI.getId(), VenderIdEnum.BDSGYY.getId()),

    ;


    /**
     * 相对 url
     */
    private String url;

    /**
     * 域名类型
     */
    private String domainType;

    /**
     * 落地页
     */
    private String landPage;

    /**
     * Field vender
     */
    private Long[] vender;

    /**
     * Constructor RedirectUrlEnum creates a new RedirectUrlEnum instance.
     *
     * @param url of type String
     * @param landPage of type String
     * @param vender of type Long...
     */
    RedirectUrlEnum(String url, String domainType, String landPage, Long... vender) {
        this.url = url;
        this.domainType = domainType;
        this.landPage = landPage;
        this.vender = vender;
    }

    /**
     * Constructor RedirectUrlEnum creates a new RedirectUrlEnum instance.
     *
     * @param url of type String
     */
    RedirectUrlEnum(String url) {
        this.url = url;
    }

    /**
     * Method getUrl returns the url of this RedirectUrlEnum object.
     *
     *
     *
     * @return the url (type String) of this RedirectUrlEnum object.
     */
    public String getUrl() {
        return url;
    }

    /**
     * Method setUrl sets the url of this RedirectUrlEnum object.
     *
     *
     *
     * @param url the url of this RedirectUrlEnum object.
     *
     * @return RedirectUrlEnum
     */
    public RedirectUrlEnum setUrl(String url) {
        this.url = url;
        return this;
    }

    /**
     * Method build
     *
     * @param domain of type DomainEnum
     * @param params of type Object...
     * @return String
     */
//    public String build(DomainEnum domain, Object... params) {
//        return domain.getDomain() + String.format(this.url, params);
//    }

    /**
     * Method getLandPage returns the landPage of this RedirectUrlEnum object.
     *
     *  落地页
     *
     * @return the landPage (type String) of this RedirectUrlEnum object.
     */
    public String getLandPage() {
        return landPage;
    }

    /**
     * Method setLandPage sets the landPage of this RedirectUrlEnum object.
     *
     *  落地页
     *
     * @param landPage the landPage of this RedirectUrlEnum object.
     *
     * @return RedirectUrlEnum
     */
    public RedirectUrlEnum setLandPage(String landPage) {
        this.landPage = landPage;
        return this;
    }

    /**
     * Method getVender returns the vender of this RedirectUrlEnum object.
     *
     *  Field vender
     *
     * @return the vender (type Long[]) of this RedirectUrlEnum object.
     */
    public Long[] getVender() {
        return vender;
    }

    /**
     * Method setVender sets the vender of this RedirectUrlEnum object.
     *
     *  Field vender
     *
     * @param vender the vender of this RedirectUrlEnum object.
     *
     * @return RedirectUrlEnum
     */
    public RedirectUrlEnum setVender(Long[] vender) {
        this.vender = vender;
        return this;
    }

    /**
     * Method getDomainType returns the domainType of this RedirectUrlEnum object.
     *
     *  域名类型
     *
     * @return the domainType (type String) of this RedirectUrlEnum object.
     */
    public String getDomainType() {
        return domainType;
    }

    /**
     * Method setDomainType sets the domainType of this RedirectUrlEnum object.
     *
     *  域名类型
     *
     * @param domainType the domainType of this RedirectUrlEnum object.
     *
     * @return RedirectUrlEnum
     */
    public RedirectUrlEnum setDomainType(String domainType) {
        this.domainType = domainType;
        return this;
    }

    /**
     * Method fromUrl
     *
     * @param url of type String
     * @return RedirectUrlEnum
     */
    public static RedirectUrlEnum fromUrl(String url) {
        RedirectUrlEnum[] redirectUrlEnums = RedirectUrlEnum.values();
        for (RedirectUrlEnum redirectUrlEnum : redirectUrlEnums) {
            if(redirectUrlEnum.getUrl().equals(url)) {
                return redirectUrlEnum;
            }
        }
        return null;
    }

    /**
     * Method toString
     * @return String
     */
    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("RedirectUrlEnum{");
        sb.append("url='").append(url).append('\'');
        sb.append(", domainType='").append(domainType).append('\'');
        sb.append(", landPage='").append(landPage).append('\'');
        sb.append(", vender=").append(vender == null ? "null" : Arrays.asList(vender).toString());
        sb.append('}');
        return sb.toString();
    }

}