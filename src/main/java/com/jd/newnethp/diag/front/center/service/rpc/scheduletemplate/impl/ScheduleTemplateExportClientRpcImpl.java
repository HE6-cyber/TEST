package com.jd.newnethp.diag.front.center.service.rpc.scheduletemplate.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.scheduletemplate.ScheduleTemplateExportClientRpc;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.schedule.client.domain.*;
import com.jdh.nethp.schedule.client.service.ScheduleTemplateExportClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 医生排班
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class ScheduleTemplateExportClientRpcImpl implements ScheduleTemplateExportClientRpc {

    @Autowired
    private ScheduleTemplateExportClient scheduleTemplateExportClient;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.SCHEDULE_TEMPLATE_BATCH_QUERY_DOCTOR_SCHEDULE_STATUS_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorScheduleStatusDTO> batchQueryDoctorScheduleStatus(DoctorScheduleParam doctorScheduleParam) {
        try {
            NhpClientInfo nhpClientInfo = initNhpClientInfo();
            log.info("ScheduleTemplateExportClientRpcImpl->batchQueryDoctorScheduleStatus->doctorScheduleParam={}, nhpClientInfo={}", JsonUtil.toJSONString(doctorScheduleParam), JsonUtil.toJSONString(nhpClientInfo));
            JsfResult<List<DoctorScheduleStatusDTO>> result = scheduleTemplateExportClient.batchQueryDoctorScheduleStatus(doctorScheduleParam, nhpClientInfo);
            log.info("ScheduleTemplateExportClientRpcImpl->batchQueryDoctorScheduleStatus->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("ScheduleTemplateExportClientRpcImpl->batchQueryDoctorScheduleStatus->error=", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "scheduleTemplateExportClient.batchQueryDoctorScheduleStatus exception:"+e.getMessage());
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.SCHEDULE_NEW_TEMPLATE_BATCH_QUERY_DOCTOR_SCHEDULE_STATUS_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ScheduleTemplateClientDTO> queryNewScheduleTemplateUseful(ScheduleClientParam scheduleClientParam) {
        try {
            log.info("ScheduleTemplateExportClientRpcImpl->queryNewScheduleTemplateUseful->scheduleClientParam={}", JsonUtil.toJSONString(scheduleClientParam));
            JsfResult<List<ScheduleTemplateClientDTO>> result = scheduleTemplateExportClient.queryNewScheduleTemplateUseful(scheduleClientParam, ClientUtil.buildClientInfo("ab321d"));
            log.info("ScheduleTemplateExportClientRpcImpl->queryNewScheduleTemplateUseful->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("ScheduleTemplateExportClientRpcImpl->queryNewScheduleTemplateUseful->error=", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "scheduleTemplateExportClient.queryNewScheduleTemplateUseful exception:"+e.getMessage());
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.SCHEDULE_PRIVATE_DOCTOR_TEMPLATE_BATCH_QUERY_DOCTOR_SCHEDULE_STATUS_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ScheduleTemplateClientDTO> queryPrivateDoctorScheduleTemplate(PersonalDoctorScheduleClientParam personalDoctorScheduleClientParam) {
        try {
            log.info("ScheduleTemplateExportClientRpcImpl->queryPersonalDoctorScheduleTemplateUseful->scheduleClientParam={}", JsonUtil.toJSONString(personalDoctorScheduleClientParam));
            JsfResult<List<ScheduleTemplateClientDTO>> result = scheduleTemplateExportClient.queryPersonalDoctorScheduleTemplateUseful(personalDoctorScheduleClientParam, ClientUtil.buildClientInfo("ab321d"));
            log.info("ScheduleTemplateExportClientRpcImpl->queryPersonalDoctorScheduleTemplateUseful->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("ScheduleTemplateExportClientRpcImpl->queryPersonalDoctorScheduleTemplateUseful->error=", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "scheduleTemplateExportClient.queryPersonalDoctorScheduleTemplateUseful exception:"+e.getMessage());
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.SCHEDULE_PRIVATE_DOCTOR_TEMPLATE_QUERY_DOCTOR_SCHEDULE_MERGED_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ScheduleTemplateClientDTO> queryScheduleTemplateUsefulMerged(ScheduleMergedClientParam scheduleMergedClientParam) {

        try {
            log.info("ScheduleTemplateExportClientRpcImpl->queryScheduleTemplateUsefulMerged->scheduleClientParam={}", JsonUtil.toJSONString(scheduleMergedClientParam));
            JsfResult<List<ScheduleTemplateClientDTO>> result = scheduleTemplateExportClient.queryScheduleTemplateUsefulMerged(scheduleMergedClientParam, ClientUtil.buildClientInfo("ab321d"));
            log.info("ScheduleTemplateExportClientRpcImpl->queryScheduleTemplateUsefulMerged->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("ScheduleTemplateExportClientRpcImpl->queryScheduleTemplateUsefulMerged->error=", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "scheduleTemplateExportClient.queryScheduleTemplateUsefulMerged exception:"+e.getMessage());
        }
        return null;
    }

    private NhpClientInfo initNhpClientInfo(){
        NhpClientInfo clientInfo = new NhpClientInfo();
        clientInfo.setAppCode(FrontConstant.APP_ID);
        clientInfo.setAppToken("ab321d");
        clientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        return clientInfo;
    }
}
