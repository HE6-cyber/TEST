package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.side.front.export.inspection.dto.InspectionDTO;
import com.jd.newnethp.cps.center.export.dto.inspection.InspectionInfoDTO;
import com.jd.newnethp.cps.center.export.dto.inspection.InspectionQueryParam;
import com.jd.newnethp.cps.center.export.dto.inspection.JsfClientInfo;
import com.jd.newnethp.cps.center.export.service.inspection.weicai.InspectOrderExport;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.InspectInspectRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请填写类的描述
 *
 * @author fanxinxin
 * @date 2024-05-23 20:17
 */

@Service
@Slf4j
public class InspectInspectRpcImpl implements InspectInspectRpc {

    @Autowired
    private InspectOrderExport inspectOrderExport;
    @Override
    public InspectionInfoDTO getInspectionDetail(InspectionQueryParam param, JsfClientInfo jsfClientInfo) {
        log.info("InspectInspectRpcImpl -> getInspectionDetail, param={},jsfClientInfo={}", param,jsfClientInfo);
        InspectionInfoDTO inspectionDTO = null;
        try {
            JsfResult<InspectionInfoDTO> result = inspectOrderExport.getInspectionDetail(param, jsfClientInfo);
            log.info("InspectionRPCImpl-->getInspectionDetail rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                inspectionDTO = result.getData();
            }
        } catch (Throwable e) {
            log.error("InspectionRPCImpl-->getInspectionDetail rpc,error", e);
        }
        return inspectionDTO;
    }
}
