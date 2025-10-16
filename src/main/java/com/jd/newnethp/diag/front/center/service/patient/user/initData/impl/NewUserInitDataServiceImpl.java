package com.jd.newnethp.diag.front.center.service.patient.user.initData.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.user.UserTagContext;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.UserTagInitData;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import com.jd.newnethp.diag.front.center.service.rpc.review.MarketingBubblePictureExportRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 新用户
 */
@Service("newUserInitData")
public class NewUserInitDataServiceImpl implements UserTagInitData {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private MarketingBubblePictureExportRpc marketingBubblePictureExportRpc;

    @Autowired
    private OrderRightsExportRpc orderRightsExportRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private DuccUtil duccUtil;


    /**
     * 不是新人缓存key
     */
    private static final String NEWUSERINITDATA_NOTNEWUSER_ = "newUserInitData_notNewUser_";

    @Override
    public UserTagVO initData(UserTagContext userTagContext) {
        if(userTagContext == null || StringUtil.isBlank(userTagContext.getUserPin())){
            logger.info("NewUserInitDataServiceImpl->initData,参数为空");
            return null;
        }
        String cacheKey = NEWUSERINITDATA_NOTNEWUSER_+userTagContext.getUserPin();
        String notNewUserCache = jimRedisService.get(cacheKey);
        if (StringUtil.isNotEmpty(notNewUserCache)) {
            logger.info("NewUserInitDataServiceImpl->initData->命中不是新人缓存，直接返回，userpin={}", userTagContext.getUserPin());
            return null;
        }
        boolean logicSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "review_is_new_user_logic_switch", true);
        Boolean isNewUser;
        if (logicSwitch) {
            isNewUser = marketingBubblePictureExportRpc.isNewUserByBubble(userTagContext.getUserPin());
        } else {
            isNewUser = orderRightsExportRpc.isNewUser(userTagContext.getUserPin());
        }
        if (Objects.nonNull(isNewUser) && !isNewUser) {
            // 不是新人则永久不是新人，写入长时间缓存中
            jimRedisService.setEx(cacheKey, "yes", 30, TimeUnit.DAYS);
            return null;
        }
        String defaultConfig = "{\"defaultIconUrl\":\"\",\"defaultName\":\"新人5折\"}";
        JSONObject newUserConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_TAG_COMPONENT_CONFIG_NEW_USER, JSONObject.class, JSON.parseObject(defaultConfig));
        UserTagVO userTagVO = newUserConfig.getObject(userTagContext.getPageId(), UserTagVO.class);
        if (userTagVO == null){
            userTagVO = new UserTagVO();
            userTagVO.setIconUrl(newUserConfig.getString("defaultIconUrl"));
            userTagVO.setName(newUserConfig.getString("defaultName"));
            userTagVO.setTagType(newUserConfig.getInteger("defaultTagType"));
        }
        return userTagVO;
    }
}
