package com.jd.newnethp.diag.front.center.service.patient.user.initData.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.UserTagConstant;
import com.jd.newnethp.diag.front.center.common.enums.CouponActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.SpringWishActivityDTO;
import com.jd.newnethp.diag.front.center.service.activitycoupon.ActivityCouponService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.user.UserTagContext;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.UserTagInitData;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 新用户
 */
@Service("newUserCouponInitData")
public class NewUserCouponInitDataServiceImpl implements UserTagInitData {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private CouponInfoService couponInfoService;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 没有新人券缓存key
     */
    private static final String NOT_NEW_USER_COUPON = "notNewUserCoupon_";


    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ActivityCouponService activityCouponService;

    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public UserTagVO initData(UserTagContext userTagContext) {
        boolean isUserCoupon = false;
        boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.NEW_USER_COUPON_CACHE_SWITCH, userTagContext.getUserPin(),true);
        if(flag){
            isUserCoupon = checkUserCouponCache(userTagContext.getUserPin());
        } else {
            //判断用户是否有新人优惠卷
            Long maxUsableTime = couponInfoService.getNewUserCouponMaxUsableTime(userTagContext.getUserPin());
            isUserCoupon = maxUsableTime >= System.currentTimeMillis();
        }
        if(!isUserCoupon){
            return null;
        }
        String defaultConfig = "{\"defaultIconUrl\":\"\",\"defaultName\":\"新人5折\"}";
        JSONObject newUserConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_TAG_COMPONENT_CONFIG_NEW_USER_COUPON, JSONObject.class, JSON.parseObject(defaultConfig));
        UserTagVO userTagVO = newUserConfig.getObject(userTagContext.getPageId(), UserTagVO.class);
        if (userTagVO == null){
            userTagVO = new UserTagVO();
            userTagVO.setIconUrl(newUserConfig.getString("defaultIconUrl"));
            userTagVO.setName(newUserConfig.getString("defaultName"));
            userTagVO.setTagType(newUserConfig.getInteger("defaultTagType"));
        }
        return userTagVO;
    }

    /**
     * 判断新人优惠券
     * @param userPin
     * @return
     */
    private boolean checkUserCouponCache(String userPin){
        String cacheKey = NOT_NEW_USER_COUPON+userPin;
        String notNewUserCouponCache = jimRedisService.get(cacheKey);
        if (StringUtil.isNotEmpty(notNewUserCouponCache)) {
            logger.info("NewUserCouponInitDataServiceImpl->existActivityCouponFuture->命中没有新人优惠券缓存，直接返回，userpin={}", userPin);
            return false;
        }
        List<ActivityAttendDetailDTO> activityAttendDetails = activityCouponService.getActivityAttendDetail(userPin, CouponActivityTypeEnum.NEW_USER.getActivityType(), null, null);
        logger.info("NewUserCouponInitDataServiceImpl.getActivityAttendDetail.userPin:{},result:{}", userPin, JsonUtil.toJSONString(activityAttendDetails));
        if (CollectionUtils.isEmpty(activityAttendDetails)) {
            return false;
        }
        List<String> couponIds = new ArrayList<>();
        activityAttendDetails.stream().forEach(p -> {
            if (CollectionUtils.isEmpty(p.getResultData())) {
                return;
            }
            p.getResultData().stream().filter(q -> q.get("couponId") != null && q.get("endTime") != null && (long)
                    q.get("endTime") > System.currentTimeMillis()).forEach(q -> {
                couponIds.add(q.get("couponId").toString());
            });
        });
        if (CollectionUtils.isEmpty(couponIds)) {
            // 没有可用的新人券，写入长时间缓存中
            jimRedisService.setEx(cacheKey, "yes", 30, TimeUnit.DAYS);
            return false;
        }
        //查询券未使用状态
        CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
        couponGeneralParam.setCouponIdList(couponIds);
        UserInfo userInfo = new UserInfo();
        userInfo.setPin(userPin);
        couponGeneralParam.setUserInfo(userInfo);
        List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        logger.info("NewUserCouponInitDataServiceImpl.getGeneralCouponByCouponId.userPin:{},result:{}", userPin, JsonUtil.toJSONString(couponGenerals));
        if(CollectionUtils.isEmpty(couponGenerals)){
            // 主站未查询到券状态，写入长时间缓存中
            jimRedisService.setEx(cacheKey, "yes", 30, TimeUnit.DAYS);
            return false;
        }
        boolean existActivityCoupon = couponGenerals.stream().anyMatch(p -> p.getState() == 2);
        if (!existActivityCoupon) {
            // 新人券过期则永久过期，写入长时间缓存中
            jimRedisService.setEx(cacheKey, "yes", 30, TimeUnit.DAYS);
        }
        return existActivityCoupon;
    }
}
