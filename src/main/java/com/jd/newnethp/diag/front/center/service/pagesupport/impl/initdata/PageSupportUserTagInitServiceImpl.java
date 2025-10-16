package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.user.UserInfoService;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 患者的10001单pid是否被删除
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportUserTagInit")
public class PageSupportUserTagInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportUserTagInitServiceImpl.class);

    @Autowired
    private UserInfoService userInfoService;


    @Override
    public void initData(PageSupportContext pageSupportContext) {
        List<UserTagVO> userTagVOList = userInfoService.userTag(pageSupportContext.getUserPin(), pageSupportContext.getPageId());
        pageSupportContext.put(PageSupportConstant.USER_TAG, userTagVOList);
    }
}
