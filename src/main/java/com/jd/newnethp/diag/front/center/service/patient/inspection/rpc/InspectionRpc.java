package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc;

import com.jd.nethp.doctor.side.front.export.inspection.dto.InspectionDTO;
import com.jd.nethp.doctor.side.front.export.inspection.param.InspectionQueryParam;
import com.jd.nethp.doctor.side.front.export.util.JsfClientInfo;

import java.util.List;

/**
 * 医生端检验单接口
 *
 * @author dupenglun
 * @date 2020-09-25 11:23
 */
public interface InspectionRpc {

    /**
     * 获取检验单详情
     *
     * @param inspectionQueryParam
     * @param jsfClientInfo
     * @return
     */
    InspectionDTO getInspectionDetail(InspectionQueryParam inspectionQueryParam, JsfClientInfo jsfClientInfo);

    /**
     * 根据患者 id 和检验项 id list 分配医生
     *
     * @param inspectionItemIdList
     * @param patientId
     * @return
     */
    InspectionDTO getRecentInspection(List<Long> inspectionItemIdList, Long patientId);
}
