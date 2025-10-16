package com.jd.newnethp.diag.front.center.service.patient.base.domain;

/**
 * 医生详情页头部信息工作状态配置
 *
 * @author dupenglun
 * @date 2021-04-20 14:42
 */
public class DoctorWorkStatusConfig {

    /**
     * 是否展示
     */
    private boolean showFlag;

    /**
     * 非“开诊”提示语
     */
    private String offlinePrompt;

    public boolean getShowFlag() {
        return showFlag;
    }

    public void setShowFlag(boolean showFlag) {
        this.showFlag = showFlag;
    }

    public String getOfflinePrompt() {
        return offlinePrompt;
    }

    public void setOfflinePrompt(String offlinePrompt) {
        this.offlinePrompt = offlinePrompt;
    }

}
