package com.jd.newnethp.diag.front.center.service.diaglist.processor;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 问诊单列表数据加工-设置患者隐私
 * @author chenweixu3
 * @date 2023/3/10 2:33 PM
 **/
@Slf4j
@Service("diagListSensitiveFiltration")
public class DiagListSensitiveFiltrationImpl implements ListDataProcess {

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Override
    @JProfiler(jKey = "ListDataProcess.diagList.DiagListSensitiveFiltrationImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void process(String queryBean, BeanConfig beanConfig, ListBaseContext context) throws Exception {
        log.debug("DiagListSensitiveFiltrationImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
        if (MapUtils.isEmpty(queryDataMap) || CollectionUtils.isEmpty(processDataList)) {
            return;
        }

        String userPin = context.getUserPin();

        if (StringUtil.isBlank(userPin)) {
            log.warn("DiagListSensitiveFiltrationImpl#process -> 参数错误, context={}", JsonUtil.toJSONString(context));
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
        log.info("DiagListSensitiveFiltrationImpl#process -> getUserPrivacy userPin={}, res={}", userPin, res);
        if (!res) {
            processDataList.forEach(item -> {
                item.setPatientName(MaskUtil.maskPrivacyName(item.getPatientName()));
            });
        }
        log.debug("DiagListSensitiveFiltrationImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
    }

}