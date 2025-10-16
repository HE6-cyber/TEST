package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientInfoManageServiceRpc;
import com.jd.pop.patient.client.domain.BasePatientInfoDTO;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.JsfResult;
import com.jd.pop.patient.client.service.PatientInfoManageService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PatientInfoManageServiceRpcImpl implements PatientInfoManageServiceRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    private final static String PATIENT_INFO_MANAGE_SERVICE_SUCCESS_CODE = "0";

    @Autowired
    private PatientInfoManageService patientInfoManageService;

    @Override
    @JProfiler(jKey = "com.jd.pop.patient.client.service.PatientInfoManageService.updatePatientInfoByPatientId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public BasePatientInfoDTO updatePatientInfoByPatientId(BasePatientInfoDTO basePatientInfoDTO) {
        JsfResult<BasePatientInfoDTO> jsfResult = new JsfResult<>();
        try {
            JSFClientInfo jsfClientInfo=new JSFClientInfo();
            jsfClientInfo.setAppName(FrontConstant.APP_NAME);
            jsfClientInfo.setAppId(FrontConstant.APP_ID);
            jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
            jsfClientInfo.setSourceMethod("com.jd.newnethp.diag.front.center.service.rpc.patient.impl.PatientInfoManageServiceRpcImpl.updatePatientInfoByPatientId");
            logger.info("PatientInfoManageServiceRpcImpl#updatePatientInfoByPatientId -> basePatientInfoDTO:{}, jsfClientInfo:{}", JsonUtil.toJSONString(basePatientInfoDTO), JsonUtil.toJSONString(jsfClientInfo));
            jsfResult = patientInfoManageService.updatePatientInfoByPatientId(basePatientInfoDTO, jsfClientInfo);
            logger.info("PatientInfoManageServiceRpcImpl#updatePatientInfoByPatientId -> result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null) {
                if (PATIENT_INFO_MANAGE_SERVICE_SUCCESS_CODE.equals(jsfResult.getCode())) {
                    return jsfResult.getData();
                } else {
                    JsfResult<BasePatientInfoDTO> finalJsfResult = jsfResult;
                    throw new BusinessException(new ErrorCode() {
                        @Override
                        public String getCode() {
                            return finalJsfResult.getCode();
                        }
                        @Override
                        public String getDescription() {
                            return finalJsfResult.getDesc();
                        }
                    });
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            logger.error("PatientInfoManageServiceRpcImpl#updatePatientInfoByPatientId -> has error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

}