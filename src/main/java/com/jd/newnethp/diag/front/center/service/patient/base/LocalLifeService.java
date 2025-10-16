package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/5 14:37
 */
public interface LocalLifeService {
    /**
     * 本地生活获取医生信息(批量)
     * @param userPin
     * @param doctorIds
     * @return
     */
    List<DoctorDetailConfigDTO> getDoctorDetailDataForLocalLifeBatch(String userPin, List<Long> doctorIds);
}
