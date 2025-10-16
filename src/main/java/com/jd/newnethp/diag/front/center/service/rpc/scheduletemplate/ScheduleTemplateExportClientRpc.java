package com.jd.newnethp.diag.front.center.service.rpc.scheduletemplate;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jdh.nethp.schedule.client.domain.*;

import java.util.List;

/**
 * 医生排班
 *
 * @author pengdeman
 */
public interface ScheduleTemplateExportClientRpc {

    /**
     * 医生排班可约状态批量查询
     *
     * @param doctorScheduleParam 入参
     * @return 排班可约状态
     */
    List<DoctorScheduleStatusDTO> batchQueryDoctorScheduleStatus(DoctorScheduleParam doctorScheduleParam);


    /**
     * 新排班接口
     * @param scheduleClientParam
     * @return
     */
    List<ScheduleTemplateClientDTO> queryNewScheduleTemplateUseful(ScheduleClientParam scheduleClientParam);

    /**
     * 私人医生排班查询
     * @param personalDoctorScheduleClientParam
     * @return
     */
    List<ScheduleTemplateClientDTO> queryPrivateDoctorScheduleTemplate(PersonalDoctorScheduleClientParam personalDoctorScheduleClientParam);


    /**
     * 排班查询合并接口
     *      * 0、默认排班
     *      * 1、查询私人医生排班
     *    private Integer scheduleType;
     * @return
     */
    List<ScheduleTemplateClientDTO> queryScheduleTemplateUsefulMerged(ScheduleMergedClientParam scheduleMergedClientParam);
}
