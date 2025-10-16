package com.jd.newnethp.diag.front.center.service.rpc.scheduleplan;

import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.SimpleSchedulePlanCacheDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.VideoOutpatientDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.param.VideoOutpatientParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.VideoOutpatientPlanCacheParam;

import java.util.List;

public interface DoctorStoreExportRpc {

    /**
     * 根据多个医生ID查询指定日期的排班数据 视频门诊 多个医生号源信息
     * @param videoOutpatientParam
     * @return
     */
    List<VideoOutpatientDTO> getVideoOutpatientForDoctorIdList(VideoOutpatientParam videoOutpatientParam);


    /**
     * 查询多个医生的排班
     * @param videoOutpatientPlanCacheParam
     * @return
     */
    List<SimpleSchedulePlanCacheDTO> getVideoOutpatientPlanCache(VideoOutpatientPlanCacheParam videoOutpatientPlanCacheParam);
}
