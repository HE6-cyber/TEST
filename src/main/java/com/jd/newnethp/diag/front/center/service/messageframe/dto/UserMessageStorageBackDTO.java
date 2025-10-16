package com.jd.newnethp.diag.front.center.service.messageframe.dto;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-05-24 20:22
 */
public class UserMessageStorageBackDTO {
    /**
     *消息id
     */
    private Integer id;
    /**
     *消息类型
     */
    private Integer mesType;

    /**
     * 病情描述
     */
    private String diseaseDesc;
    /**
     * 病情图片描述
     */
    private String diseasePic;

    /**
     *原图key
     */
    private String originalImgKey;
    /**
     *原图宽度
     */
    private Integer originalImgWidth;
    /**
     *原图高度
     */
    private Integer originalImgHeight;
    /**
     *原图url
     */
    private String originalImgUrl;

    /**
     *压缩图高度
     */
    private Integer compressImgHeight;
    /**
     *压缩图宽度
     */
    private Integer compressImgWidth;
    /**
     *压缩图短地址
     */
    private String compressImgShortUrl;
    /**
     *压缩图地址
     */
    private String compressImgUrl;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getMesType() {
        return mesType;
    }

    public void setMesType(Integer mesType) {
        this.mesType = mesType;
    }

    public String getDiseaseDesc() {
        return diseaseDesc;
    }

    public void setDiseaseDesc(String diseaseDesc) {
        this.diseaseDesc = diseaseDesc;
    }

    public String getDiseasePic() {
        return diseasePic;
    }

    public void setDiseasePic(String diseasePic) {
        this.diseasePic = diseasePic;
    }

    public String getOriginalImgKey() {
        return originalImgKey;
    }

    public void setOriginalImgKey(String originalImgKey) {
        this.originalImgKey = originalImgKey;
    }

    public Integer getOriginalImgWidth() {
        return originalImgWidth;
    }

    public void setOriginalImgWidth(Integer originalImgWidth) {
        this.originalImgWidth = originalImgWidth;
    }

    public Integer getOriginalImgHeight() {
        return originalImgHeight;
    }

    public void setOriginalImgHeight(Integer originalImgHeight) {
        this.originalImgHeight = originalImgHeight;
    }

    public String getOriginalImgUrl() {
        return originalImgUrl;
    }

    public void setOriginalImgUrl(String originalImgUrl) {
        this.originalImgUrl = originalImgUrl;
    }

    public Integer getCompressImgHeight() {
        return compressImgHeight;
    }

    public void setCompressImgHeight(Integer compressImgHeight) {
        this.compressImgHeight = compressImgHeight;
    }

    public Integer getCompressImgWidth() {
        return compressImgWidth;
    }

    public void setCompressImgWidth(Integer compressImgWidth) {
        this.compressImgWidth = compressImgWidth;
    }

    public String getCompressImgShortUrl() {
        return compressImgShortUrl;
    }

    public void setCompressImgShortUrl(String compressImgShortUrl) {
        this.compressImgShortUrl = compressImgShortUrl;
    }

    public String getCompressImgUrl() {
        return compressImgUrl;
    }

    public void setCompressImgUrl(String compressImgUrl) {
        this.compressImgUrl = compressImgUrl;
    }

    @Override
    public String toString() {
        return "UserMessageStorageBackDTO{" +
                "id=" + id +
                ", mesType=" + mesType +
                ", diseaseDesc='" + diseaseDesc + '\'' +
                ", diseasePic='" + diseasePic + '\'' +
                ", originalImgKey='" + originalImgKey + '\'' +
                ", originalImgWidth=" + originalImgWidth +
                ", originalImgHeight=" + originalImgHeight +
                ", originalImgUrl='" + originalImgUrl + '\'' +
                ", compressImgHeight=" + compressImgHeight +
                ", compressImgWidth=" + compressImgWidth +
                ", compressImgShortUrl='" + compressImgShortUrl + '\'' +
                ", compressImgUrl='" + compressImgUrl + '\'' +
                '}';
    }
}
