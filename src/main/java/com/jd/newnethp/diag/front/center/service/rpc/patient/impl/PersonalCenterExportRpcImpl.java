package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PersonalCenterExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.UserInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.PersonalCenterExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/8/24 18:34
 */
@Service
public class PersonalCenterExportRpcImpl implements PersonalCenterExportRpc {
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private PersonalCenterExport personalCenterExport;
    @Override
    @JProfiler(jKey = "rpc.patient.PersonalCenterExport.getUserInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserInfoDTO getUserInfo(String userPin) {

        try {
            Result<UserInfoDTO> userInfo = personalCenterExport.getUserInfo(ClientUtil.getRxClientDTO(null), userPin);
            logger.info("PersonalCenterExportRpcImpl-->getUserInfo userInfo={}", JsonUtil.toJSONString(userInfo));
            if (userInfo != null && BusinessErrorCode.SUCCESS.getCode().equals(userInfo.getCode()) && userInfo.getData() != null) {
                return userInfo.getData();
            }
        } catch (Exception e) {
            logger.error("PersonalCenterExportRpcImpl-->getUserInfo exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call personalCenterExport.getUserInfo exception");
        }
        return null;
    }
}
