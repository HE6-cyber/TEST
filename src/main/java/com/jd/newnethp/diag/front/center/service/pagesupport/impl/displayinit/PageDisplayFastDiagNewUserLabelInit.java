package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 极速新人标签初始化
 * @author pengdeman
 */
@Component("pageDisplayFastDiagNewUserLabelInit")
public class PageDisplayFastDiagNewUserLabelInit implements PageDisplayInitData {

    private static final Logger logger = LoggerFactory.getLogger(PageDisplayFastDiagNewUserLabelInit.class);

    @Autowired
    private NewUserService newUserService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        if (Objects.isNull(pageDisplayContext.getUserPin())) {
            logger.info("PageDisplayFastDiagNewUserLabelInit->initData->userPin is null");
            return;
        }
        String userPin = pageDisplayContext.getUserPin();
        JSONObject bodyJson = new JSONObject();
        bodyJson.put("userPin", userPin);
        bodyJson.put("sceneCode", "QuickDiagNewUser");
        bodyJson.put("sourcePage", "oneToTwo");
        Object fastDiagNewUserLabel = newUserService.getNewUserLabel(bodyJson);
        if (Objects.nonNull(fastDiagNewUserLabel)) {
            pageDisplayContext.put(PageDisplayConstant.FAST_DIAG_NEW_USER_LABEL_INFO, fastDiagNewUserLabel);
        } else {
            logger.info("PageDisplayFastDiagNewUserLabelInit->initData->fastDiagNewUserLabel is null! userPin={}", userPin);
        }
    }
}
