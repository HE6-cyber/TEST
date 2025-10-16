package com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInviteRpc;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorInviteDTO;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.enterprise.EnterpriseDTO;
import com.jd.pop.nethp.base.export.dto.enterprise.RepresentDTO;
import com.jd.pop.nethp.base.export.param.enterprise.RepresentDoctorParam;
import com.jd.pop.nethp.base.export.service.enterprise.EnterpriseDoctorExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * 请填写类的描述
 *
 * @author fanxinxin
 * @date 2020-06-01 20:32
 */
@Service
public class DoctorInviteRpcImpl implements DoctorInviteRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private EnterpriseDoctorExportService enterpriseDoctorExport;

    /**
     * 医生同意或者拒绝
     * @param inviteCode
     * @param doctorPin
     * @param inviteState
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.doctorAgreeAndRefuse", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean doctorAgreeAndRefuse(String inviteCode, String doctorPin, Integer inviteState) {
        logger.info("DoctorInviteRpcImpl->doctorAgreeAndRefuse, doctorPin:{}, inviteCode:{}, inviteState:{}", doctorPin, inviteCode, inviteState);
        try {
            RepresentDoctorParam param = new RepresentDoctorParam();
            param.setDoctorPin(doctorPin);
            param.setInviteCode(inviteCode);
            param.setInviteState(inviteState);
            logger.info("DoctorInviteRpcImpl->doctorAgreeAndRefuse, param:{}", JsonUtil.toJSONString(param));
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo("com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.doctorAgreeAndRefuse", null);
            JsfResult<Boolean> result = enterpriseDoctorExport.doctorAgreeAndRefuse(param, jsfClientInfo);
            logger.info("DoctorInviteRpcImpl->doctorAgreeAndRefuse, 接口调用result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.isSuccess()) {
                logger.info("DoctorInviteRpcImpl->doctorAgreeAndRefuse, 接口调用成功");
                return true;
            } else {
                logger.info("DoctorInviteRpcImpl->doctorAgreeAndRefuse, 接口调用失败");
                return false;
            }
        } catch (Throwable e){
            logger.error("DoctorInviteRpcImpl->doctorAgreeAndRefuse, error", e);
            return false;
        }
    }



    /**
     * 获取邀请码详情接口
     * @param inviteCode
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.getEnterpriseInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInviteDTO getEnterpriseInfo(String inviteCode) {
        logger.info("DoctorInviteRpcImpl->getEnterpriseInfo, inviteCode:{}", inviteCode);
        try {
            RepresentDoctorParam param = new RepresentDoctorParam();
            param.setInviteCode(inviteCode);
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo("com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.getEnterpriseInfo", null);
            JsfResult<EnterpriseDTO> result = enterpriseDoctorExport.getEnterpriseInfo(param, jsfClientInfo);
            logger.info("DoctorInviteRpcImpl->getEnterpriseInfo, 接口调用result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                logger.info("DoctorInviteRpcImpl->getEnterpriseInfo, 接口调用成功");
                DoctorInviteDTO doctorInviteDTO = new DoctorInviteDTO();
                BeanUtil.copyProperties(result.getData(), doctorInviteDTO);
                return doctorInviteDTO;
            }
        } catch (Throwable e) {
            logger.error("DoctorInviteRpcImpl->getEnterpriseInfo, error", e);
            return null;
        }
        return null;
    }

    /**
     * 校验邀请码是否过期
     * @param inviteCode
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.checkInviteCode", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean checkInviteCode(String inviteCode) {
        logger.info("DoctorInviteRpcImpl->checkInviteCode, inviteCode:{}", inviteCode);
        Boolean res = Boolean.FALSE;
        try {
            RepresentDoctorParam param = new RepresentDoctorParam();
            param.setInviteCode(inviteCode);
            logger.info("DoctorInviteRpcImpl->checkInviteCode, param:{}",JsonUtil.toJSONString(param));
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo("com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.checkInviteCode", null);
            JsfResult<RepresentDTO> result = enterpriseDoctorExport.getRepresentInfo(param, jsfClientInfo);
            logger.info("DoctorInviteRpcImpl->checkInviteCode, 接口调用result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                if (Objects.equals(result.getData().getRepresentState(), 1)) {
                    res = Boolean.TRUE;
                } else {
                    res = Boolean.FALSE;
                }
                return res;
            }
            throw BusinessException.asBusinessException(AppBusinessErrorCode.NETHP_REPRESENT_NOT_EXIST);
        } catch (BusinessException e) {
            logger.error("DoctorInviteRpcImpl->checkInviteCode, businessException", JsonUtil.toJSONString(e.getErrorCode()));
            throw e;
        } catch (Throwable e) {
            logger.error("DoctorInviteRpcImpl->checkInviteCode, error", e);
            return res;
        }

    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.representInviteDoctorStatus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean representInviteDoctorStatus(String inviteCode, String doctorPin) {
        logger.info("DoctorInviteRpcImpl -> representInviteDoctorStatus, inviteCode={},doctorPin={}", inviteCode,doctorPin);
        Boolean result = Boolean.FALSE;
        try {
            RepresentDoctorParam param = new RepresentDoctorParam();
            param.setInviteCode(inviteCode);
            param.setDoctorPin(doctorPin);
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo("com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.representInviteDoctorStatus", null);
            JsfResult<Boolean> jsfResult = enterpriseDoctorExport.representInviteDoctorStatus(param,jsfClientInfo);
            logger.info("DoctorInviteRpcImpl -> representInviteDoctorStatus ,result={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && jsfResult.isSuccess()){
                result = Boolean.TRUE;
            }else if (jsfResult != null && "19005".equals(jsfResult.getCode())) {
                AppBusinessErrorCode undefinedError = AppBusinessErrorCode.NETHP_REPRESENT_NOT_EXIST;
                throw BusinessException.asBusinessException(undefinedError);
            }else if (jsfResult != null && "19006".equals(jsfResult.getCode())){
                AppBusinessErrorCode undefinedError = AppBusinessErrorCode.NETHP_ENTERPRISE_DOCTOR_ISEXIST;
                throw BusinessException.asBusinessException(undefinedError);
            }else if (jsfResult != null && "19007".equals(jsfResult.getCode())){
                AppBusinessErrorCode undefinedError = AppBusinessErrorCode.NETHP_REPRESENT_DOCTOR_INVITE_ISSEND;
                throw BusinessException.asBusinessException(undefinedError);
            }else if (jsfResult != null && "19008".equals(jsfResult.getCode())){
                AppBusinessErrorCode undefinedError = AppBusinessErrorCode.NETHP_DOCTOR_REFUSE_REPRESENT_INVITE;
                throw BusinessException.asBusinessException(undefinedError);
            }else if (jsfResult != null && "22005".equals(jsfResult.getCode())){
                AppBusinessErrorCode undefinedError = AppBusinessErrorCode.DOCTOR_PHONE_INVALID;
                throw BusinessException.asBusinessException(undefinedError);
            }else{
                AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
                throw BusinessException.asBusinessException(undefinedError);
            }
        } catch (BusinessException e) {
            logger.error("DoctorInviteRpcImpl->representInviteDoctorStatus, businessException", JsonUtil.toJSONString(e.getErrorCode()));
            throw e;
        } catch (Throwable e) {
            logger.error("DoctorInviteRpcImpl->representInviteDoctorStatus, error", e);
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.inviteDoctorSuccess", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean inviteDoctorSuccess(String inviteCode, String doctorPin) {
        logger.info("DoctorInviteRpcImpl -> inviteDoctorSuccess, inviteCode={},doctorPin={}", inviteCode,doctorPin);
        Boolean result = Boolean.FALSE;
        try {
            RepresentDoctorParam param = new RepresentDoctorParam();
            param.setInviteCode(inviteCode);
            param.setDoctorPin(doctorPin);
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo("com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInviteRpcImpl.inviteDoctorSuccess", null);
            JsfResult<Boolean> jsfResult = enterpriseDoctorExport.inviteDoctorSuccess(param,jsfClientInfo);
            logger.info("DoctorInviteRpcImpl -> inviteDoctorSuccess ,result={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && jsfResult.isSuccess()){
                result = Boolean.TRUE;
            }
        } catch (Throwable e) {
            logger.error("DoctorInviteRpcImpl->inviteDoctorSuccess, error", e);
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }
}
