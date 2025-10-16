package com.jd.newnethp.diag.front.center.service.patient.base.domain;

import java.util.*;

/**
 * 医生服务配置信息
 */
public class DoctorServiceInfoConfig {
    /**
     * 图标
     */
    private String icon;
    /**
     * 服务名称
     */
    private String name;
    /**
     * 排除项
     */
    private List<String> excludeSubList;
    /**
     * 服务子项
     */
    private Map<String,Object> subListInfo;
    /**
     * 扩展项
     */
    private Map<String, Object> ext;
    /**
     * 时间与价格之间的分隔符
     */
    private String splitChar;
    /**
     * 描述信息
     */
    private String desc;
    /**
     * 价格描述信息
     */
    private String priceDesc;

    /**
     * 扩展名称
     */
    private String name2;

    /**
     * 自定义轮次信息
     */
    private Integer customSessionRound;

    /**
     * sku跳转链接
     */
    private String skuLinkUrl;

    /**
     * sku 替换链接
     */
    private String skuReplaceUrl;

    /**
     * 提单场景
     */
    private Integer businessScene;

    /**
     * 校验
     */
    private Boolean checkSubmitOrder;

    /**
     * 判断是否有进行中的问诊单
     */
    private Boolean judgeInDiag;

    /**
     * 义诊活动名称
     */
    private String volunteerActiveName;

    /**
     *义诊活动副标题
     */
    private String volunteerActiveDesc;

    /**
     * 是否计算配置的服务时长
     */
    private Boolean countServiceTime;

    /**
     * 是否查主数据服务时长
     */
    private Boolean getMainDataServiceTime;
    /**
     * 描述信息
     */
    private String extDesc;

    /**
     * 是否使用义诊活动的问诊时长
     */
    private Boolean useVolunteerActiveDiagTime;
    /**
     * 允许暴露或业务需要用到的医生服务
     * 格式为 serviceType_businessType_sceneCode
     * 20240119添加
     */
    private List<String> allownServiceList;

    public Boolean getJudgeInDiag() {
        return judgeInDiag;
    }

    public void setJudgeInDiag(Boolean judgeInDiag) {
        this.judgeInDiag = judgeInDiag;
    }

    public Boolean getCheckSubmitOrder() {
        return checkSubmitOrder;
    }

    public void setCheckSubmitOrder(Boolean checkSubmitOrder) {
        this.checkSubmitOrder = checkSubmitOrder;
    }

    public Integer getBusinessScene() {
        return businessScene;
    }

    public void setBusinessScene(Integer businessScene) {
        this.businessScene = businessScene;
    }

    public String getSkuLinkUrl() {
        return skuLinkUrl;
    }

    public void setSkuLinkUrl(String skuLinkUrl) {
        this.skuLinkUrl = skuLinkUrl;
    }

    public String getName2() {
        return name2;
    }

    public void setName2(String name2) {
        this.name2 = name2;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getExcludeSubList() {
        return excludeSubList;
    }

    public void setExcludeSubList(List<String> excludeSubList) {
        this.excludeSubList = excludeSubList;
    }

    public Map<String, Object> getSubListInfo() {
        return subListInfo;
    }

    public void setSubListInfo(Map<String, Object> subListInfo) {
        this.subListInfo = subListInfo;
    }

    public Map<String, Object> getExt() {
        return ext;
    }

    public void setExt(Map<String, Object> ext) {
        this.ext = ext;
    }

    public String getSplitChar() {
        return splitChar;
    }

    public void setSplitChar(String splitChar) {
        this.splitChar = splitChar;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getPriceDesc() {
        return priceDesc;
    }

    public void setPriceDesc(String priceDesc) {
        this.priceDesc = priceDesc;
    }

    public Integer getCustomSessionRound() {
        return customSessionRound;
    }

    public void setCustomSessionRound(Integer customSessionRound) {
        this.customSessionRound = customSessionRound;
    }

    public String getVolunteerActiveName() {
        return volunteerActiveName;
    }

    public void setVolunteerActiveName(String volunteerActiveName) {
        this.volunteerActiveName = volunteerActiveName;
    }

    public String getVolunteerActiveDesc() {
        return volunteerActiveDesc;
    }

    public void setVolunteerActiveDesc(String volunteerActiveDesc) {
        this.volunteerActiveDesc = volunteerActiveDesc;
    }

    public String getSkuReplaceUrl() {
        return skuReplaceUrl;
    }

    public void setSkuReplaceUrl(String skuReplaceUrl) {
        this.skuReplaceUrl = skuReplaceUrl;
    }

    public Boolean getCountServiceTime() {
        return countServiceTime;
    }

    public void setCountServiceTime(Boolean countServiceTime) {
        this.countServiceTime = countServiceTime;
    }

    public Boolean getGetMainDataServiceTime() {
        return getMainDataServiceTime;
    }

    public void setGetMainDataServiceTime(Boolean getMainDataServiceTime) {
        this.getMainDataServiceTime = getMainDataServiceTime;
    }

    public Boolean getUseVolunteerActiveDiagTime() {
        return useVolunteerActiveDiagTime;
    }

    public void setUseVolunteerActiveDiagTime(Boolean useVolunteerActiveDiagTime) {
        this.useVolunteerActiveDiagTime = useVolunteerActiveDiagTime;
    }

    //升序排序
    public static <K, V extends Comparable<? super V>> Map<K, V> sortByValueAscending(Map<K, V> map)
    {
        List<Map.Entry<K, V>> list = new LinkedList<Map.Entry<K, V>>(map.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<K, V>>()
        {
            @Override
            public int compare(Map.Entry<K, V> o1, Map.Entry<K, V> o2)
            {
                int compare = (o1.getValue()).compareTo(o2.getValue());
                return compare;
            }
        });

        Map<K, V> result = new LinkedHashMap<K, V>();
        for (Map.Entry<K, V> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public String getExtDesc() {
        return extDesc;
    }

    public void setExtDesc(String extDesc) {
        this.extDesc = extDesc;
    }

    public List<String> getAllownServiceList() {
        return allownServiceList;
    }

    public void setAllownServiceList(List<String> allownServiceList) {
        this.allownServiceList = allownServiceList;
    }
}
