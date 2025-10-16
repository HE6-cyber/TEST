package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

/**
 * @author wangmeng247
 * @date 2019/12/16 11:27:40
 */
public class JdXkSkuUrlVo {
    /**
     * 短链
     */
    private String shortURL;
    /**
     * 正常链接
     */
    private String clickURL;

    public String getShortURL() {
        return shortURL;
    }

    public JdXkSkuUrlVo setShortURL(String shortURL) {
        this.shortURL = shortURL;
        return this;
    }

    public String getClickURL() {
        return clickURL;
    }

    public JdXkSkuUrlVo setClickURL(String clickURL) {
        this.clickURL = clickURL;
        return this;
    }
}
