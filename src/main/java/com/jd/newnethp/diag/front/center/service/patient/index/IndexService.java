package com.jd.newnethp.diag.front.center.service.patient.index;

import com.jd.newnethp.diag.front.center.export.dto.HomePageDepartmentDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorInfoDTO;

import java.util.List;
import java.util.Map;

/**
 * 首页服务
 */
public interface IndexService {

    /**
     * 根据科室ID查询科室信息
     * @return
     */
    List<HomePageDepartmentDetailDTO> homePageInfoDepartmentDetail(String userPin);

    /**
     * 根据科室ID查询医生信息
     * gw functionId: NHFAppPatientIndex_homePageInfoDoctorInfoByDepId
     * @param map
     * @return
     */
    HomePageDoctorInfoDTO homePageInfoDoctorInfoByDepId(Map map);
}
