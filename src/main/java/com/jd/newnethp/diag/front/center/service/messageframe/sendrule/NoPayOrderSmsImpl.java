package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.alibaba.fastjson.JSONObject;
import com.jd.hub.export.param.ValidBindParam;
import com.jd.hub.export.service.WechatService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

/**
 * https://cf.jd.com/pages/viewpage.action?pageId=325538130
 * 未支付订单 短信校验规则
 * 22:00-7:00  不发送该消息
 * 是否绑定微信，绑定微信不发短信，未绑定微信发送短信
 *
 * @author ext.husheng
 * @date 2020-08-04 14:43
 */
@Service("noPayOrderSmsImpl")
public class NoPayOrderSmsImpl extends AbstractSendMsgRule {

	private final Logger logger = LoggerFactory.getLogger(getClass());

	/**
	 * 查询是否绑定接口开关
	 */
	private final static String IS_SEARCH_ISBIND = "is_search_isBind";

	@Autowired
	private WechatService wechatService;
    @Autowired
    private DuccUtil duccUtil;


	@Override
	public Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		if (messageDataMap == null) {
			logger.warn("NoPayOrderSmsImpl#executing -> 上下文不存在，NoPayOrderSmsImpl校验不通过，不发送此规则消息");
			return false;
		}
		DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
		logger.debug("NoPayOrderSmsImpl#executing -> 上下文获取 diagInfo={}", JsonUtil.toJSONString(diagInfo));
		if (null == diagInfo) {
			logger.error("NoPayOrderSmsImpl#executing -> 上下文中不存在问诊单信息，NoPayOrderSmsImpl校验不通过，不发送此规则消息");
			return false;
		}
		InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), InnerBusinessData.class);
		if (
			!DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(diagInfo.getDiagType()) &&
			!DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId().equals(diagInfo.getDiagType()) &&
			!DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType()) &&
			(
				innerBusinessData == null ||
				!Integer.valueOf(37).equals(innerBusinessData.getBusinessScene())
			)
		) {
            return false;
        }
		// 规则一: 订单未支付
		if (!PayStatusEnum.WAIT_PAY.getPayStatus().equals(diagInfo.getPayStatu())) {
			return false;
		}
		// 规则二: 22:00-07:00不发送信息
		Date now = new Date();
		if (DateUtil.isBetween22PmAnd7AmNow(now)) {
			return false;
		}
		// 规则三:是否绑定微信,绑定微信不发送短信
		// 规则三:1）获取userPin
		Map<String, Object> param = sendMessageData.getParam();
		String userPin = (String) param.get("userPin");
		if (StringUtils.isBlank(userPin)) {
			return false;
		}
		// 规则三:2）接口挂掉降级直接返还true
		Boolean isSearch = duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, IS_SEARCH_ISBIND, Boolean.TRUE);
        if (!isSearch) {
			return true;
        }
		try {
			ValidBindParam validBindParam = new ValidBindParam();
			validBindParam.setAppid(FrontConstant.DIAG_WECHAT_APP_ID);
			validBindParam.setUserPin(userPin);
			JsfResult<Boolean> jsfResult = wechatService.isBind(validBindParam);
			if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
				// false未绑定微信
				return !jsfResult.getData();
			}
			return true;
		} catch (Exception e) {
			logger.error("NoPayOrderSmsImpl#executing -> wechatService.isBind has error", e);
			return true;
		}
	}


}
