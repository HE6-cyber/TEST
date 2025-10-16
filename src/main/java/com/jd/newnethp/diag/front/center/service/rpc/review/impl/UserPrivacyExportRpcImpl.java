package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserPrivacyDTO;
import com.jd.newnethp.diag.review.center.export.service.UserPrivacyExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Created with JD.com
 * Description:用户隐私配置
 *
 * @author: zhaohuimiao1
 * @date: 2021/10/12
 * @time: 11:14
 */
@Service
public class UserPrivacyExportRpcImpl implements UserPrivacyExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private UserPrivacyExport userPrivacyExport;
    @Resource
    private JimRedisService jimRedisService;

    @Override
    @JProfiler(jKey = "front.rpc.UserPrivacyExportRpcImpl.setUserPrivacy", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean setUserPrivacy(String userPin,Integer type) {
        try {
            UserPrivacyDTO userPrivacyDTO = new UserPrivacyDTO();
            userPrivacyDTO.setUserPin(userPin);
            userPrivacyDTO.setRelDataType(type);
            logger.info("UserPrivacyExportRpcImpl-->setUserPrivacy userPrivacyDTO={}", JsonUtil.toJSONString(userPrivacyDTO));
            Result<Boolean> result = userPrivacyExport.setUserPrivacy(userPrivacyDTO);
            logger.info("UserPrivacyExportRpcImpl-->setUserPrivacy result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("UserPrivacyExportRpcImpl-->setUserPrivacy exception", e);
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "front.rpc.UserPrivacyExportRpcImpl.getUserPrivacy", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean getUserPrivacy(String userPin) {
        try {
            if (StringUtils.isBlank(userPin)) {
                logger.info("UserPrivacyExportRpcImpl-->getUserPrivacy param userPin is null");
                return false;
            }
            UserPrivacyDTO userPrivacyDTO = new UserPrivacyDTO();
            userPrivacyDTO.setUserPin(userPin);
            logger.info("UserPrivacyExportRpcImpl-->getUserPrivacy userPrivacyDTO={}", JsonUtil.toJSONString(userPrivacyDTO));
            Result<Boolean> result = userPrivacyExport.getUserPrivacyState(userPrivacyDTO);
            logger.info("UUserPrivacyExportRpcImpl-->getUserPrivacy result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("UserPrivacyExportRpcImpl-->getUserLevel exception", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_USERPRIVACYEXPORT_GETUSERPRIVACYSTATE_ERROR, String.format("UserPrivacyExportRpcImpl getUserPrivacyState error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return false;
    }
}
