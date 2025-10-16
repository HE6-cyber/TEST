package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorSearchItemDTO;

import java.util.List;

/**
 * 疾病词推荐医生楼层数据
 *
 * @author dupenglun
 * @date 2021-07-13 10:20
 */
public class DiseaseRecommendDoctor {

    /**
     * 科室集合
     */
    private List<AllDepartmentDTO> departmentDTOList;

    /**
     * 西医科室推荐医生
     */
    private List<DoctorSearchItemDTO> westernDoctorList;

    /**
     * 中医科室推荐医生
     */
    private List<DoctorSearchItemDTO> chineseDoctorList;

    /**
     * 查看更多
     */
    private String viewMoreLink;

    public List<AllDepartmentDTO> getDepartmentDTOList() {
        return departmentDTOList;
    }

    public void setDepartmentDTOList(List<AllDepartmentDTO> departmentDTOList) {
        this.departmentDTOList = departmentDTOList;
    }

    public List<DoctorSearchItemDTO> getWesternDoctorList() {
        return westernDoctorList;
    }

    public void setWesternDoctorList(List<DoctorSearchItemDTO> westernDoctorList) {
        this.westernDoctorList = westernDoctorList;
    }

    public List<DoctorSearchItemDTO> getChineseDoctorList() {
        return chineseDoctorList;
    }

    public void setChineseDoctorList(List<DoctorSearchItemDTO> chineseDoctorList) {
        this.chineseDoctorList = chineseDoctorList;
    }

    public String getViewMoreLink() {
        return viewMoreLink;
    }

    public void setViewMoreLink(String viewMoreLink) {
        this.viewMoreLink = viewMoreLink;
    }
}
