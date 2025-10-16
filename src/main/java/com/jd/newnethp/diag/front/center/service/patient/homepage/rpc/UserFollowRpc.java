package com.jd.newnethp.diag.front.center.service.patient.homepage.rpc;

import com.jd.seckill.rpc.model.UserFollowParam;
import com.jd.seckill.rpc.model.UserFollowResult;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2022-03-15 12:34
 */
public interface UserFollowRpc {

    UserFollowResult userFollow(UserFollowParam userFollowParam);
}
