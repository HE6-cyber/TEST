package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import IceInternal.Ex;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 医生推荐90分钟未接诊延时短信自定义SendRule
 *
 * @author chenweixu3
 * @date 2021-09-06 10:15
 */
@Component("recommendDoctorDeLaySmsSendRule")
public class RecommendDoctorDeLaySmsSendRule extends AbstractSendMsgRule {

	/**
	 * 打印日志
	 */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private OrderServiceRpc orderServiceRpc;
	@Autowired
	private FirstOrderRightsRpc firstOrderRightsRpc;

	@Override
	protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		logger.debug("RecommendDoctorDeLaySmsSendRule#executing -> 进入");
		if (sendMessageData == null) {
			logger.warn("RecommendDoctorDeLaySmsSendRule#executing -> sendMessageData为空，RecommendDoctorDeLaySmsSendRule校验不通过，不发送此规则消息");
			return false;
		}
		try {
			// 判断问诊单是否为待接诊状态
			String diagIdStr = sendMessageData.getParam().get("diagId") + "";
			if (StringUtil.isNotBlank(diagIdStr)) {
				logger.debug("RecommendDoctorDeLaySmsSendRule#executing -> diagIdStr:{}", diagIdStr);
				Long diagId = Long.parseLong(diagIdStr);
				DiagQueryParam param = new DiagQueryParam();
				param.setDiagId(diagId);
				DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
				logger.debug("RecommendDoctorDeLaySmsSendRule#executing -> nethpDiagInfoByDiagId:{}", JsonUtil.toJSONString(nethpDiagInfoByDiagId));
				if (nethpDiagInfoByDiagId != null && DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(nethpDiagInfoByDiagId.getDiagnoseStatus())) {
					// 当为定向单时，判断医患之间是否存在诊后管理类订单
					if (StringUtils.isNotBlank(nethpDiagInfoByDiagId.getDoctorPin())) {
						logger.debug("RecommendDoctorDeLaySmsSendRule#executing -> doctorPin:{}", nethpDiagInfoByDiagId.getDoctorPin());
						Boolean aBoolean = true;
						try {
							WhetherHaveOrderRightsDTO whetherHaveOrderRightsDTO = new WhetherHaveOrderRightsDTO();
							whetherHaveOrderRightsDTO.setDiagType(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
							whetherHaveOrderRightsDTO.setUserPin(nethpDiagInfoByDiagId.getUserPin());
							whetherHaveOrderRightsDTO.setDoctorPin(nethpDiagInfoByDiagId.getDoctorPin());
							aBoolean = firstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(whetherHaveOrderRightsDTO);
							logger.debug("RecommendDoctorDeLaySmsSendRule#executing -> aBoolean:{}", aBoolean);
						} catch (Exception e) {
							logger.error("RecommendDoctorDeLaySmsSendRule#executing -> has error firstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock");
						}
						return aBoolean;
					} else {
						return true;
					}
				}
			} else {
				logger.error("RecommendDoctorDeLaySmsSendRule#executing -> sendMessageData get diagId is null, sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
			}
		} catch (Exception e) {
			logger.error("RecommendDoctorDeLaySmsSendRule#executing -> has error!", e);
		}
		return false;
	}

}