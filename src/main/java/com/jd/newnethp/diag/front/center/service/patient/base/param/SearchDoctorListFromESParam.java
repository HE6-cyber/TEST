package com.jd.newnethp.diag.front.center.service.patient.base.param;

import java.util.Set;

/**
 * 查询医生白名单参数
 * 目前只支持这么多后续再补充
 *
 * @author mawenjie12
 * @date 2020-07-08 14:46
 */
public class SearchDoctorListFromESParam {
    /**
     * 查询页码
     */
    private Integer pageIndex;

    /**
     * 展示条数
     */
    private Integer pageSize;
    /**
     * 一级科室ID
     */
    private Integer departmentId;
    /**
     * 二级科室ID
     */
    private Integer secondDepartmentId;

    /**
     * 排序标志 不传是默认排序
     * patientEvaluationRate--患者好评率  receivePatientNum--接诊人数  averageResponseTime --   接诊人数
     */
    private String sortItem;
    /**
     * 白名单信息
     *
     * 10027：家庭医生-开通预约电话医生
     * 10028：家庭医生-开通预约视频医生
     */
    private Set<Long> dictionaryIdSet;

    /**
     * 职业类型 1兼职2全职
     */
    private Integer jobType;

    /**
     * 默认是升序
     * ASC(1, "升序"),
     * DESC(2, "降序");
     */
    private Integer sort;

    public Integer getPageIndex() {
        return pageIndex;
    }

    public void setPageIndex(Integer pageIndex) {
        this.pageIndex = pageIndex;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public Integer getSecondDepartmentId() {
        return secondDepartmentId;
    }

    public void setSecondDepartmentId(Integer secondDepartmentId) {
        this.secondDepartmentId = secondDepartmentId;
    }

    public Set<Long> getDictionaryIdSet() {
        return dictionaryIdSet;
    }

    public void setDictionaryIdSet(Set<Long> dictionaryIdSet) {
        this.dictionaryIdSet = dictionaryIdSet;
    }

    public Integer getJobType() {
        return jobType;
    }

    public void setJobType(Integer jobType) {
        this.jobType = jobType;
    }

    public String getSortItem() {
        return sortItem;
    }

    public void setSortItem(String sortItem) {
        this.sortItem = sortItem;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
