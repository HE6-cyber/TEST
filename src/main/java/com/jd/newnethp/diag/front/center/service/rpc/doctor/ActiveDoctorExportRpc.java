package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import java.util.List;
import java.util.Map;

/**
 * 兼职医生查询在线
 *
 * @author liujiangshan1
 * @date 2022-07-04 18:37
 */
public interface ActiveDoctorExportRpc {

    /**
     * 批量查询兼职医生是否在线
     * @param doctorIdList
     * @return
     */
    Map<Long,Boolean>  queryDcotorActive(List<Long> doctorIdList);

    /**
     * 查询兼职医生是否在线
     * @param doctorId
     * @return
     */
    Boolean getActiveDoctorStatisticalDTOByDocId(Long doctorId);

}
