package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemResultDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemResultParam;
import com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


/**
 * 问诊单接诊事件发送欢迎语SendRule
 *
 * @author anyongcong
 * @date 2023-07-21 15:15
 */
@Component("diagReplyWelcomeMsgSendRule")
public class DiagReplyWelcomeMsgSendRule extends AbstractSendMsgRule {

	/**
	 * 打印日志
	 */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private DuccUtil duccUtil;

	@Autowired
	private SurveyItemQueryClient surveyItemQueryClient;


	@Override
	protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		if (messageDataMap == null) {
			logger.warn("DiagReplyWelcomeMsgSendRule#executing -> 订单信息为空，DiagReplyWelcomeMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
		logger.debug("DiagReplyWelcomeMsgSendRule#executing -> 上下文获取 diagInfo={}", JsonUtil.toJSONString(diagInfo));
		if (null == diagInfo) {
			logger.error("DiagReplyWelcomeMsgSendRule#executing -> 上下文中不存在问诊单信息，DiagReplyWelcomeMsgSendRule校验不通过，不发送此规则消息");
			return false;
		}
		// 如果量表都已经答完，则不发送欢迎语
		if (isAnswerAllSurvey(diagInfo)){
			logger.info("DiagReplyWelcomeMsgSendRule#executing -> 量表都已经答完, 取消本次消息发送, diagId={}", diagInfo.getPlatformDiagId());
			return false;
		}
		return true;
	}

	private boolean isAnswerAllSurvey(DiagInfoTransferDTO diagInfo) {
		String businessData = diagInfo.getBusinessData();
		JSONObject businessDataJson = JSONObject.parseObject(businessData);
		if (!businessDataJson.containsKey("surveyItemIdList")) {
			return false;
		}
		List<Long> surveyItemIdList = JSONObject.parseArray(businessDataJson.getString("surveyItemIdList"), Long.class);
		SurveyTaskItemResultParam surveyTaskItemResultParam = new SurveyTaskItemResultParam();
		surveyTaskItemResultParam.setItemIds(surveyItemIdList);
		List<SurveyTaskItemResultDTO> itemResultDTOList = getItemResult(surveyTaskItemResultParam);
		if (CollectionUtil.isEmpty(itemResultDTOList)){
			logger.info("DiagReplyWelcomeMsgSendRule#getItemResult -> 获取随访信息失败，默认未答题");
			return false;
		}
		boolean isAnswerAllSurvey = true;
		for (SurveyTaskItemResultDTO surveyTaskItemResultDTO : itemResultDTOList) {
			if (surveyTaskItemResultDTO==null || !Integer.valueOf(3).equals(surveyTaskItemResultDTO.getTaskItemStatus())){
				logger.info("DiagReplyWelcomeMsgSendRule#getItemResult -> 获取随访itemIdList={}存在未答题", JsonUtil.toJSONString(itemResultDTOList));
				isAnswerAllSurvey = false;
				break;
			}
		}
        return isAnswerAllSurvey;
	}

	private List<SurveyTaskItemResultDTO> getItemResult(SurveyTaskItemResultParam surveyTaskItemResultParam) {
		CallerInfo callerInfo = UmpUtil.getInstance().start("sendrule.DiagReplyWelcomeMsgSendRule.getItemResult");
		List<SurveyTaskItemResultDTO> result = null;
		logger.info("DiagReplyWelcomeMsgSendRule#getItemResult -> surveyTaskItemResultParam:{}", JsonUtil.toJSONString(surveyTaskItemResultParam));
		try {
			JsfResult<List<SurveyTaskItemResultDTO>> jsfResult = surveyItemQueryClient.getItemResult(surveyTaskItemResultParam, RxClientUtil.getNhpClientInfo());
			logger.info("DiagReplyWelcomeMsgSendRule#getItemResult -> jsfResult:{}", JsonUtil.toJSONString(jsfResult));
			if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
				result = jsfResult.getData();
			}
		} catch (Exception e) {
			UmpUtil.getInstance().error(callerInfo);
			logger.error("DiagReplyWelcomeMsgSendRule#getItemResult -> has error", e);
		} finally {
			UmpUtil.getInstance().end(callerInfo);
		}
		return result;
	}
}