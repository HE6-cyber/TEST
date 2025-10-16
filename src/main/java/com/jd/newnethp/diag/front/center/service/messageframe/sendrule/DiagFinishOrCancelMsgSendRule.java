package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;


import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * 问诊单取消/结束事件发送咚咚消息SendRule
 *
 * @author wangtaijinag
 * @date 2025-07-08 15:15
 */
@Component("diagFinishOrCancelMsgSendRule")
public class DiagFinishOrCancelMsgSendRule extends AbstractSendMsgRule {

	/**
	 * 打印日志
	 */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	/**
	 * imMessageExportRpc
	 */
	@Resource
	private ImMessageExportRpc imMessageExportRpc;

	@Override
	protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		if (messageDataMap == null) {
			logger.warn("DiagFinishOrCancelMsgSendRule#executing -> 订单信息为空，DiagFinishOrCancelMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
		logger.debug("DiagFinishOrCancelMsgSendRule#executing -> 上下文获取 diagInfo={}", JsonUtil.toJSONString(diagInfo));
		if (null == diagInfo) {
			logger.error("DiagFinishOrCancelMsgSendRule#executing -> 上下文中不存在问诊单信息，DiagFinishOrCancelMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		// 如果根据sid查询到的最新单不是当前单，则不发送结束/取消的咚咚消息
		Long currentDiagId = diagInfo.getPlatformDiagId();
		String baseSid = StringUtil.isBlank(diagInfo.getGid()) ? diagInfo.getSid() : diagInfo.getGid();

		if (!isNewestDiag(currentDiagId,baseSid)){
			logger.info("DiagFinishOrCancelMsgSendRule#executing -> 根据sid查询到的最新单不是当前单, 取消本次消息发送, currentDiagId={}", currentDiagId);
			return false;
		}
		return true;
	}

	private boolean isNewestDiag(Long currentDiagId,String baseSid) {
		PatientRelationBaseDTO patientRelationBaseDTO = imMessageExportRpc.getPatientRelationBysid(baseSid);
		if(patientRelationBaseDTO == null || Objects.equals(currentDiagId,patientRelationBaseDTO.getDiagId())){
			return true;
		}
		logger.info("DiagFinishOrCancelMsgSendRule#isNewestDiag -> 根据sid查询到的最新单不是当前单, currentDiagId={},newestDiagId={}", currentDiagId,patientRelationBaseDTO.getDiagId());
		return false;

	}

}