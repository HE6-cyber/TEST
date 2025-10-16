package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.health.management.platform.employee.export.dto.UserRightInfoDTO;
import com.jd.health.management.platform.employee.export.dto.UserServiceInfoDTO;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.FulfilFinishData;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.mq.dto.FulfilFinishRuleConfig;
import com.jd.newnethp.diag.front.center.service.patient.healthmanagement.OrderFulfilApiServiceRpc;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 健管-服务包履约成功xx天后延时消息SendRule
 *
 * @author chenweixu3
 * @date 2021-06-04 21:15
 */
@Component("fulFilFinishAfterDelayMsgSendRule")
public class FulFilFinishAfterDelayMsgSendRule extends AbstractSendMsgRule {

	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private OrderFulfilApiServiceRpc orderFulfilApiServiceRpc;


	@Override
	protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		if (messageDataMap == null) {
			logger.error("fulFilFinishAfterDelayMsgSendRule#executing -> 上下文为空，FulFilFinishMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		FulfilFinishData fulfilFinishData = (FulfilFinishData) messageDataMap.get(MessageDataInitEnum.PRI_HM_FULFILFINISH_DATA_INIT.getKey());
		logger.debug("fulFilFinishAfterDelayMsgSendRule#executing -> 上下文获取 fulfilFinishData={}", JsonUtil.toJSONString(fulfilFinishData));
		if (fulfilFinishData == null) {
			logger.error("fulFilFinishAfterDelayMsgSendRule#executing -> 上下文中不存在fulfilFinishData，FulFilFinishAfterDelayMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		Long skuId = fulfilFinishData.getSkuId();
		Long afterDayInMinutes = fulfilFinishData.getAfterDayInMinutes();
		Long beforeDayInMinutes = fulfilFinishData.getBeforeDayInMinutes();
		Long orderId = fulfilFinishData.getOrderId();
		String ownerPin = fulfilFinishData.getOwnerPin();
		FulfilFinishRuleConfig fulfilFinishRuleConfig = fulfilFinishData.getFulfilFinishRuleConfig();
		if (skuId == null ||
				afterDayInMinutes == null ||
				beforeDayInMinutes == null ||
				orderId == null ||
				StringUtil.isBlank(ownerPin) ||
				fulfilFinishRuleConfig == null
		) {
			logger.error("fulFilFinishAfterDelayMsgSendRule#executing -> 上下文fulfilFinishData数据错误，FulFilFinishAfterDelayMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		List<UserServiceInfoDTO> userServiceInfoDTOList;
		try {
			userServiceInfoDTOList = orderFulfilApiServiceRpc.queryServiceListByOrder(ownerPin, orderId);
		} catch (Exception e) {
			logger.error("fulFilFinishAfterDelayMsgSendRule#executing -> userServiceInfoDTOList rpc 调用异常！");
			return false;
		}
		if (CollectionUtils.isEmpty(userServiceInfoDTOList)) {
			logger.error("fulFilFinishAfterDelayMsgSendRule#executing -> 健管接口查询返回为空 ownerPin={}, orderId={}", ownerPin, orderId);
			return false;
		}
		UserServiceInfoDTO userServiceInfoDTO = null;
		for (UserServiceInfoDTO item : userServiceInfoDTOList) {
			if (item.getSkuNo().equals(skuId)) {
				userServiceInfoDTO = item;
				break;
			}
		}
		if (userServiceInfoDTO == null || userServiceInfoDTO.getRightInfo().size() < 1) {
			logger.error("fulFilFinishAfterDelayMsgSendRule#executing -> 健管接口查询未查询到该sku的服务包 或 服务细项为空 skuId={}, ownerPin={}, orderId={}", skuId, ownerPin, orderId);
			return false;
		}
		// 服务包status 1未过期（已生效）、2已过期、3已作废(已退款)、4待生效、5已用完
		if (userServiceInfoDTO.getStatus() == 2 || userServiceInfoDTO.getStatus() == 3 || userServiceInfoDTO.getStatus() == 5) {
			logger.warn("fulFilFinishAfterDelayMsgSendRule#executing -> 服务包状态={}错误, 不发送此消息, packageId={}, skuId={}, ownerPin={}, orderId={}", userServiceInfoDTO.getStatus(), userServiceInfoDTO.getPackageId(), skuId, ownerPin, orderId);
			return false;
		}
		// 1. 服务包有效时间是否大于设置的afterDayInMinutes
		// 2. 服务包履约后afterDayInMinutes是否和过期前beforeDayInMinutes是同一天
		if (!fulfilFinishRuleConfig.afterDayAllow(userServiceInfoDTO.getEffectiveDate(), userServiceInfoDTO.getExpiryDate())) {
			logger.warn("fulFilFinishAfterDelayMsgSendRule#executing -> afterDayAllow校验不通过, 不发送此消息, packageId={}, skuId={}, ownerPin={}, orderId={}", userServiceInfoDTO.getPackageId(), skuId, ownerPin, orderId);
			return false;
		}
		// 服务包内细项权益是否存在尚未履约的（尚未履约是否=有剩余次数）
		boolean itemsAllow = false;
		for (UserRightInfoDTO userRightInfoDTO : userServiceInfoDTO.getRightInfo()) {
			if (userRightInfoDTO.getRemainNum() > 0) {
				logger.debug("fulFilFinishAfterDelayMsgSendRule#executing -> itemsAllow校验通过, 存在未履约的权益细项, userRightInfoDTO={}", JsonUtil.toJSONString(userRightInfoDTO));
				itemsAllow = true;
				break;
			}
		}
		return itemsAllow;
	}

}