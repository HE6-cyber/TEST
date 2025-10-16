package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 问诊单接诊事件快速类消息自定义SendRule
 *
 * @author chenweixu3
 * @date 2021-04-21 15:15
 */
@Component("diagReplyFastDiagMsgSendRule")
public class DiagReplyFastDiagMsgSendRule extends AbstractSendMsgRule {

	/**
	 * 打印日志
	 */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private DuccUtil duccUtil;


	@Override
	protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		if (messageDataMap == null) {
			logger.warn("DiagReplyFastDiagMsgSendRule#executing -> 订单信息为空，DiagReplyFastDiagMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
		logger.debug("DiagReplyFastDiagMsgSendRule#executing -> 上下文获取 diagInfo={}", JsonUtil.toJSONString(diagInfo));
		if (null == diagInfo) {
			logger.error("DiagReplyFastDiagMsgSendRule#executing -> 上下文中不存在问诊单信息，DiagReplyFastDiagMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		// 商品推荐三期项目和12月健康月活动走配置化
		Integer businessScene = diagInfo.getInnerBusinessDataObj().getBusinessScene();
		Boolean businessSceneDucc;
		if (businessScene == null) {
			businessSceneDucc = false;
		} else {
			businessSceneDucc = duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.DIAGREPLYFASTDIAGMSGSENDRULE_BUSINESSSCENEDUCC, businessScene.toString());
		}
		return !businessSceneDucc;
	}

}