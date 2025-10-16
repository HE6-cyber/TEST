package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.review.center.export.dto.UserLevelDTO;

/**
 * 描述 用户等级RPC
 * author zhangshaodi
 *
 * @date 2021/7/8 11:10
 */
public interface UserLevelExportRpc {
    UserLevelDTO getUserLevel(String userPin, String level);
}
