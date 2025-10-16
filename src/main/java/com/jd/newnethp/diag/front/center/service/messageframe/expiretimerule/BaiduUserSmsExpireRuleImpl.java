package com.jd.newnethp.diag.front.center.service.messageframe.expiretimerule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jdh.nethp.message.frame.MessageExpireRuleService;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 百度运营短信防重时间
 *
 * @author ext.husheng
 * @date 2020-08-11 09:34
 */
@Service("baiduUserSmsExpireRuleImpl")
public class BaiduUserSmsExpireRuleImpl implements MessageExpireRuleService {

	/**
	 * 打印日志
	 */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public Integer executeRule(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
		// 一年后
		Integer date = 365 * 24 * 60 * 60;
		logger.info("BaiduUserSmsExpireRuleImpl->date={}", JsonUtil.toJSONString(date));
		return date;
	}

}