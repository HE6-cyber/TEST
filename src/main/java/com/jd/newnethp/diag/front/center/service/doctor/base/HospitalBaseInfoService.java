package com.jd.newnethp.diag.front.center.service.doctor.base;

import com.jd.pop.nethp.base.export.dto.HospitalDTO;

import java.util.List;

/**
 * 医院基础数据service
 *
 * @author madekai
 * @date 2019-12-14 18:39
 */
public interface HospitalBaseInfoService {

    /**
     * 根据医院名称搜索医院
     * @param hospitalName 医院名称
     * @return List<HospitalDTO>
     */
    List<HospitalDTO> queryHospitalByName(String hospitalName);

}
