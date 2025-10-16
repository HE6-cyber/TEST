package com.jd.newnethp.diag.front.center.service.patient.evaluation.domain;

import java.math.BigDecimal;

/**
 * 划价结果信息
 */
public class RegFeeResultInfo {
    /**
     * 医保支付金额
     */
    private BigDecimal insureAmount;
    /**
     * 个人账户支付金额
     */
    private BigDecimal accountAmount;
    /**
     * 现金支付金额
     */
    private BigDecimal cashAmount;
    /**
     * 减免金额
     */
    private BigDecimal waiverAmount;
    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    public BigDecimal getInsureAmount() {
        return insureAmount;
    }

    public void setInsureAmount(BigDecimal insureAmount) {
        this.insureAmount = insureAmount;
    }

    public BigDecimal getAccountAmount() {
        return accountAmount;
    }

    public void setAccountAmount(BigDecimal accountAmount) {
        this.accountAmount = accountAmount;
    }

    public BigDecimal getCashAmount() {
        return cashAmount;
    }

    public void setCashAmount(BigDecimal cashAmount) {
        this.cashAmount = cashAmount;
    }

    public BigDecimal getWaiverAmount() {
        return waiverAmount;
    }

    public void setWaiverAmount(BigDecimal waiverAmount) {
        this.waiverAmount = waiverAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
