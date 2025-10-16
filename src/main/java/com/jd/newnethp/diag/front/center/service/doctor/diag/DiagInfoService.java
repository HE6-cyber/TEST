package com.jd.newnethp.diag.front.center.service.doctor.diag;

import com.jd.newnethp.diag.doctor.center.export.core.dto.DiagOptionDTO;
import com.jd.newnethp.diag.export.doctor.dto.DoctorDiagNumInfoDTO;

import java.util.List;
import java.util.Map;

public interface DiagInfoService {

    /**
     * 根据医生pin和租户code查询问诊数量统计
     * @param doctorPin
     * @param tenantType
     * @return
     */
    DoctorDiagNumInfoDTO getDiagNumForTenantType(String doctorPin, String tenantType);

    /**
     * 医生端问诊列表筛选项
     *
     * @param userPin
     * @param tenantType
     * @return
     */
    List<DiagOptionDTO> listDiagOptions(String userPin, String tenantType);

    /**
     * 得到电话问诊服务介绍  和 宣传图
     * @return
     */
    Map<String,Object> phoneDiagIntroduce();

}