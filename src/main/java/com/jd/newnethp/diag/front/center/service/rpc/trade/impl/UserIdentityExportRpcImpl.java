package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.UserIdentityExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserIdentityDTO;
import com.jd.newnethp.diag.review.center.export.service.UserIdentityExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author : dpy
 * @version V1.0
 * @Description: TODO
 * @date Date : 2024年08月29日 4:25 下午
 */
@Service
public class UserIdentityExportRpcImpl implements UserIdentityExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private UserIdentityExport userIdentityExportService;
    @Override
    @JProfiler(jKey = "UserIdentityExportRpcImpl.queryUserIdentity", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserIdentityDTO queryUserIdentity(String pin) {
        logger.info("UserIdentityExportRpcImpl.queryUserIdentity|param:{}",pin);
        Result<UserIdentityDTO> result = userIdentityExportService.queryUserIdentity(new RxClientDTO(), pin);
        logger.info("UserIdentityExportRpcImpl.queryUserIdentity|result:{}", JsonUtil.toJSONString(result));
        if(Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())){
            return result.getData();
        }
        return null;
    }
}