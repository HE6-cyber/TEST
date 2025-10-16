package com.jd.newnethp.diag.front.center.service.patient.lrj.domain;

/**
 * 急速视频问诊单id
 *
 * @author liudehui1
 * @date 2020-01-03 11:38
 */
public class QuickVideoDiag {
    /**
     * 问诊中的问诊单id
     */
    private Long ingDiagId;
    /**
     * 待接诊的问诊单id
     */
    private Long waritDiagId;
    /**
     * 待接诊订单号
     */
    private Long waitOrderId;

    public Long getIngDiagId() {
        return ingDiagId;
    }

    public void setIngDiagId(Long ingDiagId) {
        this.ingDiagId = ingDiagId;
    }

    public Long getWaritDiagId() {
        return waritDiagId;
    }

    public void setWaritDiagId(Long waritDiagId) {
        this.waritDiagId = waritDiagId;
    }

    public Long getWaitOrderId() {
        return waitOrderId;
    }

    public void setWaitOrderId(Long waitOrderId) {
        this.waitOrderId = waitOrderId;
    }
}
