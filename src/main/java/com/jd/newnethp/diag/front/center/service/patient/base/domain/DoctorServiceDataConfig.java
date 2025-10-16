package com.jd.newnethp.diag.front.center.service.patient.base.domain;

/**
 * 医生详情页头部信息服务数据配置
 *
 * @author dupenglun
 * @date 2021-04-20 14:42
 */
public class DoctorServiceDataConfig {

    /**
     * 是否展示
     */
    private boolean showFlag;

    /**
     * 是否参与义诊
     */
    private boolean showActivityFlag;

    public boolean getShowFlag() {
        return showFlag;
    }

    public void setShowFlag(boolean showFlag) {
        this.showFlag = showFlag;
    }

    public boolean getShowActivityFlag() {
        return showActivityFlag;
    }

    public void setShowActivityFlag(boolean showActivityFlag) {
        this.showActivityFlag = showActivityFlag;
    }
}
