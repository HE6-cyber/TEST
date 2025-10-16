package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoForDiagExportServiceRpc;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorDetailInfoDTO;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/5 16:43
 */
@Service
public class DoctorInfoForDiagExportServiceRpcImpl implements DoctorInfoForDiagExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;

    @Override
    @JProfiler(jKey = "rpc.doctor.DoctorInfoForDiagExportServic.getDoctorInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorDetailInfoDTO getDoctorDetailInfoForPin(String doctorPin) {
        logger.info("DoctorInfoForDiagExportServiceRpcImpl->getDoctorDetailInfoForPin.before,doctorPin={}",doctorPin);
        JsfResult<DoctorDetailInfoDTO> doctorInfoByPin = doctorInfoForDiagExportService.getDoctorInfoByPin(doctorPin);
        logger.info("DoctorInfoForDiagExportServiceRpcImpl->getDoctorDetailInfoForPin.after,doctorPin={},result:{}",doctorPin, JsonUtil.toJSONString(doctorInfoByPin));
        if (doctorInfoByPin != null && BusinessErrorCode.SUCCESS.getCode().equals(doctorInfoByPin.getCode()) && doctorInfoByPin.getData() != null) {
            return doctorInfoByPin.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.doctor.DoctorInfoForDiagExportServic.getDoctorDetailBySkuId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorDiagDTO getDoctorDetailBySkuId(Long skuId) {
        logger.info("DoctorInfoForDiagExportServiceRpcImpl->getDoctorDetailBySkuId->skuId={}", skuId);
        DoctorDiagDTO doctorDiagDTO = null;
        try {
            JsfResult<DoctorDiagDTO> result = doctorInfoForDiagExportService.queryDoctorInfoBySkuId(skuId);
            logger.info("DoctorInfoForDiagExportServiceRpcImpl->getDoctorDetailBySkuId->查询医生详细信息. skuId:{},result:{}", skuId, JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                doctorDiagDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorInfoForDiagExportServiceRpcImpl->getDoctorDetailBySkuId->查询医生详细信息异常. skuId:{}", skuId, e);
        }
        return doctorDiagDTO;
    }

    @Override
    @JProfiler(jKey = "rpc.doctor.DoctorInfoForDiagExportServic.queryDoctorInfoByDocIdAndType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorDiagDTO queryDoctorInfoByDocIdAndType(Long doctorId, Integer serviceTypeId, Integer businessType) {
        logger.info("DoctorInfoForDiagExportServiceRpcImpl->queryDoctorInfoByDocIdAndType->doctorId={},doctorId={},businessType={}", doctorId,serviceTypeId,businessType);
        DoctorDiagDTO doctorDiagDTO = null;
        try {
            JsfResult<DoctorDiagDTO> result = doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(doctorId, serviceTypeId, businessType);
            logger.info("DoctorInfoForDiagExportServiceRpcImpl->result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                doctorDiagDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorInfoForDiagExportServiceRpcImpl->queryDoctorInfoByDocIdAndType->查私人医生细信息异常", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTORINFOFORDIAGEXPORTSERVICE_QUERYDOCTORINFOBYDOCIDANDTYPE_ERROR, String.format("查私人医生细信息异常logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return doctorDiagDTO;
    }
}
