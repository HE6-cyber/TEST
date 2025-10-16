package com.jd.newnethp.diag.front.center.service.mq.dto;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import org.joda.time.DateTime;
import org.joda.time.Duration;
import org.slf4j.Logger;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * 服务包履约消息规则配置
 *
 * @author chenweixu3
 * @date 2021-06-02 16:27
 */
public class FulfilFinishRuleConfig {

    private final Logger logger = LogUtil.getLogger(FulfilFinishRuleConfig.class);

    private final Long afterDayInMinutes;
    private final Long beforeDayInMinutes;
    private final List<Integer> beneficialProviderWhiteList;
    private final Boolean diagInfoCheck;
    private final List<Integer> diagTypeWhiteList;
    private final List<Long> skuBlackList;


    public FulfilFinishRuleConfig(JSONObject jsonObject) {
        if (jsonObject == null) {
            logger.error("FulfilFinishRuleConfig-->constructor error jsonObject is null");
            throw new BusinessException(AppBusinessErrorCode.FULFILFINISH_MESSAGE_RULE_CONFIG_ERROR);
        }
        Long afterDayInMinutes = jsonObject.getLong("afterDayInMinutes");
        Long beforeDayInMinutes = jsonObject.getLong("beforeDayInMinutes");
        JSONArray beneficialProviderWhiteJSONArray = jsonObject.getJSONArray("beneficialProviderWhiteList");
        Boolean diagInfoCheck = jsonObject.getBoolean("diagInfoCheck");
        JSONArray diagTypeWhiteJSONArray = jsonObject.getJSONArray("diagTypeWhiteList");
        JSONArray skuBlackJSONArray = jsonObject.getJSONArray("skuBlackList");
        if (afterDayInMinutes == null) {
            logger.error("FulfilFinishRuleConfig-->constructor error afterDayInMinutes is null");
            throw new BusinessException(AppBusinessErrorCode.FULFILFINISH_MESSAGE_RULE_CONFIG_ERROR);
        }
        if (beforeDayInMinutes == null) {
            logger.error("FulfilFinishRuleConfig-->constructor error beforeDayInMinutes is null");
            throw new BusinessException(AppBusinessErrorCode.FULFILFINISH_MESSAGE_RULE_CONFIG_ERROR);
        }
        if (beneficialProviderWhiteJSONArray == null) {
            logger.error("FulfilFinishRuleConfig-->constructor error beneficialProviderWhiteJSONArray is null");
            throw new BusinessException(AppBusinessErrorCode.FULFILFINISH_MESSAGE_RULE_CONFIG_ERROR);
        }
        if (diagInfoCheck == null) {
            logger.error("FulfilFinishRuleConfig-->constructor error diagInfoCheck is null");
            throw new BusinessException(AppBusinessErrorCode.FULFILFINISH_MESSAGE_RULE_CONFIG_ERROR);
        }
        if (diagTypeWhiteJSONArray == null) {
            logger.error("FulfilFinishRuleConfig-->constructor error diagTypeWhiteJSONArray is null");
            throw new BusinessException(AppBusinessErrorCode.FULFILFINISH_MESSAGE_RULE_CONFIG_ERROR);
        }
        if (skuBlackJSONArray == null) {
            logger.error("FulfilFinishRuleConfig-->constructor error skuBlackJSONArray is null");
            throw new BusinessException(AppBusinessErrorCode.FULFILFINISH_MESSAGE_RULE_CONFIG_ERROR);
        }
        this.afterDayInMinutes = afterDayInMinutes;
        this.beforeDayInMinutes = beforeDayInMinutes;
        this.beneficialProviderWhiteList = beneficialProviderWhiteJSONArray.toJavaList(Integer.class);
        this.diagInfoCheck = diagInfoCheck;
        this.diagTypeWhiteList = diagTypeWhiteJSONArray.toJavaList(Integer.class);
        this.skuBlackList = skuBlackJSONArray.toJavaList(Long.class);
    }

    /**
     * 1. 服务包有效时间是否大于设置的afterDayInMinutes
     * 2. 服务包履约后afterDayInMinutes是否和过期前beforeDayInMinutes是同一天
     * @param effectiveDate 健管返回服务包生效时间
     * @param expiryDate 健管返回服务包过期时间
     * @return
     */
    public boolean afterDayAllow(Date effectiveDate, Date expiryDate) {
        if (effectiveDate != null && expiryDate != null) {
            Date after = new Date(effectiveDate.getTime() + afterDayInMinutes * 60 * 1000);
            Date before = new Date(expiryDate.getTime() - beforeDayInMinutes * 60 * 1000);
            if (expiryDate.after(after) && after.compareTo(before) != 0) {
                return true;
            } else {
                return false;
            }
        } else {
            logger.error("FulfilFinishRuleConfig-->afterDayAllow error effectiveDate or expiryDate is null");
            return false;
        }
    }

    /**
     * 1. 服务包有效时间是否大于beforeDayInMinutes
     * @param effectiveDate 健管返回服务包生效时间
     * @param expiryDate 健管返回服务包过期时间
     * @return
     */
    public boolean beforeDayAllow(Date effectiveDate, Date expiryDate) {
        if (effectiveDate != null && expiryDate != null) {
            Date before = new Date(expiryDate.getTime() - beforeDayInMinutes * 60 * 1000);
            if (effectiveDate.before(before)) {
                return true;
            } else {
                return false;
            }
        } else {
            logger.error("FulfilFinishRuleConfig-->beforeDayAllow error effectiveDate or expiryDate is null");
            return false;
        }
    }

    /**
     * 是否需要进行问诊单校验
     * @return
     */
    public boolean validDiagInfo() {
        if (diagInfoCheck == null) {
            return false;
        }
        return diagInfoCheck;
    }

    /**
     * 给定业务场景是否在白名单中
     * @param beneficialProvider 业务场景值
     * @return
     */
    public boolean beneficialProviderInWhiteList(Integer beneficialProvider) {
        if (CollectionUtils.isEmpty(beneficialProviderWhiteList)) {
            logger.warn("FulfilFinishRuleConfig-->beneficialProviderWhiteList is empty, return true");
            return true;
        }
        return beneficialProviderWhiteList.contains(beneficialProvider);
    }

    /**
     * 给定问诊单类型集合中，是否有一个问诊单类型在白名单中
     * @param diagTypeList 问诊单类型集合
     * @return
     */
    public boolean diagTypeInWhiteList(List<Integer> diagTypeList) {
        if (CollectionUtils.isEmpty(diagTypeWhiteList)) {
            logger.warn("FulfilFinishRuleConfig-->diagTypeList is empty, return true");
            return true;
        }
        for (Integer item : diagTypeList) {
            if (diagTypeWhiteList.contains(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 给定skuId是否在黑名单中
     * @param skuId skuId
     * @return
     */
    public boolean skuInBlackList(Long skuId) {
        if (CollectionUtils.isEmpty(skuBlackList)) {
            logger.warn("FulfilFinishRuleConfig-->skuBlackList is empty, return false");
            return false;
        }
        return skuBlackList.contains(skuId);
    }

    public Long getAfterDayInMinutes() {
        return afterDayInMinutes;
    }

    public Long getBeforeDayInMinutes() {
        return beforeDayInMinutes;
    }

    public List<Integer> getBeneficialProviderWhiteList() {
        return beneficialProviderWhiteList;
    }

    public Boolean getDiagInfoCheck() {
        return diagInfoCheck;
    }

    public List<Integer> getDiagTypeWhiteList() {
        return diagTypeWhiteList;
    }

    public List<Long> getSkuBlackList() {
        return skuBlackList;
    }

    public static void main(String[] args) {
        String checkConfig = "{\"afterDay\":\"7\",\"beforeDay\":\"3\",\"beneficialProviderWhiteList\":[128,10],\"diagInfoCheck\":true,\"diagTypeWhiteList\":[10003,30003,20003,10000,30000,20000,10013],\"skuBlackList\":[100010144437,100010216543,100010216547,100018005478,100010216549,100017683250,100017683234,100017683218,100010108721,100017483402,100018032950,100018032968,100018032966,100018032946,100018032948,100018032860,100018231642,100018231632,100010291793,100018231612,100018231614,100018244360,100018354868,100010349765,100010349771,100010349763,100010349767,100018407546,100018407542,100018407544,100010349769,100018407548,100018407524,100018354866,100018354834,100018354870,100018523280,100018523298,100018523276,100010388647,100018523296,100018542426,100018542424,100018523300,100018523256,100018523278,100010388645,100018523274,100018523294,100010388643,100018523258,100018523290,100018523292,100010388649,100010388641,100017628014,100018542390,100018542420,100018620470,100018672740,100010474761,100018781542,100018781548,100010474667,100018781494,100018781530,100018781526,100010474677,100018781496,100018781524,100018781506,100010474673,100018781554,100018781500,100018781522,100018781546,100018781498,100010474675,100018781528,100018781550,100010474671,100018781532,100018781544,100018781508,100010474669,100018781510,100018781552,100018781512,100010474681,100010474679,100010474683,100018781538,100018781574,100018781572,100010474695,100010474693,100018781560,100018781556,100018781516,100018781520,100018781580,100018781564,100018781566,100018781576,100018781536,100018781558,100018781540,100018781570,100010474691,100010474689,100018781578,100018781534,100010474685,100018781582,100010474687,100010474697,100018781518,100010474699,100018781562,100010474701,100018781568,100018781610,100010474713,100018781628,100018781584,100010474711,100018781606,100018781586,100018781604,100018781634,100018781596,100018781588,100018781636,100018781622,100018781600,100010474703,100010474707,100018781602,100018781594,100018781632,100018781614,100018781590,100018781626,100018781630,100018781598,100018781612,100018781624,100010474709,100018781592,100018781608,100010474705,100018781648,100018781666,100018781668,100018781616,100010474721,100018781664,100018781640,100018781644,100018781650,100018781638,100018781654,100018781618,100010474719,100010474717,100018781686,100018781690,100010474727,100018781692,100010474723,100018781662,100018781620,100018781642,100010474729,100018781684,100018781646,100018781652,100018781682,100018781688,100018781694,100010474725,100018781706,100018781700,100018781742,100018781658,100018781698,100010474733,100018781734,100018781710,100018781674,100018781678,100018781722,100018781730,100018781728,100018781732,100018781704,100018781680,100010474735,100018781670,100018781712,100010474731,100018781702,100018781672,100018781746,100018781724,100018781744,100018781714,100018781726,100018781676,100018781660,100018781708,100018781754,100018781738,100010474753,100010474749,100010474741,100018781720,100010474755,100018781766,100018781788,100018781750,100018781786,100018781762,100018781792,100018781748,100010474747,100018781782,100018781790,100010474757,100010474759,100010474745,100010474743,100010474751,100018781764,100018781770,100018781768,100018781794,100018781772,100018781752,100018781740,100018781784,100018911820,100010518031,100018911818,100010562603,100010562605,100019044530,100019218216,100019218190,100019218214,100019211898,100019218212,100019493350,100010712063,100019493334,100019493348,100019493364,100019493332]}";
        JSONObject jsonObject = JsonUtil.parseObject(checkConfig);
        FulfilFinishRuleConfig f = new FulfilFinishRuleConfig(jsonObject);
        System.out.println(JsonUtil.toJSONString(f));
        System.out.println(new Duration(new DateTime(), new DateTime().secondOfDay().withMaximumValue()).getStandardSeconds());
    }

}