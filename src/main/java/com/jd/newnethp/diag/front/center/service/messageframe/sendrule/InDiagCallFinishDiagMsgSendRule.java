package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.media.RecordExportRpc;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jd.newnethp.media.diag.export.media.enums.BusinessTypeEnum;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 问诊单接诊事件快速类消息自定义SendRule
 *
 * @author chenweixu3
 * @date 2021-04-21 15:15
 */
@Component("inDiagCallFinishDiagMsgSendRule")
public class InDiagCallFinishDiagMsgSendRule extends AbstractSendMsgRule {

	/**
	 * 打印日志
	 */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private DuccUtil duccUtil;


	@Autowired
	private RecordExportRpc recordExportRpc;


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
		List<MeetingCallRecordSumDTO> meetingCallRecordSumDTOS = recordExportRpc.queryRecordSumByBusIdAndType(diagInfo.getPlatformDiagId().toString(), BusinessTypeEnum.DIAG_COMMON.type);
		//诊中电话订单结束（和图文结束同步结束），电话仍未拨打或未接通成功
		if(CollectionUtils.isEmpty(meetingCallRecordSumDTOS)){
			return true;
		}
		List<MeetingCallRecordSumDTO> list = meetingCallRecordSumDTOS.stream().filter(item -> item.getCallType() != null && item.getCallType() == 12 && item.getScene() != null && item.getScene() == 19 && item.getTalkedTime() != null && item.getTalkedTime() > 0).collect(Collectors.toList());
		if(CollectionUtils.isEmpty(list)){
			return true;
		}
		return false;
	}

}