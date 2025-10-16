package com.jd.newnethp.diag.front.center.service.newuser.dto;

/**
 * 新用户的条件对象
 *
 * @author liuxiaoye9
 */
public class NewUserCheckVegaResultDTO {

    /**
     * 问诊类型
     */
    private Integer diagType;

    /**
     * 问诊单状态
     */
    private Integer diagNoseStatus;

    /**
     * 问诊场景值
     */
    private Integer businessScene;

    /**
     * 问诊单id
     */
    private Long diagId;

    /**
     * 是否是新人标识 1是 0不是
     */
    private Integer isNewUserFlag;

    public Integer getIsNewUserFlag() {
        return isNewUserFlag;
    }

    public void setIsNewUserFlag(Integer isNewUserFlag) {
        this.isNewUserFlag = isNewUserFlag;
    }

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }

    public Integer getDiagType() {
        return diagType;
    }

    public void setDiagType(Integer diagType) {
        this.diagType = diagType;
    }

    public Integer getDiagNoseStatus() {
        return diagNoseStatus;
    }

    public void setDiagNoseStatus(Integer diagNoseStatus) {
        this.diagNoseStatus = diagNoseStatus;
    }

    public Integer getBusinessScene() {
        return businessScene;
    }

    public void setBusinessScene(Integer businessScene) {
        this.businessScene = businessScene;
    }

    @Override
    public String toString() {
        return "NewUserCheckVegaResultDTO{" +
                "diagType=" + diagType +
                ", diagNoseStatus=" + diagNoseStatus +
                ", businessScene=" + businessScene +
                '}';
    }
}
