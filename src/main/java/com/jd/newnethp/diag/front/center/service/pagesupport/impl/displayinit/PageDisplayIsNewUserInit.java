package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;


import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.AdviceConfigUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 是否新人查询
 * @author zhangkai317
 * @date 2022年06月20日
 */
@Component("pageDisplayIsNewUserInit")
public class PageDisplayIsNewUserInit implements PageDisplayInitData {


    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PageDisplayIsNewUserInit.class);

    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;

    /**
     * 优惠券接口
     */
    @Autowired
    private CouponInfoService couponInfoService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        if(!AdviceConfigUtil.checkConfig(pageDisplayContext)){
            return;
        }
        String userPin = pageDisplayContext.getUserPin();
        try{
            Boolean newUser = rightsInfoExportRpc.isNewUser(userPin);
            // 赋值是否属于新人
            if(newUser){
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_IS_JOIN_NEW_USER_ACTIVITY,true);
            }else{
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_IS_JOIN_NEW_USER_ACTIVITY,false);
            }
            // 查询是新人优惠券的最大过期时间 非新人返回0
            Long expriedTime = couponInfoService.getNewUserCouponMaxUsableTime(pageDisplayContext.getUserPin());
            logger.info("PageDisplayIsNewUserInit->getNewUserCouponMaxUsableTime->expriedTime={}", expriedTime);
            if(newUser && expriedTime!=0 && expriedTime>System.currentTimeMillis()){
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_IS_NEW_USER,true);
            }else{
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_IS_NEW_USER,false);
            }
            logger.info("PageDisplayIsNewUserInit->getNewUserCouponMaxUsableTime->pageDisplayContext={}", JSONObject.toJSONString(pageDisplayContext));
        }catch (Exception e){
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_IS_NEW_USER,false);
        }

    }
}
