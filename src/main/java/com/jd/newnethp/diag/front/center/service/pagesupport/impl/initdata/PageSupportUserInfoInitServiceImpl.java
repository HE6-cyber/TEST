package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.LoadType;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.user.sdk.export.domain.UserBasicInfoVo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportUserInfoInit")
public class PageSupportUserInfoInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportUserInfoInitServiceImpl.class);

    @Autowired
    private UserInfoSDKService userInfoSDKService;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        UserBasicInfoVo userBaseInfoByPin = userInfoSDKService.getUserBasicInfoByPin(pageSupportContext.getUserPin(), LoadType.COMMON);
        //医生是否有处方权
        pageSupportContext.put(PageSupportConstant.USER_BASIC_INFO, userBaseInfoByPin);
    }
}
