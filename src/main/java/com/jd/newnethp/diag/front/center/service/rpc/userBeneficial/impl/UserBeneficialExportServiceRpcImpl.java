package com.jd.newnethp.diag.front.center.service.rpc.userBeneficial.impl;

import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.param.UserOwnerServicePackageParam;
import com.jd.health.management.platform.employee.export.param.UserServicePackageDoctorsParam;
import com.jd.health.management.platform.employee.export.service.UserServicePackageExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.account.UserBeneficialExportService;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.userBeneficial.UserBeneficialExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/10/26 23:13
 */
@Service
public class UserBeneficialExportServiceRpcImpl implements UserBeneficialExportServiceRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private UserBeneficialExportService userBeneficialExportService;

    @Autowired
    private UserServicePackageExportService userServicePackageExportService;

    @Override
    @JProfiler(jKey = "rpc.userBeneficial.UserBeneficialExportServiceRpcImpl.bindDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean bindDoctor(String userPin, Long beneficialId, Long doctorId) {
        logger.info("UserBeneficialExportServiceRpcImpl-->bindDoctor userPin:{},beneficialId:{},doctorId:{}", userPin,beneficialId,doctorId);
        JsfResult<Boolean> result = userBeneficialExportService.bindDoctor(userPin, beneficialId, doctorId);
        logger.info("UserBeneficialExportServiceRpcImpl-->bindDoctor result:{}", JsonUtil.toJSONString(result));
        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        //30104:用户权益已绑定过医生
        if (result != null && "30104".equals(result.getCode())){
            return true;
        }
        return false;
    }

    @Override
    public List<UserServicePackageAllFieldDTO> queryPackageByPatientAndDoctorIds(UserServicePackageDoctorsParam userServicePackageDoctorsParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("rpc.userBeneficial.UserBeneficialExportServiceRpcImpl.queryPackageByPatientAndDoctorIds");
        logger.info("UserBeneficialExportServiceRpcImpl#queryPackageByPatientAndDoctorIds -> param={}", JsonUtil.toJSONString(userServicePackageDoctorsParam));
        JsfResult<List<UserServicePackageAllFieldDTO>> jsfResult = null;
        try {
            jsfResult = userServicePackageExportService.queryPackageByPatientAndDoctorIds(userServicePackageDoctorsParam);
            logger.info("UserBeneficialExportServiceRpcImpl#queryPackageByPatientAndDoctorIds -> rpc call result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && DefaultErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.info("UserBeneficialExportServiceRpcImpl#queryPackageByPatientAndDoctorIds -> cause error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.userBeneficial.UserBeneficialExportServiceRpcImpl.queryUserServicePackageDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserServicePackageAllFieldDTO queryUserServicePackageDetail(UserOwnerServicePackageParam userOwnerServicePackageParam) {
        logger.info("UserBeneficialExportServiceRpcImpl#queryUserServicePackageDetail -> param={}", JsonUtil.toJSONString(userOwnerServicePackageParam));
        JsfResult<UserServicePackageAllFieldDTO> jsfResult = null;
        try {
            jsfResult = userServicePackageExportService.queryUserServicePackageDetail(userOwnerServicePackageParam);
            logger.info("UserBeneficialExportServiceRpcImpl#queryUserServicePackageDetail -> rpc call result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && DefaultErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("UserBeneficialExportServiceRpcImpl#queryUserServicePackageDetail -> cause error", e);
        }
        return null;
    }

}