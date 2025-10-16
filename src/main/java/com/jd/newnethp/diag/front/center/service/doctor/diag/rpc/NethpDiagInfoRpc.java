package com.jd.newnethp.diag.front.center.service.doctor.diag.rpc;

import com.jd.newnethp.diag.doctor.center.export.core.dto.DiagOptionDTO;
import com.jd.newnethp.diag.export.doctor.dto.DoctorDiagNumInfoDTO;

import java.util.List;

/**
 * 问诊服务rpc
 *
 * @author xuheng
 * @date 2019-12-03 10:28
 */
public interface NethpDiagInfoRpc {
    /**
     * 根据医生pin和租户code查询问诊数量统计
     * @param doctorPin
     * @param tenantType
     * @return
     */
    DoctorDiagNumInfoDTO getDiagNumForTenantType(String doctorPin, String tenantType);

    /**
     * 根据pin查询用户手机号
     * @param pin
     * @return
     */
    String getMobileByPin(String pin);

    /**
     * 医生端问诊列表筛选项
     * @param tenantType
     * @return
     */
    List<DiagOptionDTO> listDiagOptions(String tenantType);
}
