package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc;

import com.jd.newnethp.cps.center.export.dto.inspection.InspectionInfoDTO;
import com.jd.newnethp.cps.center.export.dto.inspection.InspectionQueryParam;
import com.jd.newnethp.cps.center.export.dto.inspection.JsfClientInfo;

/**
 * 请填写类的描述
 *
 * @author fanxinxin
 * @date 2024-05-23 20:16
 */
public interface InspectInspectRpc {

    InspectionInfoDTO getInspectionDetail(InspectionQueryParam var1, JsfClientInfo var2);
}
