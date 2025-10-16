package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.inventory.export.dto.ActivityJumpUrlDTO;
import com.jd.medicine.inventory.export.dto.CouponActivityInfoDTO;
import com.jd.medicine.inventory.export.param.CouponActivityParam;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportCokuponActivityInit")
public class PageSupportCokuponActivityInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportCokuponActivityInitServiceImpl.class);

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO == null){
            logger.info("PageSupportCokuponActivityInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        CouponActivityParam param = new CouponActivityParam();
        param.setBusinessId(diagInfoDTO.getPlatformDiagId());
        param.setUserPin(pageSupportContext.getUserPin());
        CouponActivityInfoDTO couponActivity = deductionInfoRpc.getCouponActivity(param);
        if(couponActivity == null || CollectionUtil.isEmpty(couponActivity.getActivityJumpUrlDTOList())){
            return;
        }
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        if(paramMap == null || paramMap.get("channel") == null){
            return;
        }
        String channel =paramMap.get("channel").toString();
        String appType = null;
        List<ActivityJumpUrlDTO> activityJumpUrlDTOList = couponActivity.getActivityJumpUrlDTOList();

        if (DiagChannelEnum.HETHP_SCX.getChannel().toString().equals(channel)){
            //小程序
            appType = "wxmp";
        }else if (DiagChannelEnum.PC.getChannel().toString().equals(channel)){
            //h5
            appType = "h5";
        }else if (DiagChannelEnum.JD_HEALTH_APP.getChannel().toString().equals(channel)){
            //app
            appType = "app";
        }
        for (ActivityJumpUrlDTO activityJumpUrlDTO : activityJumpUrlDTOList) {
            if(activityJumpUrlDTO.getAppType().equals(appType) && "h5,app,wxmp".contains(activityJumpUrlDTO.getJumpUrlType())){
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUPON_ACTIVITY_ID, couponActivity.getActivityId());
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ICON_URL_1008, activityJumpUrlDTO.getImageUrl());
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_JUMP_URL_1008, activityJumpUrlDTO.getJumpUrl());
                String jumpUrlType = activityJumpUrlDTO.getJumpUrlType();
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_JUMP_TYPE_1008, "h5".equals(jumpUrlType) ? 1 : "app".equals(jumpUrlType) ? 4 : "wxmp".equals(jumpUrlType) ? 2 : null);
            }
        }
    }
}
