package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorEvaluationDTO;

/**
 * @Author liliting1
 * @Date 2024/12/4
 * @Description: 评价楼层 对象
 * @Version 1.0
 */
public class CommentFloorDTO {
    /**
     * 是否显示楼层
     * true 显示
     * false 隐藏
     */
    private boolean isShowFloor;


    /**
     * 选中的tab
     * 1 选中 线上，2 线中线下
     */
    private Byte selectTab;


    /**
     * 线下评价信息
     */
    private DoctorEvaluationDTO offLineDoctorEvaluationDTO;

    /**
     * 线上评价信息
     */
    private DoctorEvaluationDTO onLineDoctorEvaluationDTO;

    public boolean isShowFloor() {
        return isShowFloor;
    }

    public void setShowFloor(boolean showFloor) {
        isShowFloor = showFloor;
    }

    public Byte getSelectTab() {
        return selectTab;
    }

    public void setSelectTab(Byte selectTab) {
        this.selectTab = selectTab;
    }

    public DoctorEvaluationDTO getOffLineDoctorEvaluationDTO() {
        return offLineDoctorEvaluationDTO;
    }

    public void setOffLineDoctorEvaluationDTO(DoctorEvaluationDTO offLineDoctorEvaluationDTO) {
        this.offLineDoctorEvaluationDTO = offLineDoctorEvaluationDTO;
    }

    public DoctorEvaluationDTO getOnLineDoctorEvaluationDTO() {
        return onLineDoctorEvaluationDTO;
    }

    public void setOnLineDoctorEvaluationDTO(DoctorEvaluationDTO onLineDoctorEvaluationDTO) {
        this.onLineDoctorEvaluationDTO = onLineDoctorEvaluationDTO;
    }
}
