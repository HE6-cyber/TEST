package com.jd.newnethp.diag.front.center.service.screenTool;

import java.util.Date;

/**
 * @Classname ScreenRecordInfo
 * @Description 检测记录信息
 * @Date 2023/8/15 11:24 上午
 * @Created by xuheng
 */
public class ScreenRecordInfo {
    /**
     * 检测记录id
     * 业务主键
     */
    private Long screenRecordId;
    /**
     * 检测项id
     * 关联检测模版表
     */
    private Long screenItemId;
    /**
     * 用户pin
     * 始终不为空
     */
    private String userPin;
    /**
     * 会话id
     * 不区分单聊和群聊
     */
    private String sid;
    /**
     * 患者id
     */
    private Long pid;
    /**
     * 检测科室id
     */
    private Long screenDepartmentId;
    /**
     * 检测主诉
     */
    private String screenDesc;
    /**
     * 检测结果
     * json串
     */
    private String screenResult;
    /**
     * 检测开始时间
     */
    private Date startTime;
    /**
     * 检测结束时间
     */
    private Date endTime;
    /**
     * 检测状态
     * 1=检测中
     * 2=已完成
     */
    private Integer screenStatus;

    public Long getScreenRecordId() {
        return screenRecordId;
    }

    public void setScreenRecordId(Long screenRecordId) {
        this.screenRecordId = screenRecordId;
    }

    public Long getScreenItemId() {
        return screenItemId;
    }

    public void setScreenItemId(Long screenItemId) {
        this.screenItemId = screenItemId;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getSid() {
        return sid;
    }

    public void setSid(String sid) {
        this.sid = sid;
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public Long getScreenDepartmentId() {
        return screenDepartmentId;
    }

    public void setScreenDepartmentId(Long screenDepartmentId) {
        this.screenDepartmentId = screenDepartmentId;
    }

    public String getScreenDesc() {
        return screenDesc;
    }

    public void setScreenDesc(String screenDesc) {
        this.screenDesc = screenDesc;
    }

    public String getScreenResult() {
        return screenResult;
    }

    public void setScreenResult(String screenResult) {
        this.screenResult = screenResult;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getScreenStatus() {
        return screenStatus;
    }

    public void setScreenStatus(Integer screenStatus) {
        this.screenStatus = screenStatus;
    }
}
