package com.jd.newnethp.diag.front.center.service.docotrlist.dto;

import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;

import java.util.List;

/**
 * 医生列表信息
 *
 * @author pengdeman
 */
public class DoctorListInfoDTO {

    /**
     * 医生id集合
     */
    private List<Long> doctorIds;

    /**
     * 主数据医生信息列表
     */
    private List<DoctorInfoClientDTO> doctorInfos;

    /**
     * 页码
     */
    private Integer pageIndex;

    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 是否有下一页
     */
    private Boolean hasNextPage;

    /**
     * 总条数
     */
    private Long totalCount;

    /**
     * 是否需要本地分页,默认为true
     */
    private Boolean isNeedLocalPage = true;

    public List<Long> getDoctorIds() {
        return doctorIds;
    }

    public void setDoctorIds(List<Long> doctorIds) {
        this.doctorIds = doctorIds;
    }

    public List<DoctorInfoClientDTO> getDoctorInfos() {
        return doctorInfos;
    }

    public void setDoctorInfos(List<DoctorInfoClientDTO> doctorInfos) {
        this.doctorInfos = doctorInfos;
    }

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

    public Boolean getHasNextPage() {
        return hasNextPage;
    }

    public void setHasNextPage(Boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }

    public Boolean getNeedLocalPage() {
        return isNeedLocalPage;
    }

    public void setNeedLocalPage(Boolean needLocalPage) {
        isNeedLocalPage = needLocalPage;
    }

    @Override
    public String toString() {
        return "DoctorListInfoDTO{" +
                "doctorIds=" + doctorIds +
                ", doctorInfos=" + doctorInfos +
                ", pageIndex=" + pageIndex +
                ", pageSize=" + pageSize +
                ", hasNextPage=" + hasNextPage +
                ", totalCount=" + totalCount +
                ", isNeedLocalPage=" + isNeedLocalPage +
                '}';
    }
}
