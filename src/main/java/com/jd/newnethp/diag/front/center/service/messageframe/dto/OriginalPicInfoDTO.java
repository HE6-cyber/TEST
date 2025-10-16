package com.jd.newnethp.diag.front.center.service.messageframe.dto;

/**
 * @Classname OriginalPicInfoDTO
 * @Description TODO
 * @Date 2021/8/5 4:50 PM
 * @Created by xuheng
 */
public class OriginalPicInfoDTO {
    private String originalUrl;
    private String compressUrl;
    private int picHigh;
    private Integer picWide;

    private OriginalPicInfoDTO(OriginalPicInfoDTO.Builder builder) {
        this.setOriginalUrl(builder.originalUrl);
        this.setCompressUrl(builder.compressUrl);
        this.setPicHigh(builder.picHigh);
        this.setPicWide(builder.picWide);
    }

    public String getOriginalUrl() {
        return this.originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public String getCompressUrl() {
        return this.compressUrl;
    }

    public void setCompressUrl(String compressUrl) {
        this.compressUrl = compressUrl;
    }

    public int getPicHigh() {
        return this.picHigh;
    }

    public void setPicHigh(int picHigh) {
        this.picHigh = picHigh;
    }

    public Integer getPicWide() {
        return this.picWide;
    }

    public void setPicWide(Integer picWide) {
        this.picWide = picWide;
    }

    public OriginalPicInfoDTO() {
    }

    public static final class Builder {
        private String originalUrl;
        private String compressUrl;
        private int picHigh;
        private Integer picWide;

        public Builder() {
        }

        public OriginalPicInfoDTO.Builder originalUrl(String val) {
            this.originalUrl = val;
            return this;
        }

        public OriginalPicInfoDTO.Builder compressUrl(String val) {
            this.compressUrl = val;
            return this;
        }

        public OriginalPicInfoDTO.Builder picHigh(int val) {
            this.picHigh = val;
            return this;
        }

        public OriginalPicInfoDTO.Builder picWide(Integer val) {
            this.picWide = val;
            return this;
        }

        public OriginalPicInfoDTO build() {
            return new OriginalPicInfoDTO(this);
        }
    }
}
