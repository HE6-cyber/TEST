package com.jd.newnethp.diag.front.center.service.prediagguide.domain;

import java.math.BigDecimal;

/**
 * @Author liliting1
 * @Date 2024/3/6
 * @Description:
 * @Version 1.0
 */
public class WaitReceptTimeDTO {

    /**
     * 医生当前时间平均接诊时长 单位：分钟
     */
    BigDecimal personAverageDuration ;

    /**
     * 同级别医生当前时间平均接诊时长
     */
    BigDecimal levelAverageDuration ;

    /**
     * 当前时间标
     * 1:白天 2:晚上 3:凌晨
     */
    private  Integer timeFlag;

    /**
     * 医生当前时间平均接诊时长 的文本表达形式
     * 如：xx分钟 x小时
     */
    private  String waitTimeText;

    public BigDecimal getPersonAverageDuration() {
        return personAverageDuration;
    }

    public void setPersonAverageDuration(BigDecimal personAverageDuration) {
        this.personAverageDuration = personAverageDuration;
    }

    public BigDecimal getLevelAverageDuration() {
        return levelAverageDuration;
    }

    public void setLevelAverageDuration(BigDecimal levelAverageDuration) {
        this.levelAverageDuration = levelAverageDuration;
    }

    public Integer getTimeFlag() {
        return timeFlag;
    }

    public void setTimeFlag(Integer timeFlag) {
        this.timeFlag = timeFlag;
    }

    public String getWaitTimeText() {
        return waitTimeText;
    }

    public void setWaitTimeText(String waitTimeText) {
        this.waitTimeText = waitTimeText;
    }
}
