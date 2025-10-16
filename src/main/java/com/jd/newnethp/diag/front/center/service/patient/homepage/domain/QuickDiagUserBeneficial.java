package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import io.swagger.models.auth.In;

/**
 * 极速问诊楼层用户权益
 *
 * @author dupenglun
 * @date 2021-07-02 14:53
 */
public class QuickDiagUserBeneficial {

    /**
     * 权益总次数
     */
    private Integer totalCount;

    /**
     * 剩余次数
     */
    private Integer residueCount;

    /**
     * 权益类型
     */
    private Integer beneficialProvider;

    /**
     * 极速问诊icon
     */
    private String iconUrl;

    /**
     * 极速问诊单量（前一日）
     */
    private Integer fastDiagCount;

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getResidueCount() {
        return residueCount;
    }

    public void setResidueCount(Integer residueCount) {
        this.residueCount = residueCount;
    }

    public Integer getBeneficialProvider() {
        return beneficialProvider;
    }

    public void setBeneficialProvider(Integer beneficialProvider) {
        this.beneficialProvider = beneficialProvider;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public Integer getFastDiagCount() {
        return fastDiagCount;
    }

    public void setFastDiagCount(Integer fastDiagCount) {
        this.fastDiagCount = fastDiagCount;
    }

    @Override
    public String toString() {
        return "QuickDiagUserBeneficial{" +
                "totalCount=" + totalCount +
                ", residueCount=" + residueCount +
                ", beneficialProvider=" + beneficialProvider +
                ", iconUrl='" + iconUrl + '\'' +
                ", fastDiagCount=" + fastDiagCount +
                '}';
    }
}
