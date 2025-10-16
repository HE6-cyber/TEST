package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 提单卡片配置信息
 *
 * @author pengdeman
 */
public class SubmitOrderCardInfo {

    /**
     * sku 场景  ，与主数据对应
     */
    private String sceneCode;

    /**
     * 互医的值场景
     */
    private Integer scene;

    /**
     * 校验规则el表达式
     */
    private String checkRuleEl;

    /**
     * 校验规则
     * checkRuleBase、checkRuleFullTimeDoctor、checkRuleNewCustomer、checkRulePlus、checkRuleRightsNum、checkRuleServiceCard
     */
    private List<String> checkRule;

    /**
     * sku获取服务
     * defaultSkuGetService、serviceCardSkuGetService
     */
    private List<String> skuGetService;

    /**
     * 医生类型 11，兼职     61，全职
     */
    private Integer doctorType;

    /**
     * 是否支持优惠券
     */
    private boolean supportCoupon;

    /**
     * 是否智能选券
     */
    private boolean autoSelectCoupon;

    /**
     * 标题
     */
    private String title;

    /**
     * 二级标题
     */
    private String subtitle;
    /**
     * 三级标题
     */
    private String thirdTitle;

    /**
     * 问诊时长
     */
    private String duration;

    /**
     * 是否展示推荐标识
     */
    private boolean recommend;

    /**
     * 初始价格
     */
    private BigDecimal initialPrice;

    /**
     * 促销文案
     */
    private String promotionText;

    /**
     * 当前场景命中的时候，不再往后执行
     */
    private boolean runEnd;

    /**
     * 其它参数
     * 例如：权益次数 编码
     */
    private Map<String, String> param;

    /**
     * 主数据serviceType
     */
    private Integer serviceType;

    /**
     * 主数据businessType
     */
    private Integer businessType;

    /**
     * 排序权重
     */
    private Integer score;

    /**
     * 是否展示权益次数
     */
    private boolean showNumber;

    /**
     * 追问轮次
     */
    private Integer remainingNum;

    /**
     * 追问轮次
     */
    private String desc;

    /**
     * 图片链接
     */
    private String skuImage;

    /**
     * 卡片排序
     */
    private Integer sort;
    /**
     * 接口切换 1：老接口 2：新接口
     */
    private Integer serviceSwitch;

    /**
     * 卡片展示配置
     */
    private String cardJslt;

    /**
     * 校验规则el表达式V2
     */
    private String checkRuleElV2;

    /**
     * 卡片id
     */
    private String cardId;
    /**
     * 卡片url
     */
    private String cardUrl;

    /**
     * 扩展字段
     */
    private Map<String,String> extendsInfo;

    /**
     * 试金石实验id
     */
    private String expId;
    /**
     * 试金石实验标识
     */
    private String buriedStr;

    /**
     * 卡片标签
     */
    private String cardLabel;

    /**
     * 二级标题集合
     */
    private List<Map<String, Object>> subtitleList;

    /**
     * 限制次数的提单场景
     * @return
     */
    private Integer limitScene;
    /**
     * 订单下单限制类型
     * 可以不传，
     * 1代表校验0元单可提单数量
     */
    private Integer diagSubmitLimitType;

    /**
     * 组装卡片数据
     */
    private String assembleCardDataService;

    /**
     * 组装卡片数据
     */
    private List<String> assembleCardDataServiceList;

    /**
     * 费用类型
     */
    private String feeType;

    /**
     * 额外费用类型
     */
    private String extraType;

    /**
     * 费用类型
     */
    private String sceneType;

    /**
     * 扩展字段
     */
    private Map<String,Object> extendsDataInfo;

    /**
     * 优惠券处理
     */
    private String couponService;
    /**
     * 卡片名称，对应着前端的卡片代码，值由前端定义，配置在ducc的卡片对象上
     * https://joyspace.jd.com/sheets/RE7qEH2fOPZtzg3yyLEH
     */
    private String cardName;

    /**
     * 需要查询的活动Id类型
     */
    private List<Integer> activityIdType;

    public List<Integer> getActivityIdType() {
        return activityIdType;
    }

    public void setActivityIdType(List<Integer> activityIdType) {
        this.activityIdType = activityIdType;
    }

    public String getCouponService() {
        return couponService;
    }

    public void setCouponService(String couponService) {
        this.couponService = couponService;
    }

    public Map<String, Object> getExtendsDataInfo() {
        return extendsDataInfo;
    }

    public void setExtendsDataInfo(Map<String, Object> extendsDataInfo) {
        this.extendsDataInfo = extendsDataInfo;
    }

    public Map<String, String> getExtendsInfo() {
        return extendsInfo;
    }


    public void setExtendsInfo(Map<String, String> extendsInfo) {
        this.extendsInfo = extendsInfo;
    }

    public String getCardUrl() {
        return cardUrl;
    }

    public void setCardUrl(String cardUrl) {
        this.cardUrl = cardUrl;
    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    public String getCheckRuleElV2() {
        return checkRuleElV2;
    }

    public void setCheckRuleElV2(String checkRuleElV2) {
        this.checkRuleElV2 = checkRuleElV2;
    }

    public String getSceneCode() {
        return sceneCode;
    }

    public void setSceneCode(String sceneCode) {
        this.sceneCode = sceneCode;
    }

    public Integer getScene() {
        return scene;
    }

    public void setScene(Integer scene) {
        this.scene = scene;
    }

    public String getCheckRuleEl() {
        return checkRuleEl;
    }

    public void setCheckRuleEl(String checkRuleEl) {
        this.checkRuleEl = checkRuleEl;
    }

    public List<String> getCheckRule() {
        return checkRule;
    }

    public void setCheckRule(List<String> checkRule) {
        this.checkRule = checkRule;
    }

    public List<String> getSkuGetService() {
        return skuGetService;
    }

    public void setSkuGetService(List<String> skuGetService) {
        this.skuGetService = skuGetService;
    }

    public Integer getDoctorType() {
        return doctorType;
    }

    public void setDoctorType(Integer doctorType) {
        this.doctorType = doctorType;
    }

    public boolean getSupportCoupon() {
        return supportCoupon;
    }

    public void setSupportCoupon(boolean supportCoupon) {
        this.supportCoupon = supportCoupon;
    }

    public boolean getAutoSelectCoupon() {
        return autoSelectCoupon;
    }

    public void setAutoSelectCoupon(boolean autoSelectCoupon) {
        this.autoSelectCoupon = autoSelectCoupon;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public boolean getRecommend() {
        return recommend;
    }

    public void setRecommend(boolean recommend) {
        this.recommend = recommend;
    }

    public BigDecimal getInitialPrice() {
        return initialPrice;
    }

    public void setInitialPrice(BigDecimal initialPrice) {
        this.initialPrice = initialPrice;
    }

    public String getPromotionText() {
        return promotionText;
    }

    public void setPromotionText(String promotionText) {
        this.promotionText = promotionText;
    }

    public boolean isRunEnd() {
        return runEnd;
    }

    public void setRunEnd(boolean runEnd) {
        this.runEnd = runEnd;
    }

    public Map<String, String> getParam() {
        return param;
    }

    public void setParam(Map<String, String> param) {
        this.param = param;
    }

    public Integer getServiceType() {
        return serviceType;
    }

    public void setServiceType(Integer serviceType) {
        this.serviceType = serviceType;
    }

    public Integer getBusinessType() {
        return businessType;
    }

    public void setBusinessType(Integer businessType) {
        this.businessType = businessType;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public boolean getShowNumber() {
        return showNumber;
    }

    public void setShowNumber(boolean showNumber) {
        this.showNumber = showNumber;
    }

    public Integer getRemainingNum() {
        return remainingNum;
    }

    public void setRemainingNum(Integer remainingNum) {
        this.remainingNum = remainingNum;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getSkuImage() {
        return skuImage;
    }

    public void setSkuImage(String skuImage) {
        this.skuImage = skuImage;
    }

    public boolean isSupportCoupon() {
        return supportCoupon;
    }

    public boolean isAutoSelectCoupon() {
        return autoSelectCoupon;
    }

    public boolean isRecommend() {
        return recommend;
    }

    public boolean isShowNumber() {
        return showNumber;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getServiceSwitch() {
        return serviceSwitch;
    }

    public void setServiceSwitch(Integer serviceSwitch) {
        this.serviceSwitch = serviceSwitch;
    }

    public String getThirdTitle() {
        return thirdTitle;
    }

    public void setThirdTitle(String thirdTitle) {
        this.thirdTitle = thirdTitle;
    }

    public String getCardJslt() {
        return cardJslt;
    }

    public void setCardJslt(String cardJslt) {
        this.cardJslt = cardJslt;
    }

    public String getExpId() {
        return expId;
    }

    public void setExpId(String expId) {
        this.expId = expId;
    }

    public String getBuriedStr() {
        return buriedStr;
    }

    public void setBuriedStr(String buriedStr) {
        this.buriedStr = buriedStr;
    }

    public String getCardLabel() {
        return cardLabel;
    }

    public void setCardLabel(String cardLabel) {
        this.cardLabel = cardLabel;
    }

    public List<Map<String, Object>> getSubtitleList() {
        return subtitleList;
    }

    public void setSubtitleList(List<Map<String, Object>> subtitleList) {
        this.subtitleList = subtitleList;
    }

    public Integer getLimitScene() {
        return limitScene;
    }

    public void setLimitScene(Integer limitScene) {
        this.limitScene = limitScene;
    }

    public Integer getDiagSubmitLimitType() {
        return diagSubmitLimitType;
    }

    public void setDiagSubmitLimitType(Integer diagSubmitLimitType) {
        this.diagSubmitLimitType = diagSubmitLimitType;
    }

    public String getAssembleCardDataService() {
        return assembleCardDataService;
    }

    public void setAssembleCardDataService(String assembleCardDataService) {
        this.assembleCardDataService = assembleCardDataService;
    }

    public List<String> getAssembleCardDataServiceList() {
        return assembleCardDataServiceList;
    }

    public void setAssembleCardDataServiceList(List<String> assembleCardDataServiceList) {
        this.assembleCardDataServiceList = assembleCardDataServiceList;
    }

    public String getFeeType() {
        return feeType;
    }

    public void setFeeType(String feeType) {
        this.feeType = feeType;
    }

    public String getExtraType() {
        return extraType;
    }

    public void setExtraType(String extraType) {
        this.extraType = extraType;
    }

    public String getSceneType() {
        return sceneType;
    }

    public void setSceneType(String sceneType) {
        this.sceneType = sceneType;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }
}
