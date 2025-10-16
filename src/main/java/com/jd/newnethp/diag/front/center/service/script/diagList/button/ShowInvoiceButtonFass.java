package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.patient.invoice.InvoiceService;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xuheng
 * @Classname ShowInvoiceButtonFass
 * @Description 问诊单列表-查看发票按钮
 * @Date 2025/9/16 10:00
 */
public class ShowInvoiceButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    @Resource
    private InvoiceService invoiceService;
    /**
     * 根据诊断订单列表项结果和查询数据，构建查看发票按钮。
     * @param binding 包含查询bean和上下文信息的绑定对象
     * @return 无返回值
     */
    @Override
    public Object run(Binding binding) {
        try {
            String queryBean = (String) binding.getVariable("queryBean");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
            List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
            if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
                return null;
            }
            String pin = "";
            Map<Long, String> orderInvoiceUrl = getInvoiceUrls(processDataList,pin);
            for (DiagOrderListItemResult diagOrderListItemResult : processDataList) {
                if (checkDiag(diagOrderListItemResult,queryDataMap.get(diagOrderListItemResult.getDiagId()+""))){
                    if (orderInvoiceUrl.containsKey(diagOrderListItemResult.getOrderId())) {
                        diagOrderListItemResult.setInvoiceUrl(orderInvoiceUrl.get(diagOrderListItemResult.getOrderId()));
                        DiagListButtonDTO button = new DiagListButtonDTO();
                        button.setSort(2);
                        button.setButtonName("查看发票");
                        button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                        button.setDesc("查看发票");
                        button.setJumpUrl(orderInvoiceUrl.get(diagOrderListItemResult.getOrderId()));
                        button.setCode(DiagOrderListButtonEnum.VIEW_INVOICE.getCode());
                        diagOrderListItemResult.getDiagListButton().add(button);
                        diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.VIEW_INVOICE.getCode());
                    }

                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 根据订单列表获取发票 URL。
     * @param processDataList 订单列表。
     * @param pin 用户 PIN 码。
     * @return 订单 ID 到发票 URL 的映射。
     */
    private Map<Long, String> getInvoiceUrls(List<DiagOrderListItemResult> processDataList, String pin) {
        List<Long> collect = processDataList.stream().map(v -> v.getOrderId()).collect(Collectors.toList());
        Map<Long, String> orderInvoiceUrl = invoiceService.findOrderInvoiceUrl(pin, collect, 1);

        return orderInvoiceUrl;
    }

    /**
     * 检查诊断订单列表项是否满足条件。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断订单列表DTO对象。
     * @return 如果满足条件则返回true，否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        // venderId!=8888或租户是JD1111(人民日报)
        if (!VenderIdEnum.JINGDONG.getId().equals(diagOrderListItemResult.getVenderId()) || TenantTypeEnum.JD_RMRB.getCode().equals(diagOrderListItemResult.getTenantType())) {
            return false;
        }
        // 排除0元单
        if (diagOrderListItemResult.getOrderSum() == null || diagOrderListItemResult.getOrderSum().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        // 排除非正常完成的订单
        if (!DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagOrderListItemResult.getDiagStatus())) {
            return false;
        }
        // 排除旧订单
        if (!Boolean.TRUE.equals(diagOrderListItemResult.getCheckInvoice())) {
            return false;
        }
        return true;
    }
}