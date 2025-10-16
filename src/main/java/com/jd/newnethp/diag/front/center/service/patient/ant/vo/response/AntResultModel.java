package com.jd.newnethp.diag.front.center.service.patient.ant.vo.response;

import java.util.List;

/**
 * @author wangmeng247
 * @date 2019/12/18 10:31:33
 */
public class AntResultModel<T> {
    /**
     * skuId
     */
    private List<String> skuId;
    /**
     * 渠道商id
     */
    private String facilitatorId;
    /**
     * 子渠道商id
     */
    private String subUnionId;

    /**
     * 是否vip  2--是；1--否
     * 是否存在用户：0-不存在；1-存在
     */
    private String status;

    private T skuIdInfo;
    /**
     * 不存在则跳转蚂蚁注册地址
     */
    private String registerUrl;

    /**
     * 数量
     */
    private Integer count;

    //坚持名言
    /**
     * 内容
     */
    private String content;
    /**
     * 名言作者
     */
    private String author;
    /**
     * 名言图片
     */
    private String imgUri;

    //我的医生关键信息
    /**
     * 是否有未读信息(true|有未读  false|无未读消息)
     */
    private Boolean hasUnRead;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 医生头像
     */
    private String doctorImgUrl;
    /**
     * 消息类型
     * 1-文本；2-图片；3-语音
     */
    private Integer contentType;
    /**
     * 消息类型
     * openId
     */
    private String openId;


    private static String status_ok = "2";


    public List<String> getSkuId() {
        return skuId;
    }

    public AntResultModel setSkuId(List<String> skuId) {
        this.skuId = skuId;
        return this;
    }

    public String getFacilitatorId() {
        return facilitatorId;
    }

    public AntResultModel setFacilitatorId(String facilitatorId) {
        this.facilitatorId = facilitatorId;
        return this;
    }

    public String getSubUnionId() {
        return subUnionId;
    }

    public AntResultModel setSubUnionId(String subUnionId) {
        this.subUnionId = subUnionId;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public AntResultModel setStatus(String status) {
        this.status = status;
        return this;
    }

    public T getSkuIdInfo() {
        return skuIdInfo;
    }

    public AntResultModel<T> setSkuIdInfo(T skuIdInfo) {
        this.skuIdInfo = skuIdInfo;
        return this;
    }

    public Boolean isVip(){
        if (status_ok.equals(status)){
            return true;
        }else{
            return false;
        }
    }

    public String getRegisterUrl() {
        return registerUrl;
    }

    public AntResultModel<T> setRegisterUrl(String registerUrl) {
        this.registerUrl = registerUrl;
        return this;
    }

    public Integer getCount() {
        return count;
    }

    public AntResultModel<T> setCount(Integer count) {
        this.count = count;
        return this;
    }

    public String getContent() {
        return content;
    }

    public AntResultModel<T> setContent(String content) {
        this.content = content;
        return this;
    }

    public String getAuthor() {
        return author;
    }

    public AntResultModel<T> setAuthor(String author) {
        this.author = author;
        return this;
    }

    public String getImgUri() {
        return imgUri;
    }

    public AntResultModel<T> setImgUri(String imgUri) {
        this.imgUri = imgUri;
        return this;
    }

    public Boolean getHasUnRead() {
        return hasUnRead;
    }

    public AntResultModel<T> setHasUnRead(Boolean hasUnRead) {
        this.hasUnRead = hasUnRead;
        return this;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public AntResultModel<T> setDoctorName(String doctorName) {
        this.doctorName = doctorName;
        return this;
    }

    public String getDoctorImgUrl() {
        return doctorImgUrl;
    }

    public AntResultModel<T> setDoctorImgUrl(String doctorImgUrl) {
        this.doctorImgUrl = doctorImgUrl;
        return this;
    }

    public Integer getContentType() {
        return contentType;
    }

    public AntResultModel<T> setContentType(Integer contentType) {
        this.contentType = contentType;
        return this;
    }

    public String getOpenId() {
        return openId;
    }

    public AntResultModel<T> setOpenId(String openId) {
        this.openId = openId;
        return this;
    }
}
