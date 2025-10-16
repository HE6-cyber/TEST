package com.jd.newnethp.diag.front.center.service.pagesupport.impl.rule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportComponentRule;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils.ABDuccConfig;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils.ABUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 主站跳转购物车切量
 * @author zhangkai317
 * @data 2021年11月22日
 */
@Slf4j
@Service("pageSupportCartABRule")
public class PageSupportCartABRuleServiceImpl implements PageSupportComponentRule {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportCartABRuleServiceImpl.class);

    @Autowired
    private DuccUtil duccUtil;

//    @Autowired
//    private DsLbsApiService dsLbsApiService;

    @Override
    public boolean check(PageSupportContext pageSupportContext, String componentId) {
        String uuid;
        String agent = pageSupportContext.getAgent();
        logger.info("PageSupportCartABRuleServiceImpl->check,agent={}", agent);
        if(StringUtil.isBlank(agent)){
            return false;
        }
        uuid = ABUtil.getUuidFromUa(agent);
        if(StringUtil.isBlank(uuid)){
            logger.info("PageSupportCartABRuleServiceImpl->check,uuid is null");
            return false;
        }
        try{
            if(!ABUtil.checkInVersion(agent,"10.2.6")){
                logger.info("PageSupportCartABRuleServiceImpl->check,version < 10.2.6");
                return false;
            }
            String abConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_SUPPORT_CART_ABTEST, "");
            if(StringUtil.isBlank(abConfigStr)){
                logger.info("PageSupportCartABRuleServiceImpl->check,ducc is null");
                return false;
            }
            ABDuccConfig abDuccConfig = JsonUtil.parseObject(abConfigStr,ABDuccConfig.class);
            if(abDuccConfig == null){
                logger.info("PageSupportCartABRuleServiceImpl->check,config is null");
                return false;
            }
            boolean ab = ABUtil.checkUserInAB(pageSupportContext.getUserPin(), uuid, abDuccConfig);
//            if(abDuccConfig.getAbWhiteSwitch() != null && abDuccConfig.getAbWhiteSwitch()){
//                if(!ab){
//                    ApiResult<Boolean> booleanApiResult = dsLbsApiService.checkInABWhiteList(pageSupportContext.getUserPin());
//                    return booleanApiResult.getData() != null ? booleanApiResult.getData() : false;
//                }
//            }
            logger.info("PageSupportCartABRuleServiceImpl->check,ab={}", ab);
            return ab;
        }catch (Exception e){
            log.info("PageSupportCartABRuleServiceImpl-->check error pin:{},uuid:{}",pageSupportContext.getUserPin(),uuid,e);
            return false;
        }
    }
}
