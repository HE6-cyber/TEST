package com.jd.newnethp.diag.front.center.service.patient.base.param;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/4/6 16:07
 */
public class PopAskWindowParam {

    /**
     * 是否弹窗
     */
    private String canPop;
    /**
     * 问诊单id
     */
    private Long diagId;
    /**
     * 跳转链接
     */
    private String skuLinkUrl;

    public String getSkuLinkUrl() {
        return skuLinkUrl;
    }

    public void setSkuLinkUrl(String skuLinkUrl) {
        this.skuLinkUrl = skuLinkUrl;
    }

    public String getCanPop() {
        return canPop;
    }

    public void setCanPop(String canPop) {
        this.canPop = canPop;
    }

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }
}
