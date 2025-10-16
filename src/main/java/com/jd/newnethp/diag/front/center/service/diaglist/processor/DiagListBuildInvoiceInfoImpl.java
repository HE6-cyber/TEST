package com.jd.newnethp.diag.front.center.service.diaglist.processor;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.diag.front.center.service.patient.invoice.InvoiceService;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 问诊单列表数据加工-设置发票信息
 * @author chenweixu3
 * @date 2023/3/10 2:35 PM
 **/
@Slf4j
@Service("diagListBuildInvoiceInfo")
public class DiagListBuildInvoiceInfoImpl implements ListDataProcess {
    @Resource
    private InvoiceService invoiceService;

    @Override
    @JProfiler(jKey = "ListDataProcess.diagList.DiagListBuildInvoiceInfoImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void process(String queryBean, BeanConfig beanConfig, ListBaseContext context) throws Exception {
        log.debug("DiagListBuildInvoiceInfoImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
        if (MapUtils.isEmpty(queryDataMap) || CollectionUtils.isEmpty(processDataList)) {
            return;
        }

        String userPin = context.getUserPin();
        DiagOrderListParam requestParam = (DiagOrderListParam) context.getContextParam().get("requestParam");
        Integer queryChannel = Objects.nonNull(requestParam.getQueryChannel()) ? requestParam.getQueryChannel() : null;

        if (StringUtil.isBlank(userPin) || Objects.isNull(queryChannel)) {
            log.warn("DiagListBuildInvoiceInfoImpl#process -> 参数错误, context={}", JsonUtil.toJSONString(context));
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        List<Long> orderIds = new ArrayList<>();
        for (DiagOrderListItemResult item : processDataList) {
            // venderId!=8888或租户是JD1111(人民日报)
            if (!VenderIdEnum.JINGDONG.getId().equals(item.getVenderId()) || TenantTypeEnum.JD_RMRB.getCode().equals(item.getTenantType())) {
                continue;
            }
            // 排除0元单
            if (item.getOrderSum() == null || item.getOrderSum().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            // 排除非正常完成的订单
            if (!DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(item.getDiagStatus())) {
                continue;
            }
            // 排除旧订单
            if (!Boolean.TRUE.equals(item.getCheckInvoice())) {
                continue;
            }
            orderIds.add(item.getOrderId());
        }
        if (orderIds.size() > 0) {
            Map<Long, String> orderInvoiceUrl = invoiceService.findOrderInvoiceUrl(userPin, orderIds, queryChannel);
            if (orderInvoiceUrl != null && orderInvoiceUrl.size() > 0) {
                for (DiagOrderListItemResult item : processDataList) {
                    if (orderInvoiceUrl.containsKey(item.getOrderId())) {
                        item.setInvoiceUrl(orderInvoiceUrl.get(item.getOrderId()));
                        List<String> buttonList = item.getButtonList();
                        if (buttonList == null) {
                            buttonList = new ArrayList<>();
                        }
                        buttonList.add(DiagOrderListButtonEnum.VIEW_INVOICE.getCode());
                        item.setButtonList(buttonList);
                    }
                }
            }
        }
        log.debug("DiagListBuildInvoiceInfoImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
    }

}