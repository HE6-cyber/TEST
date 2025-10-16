package com.jd.newnethp.diag.front.center.service.rpc.scheduleplan.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.outpatienthall.DoctorStoreExport;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.SimpleSchedulePlanCacheDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.VideoOutpatientDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.param.VideoOutpatientParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.VideoOutpatientPlanCacheParam;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.service.rpc.scheduleplan.DoctorStoreExportRpc;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DoctorStoreExportRpcImpl implements DoctorStoreExportRpc {

    @Autowired
    private DoctorStoreExport doctorStoreExport;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_STORE_EXPORT_GET_VIDEO_OUTPATIENT_FOR_DOCTOR_ID_LIST, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<VideoOutpatientDTO> getVideoOutpatientForDoctorIdList(VideoOutpatientParam videoOutpatientParam) {
        try {
            ClientInfo clientInfo = new ClientInfo();
            clientInfo.setTenantId("JD8888");
            clientInfo.setConsumerMethod("getVideoOutpatientForDoctorIdList");
            clientInfo.setToken("123456");
            clientInfo.setConsumerIp(IpUtil.getInet4AddressNoException());
            clientInfo.setBusinessTypeId(1102);
            log.info("DoctorStoreExportRpcImpl->getVideoOutpatientForDoctorIdList->doctorScheduleParam={}, clientInfo={}", JsonUtil.toJSONString(videoOutpatientParam), JsonUtil.toJSONString(clientInfo));
            JsfResult<List<VideoOutpatientDTO>> jsfResult = doctorStoreExport.getVideoOutpatientForDoctorIdList(clientInfo, videoOutpatientParam);
            log.info("DoctorStoreExportRpcImpl->getVideoOutpatientForDoctorIdList->result={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            log.error("DoctorStoreExportRpcImpl->getVideoOutpatientForDoctorIdList->error=", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "DoctorStoreExportRpcImpl.getVideoOutpatientForDoctorIdList exception:"+e.getMessage());
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_STORE_EXPORT_GET_VIDEO_OUTPATIENT_PLAN_CACHE, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SimpleSchedulePlanCacheDTO> getVideoOutpatientPlanCache(VideoOutpatientPlanCacheParam videoOutpatientPlanCacheParam) {
        try {
            ClientInfo clientInfo = new ClientInfo();
            clientInfo.setTenantId("JD8888");
            clientInfo.setConsumerMethod("getVideoOutpatientPlanCache");
            clientInfo.setToken("123456");
            clientInfo.setConsumerIp(IpUtil.getInet4AddressNoException());
            clientInfo.setBusinessTypeId(1102);
            log.info("DoctorStoreExportRpcImpl->getVideoOutpatientPlanCache->doctorScheduleParam={}, clientInfo={}", JsonUtil.toJSONString(videoOutpatientPlanCacheParam), JsonUtil.toJSONString(clientInfo));
            JsfResult<List<SimpleSchedulePlanCacheDTO>> jsfResult = doctorStoreExport.getVideoOutpatientPlanCache(clientInfo, videoOutpatientPlanCacheParam);
            log.info("DoctorStoreExportRpcImpl->getVideoOutpatientPlanCache->result={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            log.error("DoctorStoreExportRpcImpl->getVideoOutpatientPlanCache->error=", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "DoctorStoreExportRpcImpl.getVideoOutpatientPlanCache exception:"+e.getMessage());
        }
        return null;
    }
}
