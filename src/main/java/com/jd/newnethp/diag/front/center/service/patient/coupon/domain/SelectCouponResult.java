package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponInfoDTO;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author wangmeng247
 * @date 2019/11/13
 */
public class SelectCouponResult{
    /**
     * 返回码
     */
    private String code;
    /**
     * 返回信息
     */
    private String msg;
    /**
     * 是否成功
     */
    private boolean success;
    /**
     * 结果列表
     */
    private List<CouponInfoDTO> couponInfoDTOList = new ArrayList();

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<CouponInfoDTO> getCouponInfoDTOList() {
        return couponInfoDTOList;
    }

    public void setCouponInfoDTOList(List<CouponInfoDTO> couponInfoDTOList) {
        this.couponInfoDTOList = couponInfoDTOList;
    }
}
