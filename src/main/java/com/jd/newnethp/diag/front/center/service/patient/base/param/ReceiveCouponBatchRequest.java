package com.jd.newnethp.diag.front.center.service.patient.base.param;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzengke
 * @description
 * @date 2022/4/14
 */
public class ReceiveCouponBatchRequest implements Serializable {

    private static final long serialVersionUID = -1L;

    private String pin;
    private List<Coupon> coupons;
    private String ip;
    private String shshshfp;
    private String shshshfpa;
    private String shshshfpb;
    private String eid;
    private String fp;
    private String jda;
    private String userAgent;
    private String referUrl;
    private String userArea;

    public static class Coupon{

        private String encryptedKey;

        private Long ruleId;

        public String getEncryptedKey() {
            return encryptedKey;
        }

        public void setEncryptedKey(String encryptedKey) {
            this.encryptedKey = encryptedKey;
        }

        public Long getRuleId() {
            return ruleId;
        }

        public void setRuleId(Long ruleId) {
            this.ruleId = ruleId;
        }
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public List<Coupon> getCoupons() {
        return coupons;
    }

    public void setCoupons(List<Coupon> coupons) {
        this.coupons = coupons;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getShshshfp() {
        return shshshfp;
    }

    public void setShshshfp(String shshshfp) {
        this.shshshfp = shshshfp;
    }

    public String getShshshfpa() {
        return shshshfpa;
    }

    public void setShshshfpa(String shshshfpa) {
        this.shshshfpa = shshshfpa;
    }

    public String getShshshfpb() {
        return shshshfpb;
    }

    public void setShshshfpb(String shshshfpb) {
        this.shshshfpb = shshshfpb;
    }

    public String getEid() {
        return eid;
    }

    public void setEid(String eid) {
        this.eid = eid;
    }

    public String getFp() {
        return fp;
    }

    public void setFp(String fp) {
        this.fp = fp;
    }

    public String getJda() {
        return jda;
    }

    public void setJda(String jda) {
        this.jda = jda;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getReferUrl() {
        return referUrl;
    }

    public void setReferUrl(String referUrl) {
        this.referUrl = referUrl;
    }

    public String getUserArea() {
        return userArea;
    }

    public void setUserArea(String userArea) {
        this.userArea = userArea;
    }
}
