package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.service.UserOperateMarkExport;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;

/**
 * NPS延时短信发送规则
 *
 * @author chenweixu3
 * @date 2021-09-07 15:08
 */
@Component("NPSLastTenMinutesSendRule")
public class NPSLastTenMinutesSendRule extends AbstractSendMsgRule {

	private final Logger logger = LoggerFactory.getLogger(getClass());

	private static final long TWELVE_MINUTES_IN_MILLISECOND = 12 * 60 * 1000L;
	private static final long NINE_MINUTES_IN_MILLISECOND = 9 * 60 * 1000L;

	@Autowired
	private OrderServiceRpc orderServiceRpc;
	@Autowired
	private UserOperateMarkExport userOperateMarkExport;
	@Autowired
	private DongDongMessageExport dongDongMessageExport;

	@Override
	protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
			logger.error("NPSLastTenMinutesSendRule#executing -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
			return false;
		}
		DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
		if (diagInfoTransferDTO == null) {
			logger.error("NPSLastTenMinutesSendRule#executing -> 上下文中不存在问诊单信息，NPSLastTenMinutesSendRule校验不通过，不发送此规则短信");
			return false;
		}
		DiagQueryParam param = new DiagQueryParam();
		param.setDiagId(diagInfoTransferDTO.getPlatformDiagId());
		DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
		if (nethpDiagInfoByDiagId == null) {
			logger.error("NPSLastTenMinutesSendRule#executing -> 问诊单信息为空, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
			return false;
		}
		// 判断订单是否是问诊中
		if (!DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(nethpDiagInfoByDiagId.getDiagnoseStatus())) {
			logger.info("NPSLastTenMinutesSendRule#executing -> 问诊单已不是问诊中状态, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
			return false;
		}
		// 判断是否发生延诊
		Integer oldDiagLimitTimes = diagInfoTransferDTO.getDiagLimitTimes();
		Integer diagLimitTimes = nethpDiagInfoByDiagId.getDiagLimitTimes();
		if (!oldDiagLimitTimes.equals(diagLimitTimes)) {
			logger.info("NPSLastTenMinutesSendRule#executing -> 问诊单产生延诊, 取消本次消息发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
			return false;
		}
		// 判断当前发送时间是否大于问诊结束前12分钟
		long diagEndTime = nethpDiagInfoByDiagId.getDiagnoseStartTime().getTime() + diagLimitTimes * 60 * 1000;
		if (diagEndTime - System.currentTimeMillis() > TWELVE_MINUTES_IN_MILLISECOND) {
			logger.info("NPSLastTenMinutesSendRule#executing -> 问诊单结束时间-当前时间>12分钟, 取消本次消息发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
			return false;
		}
		// 判断当前发送时间是否小于问诊结束前9分钟
		if (diagEndTime - System.currentTimeMillis() < NINE_MINUTES_IN_MILLISECOND) {
			logger.info("NPSLastTenMinutesSendRule#executing -> 问诊单结束时间-当前时间<9分钟, 取消本次消息发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
			return false;
		}
		// 判断当前问诊单今天是否已经发送过该消息
		if (isRead(diagInfoTransferDTO.getPlatformDiagId())) {
			logger.info("NPSLastTenMinutesSendRule#executing -> 该问诊单今日已发送过, 取消本次消息发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
			return false;
		}
		// 判断用户是否离线
		if (whetherOnline(diagInfoTransferDTO.getUserPin())) {
			logger.info("NPSLastTenMinutesSendRule#executing -> 用户在线, 取消本次消息发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
			return false;
		}
		// 标记今日已发送
		markRead(diagInfoTransferDTO.getPlatformDiagId());
		return true;
	}

	public boolean whetherOnline(String userPin) {
		CallerInfo callerInfo = UmpUtil.getInstance().start("sendrule.NPSLastTenMinutesSendRule.whetherOnline");
		boolean result = false;
		logger.info("NPSLastTenMinutesSendRule#whetherOnline -> userPin:{}", userPin);
		try {
			Result<Boolean> jsfResult = dongDongMessageExport.whetherOnline(RxClientUtil.getRxClientDTO(null), userPin, "PATIENT");
			logger.info("NPSLastTenMinutesSendRule#whetherOnline -> jsfResult:{}", JsonUtil.toJSONString(jsfResult));
			if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
				result = jsfResult.getData();
			}
		} catch (Exception e) {
			UmpUtil.getInstance().error(callerInfo);
			logger.error("NPSLastTenMinutesSendRule#whetherOnline -> has error", e);
		} finally {
			UmpUtil.getInstance().end(callerInfo);
		}
		return result;
	}

	public boolean isRead(Long diagId) {
		CallerInfo callerInfo = UmpUtil.getInstance().start("sendrule.NPSLastTenMinutesSendRule.isRead");
		boolean result = false;
		try {
			UserOperateMarkDTO query = new UserOperateMarkDTO();
			query.setPin(diagId + "");
			query.setAppEnum(2);
			query.setOperateType(7L);
			query.setSpare(0L);
			logger.info("NPSLastTenMinutesSendRule#isRead -> param:{}", JsonUtil.toJSONString(query));
			Result<Boolean> jsfResult = userOperateMarkExport.isRead(query);
			logger.info("NPSLastTenMinutesSendRule#isRead -> jsfResult:{}", JsonUtil.toJSONString(jsfResult));
			if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
				result = jsfResult.getData();
			}
		} catch (Exception e) {
			UmpUtil.getInstance().error(callerInfo);
			logger.error("NPSLastTenMinutesSendRule#isRead -> has error", e);
		} finally {
			UmpUtil.getInstance().end(callerInfo);
		}
		return result;
	}

	public boolean markRead(Long diagId) {
		CallerInfo callerInfo = UmpUtil.getInstance().start("sendrule.NPSLastTenMinutesSendRule.markRead");
		boolean result = false;
		try {
			UserOperateMarkDTO mark = new UserOperateMarkDTO();
			mark.setPin(diagId + "");
			mark.setAppEnum(2);
			mark.setOperateType(7L);
			mark.setSpare(0L);
			long timeOut = 86400000 - DateUtils.getFragmentInMilliseconds(Calendar.getInstance(), Calendar.DATE);
			mark.setTimeout(timeOut / 1000);
			logger.info("NPSLastTenMinutesSendRule#markRead -> param:{}", JsonUtil.toJSONString(mark));
			Result<Boolean> jsfResult = userOperateMarkExport.markRead(mark);
			logger.info("NPSLastTenMinutesSendRule#markRead -> jsfResult:{}", JsonUtil.toJSONString(jsfResult));
			if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
				result = jsfResult.getData();
			}
		} catch (Exception e) {
			UmpUtil.getInstance().error(callerInfo);
			logger.error("NPSLastTenMinutesSendRule#markRead -> has error", e);
		} finally {
			UmpUtil.getInstance().end(callerInfo);
		}
		return result;
	}

}