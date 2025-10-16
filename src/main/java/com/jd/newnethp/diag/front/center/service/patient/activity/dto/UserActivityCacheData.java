package com.jd.newnethp.diag.front.center.service.patient.activity.dto;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.UserActivityDoctorDataDTO;

import java.io.Serializable;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-01-18 20:32
 */
public class UserActivityCacheData implements Serializable {
    private UserActivityDoctorDataDTO dtoData;

    private List<Long> diagIdList;

    public UserActivityDoctorDataDTO getDtoData() {
        return dtoData;
    }

    public UserActivityCacheData setDtoData(UserActivityDoctorDataDTO dtoData) {
        this.dtoData = dtoData;
        return this;
    }

    public List<Long> getDiagIdList() {
        return diagIdList;
    }

    public UserActivityCacheData setDiagIdList(List<Long> diagIdList) {
        this.diagIdList = diagIdList;
        return this;
    }
}
