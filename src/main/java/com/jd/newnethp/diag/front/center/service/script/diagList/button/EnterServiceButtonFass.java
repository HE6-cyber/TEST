package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;

import java.util.List;
import java.util.Map;

/**
 * @author xuheng
 * @Classname EnterServiceButtonFass
 * @Description 问诊单列表-进入服务按钮
 * @Date 2025/9/22 16:13
 */
public class EnterServiceButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 根据诊断信息和查询结果生成“进入服务”按钮。
     * @param binding 绑定对象，包含查询bean和上下文信息。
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
            for (DiagOrderListItemResult diagOrderListItemResult : processDataList) {
                if (checkDiag(diagOrderListItemResult,queryDataMap.get(diagOrderListItemResult.getDiagId()+""))){
                    JSONObject jsonObject = JsonUtil.parseObject(queryDataMap.get(diagOrderListItemResult.getDiagId() + "").getBusinessData());
                    String jumpUrl = "https://m.healthjd.com/s/followup/taskDetail?diagId="+diagOrderListItemResult.getDiagId()+"&taskGroupId="+jsonObject.get("taskGroupId");

                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("进入服务");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("进入服务");
                    button.setJumpUrl(jumpUrl);
                    button.setCode(DiagOrderListButtonEnum.ENTER_SERVICE.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.ENTER_SERVICE.getCode());
                    diagOrderListItemResult.getExtendInfo().put(DiagListJumpUrlEnum.ENTER_SERVICE_URL.getCode(), jumpUrl);
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 检查诊断订单是否符合特定条件
     * @param diagOrderListItemResult 诊断订单列表项结果
     * @param queryDiagListDTO 查询诊断列表DTO
     * @return 如果诊断订单符合条件则返回true，否则返回false
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(queryDiagListDTO.getCancelStatus())
                || CancelStatusEnum.CANCELED.getCancelStatus().equals(queryDiagListDTO.getCancelStatus())){
        }else if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagOrderListItemResult.getDiagType())){
            if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())
                    || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(diagOrderListItemResult.getOrderStatus())
                    || DiagOrderStatusEnum.IN_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())
            ) {
                return true;
            }
        }
        return false;
    }
}
