package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.service.patient.base.domain.CustomDoctorListInfoDTO;

import java.util.Map;

/**
 * 自定义查询医生IDs及配置
 * @author songyuntong1
 * @date 2022-10-13 11:02
 */
public interface DoctorListSearchCustomService {

    /**
     * 构建医生ids及医生展示配置
     * @param pin
     * @param paramMap
     * @param extraParamMap
     * @return
     */
    CustomDoctorListInfoDTO buildCustomDoctorListInfo(String pin, Map paramMap, Map extraParamMap);

}
