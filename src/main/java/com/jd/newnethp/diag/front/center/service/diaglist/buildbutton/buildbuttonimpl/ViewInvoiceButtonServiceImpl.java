package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.diag.front.center.service.patient.invoice.InvoiceService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * 问诊单列表 查看发票
 * author zhangshaodi
 *
 * @date 2023/7/23 13:44
 */
@Slf4j
@Service("viewInvoiceButtonService")
public class ViewInvoiceButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private InvoiceService invoiceService;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"viewInvoice", true);
            if(!buttonSwitch){
                log.info("ViewInvoiceButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }

            DiagOrderListParam requestParam = buildButtonParam.getRequestParam();
            DiagOrderListItemResult item = buildButtonParam.getDiagOrderListItemResult();

            Map<Long, String> orderInvoiceUrl = findOrderInvoiceUrl(item, requestParam);
            log.info("ViewInvoiceButtonServiceImpl diagId={},orderInvoiceUrl={}",item.getDiagId(),JsonUtil.toJSONString(orderInvoiceUrl));
            if(MapUtils.isNotEmpty(orderInvoiceUrl) && StringUtil.isNotBlank(orderInvoiceUrl.get(item.getOrderId()))){
                ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
                DiagListButtonDTO viewInvoicButton = new DiagListButtonDTO();
                viewInvoicButton.setSort(buttonBaseConfig.getSort());
                viewInvoicButton.setButtonName(buttonBaseConfig.getDesc());
                viewInvoicButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                viewInvoicButton.setDesc(buttonBaseConfig.getDesc());
                viewInvoicButton.setCode(buttonBaseConfig.getCode());
                viewInvoicButton.setJumpUrl(orderInvoiceUrl.get(item.getOrderId()));
                item.getDiagListButton().add(viewInvoicButton);
            }
        }catch (Exception e){
            log.error("ViewInvoiceButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.VIEW_INVOICE_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("ViewInvoiceButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 批量查询问诊单对应的发票信息
     * @param item
     * @param requestParam
     * @return
     */
    Map<Long,String> findOrderInvoiceUrl(DiagOrderListItemResult item,DiagOrderListParam requestParam){

        Map<Long, String> orderInvoiceUrl = new HashMap<>();

        Integer queryChannel = Objects.nonNull(requestParam.getQueryChannel()) ? requestParam.getQueryChannel() : null;
        String userPin = requestParam.getUserPin();
        if (StringUtil.isBlank(userPin) || Objects.isNull(queryChannel)) {
            return orderInvoiceUrl;
        }

        List<Long> orderIds = new ArrayList<>();
        // venderId!=8888或租户是JD1111(人民日报)
        if (!VenderIdEnum.JINGDONG.getId().equals(item.getVenderId()) || TenantTypeEnum.JD_RMRB.getCode().equals(item.getTenantType())) {
            return orderInvoiceUrl;
        }
        // 排除0元单
        if (item.getOrderSum() == null || item.getOrderSum().compareTo(BigDecimal.ZERO) <= 0) {
            return orderInvoiceUrl;
        }
        // 排除非正常完成的订单
        if (!com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(item.getDiagStatus())) {
            return orderInvoiceUrl;
        }
        // 排除旧订单
        if (!Boolean.TRUE.equals(item.getCheckInvoice())) {
            return orderInvoiceUrl;
        }

        orderIds.add(item.getOrderId());
        if (orderIds.size() > 0) {
            orderInvoiceUrl = invoiceService.findOrderInvoiceUrl(userPin, orderIds, queryChannel);
        }
        return orderInvoiceUrl;
    }

}
