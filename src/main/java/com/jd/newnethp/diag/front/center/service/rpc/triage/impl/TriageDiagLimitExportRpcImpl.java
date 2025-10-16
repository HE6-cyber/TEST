package com.jd.newnethp.diag.front.center.service.rpc.triage.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.export.triage.dto.DoctorResourceUsageDTO;
import com.jd.newnethp.diag.export.triage.param.*;
import com.jd.newnethp.diag.export.triage.service.TriageDiagLimitExport;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageDiagLimitExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 分诊RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class TriageDiagLimitExportRpcImpl implements TriageDiagLimitExportRpc {

    @Resource
    private TriageDiagLimitExport triageDiagLimitExport;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.TriageDiagLimitExportRpcImpl.checkDepartmentCapability", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean checkDepartmentCapability(DepartLimitParam departLimitParam) {
        log.info("TriageDiagLimitExportRpcImpl-->checkDepartmentCapability rpc param={}", JsonUtil.toJSONStringWithDateFormat(departLimitParam));
        Result<Boolean> result = triageDiagLimitExport.checkDepartmentCapability(departLimitParam);
        log.info("TriageDiagLimitExportRpcImpl-->checkDepartmentCapability rpc result={}", JsonUtil.toJSONStringWithDateFormat(result));
        return result != null && result.getData() != null && result.getData();
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.TriageDiagLimitExportRpcImpl.checkDoctorCapability", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorCapabilityDTO checkDoctorCapability(DoctorCapabilityParam doctorCapabilityParam) {
        log.info("JdDoctorServiceImpl->triageDiagLimitExport.checkDoctorCapability->param={}", JsonUtil.toJSONString(doctorCapabilityParam));
        Result<DoctorCapabilityDTO> result = triageDiagLimitExport.checkDoctorCapability(doctorCapabilityParam);
        log.info("JdDoctorServiceImpl->triageDiagLimitExport.checkDoctorCapability->result={}", JsonUtil.toJSONString(result));
        if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())) {
            return result.getData();
        }
        return null;
    }

    /**
     * 检查京医服务能力
     * @param queryJdDoctorParam
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.TriageDiagLimitExportRpcImpl.checkJdDoctorCapability", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Integer checkJdDoctorCapability(QueryJdDoctorParam queryJdDoctorParam) {
        log.info("TriageDiagLimitExportRpcImpl-->checkJdDoctorCapability rpc queryJdDoctorParam={}", JsonUtil.toJSONStringWithDateFormat(queryJdDoctorParam));
        Result<Integer> result = triageDiagLimitExport.checkJdDoctorCapability(queryJdDoctorParam);
        log.info("TriageDiagLimitExportRpcImpl-->checkJdDoctorCapability rpc result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result!=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 查询医生是否在线
     * @param doctorResourceUsageParam
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.TriageDiagLimitExportRpcImpl.getDoctorResourceUsage", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<DoctorResourceUsageDTO> getDoctorResourceUsage(DoctorResourceUsageParam doctorResourceUsageParam) {
        log.info("TriageDiagLimitExportRpcImpl-->getDoctorResourceUsage rpc doctorResourceUsageParam={}", JsonUtil.toJSONStringWithDateFormat(doctorResourceUsageParam));
        Result<List<DoctorResourceUsageDTO>> result = triageDiagLimitExport.getDoctorResourceUsage(RxClientUtil.getRxClientDTO(""),doctorResourceUsageParam);
        log.info("TriageDiagLimitExportRpcImpl-->getDoctorResourceUsage rpc result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result!=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
