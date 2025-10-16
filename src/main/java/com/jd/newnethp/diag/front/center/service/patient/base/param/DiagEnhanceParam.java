package com.jd.newnethp.diag.front.center.service.patient.base.param;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/30 10:09
 */
public class DiagEnhanceParam {
    //平均接诊时间
    private Long averageResponseTime;
    //退诊时间
    private Long withdrawalTimeLong;
    //接诊后回复患者 默认超时时长 30分钟(白天）
    private Long answerTimeoutDay;
    //接诊后回复患者 默认超时时长 40分钟(晚上）
    private Long answerTimeoutNight;
    //计时开始时间
    private String startTime;
    //计时结束时间
    private String endTime;
    //追问消息默认回复时长
    private Long isAskTime;
    public Long getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(Long averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public Long getWithdrawalTimeLong() {
        return withdrawalTimeLong;
    }

    public void setWithdrawalTimeLong(Long withdrawalTimeLong) {
        this.withdrawalTimeLong = withdrawalTimeLong;
    }

    public Long getAnswerTimeoutDay() {
        return answerTimeoutDay;
    }

    public void setAnswerTimeoutDay(Long answerTimeoutDay) {
        this.answerTimeoutDay = answerTimeoutDay;
    }

    public Long getAnswerTimeoutNight() {
        return answerTimeoutNight;
    }

    public void setAnswerTimeoutNight(Long answerTimeoutNight) {
        this.answerTimeoutNight = answerTimeoutNight;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Long getIsAskTime() {
        return isAskTime;
    }

    public void setIsAskTime(Long isAskTime) {
        this.isAskTime = isAskTime;
    }
}
