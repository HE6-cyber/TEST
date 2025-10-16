package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jdh.nethp.doctor.diag.client.doctorstatus.dto.BusyIdleDto;
import com.jdh.nethp.doctor.diag.client.doctorstatus.param.BusyIdleParam;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-07-05 11:26
 */
public interface DoctorWorkStatusExportServiceRpc {
    /**
     * 查询全职医生是否在线
     * @param doctorIdList
     * @return
     */
    Map<Long,Boolean> queryDcotorActive(List<Long> doctorIdList);

    /**
     * 查当前时间医生是否处于忙碌状态
     * @param busyIdleParam 医生pin
     * @return 忙碌状态
     */
    BusyIdleDto queryDoctorBusyStatus(BusyIdleParam busyIdleParam);

    /**
     * 查询当天医生的忙碌时段
     * @param busyIdleParam 医生pin
     * @return 忙碌状态
     */
    BusyIdleDto queryDoctorCurrentBusyTime(BusyIdleParam busyIdleParam);

    /**
     * 根据医生列表批量查询当前的忙碌状态。
     * @param busyIdleParamList 包含医生信息的参数列表。
     * @return 医生忙闲状态的DTO列表。
     */
    List<BusyIdleDto> queryDoctorBusyIdleCurrentStatusByList(List<BusyIdleParam> busyIdleParamList);

}
