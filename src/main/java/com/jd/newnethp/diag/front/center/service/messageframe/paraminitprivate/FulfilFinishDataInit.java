package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.health.management.platform.employee.export.dto.UserServiceInfoDTO;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.EncodeUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.FulfilFinishData;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import com.jd.newnethp.diag.front.center.service.mq.dto.FulfilFinishRuleConfig;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * fulfilFinishData初始化
 *
 * @author chenweixu3
 * @date 2021-06-03 21:57
 */
@Service
public class FulfilFinishDataInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(FulfilFinishDataInit.class);
    private static final Long oneDayMinutes = 24 * 60L;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;
    // 转换成短链的方法
    @Autowired
    private ShortUrlService shortUrlService;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        FulfilFinishData fulfilFinishData = null;
        try {
            FulfilFinishRuleConfig fulfilFinishRuleConfig = new FulfilFinishRuleConfig(JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.FULFILFINISH_MESSAGE_RULE_CONFIG)));
//            List<UserServiceInfoDTO> userServiceInfoDTOList = JsonUtil.parseArray(JsonUtil.toJSONString(sendMessageData.getParam().get("userServiceInfoDTOList")), UserServiceInfoDTO.class);
            fulfilFinishData = new FulfilFinishData();
            fulfilFinishData.setAfterDayInMinutes(fulfilFinishRuleConfig.getAfterDayInMinutes());
            fulfilFinishData.setBeforeDayInMinutes(fulfilFinishRuleConfig.getBeforeDayInMinutes());
            fulfilFinishData.setPackageId(Long.parseLong(sendMessageData.getParam().get("packageId") + ""));
            fulfilFinishData.setEquityPackageId(Long.parseLong(sendMessageData.getParam().get("equityPackageId") + ""));
            fulfilFinishData.setEquityPackageName(sendMessageData.getParam().get("equityPackageName") + "");
            fulfilFinishData.setBeneficialProvider(Integer.parseInt(sendMessageData.getParam().get("beneficialProvider") + ""));
            fulfilFinishData.setSkuId(Long.parseLong(sendMessageData.getParam().get("skuId") + ""));
            fulfilFinishData.setOrderId(Long.parseLong(sendMessageData.getParam().get("orderId") + ""));
            fulfilFinishData.setOrderSum(new BigDecimal(sendMessageData.getParam().get("orderSum") + ""));
            fulfilFinishData.setPayTime(sendMessageData.getParam().get("payTime") + "");
//            fulfilFinishData.setDiagInfoDTO(JsonUtil.parseObject(JsonUtil.toJSONString(sendMessageData.getParam().get("diagInfoDTO")), DiagInfoDTO.class));
            fulfilFinishData.setOwnerPin(sendMessageData.getParam().get("ownerPin") + "");
            fulfilFinishData.setUserPhone(getUserPhone(fulfilFinishData.getOwnerPin()));
//            fulfilFinishData.setUserServiceInfoDTOList(userServiceInfoDTOList);
            fulfilFinishData.setFulfilFinishRuleConfig(fulfilFinishRuleConfig);
            fulfilFinishData.setEffectiveDate(new Date(Long.parseLong(sendMessageData.getParam().get("effectiveDate") + "")));
            fulfilFinishData.setExpiryDate(new Date(Long.parseLong(sendMessageData.getParam().get("expiryDate") + "")));
            // 转URL为encode
            String jumpUrl = "https://m.healthjd.com/s/orderDetail?orderId="+sendMessageData.getParam().get("orderId")+"&hy_entry=Massage_Servicepackage";
            String encodeUrl = EncodeUtil.encodeUrl(jumpUrl);
            String newUrl = "https://m.healthjd.com/health_forward?path=/pages/login/wv-common/wv-common?h5_url=" +encodeUrl;
            // 转为短链
            if (StringUtil.isNotBlank(newUrl)) {
                newUrl = shortUrlService.getShortUrl(newUrl);
                fulfilFinishData.setNewAppletShortUrl(newUrl);
            }
            Long beforeDayInMinutes = fulfilFinishData.getBeforeDayInMinutes();
            int lastDays;
            if (beforeDayInMinutes <= oneDayMinutes) {
                lastDays = 1;
            } else {
                lastDays = beforeDayInMinutes / oneDayMinutes + beforeDayInMinutes % oneDayMinutes > 0 ? 1 : 0;
            }
            fulfilFinishData.setLastDays(lastDays);
        } catch (DataInitException de) {
            logger.error("FulfilFinishDataInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("FulfilFinishDataInit#initData -> has error", e);
        }
        logger.info("FulfilFinishDataInit#initData -> fulfilFinishData={}", JsonUtil.toJSONString(fulfilFinishData));
        return fulfilFinishData;
    }

    private String getUserPhone(String userPin) {
        String userPhone = "";
        try {
            logger.debug("FulfilFinishDataInit#getUserPhone -> nethpDiagInfoRpc.getMobileByPin 入参 userPin={}", userPin);
            userPhone = nethpDiagInfoRpc.getMobileByPin(userPin);
            logger.debug("FulfilFinishDataInit#getUserPhone -> nethpDiagInfoRpc.getMobileByPin 返回 result={}", StringUtil.isNotBlank(userPhone));
        } catch (Exception e) {
            logger.debug("FulfilFinishDataInit#getUserPhone -> nethpDiagInfoRpc.getMobileByPin has error", e);
        }
        return userPhone;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_HM_FULFILFINISH_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_HM_FULFILFINISH_DATA_INIT.getKey();
    }

}