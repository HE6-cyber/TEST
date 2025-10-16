package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.MarkOperateTypeEnum;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 互医首页和问诊IM弹窗是否标记信息
 *
 * @author pengdeman
 */
@Slf4j
@Service("pageSupportPopMarkInit")
public class PageSupportPopMarkInitServiceImpl implements PageSupportInitData {

    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Override
    @JProfiler(jKey = "PageSupportInitData-pageSupportPopMarkInit", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void initData(PageSupportContext pageSupportContext) {
        log.info("PageSupportPopMarkInitServiceImpl->initData->start={}", System.currentTimeMillis());
        pageSupportContext.put(PageSupportConstant.HOME_AND_IM_POP_MARK, false);
        String userPin = pageSupportContext.getUserPin();
        if (Objects.isNull(pageSupportContext.getUserPin())) {
            log.info("PageSupportPopMarkInitServiceImpl->initData->userPin is null");
            if (Objects.equals("homepageleave", pageSupportContext.getPageId())) {
                log.info("PageSupportPopMarkInitServiceImpl->initData->homepageleave userPin is null");
                // 互医首页允许非登陆态弹窗
                pageSupportContext.put(PageSupportConstant.HOME_AND_IM_POP_MARK, true);
            }
            return;
        }
        UserOperateMarkDTO param = new UserOperateMarkDTO();
        param.setPin(userPin);
        param.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        param.setOperateType(MarkOperateTypeEnum.HOME_AND_IM_LEAVE_POP.getOperateType());
        param.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        Boolean result = userOperateMarkExportRpc.isRead(param);
        log.info("PageSupportPopMarkInitServiceImpl->initData->result={}", result);
        pageSupportContext.put(PageSupportConstant.HOME_AND_IM_POP_MARK, !result);

    }
}
