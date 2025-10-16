package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.side.front.export.inspection.dto.InspectionDTO;
import com.jd.nethp.doctor.side.front.export.inspection.param.InspectionItemRequest;
import com.jd.nethp.doctor.side.front.export.inspection.param.InspectionQueryParam;
import com.jd.nethp.doctor.side.front.export.inspection.service.jsf.InspectionExport;
import com.jd.nethp.doctor.side.front.export.util.JsfClientInfo;
import com.jd.newnethp.cps.center.export.service.inspection.weicai.InspectOrderExport;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.InspectionRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.healthrecord.PatientInfoDetailDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 检验单相关RPC接口
 *
 * @author dupenglun
 * @date 2020-09-25 11:25
 */
@Service
public class InspectionRPCImpl implements InspectionRpc {


    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 医生端-检验单相关接口
     */
    @Autowired
    private InspectionExport inspectionExport;

    @Autowired
    private InspectOrderExport inspectOrderExport;

    @Override
    public InspectionDTO getInspectionDetail(InspectionQueryParam inspectionQueryParam, JsfClientInfo jsfClientInfo) {

        logger.info("InspectionRPCImpl-->getInspectionDetail rpc inspectionQueryParam={}", JsonUtil.toJSONString(inspectionQueryParam));
        InspectionDTO inspectionDTO = null;
        try {
            JsfResult<InspectionDTO> result = inspectionExport.getInspectionDetail(inspectionQueryParam, jsfClientInfo);
            logger.info("InspectionRPCImpl-->getInspectionDetail rpc result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                inspectionDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.error("InspectionRPCImpl-->getInspectionDetail rpc,error", e);
        }
        return inspectionDTO;
    }

    /**
     * 根据患者 id 和检验项 id list 分配医生
     *
     * @param inspectionItemIdList
     * @param patientId
     * @return
     */
    @Override
    public InspectionDTO getRecentInspection(List<Long> inspectionItemIdList, Long patientId) {
        logger.info("InspectionRPCImpl-->getRecentInspection rpc, inspectionItemIdList={}, patientId={}", JsonUtil.toJSONString(inspectionItemIdList), patientId);
        InspectionItemRequest inspectionItemRequest = new InspectionItemRequest();
        inspectionItemRequest.setItemIdList(inspectionItemIdList);
        inspectionItemRequest.setPatientId(patientId);

        JsfClientInfo jsfClientInfo = JsfClientInfo.buildJsfClientInfo(FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(),
                "com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl.InspectionRPCImpl.getPatientDetailInfo", null);
        JsfResult<InspectionDTO> result = inspectionExport.getRecentInspection(inspectionItemRequest, jsfClientInfo);
        logger.info("InspectionRPCImpl-->getRecentInspection rpc result={}", JsonUtil.toJSONString(result));

        if (result != null && result.isSuccess()) {
            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
