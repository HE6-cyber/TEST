package com.jd.newnethp.diag.front.center.script.sessionList

import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionInfoDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.CallerInfo
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import javax.annotation.Resource

/**
 * 会话列表-用户隐私设置
 * @author chenweixu3
 * @date 2023/4/25 4:05 PM
 **/
class SessionListUserPrivacyFassImpl extends SingletonScript {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Override
    Object run(Binding binding) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("ListDataProcess.sessionList.SessionListUserPrivacyFassImpl");
        try {
            String queryBean = (String) binding.getVariable("queryBean");
            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            log.debug("SessionListUserPrivacyFassImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
            String userPin = context.getUserPin();
            if (StringUtil.isBlank(userPin)) {
                log.warn("SessionListUserPrivacyFassImpl#process -> 参数错误, context={}", JsonUtil.toJSONString(context));
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            List<SessionInfoDTO> processDataList = (List<SessionInfoDTO>) context.getProcessResultData().get(queryBean);
            if (CollectionUtil.isEmpty(processDataList)) {
                return;
            }
            Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
            if (!res) {
                processDataList.forEach(item -> {
                    item.setPatientName(MaskUtil.maskPrivacyName(item.getPatientName()));
                });
            }
            log.debug("SessionListUserPrivacyFassImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            throw t;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }
    
}