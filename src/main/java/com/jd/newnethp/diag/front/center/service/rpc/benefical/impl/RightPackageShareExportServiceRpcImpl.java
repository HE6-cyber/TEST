package com.jd.newnethp.diag.front.center.service.rpc.benefical.impl;

import com.jd.health.management.platform.employee.export.dto.RightPackageShareRecordRpcDTO;
import com.jd.health.management.platform.employee.export.param.RightPackageShareParam;
import com.jd.health.management.platform.employee.export.service.RightPackageShareExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightPackageShareExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2025/6/25
 * @Description:
 * @Version 1.0
 */
@Slf4j
@Service("rightPackageShareExportServiceRpc")
public class RightPackageShareExportServiceRpcImpl implements RightPackageShareExportServiceRpc {

    @Resource
    private    RightPackageShareExportService rightPackageShareExportService;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.benefical.impl.RightPackageShareExportServiceRpcImpl.getRightPackageShareList", mState = {
            JProEnum.TP, JProEnum.FunctionError})
    public List<RightPackageShareRecordRpcDTO> getRightPackageShareList(String userPin, Long servicePackageRecordId) {
        try{
            log.info("RightPackageShareExportServiceRpcImpl.getRightPackageShareList |userPin:{},servicePackageRecordId={}",userPin,servicePackageRecordId);
            if (servicePackageRecordId == null){
                return null;
            }
            JsfResult<List<RightPackageShareRecordRpcDTO>> rightPackageShareList = rightPackageShareExportService
                    .getRightPackageShareList(userPin, servicePackageRecordId);
            log.info("RightPackageShareExportServiceRpcImpl.getRightPackageShareList | result : {}", JsonUtil.toJSONString(rightPackageShareList));
            //RPC异常
            if (Objects.isNull(rightPackageShareList) || !rightPackageShareList.isSuccess()) {
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return rightPackageShareList.getData();

        }catch (Exception e){
            log.error("RightPackageShareExportServiceRpcImpl.getRightPackageShareList | error :",e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.benefical.impl.RightPackageShareExportServiceRpcImpl.bindPatientFiles", mState = {
            JProEnum.TP, JProEnum.FunctionError})
    public Boolean bindPatientFiles(RightPackageShareParam packageShareParam)  {
        try{
            log.info("RightPackageShareExportServiceRpcImpl.bindPatientFiles |packageShareParam={}",JsonUtil.toJSONString(packageShareParam));
            if (Objects.isNull(packageShareParam) || Objects.isNull(packageShareParam.getServicePackageRecordId())){
                return false;
            }
            JsfResult<Boolean> booleanJsfResult = rightPackageShareExportService
                    .bindPatientFiles(packageShareParam);
            log.info("RightPackageShareExportServiceRpcImpl.bindPatientFiles | result : {}", JsonUtil.toJSONString(booleanJsfResult));
            //RPC异常
            if (Objects.isNull(booleanJsfResult) || !booleanJsfResult.isSuccess()) {
                throw new BusinessException(new RpcResultErrorCode(booleanJsfResult.getCode(),booleanJsfResult.getMsg()));
            }
            return booleanJsfResult.getData();
        }catch (Exception e){
            log.error("RightPackageShareExportServiceRpcImpl.bindPatientFiles | error :",e);
            throw e;
        }
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.benefical.impl.RightPackageShareExportServiceRpcImpl.unbindPatientFiles", mState = {
            JProEnum.TP, JProEnum.FunctionError})
    public Boolean unbindPatientFiles(RightPackageShareParam packageShareParam) {
        try{
            log.info("RightPackageShareExportServiceRpcImpl.unbindPatientFiles |packageShareParam={}",JsonUtil.toJSONString(packageShareParam));
            if (Objects.isNull(packageShareParam) || Objects.isNull(packageShareParam.getServicePackageRecordId())){
                return false;
            }
            JsfResult<Boolean> booleanJsfResult = rightPackageShareExportService
                    .unbindPatientFiles(packageShareParam);
            log.info("RightPackageShareExportServiceRpcImpl.unbindPatientFiles | result : {}", JsonUtil.toJSONString(booleanJsfResult));
            //RPC异常
            if (Objects.isNull(booleanJsfResult) || !booleanJsfResult.isSuccess()) {
                throw new BusinessException(new RpcResultErrorCode(booleanJsfResult.getCode(),booleanJsfResult.getMsg()));
            }

            return booleanJsfResult.getData();

        }catch (Exception e){
            log.error("RightPackageShareExportServiceRpcImpl.unbindPatientFiles | error :",e);
            throw e;
        }
    }
}
