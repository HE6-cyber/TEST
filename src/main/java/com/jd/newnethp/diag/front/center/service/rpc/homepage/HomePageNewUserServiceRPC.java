package com.jd.newnethp.diag.front.center.service.rpc.homepage;

import com.jd.newnethp.diag.review.center.export.dto.HomePageNewUserDataDTO;

/**
 * @author liuxiaoye9
 * @date 2024-06-18 14:51
 */
public interface HomePageNewUserServiceRPC {

    /**
     * 查询用户PIN的是否是新人的数据信息
     * @param userPin 用户PIN
     * @return 返回HomePageNewUserDataDTO对象
     * @throws
     */
    HomePageNewUserDataDTO queryDataInfoByUserPinAndTime(String userPin);

}
