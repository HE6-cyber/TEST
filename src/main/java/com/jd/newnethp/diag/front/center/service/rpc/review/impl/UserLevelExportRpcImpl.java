package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.ExceptionMethodCloseService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserLevelExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserLevelDTO;
import com.jd.newnethp.diag.review.center.export.service.UserLevelExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/7/8 11:12
 */
@Service
public class UserLevelExportRpcImpl implements UserLevelExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private UserLevelExport userLevelExport;
    @Autowired
    private ExceptionMethodCloseService exceptionMethodCloseService;
    @Override
    @JProfiler(jKey = "rpc.review.UserLevelExportRpcImpl.getUserLevel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserLevelDTO getUserLevel(String userPin, String level) {

        try {
//            if(exceptionMethodCloseService.exceptionMethodClose("com.jd.newnethp.diag.review.center.export.service.UserLevelExport.getUserLevel")){
//                return null;
//            }

            UserLevelDTO userLevelDTO = new UserLevelDTO();
            userLevelDTO.setUserPin(userPin);
            userLevelDTO.setLevel(level);
            logger.info("UserLevelExportRpcImpl-->getUserLevel userLevelDTO={}", JsonUtil.toJSONString(userLevelDTO));
            Result<UserLevelDTO> userLevel = userLevelExport.getUserLevel(ClientUtil.getRxClientDTO(null), userLevelDTO);
            logger.info("UserLevelExportRpcImpl-->getUserLevel userLevel={}", JsonUtil.toJSONString(userLevel));
            if (userLevel != null && BusinessErrorCode.SUCCESS.getCode().equals(userLevel.getCode()) && userLevel.getData() != null) {
                return userLevel.getData();
            }
        } catch (Exception e) {
            logger.error("UserLevelExportRpcImpl-->getUserLevel exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call userLevelExport.getUserLevel exception");
        }

        return null;
    }
}
