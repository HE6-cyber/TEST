package com.jd.newnethp.diag.front.center.service.rpc.screen.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 门店信息实体类
 */
public class StoreBaseInfo {

    /** 门店ID */
    private Long id;

    /** 门店名称（注：scf门店类型出参为店铺名称） */
    private String name;

    /** 经度 */
    private BigDecimal lng;

    /** 门店面积 */
    private BigDecimal area;

    /** 纬度 */
    private BigDecimal lat;

    /** 一级地址编码(京标) */
    private String addressProvinceCode;

    /** 二级地址编码(京标) */
    private String addressCityCode;

    /** 三级地址编码(京标) */
    private String addressCountryCode;

    /** 四级地址编码(京标) */
    private String addressStreetCode;

    /** 一级地址 */
    private String addressProvinceName;

    /** 二级地址 */
    private String addressCityName;

    /** 三级地址 */
    private String addressCountryName;

    /** 四级地址 */
    private String addressStreetName;

    /** 门店详细地址 */
    private String addressDetail;

    /** 商家ID */
    private Long venderId;

    /** 营业开始时间 */
    private String businessStartHours;

    /** 营业截止时间 */
    private String businessEndHours;

    /**
     * 门店打标（到家/当日达）
     * key: 当日达 （标识"当日达"，是中文） value：1 当日达
     * key: jddj_store (到家门店) coltype=111 模式 value：1 到家 2 平台 3 新通路
     * key: omni_channel_store （全渠道门店）value：1 全渠道o2o门店 2、scf-o2o门店 3 泰国门店
     * key: store_dada（达达快送）(主要用于配送展示) value：1 达达快送
     * key：delivery_mode(配送方式)（主要用于履约）value：1 商家自配送 2 到家达达 3 （物流O2O同城速配）4、pandago 5、lalamove
     * key：effectiveness(时效配置) value: 1 小时购
     */
    private Map<String, Integer> storeTag;

    /** 门店状态（见枚举cf 9.8 常用枚举值、通用常量定义） */
    private Integer status;

    /** 客服电话 */
    private String customerPhone;

    /** 门店电话 */
    private String storeTelephone;

    /** 门店手机号 */
    private String storeMobilePhone;

    /** 门店类型 */
    private Integer storeType;

    /** 起送价 单位：元 */
    private String initialDeliveryPrice;

    /** 限重重量 单位: 千克 */
    private String initialDeliveryWeight;

    /** 广告语 */
    private String slogan;

    /** 1有效 0无效 */
    private Integer yn;

    /**
     * 门店服务项
     * key: 服务编码（见枚举cf 9.8 常用枚举值、通用常量定义）
     * value：StoreServiceEntity
     */
    private Map<String, Object> storeServiceItems;

    /** BID */
    private Long bid;

    /** 门头照片：随机获取的一张门头照的图片存储空间url链接 */
    private String storePic;

    /** 门店Logo */
    private String storeLogo;

    /** 门店二级类目 */
    private String categoryId2;

    /** 业务类型：枚举值（见枚举cf 9.8 常用枚举值、通用常量定义） */
    private List<Integer> businessServiceList;

    /** 注册来源（见枚举cf 9.8 常用枚举值、通用常量定义） */
    private Integer registerSource;

    /** 外部id */
    private String outerId;

    /** 来自中台的buId305积理门店 */
    private Long buId;

    /** 门店子状态，目前对应积理门店的门店子状态 */
    private Integer subStatus;

    /** 子业态，来自积理系统和积理系统的业态字段信息租户业态枚举值统计 */
    private String subBusiness;

    /** 子组织ID，来自积理系统 */
    private String subOuId;

    /** 是否测试门店 true 测试门店 false 正式门店 */
    private Boolean testStore;

    /** 部门编号 */
    private Long departId;

    /** 项目编号 */
    private Long projectId;

    /** 虚拟地址 */
    private String displayAddress;

    /** 经营模式 */
    private Integer normalizedType;

    /** 创建人 */
    private String creater;

    /** 门店邮箱 */
    private String storeEmail;

    /**
     * 门店打标信息（2024年9月10日新增，替换原有数值类型map，兼容字符串的标签）
     * key: 当日达 （标识"当日达"，是中文） value：1 当日达
     * key: jddj_store (到家门店) coltype=111 模式 value：1 到家 2 平台 3 新通路
     * key: omni_channel_store （全渠道门店）value：1 全渠道o2o门店 2、scf-o2o门店 3 泰国门店
     * key：delivery_mode(配送方式)（主要用于履约）value：1 商家自配送 2 到家达达 3 （物流O2O同城速配）4、pandago 5、lalamove
     * key：effectiveness(时效配置) value: 1 小时购
     */
    private Map<String, String> storeTagInfo;

    public String getAddressCityCode() {
        return addressCityCode;
    }

    public void setAddressCityCode(String addressCityCode) {
        this.addressCityCode = addressCityCode;
    }

    public String getAddressCityName() {
        return addressCityName;
    }

    public void setAddressCityName(String addressCityName) {
        this.addressCityName = addressCityName;
    }

    public String getAddressCountryCode() {
        return addressCountryCode;
    }

    public void setAddressCountryCode(String addressCountryCode) {
        this.addressCountryCode = addressCountryCode;
    }

    public String getAddressCountryName() {
        return addressCountryName;
    }

    public void setAddressCountryName(String addressCountryName) {
        this.addressCountryName = addressCountryName;
    }

    public String getAddressDetail() {
        return addressDetail;
    }

    public void setAddressDetail(String addressDetail) {
        this.addressDetail = addressDetail;
    }

    public String getAddressProvinceCode() {
        return addressProvinceCode;
    }

    public void setAddressProvinceCode(String addressProvinceCode) {
        this.addressProvinceCode = addressProvinceCode;
    }

    public String getAddressProvinceName() {
        return addressProvinceName;
    }

    public void setAddressProvinceName(String addressProvinceName) {
        this.addressProvinceName = addressProvinceName;
    }

    public String getAddressStreetCode() {
        return addressStreetCode;
    }

    public void setAddressStreetCode(String addressStreetCode) {
        this.addressStreetCode = addressStreetCode;
    }

    public String getAddressStreetName() {
        return addressStreetName;
    }

    public void setAddressStreetName(String addressStreetName) {
        this.addressStreetName = addressStreetName;
    }

    public BigDecimal getArea() {
        return area;
    }

    public void setArea(BigDecimal area) {
        this.area = area;
    }

    public Long getBid() {
        return bid;
    }

    public void setBid(Long bid) {
        this.bid = bid;
    }

    public Long getBuId() {
        return buId;
    }

    public void setBuId(Long buId) {
        this.buId = buId;
    }

    public String getBusinessEndHours() {
        return businessEndHours;
    }

    public void setBusinessEndHours(String businessEndHours) {
        this.businessEndHours = businessEndHours;
    }

    public List<Integer> getBusinessServiceList() {
        return businessServiceList;
    }

    public void setBusinessServiceList(List<Integer> businessServiceList) {
        this.businessServiceList = businessServiceList;
    }

    public String getBusinessStartHours() {
        return businessStartHours;
    }

    public void setBusinessStartHours(String businessStartHours) {
        this.businessStartHours = businessStartHours;
    }

    public String getCategoryId2() {
        return categoryId2;
    }

    public void setCategoryId2(String categoryId2) {
        this.categoryId2 = categoryId2;
    }

    public String getCreater() {
        return creater;
    }

    public void setCreater(String creater) {
        this.creater = creater;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public Long getDepartId() {
        return departId;
    }

    public void setDepartId(Long departId) {
        this.departId = departId;
    }

    public String getDisplayAddress() {
        return displayAddress;
    }

    public void setDisplayAddress(String displayAddress) {
        this.displayAddress = displayAddress;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInitialDeliveryPrice() {
        return initialDeliveryPrice;
    }

    public void setInitialDeliveryPrice(String initialDeliveryPrice) {
        this.initialDeliveryPrice = initialDeliveryPrice;
    }

    public String getInitialDeliveryWeight() {
        return initialDeliveryWeight;
    }

    public void setInitialDeliveryWeight(String initialDeliveryWeight) {
        this.initialDeliveryWeight = initialDeliveryWeight;
    }

    public BigDecimal getLat() {
        return lat;
    }

    public void setLat(BigDecimal lat) {
        this.lat = lat;
    }

    public BigDecimal getLng() {
        return lng;
    }

    public void setLng(BigDecimal lng) {
        this.lng = lng;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getNormalizedType() {
        return normalizedType;
    }

    public void setNormalizedType(Integer normalizedType) {
        this.normalizedType = normalizedType;
    }

    public String getOuterId() {
        return outerId;
    }

    public void setOuterId(String outerId) {
        this.outerId = outerId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Integer getRegisterSource() {
        return registerSource;
    }

    public void setRegisterSource(Integer registerSource) {
        this.registerSource = registerSource;
    }

    public String getSlogan() {
        return slogan;
    }

    public void setSlogan(String slogan) {
        this.slogan = slogan;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStoreEmail() {
        return storeEmail;
    }

    public void setStoreEmail(String storeEmail) {
        this.storeEmail = storeEmail;
    }

    public String getStoreLogo() {
        return storeLogo;
    }

    public void setStoreLogo(String storeLogo) {
        this.storeLogo = storeLogo;
    }

    public String getStoreMobilePhone() {
        return storeMobilePhone;
    }

    public void setStoreMobilePhone(String storeMobilePhone) {
        this.storeMobilePhone = storeMobilePhone;
    }

    public String getStorePic() {
        return storePic;
    }

    public void setStorePic(String storePic) {
        this.storePic = storePic;
    }

    public Map<String, Object> getStoreServiceItems() {
        return storeServiceItems;
    }

    public void setStoreServiceItems(Map<String, Object> storeServiceItems) {
        this.storeServiceItems = storeServiceItems;
    }

    public Map<String, Integer> getStoreTag() {
        return storeTag;
    }

    public void setStoreTag(Map<String, Integer> storeTag) {
        this.storeTag = storeTag;
    }

    public Map<String, String> getStoreTagInfo() {
        return storeTagInfo;
    }

    public void setStoreTagInfo(Map<String, String> storeTagInfo) {
        this.storeTagInfo = storeTagInfo;
    }

    public String getStoreTelephone() {
        return storeTelephone;
    }

    public void setStoreTelephone(String storeTelephone) {
        this.storeTelephone = storeTelephone;
    }

    public Integer getStoreType() {
        return storeType;
    }

    public void setStoreType(Integer storeType) {
        this.storeType = storeType;
    }

    public String getSubBusiness() {
        return subBusiness;
    }

    public void setSubBusiness(String subBusiness) {
        this.subBusiness = subBusiness;
    }

    public String getSubOuId() {
        return subOuId;
    }

    public void setSubOuId(String subOuId) {
        this.subOuId = subOuId;
    }

    public Integer getSubStatus() {
        return subStatus;
    }

    public void setSubStatus(Integer subStatus) {
        this.subStatus = subStatus;
    }

    public Boolean getTestStore() {
        return testStore;
    }

    public void setTestStore(Boolean testStore) {
        this.testStore = testStore;
    }

    public Long getVenderId() {
        return venderId;
    }

    public void setVenderId(Long venderId) {
        this.venderId = venderId;
    }

    public Integer getYn() {
        return yn;
    }

    public void setYn(Integer yn) {
        this.yn = yn;
    }
}