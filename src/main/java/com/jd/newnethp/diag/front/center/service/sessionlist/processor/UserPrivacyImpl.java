package com.jd.newnethp.diag.front.center.service.sessionlist.processor;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 已迁移至fass ID：UserPrivacyFassImpl
 * 会话列表-用户隐私设置
 * @author chenweixu3
 * @date 2023/4/25 4:05 PM
 **/
@Deprecated
@Slf4j
@Service("userPrivacy")
public class UserPrivacyImpl implements ListDataProcess {

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Override
    @JProfiler(jKey = "ListDataProcess.sessionList.UserPrivacyImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void process(String queryBean, BeanConfig beanConfig, ListBaseContext context) throws Exception {
        log.debug("UserPrivacyImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        String userPin = context.getUserPin();
        if (StringUtil.isBlank(userPin)) {
            log.warn("UserPrivacyImpl#process -> 参数错误, context={}", JsonUtil.toJSONString(context));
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
        log.debug("UserPrivacyImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
    }

}