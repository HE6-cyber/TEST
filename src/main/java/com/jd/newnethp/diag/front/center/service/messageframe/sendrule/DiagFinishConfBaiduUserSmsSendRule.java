package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.DiagOrderListExport;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * https://cf.jd.com/pages/viewpage.action?pageId=325530658
 * 百度用户运营短信规则
 *
 * @author ext.husheng
 * @date 2020-08-10 17:11
 */
@Component("baiduUserSmsImpl")
public class DiagFinishConfBaiduUserSmsSendRule extends AbstractSendMsgRule {

	/**
	 * 打印日志
	 */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	/**
	 * 百度发送短信开关 ducc映射
	 */
	private final static String BAIDU_SMS_SWITCH = "baidu_sms_switch";

	@Autowired
	private DuccUtil duccUtil;
	@Autowired
	private DiagOrderListExport diagOrderListExport;


	@Override
	protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		if (messageDataMap == null) {
			logger.warn("DiagFinishConfBaiduUserSmsSendRule#executing -> 订单信息为空，DiagFinishConfBaiduUserSmsSendRule校验不通过，不发送此规则短信");
			return false;
		}
		DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
		logger.debug("DiagFinishConfBaiduUserSmsSendRule#executing -> 上下文获取 diagInfoTransferDTO={}", JsonUtil.toJSONString(diagInfoTransferDTO));
		if (null == diagInfoTransferDTO) {
			logger.error("DiagFinishConfBaiduUserSmsSendRule#executing -> 上下文中不存在问诊单信息，DiagFinishConfBaiduUserSmsSendRule校验不通过，不发送此规则短信");
			return false;
		}
		// 订单渠道不是百度的，不匹配该规则 百度单9-10
		Integer channel = diagInfoTransferDTO.getChannel();
		if (channel == null) {
			logger.warn("DiagFinishConfBaiduUserSmsSendRule#executing -> 渠道信息为空，DiagFinishConfBaiduUserSmsSendRule校验不通过，不发送此规则短信");
			return false;
		}
		logger.info("DiagFinishConfBaiduUserSmsSendRule#executing -> channel={}", JsonUtil.toJSONString(channel));
		// 有京东pin的百度用户下单--9  无京东pin的百度用户下单--10
		if (channel != 9 && channel != 10) {
			logger.warn("DiagFinishConfBaiduUserSmsSendRule#executing -> 非百度问诊单，DiagFinishConfBaiduUserSmsSendRule校验不通过，不发送此规则短信 channel={}", JsonUtil.toJSONString(channel));
			return false;
		}
		// 规则一：开关获取，如果开关为false，则表示不发送消息，true表示发送消息
		Boolean booleanConfig = duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, BAIDU_SMS_SWITCH, false);
		logger.debug("DiagFinishConfBaiduUserSmsSendRule#executing -> booleanConfig={}", JsonUtil.toJSONString(booleanConfig));
		if (booleanConfig != null && !booleanConfig) {
			logger.info("DiagFinishConfBaiduUserSmsSendRule#executing -> DiagFinishConfBaiduUserSmsSendRule开关校验未通过");
			return false;
		}
		// 规则二:有京东pin 有互医站内单不发送消息；
		Map<String, Object> param = sendMessageData.getParam();
		String userPin = param.get("userPin") + "";
		logger.debug("DiagFinishConfBaiduUserSmsSendRule#executing -> userPin={}", userPin);
		String userPhone = diagInfoTransferDTO.getUserPhone();
		logger.debug("DiagFinishConfBaiduUserSmsSendRule#executing -> userPhone={}", userPhone);
		if (StringUtils.isBlank(userPin) || StringUtils.isBlank(userPhone)) {
			logger.info("DiagFinishConfBaiduUserSmsSendRule#executing -> DiagFinishConfBaiduUserSmsSendRule校验不通过，pin或手机为空");
			return false;
		}
		// rpc调用,判断是否该pin下有问诊单
        // 传null查所有
		Result<List<DiagInfoDTO>> result = diagOrderListExport.getDiagInfoByUserPinAndDiagType(userPin, null);
		logger.debug("DiagFinishConfBaiduUserSmsSendRule#executing -> diagOrderListExport.getDiagInfoByUserPinAndDiagType result={}", JsonUtil.toJSONString(result));
		if (result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())) {
			logger.warn("DiagFinishConfBaiduUserSmsSendRule#executing -> DiagFinishConfBaiduUserSmsSendRule校验不通过，RPC调用异常");
			return false;
		}
		if (!CollectionUtil.isEmpty(result.getData())) {
			List<DiagInfoDTO> diagInfoDTOList = result.getData();
			diagInfoDTOList.removeIf(diagInfoDTO -> DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(diagInfoDTO.getDiagType()) || DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG.getId().equals(diagInfoDTO.getDiagType()) || diagInfoDTO.getChannel() == 9 || diagInfoDTO.getChannel() == 10);
			logger.debug("DiagFinishConfBaiduUserSmsSendRule#executing -> diagInfoDTOList={}", JsonUtil.toJSONString(diagInfoDTOList));
			if (!CollectionUtil.isEmpty(diagInfoDTOList)) {
				logger.warn("DiagFinishConfBaiduUserSmsSendRule#executing -> 有京东问诊单，不发送营销短信");
				return false;
			}
		}
		return true;
	}

	/**
	 * 以百度用户授权的电话号码为依据，把有京东PIN但没有互医站内问诊单（不包括诊后报到单和复诊续方单）的用户识别出来，并给他们发送带极速问诊链接的营销短信。
	 *
	 * 需求细节：
	 *
	 * a)        发送短信的时间，为在百度问诊结束的第7天；  --延迟队列
	 *
	 * b)        希望在发送短信前进行此校验；
	 *
	 * c)        进行排重校验，每位用户仅自动发一次；  //MsgId  一年有效期
	 *
	 * d)        有开关可控。比如若新用户免费的大促活动停止，则可以有开关停发短信。
	 *
	 */

}