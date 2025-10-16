package com.jd.newnethp.diag.front.center.service.mq.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.mq.CouponByActivityService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.rights.param.CouponByActivityDTO;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 根据活动发送优惠券接口实现
 * @author chenweixu3
 * @date 2022/4/2 2:29 PM
 **/
@Service
public class CouponByActivityServiceImpl implements CouponByActivityService {

    /**
     * logger
     */
    private final static Logger logger = LogUtil.getLogger(CouponByActivityServiceImpl.class);

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Boolean sendCouponByActivityType(CouponByActivityDTO couponByActivityDTO) {
        // 由于主数据上线较晚，故增加该开关
        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.NFD_COUPON_ACTIVITY_SWITCH, true)) {
            logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, couponByActivityDTO={}", JsonUtil.toJSONString(couponByActivityDTO));
            if (couponByActivityDTO == null ||
                    couponByActivityDTO.getPlatformDiagId() == null ||
                    StringUtils.isBlank(couponByActivityDTO.getUserPin()) ||
                    couponByActivityDTO.getActivityType() == null ||
                    couponByActivityDTO.getNeedPrevent() == null
            ) {
                logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, 参数错误");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            // 判断是否已领取过
            UserOperateMarkDTO query = new UserOperateMarkDTO();
            query.setPin(couponByActivityDTO.getPlatformDiagId() + "_" + couponByActivityDTO.getUserPin());
            query.setAppEnum(2);
            query.setOperateType(25L);
            query.setSpare(0L);
            if (userOperateMarkExportRpc.isRead(query)) {
                logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, 已领取过不再重复执行, couponByActivityDTO={}", JsonUtil.toJSONString(couponByActivityDTO));
                return true;
            }
            // 查询对应活动
            ActivityQueryParam activityQueryParam = new ActivityQueryParam();
            activityQueryParam.setActivityType(couponByActivityDTO.getActivityType());
            logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, getActivityByType, activityQueryParam={}", JsonUtil.toJSONString(activityQueryParam));
            List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
            logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, getActivityByType, activityInfoDTOList={}", JsonUtil.toJSONString(activityInfoDTOList));
            if (CollectionUtils.isEmpty(activityInfoDTOList)) {
                logger.error("CouponByActivityServiceImpl-->sendCouponByActivityType, activity is null, couponByActivityDTO:{}", JsonUtil.toJSONString(couponByActivityDTO));
                throw new BusinessException(AppBusinessErrorCode.NFD_COUPON_ACTIVITY_CLOSE);
            }
            // 根据活动领取优惠券
            ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
            activityExecuteParam.setUserPin(couponByActivityDTO.getUserPin());
            activityExecuteParam.setActivityType(couponByActivityDTO.getActivityType());
            activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
            logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, executeMarketingActivity, activityExecuteParam={}", JsonUtil.toJSONString(activityExecuteParam));
            ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
            logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, executeMarketingActivity, executeResult={}", JsonUtil.toJSONString(activityResultDTO));
            if (activityResultDTO == null || !"200".equals(activityResultDTO.getCode())) {
                logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, 补偿优惠券发送失败");
                return false;
            } else {
                // 调用操作标记进行防重处理
                if (couponByActivityDTO.getNeedPrevent() == 1) {
                    UserOperateMarkDTO mark = new UserOperateMarkDTO();
                    mark.setPin(couponByActivityDTO.getPlatformDiagId() + "_" + couponByActivityDTO.getUserPin());
                    mark.setAppEnum(2);
                    mark.setOperateType(25L);
                    mark.setSpare(0L);
                    if (couponByActivityDTO.getPreventTimeOut() != null)  mark.setTimeout(couponByActivityDTO.getPreventTimeOut());
                    userOperateMarkExportRpc.markRead(mark);
                }
                // 发送咚咚消息-优惠券卡片
                DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(couponByActivityDTO.getPlatformDiagId(), couponByActivityDTO.getUserPin());
                if (diagDetailDTO != null && (StringUtils.isNotBlank(diagDetailDTO.getDiagInfoDTO().getSid()) || StringUtils.isNotBlank(diagDetailDTO.getDiagInfoDTO().getGid()))) {
                    try {
                        Map<String, Object> param = new HashMap<>();
                        param.put("diagEventParam", null);
                        param.put("diagId", diagDetailDTO.getDiagInfoDTO().getPlatformDiagId());
                        param.put("userPin", diagDetailDTO.getDiagInfoDTO().getUserPin());
                        param.put("couponTemplate", activityInfoDTOList.get(0).getCouponTemplates().get(0));
                        SendMessageData sendMessageData = new SendMessageData();
                        sendMessageData.setEvent("nightfastdiag");
                        sendMessageData.setEventType("sendCouponCard");
                        sendMessageData.setParam(param);
                        sendMessageData.setBusinessId("FM_nightfastdiag_sendCouponCard");
                        logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                        Map<String, MessageSendResultData> ddResult = messageFrameUtil.senMsg(sendMessageData);
                        logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, sendResult={}", JsonUtil.toJSONString(ddResult));
                    } catch (Exception e) {
                        logger.error("CouponByActivityServiceImpl-->sendCouponByActivityType, has error", e);
                    }
                }
                return true;
            }
        } else {
            logger.info("CouponByActivityServiceImpl-->sendCouponByActivityType, 活动未开启");
            throw new BusinessException(AppBusinessErrorCode.NFD_COUPON_ACTIVITY_CLOSE);
        }
    }

}