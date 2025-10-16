package com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchFloorDTO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.UserFollowRpc;
import com.jd.seckill.rpc.jsf.UserFollowJsfService;
import com.jd.seckill.rpc.model.UserFollowParam;
import com.jd.seckill.rpc.model.UserFollowResult;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2022-03-15 12:35
 */
@Slf4j
@Service
public class UserFollowRpcImpl implements UserFollowRpc {

    @Resource
    private UserFollowJsfService userFollowJsfService;

    private static final String SUCCESS_CODE = "0";

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.UserFollowRpcImpl.userFollow", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserFollowResult userFollow(UserFollowParam userFollowParam) {
        log.info("UserFollowRpcImpl-->userFollow, userFollowParam:{}", JsonUtil.toJSONString(userFollowParam));
        UserFollowResult followResult = null;
        try {
            UserFollowResult result = userFollowJsfService.userFollowV2(userFollowParam);
            log.info("UserFollowRpcImpl-->userFollow, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && SUCCESS_CODE.equals(result.getCode())) {
                followResult = result;
            }
        } catch (Throwable e) {
            log.info("UserFollowRpcImpl-->userFollow, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return followResult;
    }
}
