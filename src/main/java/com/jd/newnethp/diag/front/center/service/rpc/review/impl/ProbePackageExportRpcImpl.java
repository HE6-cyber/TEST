package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.ProbePackageExportRpc;
import com.jd.newnethp.in.diag.export.probepackage.ProbePackageExport;
import com.jd.newnethp.in.diag.export.probepackage.dto.ProbePackageDTO;
import com.jd.newnethp.in.diag.export.probepackage.param.ProbePackagePageParam;
import com.jd.newnethp.in.diag.export.probepackage.param.ProbePackageParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 追问包信息初始化
 * @author zhangkai317
 * @date 2023年09月07日
 */
@Service
public class ProbePackageExportRpcImpl implements ProbePackageExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    /**
     * 追问包rpc
     */
    @Autowired
    private ProbePackageExport probePackageExport;

    /**
     * 根据会话ID查询追问包信息
     * @param userPin 网关接口入参
     * @return 追问包返回的出参对象
     */
    @Override
    @JProfiler(jKey = "rpc.medical.record.review.ProbePackageExportRpcImpl.queryProbePackage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ProbePackageDTO queryProbePackage(String userPin, String sid, String tenantType,Integer packageType) {
        try {
            ProbePackageParam probePackageParam = new ProbePackageParam();
            probePackageParam.setUserPin(userPin);
            probePackageParam.setSid(sid);
            probePackageParam.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888":tenantType);
            probePackageParam.setQueryFlag(1);
            probePackageParam.setPackageType(packageType);
            logger.info("ProbePackageExportRpcImpl-->queryProbePackage,probePackageParam:{}",JsonUtil.toJSONString(probePackageParam));
            Result<ProbePackageDTO> result = probePackageExport.queryProbePackage(RxClientUtil.getRxClientDTO(null),probePackageParam);
            logger.info("ProbePackageExportRpcImpl-->queryProbePackage,result:{}",JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        }catch (Exception e){
            logger.error("ProbePackageExportRpcImpl-->queryProbePackage,param: exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call ProbePackageExportRpcImpl.isApplyServicePackageByConfigSucc exception");
        }
        return null;
    }
    @Override
    @JProfiler(jKey = "rpc.medical.record.review.ProbePackageExportRpcImpl.queryProbePackagePage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<ProbePackageDTO> queryProbePackagePage(String sid, String tenantType) {
        try {
            ProbePackagePageParam probePackageParam = new ProbePackagePageParam();
            probePackageParam.setSid(sid);
            probePackageParam.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888":tenantType);
            logger.info("ProbePackageExportRpcImpl-->queryProbePackagePage,probePackageParam:{}",JsonUtil.toJSONString(probePackageParam));
            Result<Pagination<ProbePackageDTO>> result = probePackageExport.queryProbePackagePage(RxClientUtil.getRxClientDTO(null), probePackageParam);
            logger.info("ProbePackageExportRpcImpl-->queryProbePackagePage,result:{}",JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        }catch (Exception e){
            logger.error("ProbePackageExportRpcImpl-->queryProbePackagePage,param: exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call ProbePackageExportRpcImpl.queryProbePackagePage exception");
        }
        return null;
    }

    /**
     * 判断医生PIN是否在白名单中
     * @param doctorPin 网关接口入参
     * @return 追问包返回的出参对象
     */
    @Override
    @JProfiler(jKey = "rpc.medical.record.review.ProbePackageExportRpcImpl.judgeDoctorPinInWhiteList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean judgeDoctorPinInWhiteList(String doctorPin) {
        try {
            logger.info("ProbePackageExportRpcImpl-->judgeDoctorPinInWhiteList,doctorPin:{}",doctorPin);
            Result<Boolean> result = probePackageExport.judgeDoctorPinInWhiteList(RxClientUtil.getRxClientDTO(null),doctorPin);
            logger.info("ProbePackageExportRpcImpl-->judgeDoctorPinInWhiteList,result:{}",JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        }catch (Throwable e){
            logger.error("ProbePackageExportRpcImpl-->judgeDoctorPinInWhiteList,param: exception", e);
            return false;
        }
        return false;
    }




}
