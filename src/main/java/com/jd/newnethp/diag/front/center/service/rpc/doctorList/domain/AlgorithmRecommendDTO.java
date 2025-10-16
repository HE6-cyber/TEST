package com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiseaseDomainDTO;

import java.util.List;
import java.util.Set;

/**
 * @Author liliting1
 * @Date 2024/1/30
 * @Description: 算法医生推荐接口出参对象
 * @Version 1.0
 */
public class AlgorithmRecommendDTO {

    private Set<String> reportABSet;

    private List<AlgorithmRecommendDoctorDTO> content;

    private List<DiseaseDomainDTO> diseaseDomainList;
    private Integer hasNext;

    private String traceId;

    public Set<String> getReportABSet() {
        return reportABSet;
    }

    public void setReportABSet(Set<String> reportABSet) {
        this.reportABSet = reportABSet;
    }

    public List<AlgorithmRecommendDoctorDTO> getContent() {
        return content;
    }

    public void setContent(List<AlgorithmRecommendDoctorDTO> content) {
        this.content = content;
    }

    public List<DiseaseDomainDTO> getDiseaseDomainList() {
        return diseaseDomainList;
    }

    public void setDiseaseDomainList(List<DiseaseDomainDTO> diseaseDomainList) {
        this.diseaseDomainList = diseaseDomainList;
    }

    public Integer getHasNext() {
        return hasNext;
    }

    public void setHasNext(Integer hasNext) {
        this.hasNext = hasNext;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }
}
