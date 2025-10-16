package com.jd.newnethp.diag.front.center.service.messageframe.enums;

/**
 * 落地页枚举
 *
 * @author chenweixu3
 * @date 2021/04/08
 */

public enum LandPageEnum {

    IM(DomainTypeEnum.IM.name()),

    IM_WITHOUT_DIAG(DomainTypeEnum.IM.name()),

    RX_DETAIL(DomainTypeEnum.M.name()),

    PRI_RX_DETAIL(DomainTypeEnum.M.name()),

    MULTI_RX_DETAIL(DomainTypeEnum.M.name()),

    ORDER_EVALUATION(DomainTypeEnum.M.name()),

    DIAG_LIST(DomainTypeEnum.M.name()),

    DEPARTMENT_LIST(DomainTypeEnum.M.name()),

    DIAG_DETAIL(DomainTypeEnum.M.name()),

    ZXZJ(DomainTypeEnum.M.name()),

    SUMMARY(DomainTypeEnum.M.name()),

    QUESTIONNAIRE(DomainTypeEnum.M.name()),

    ;

    /**
     * Constructor LandPageEnum creates a new LandPageEnum instance.
     *
     * @param domainType of type String
     */
    LandPageEnum(String domainType) {}

}