package com.jd.newnethp.diag.front.center.service.patient.user.initData;

import com.jd.newnethp.diag.front.center.service.patient.user.UserTagContext;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;

/**
 * 用户标签初始化
 */
public interface UserTagInitData {

    /**
     * 初始化数据
     */
    UserTagVO initData(UserTagContext userTagContext);
}
