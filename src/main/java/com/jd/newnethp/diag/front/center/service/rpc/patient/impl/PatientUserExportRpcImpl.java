package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientUserExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.UserInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.user.UserBasicInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.user.PatientUserExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-05-26 19:41
 */
@Service
public class PatientUserExportRpcImpl implements PatientUserExportRpc {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    public static final String ACCESS_TOKEN="userCheckAdmin";

    @Autowired
    private PatientUserExport patientUserExport;

    @Override
    @JProfiler(jKey = "rpc.patient.PatientUserExport.getUserBaseInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserBasicInfoDTO getUserBaseInfoByPin(String pin) {
        logger.info("PatientUserExportRpcImpl-->getUserBaseInfoByPin userInfo,pin:{}",pin);
        Result<UserBasicInfoDTO> userInfo = patientUserExport.getUserBasicInfo(RxClientUtil.getRxClientDTO(ACCESS_TOKEN),pin);
        logger.info("PatientUserExportRpcImpl-->getUserBaseInfoByPin userInfo={}", JsonUtil.toJSONString(userInfo));
        if (userInfo != null && BusinessErrorCode.SUCCESS.getCode().equals(userInfo.getCode()) && userInfo.getData() != null) {
            return userInfo.getData();
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "PatientUserExport.getUserBaseInfoByPin");
    }
}
