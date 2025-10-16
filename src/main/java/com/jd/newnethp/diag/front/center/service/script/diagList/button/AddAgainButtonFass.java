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
 * @Classname AddAgainButtonFass
 * @Description 问诊单列表-再次加入按钮
 * @Date 2025/9/22 16:40
 */
public class AddAgainButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 构建“再次加入”按钮并添加到诊断列表项中。
     * @param binding 绑定对象，包含查询bean和上下文信息。
     * @return 无返回值。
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
                    String jumpUrl = "https://m.healthjd.com/jdhHealthjd/surveyServiceDetail/followup?doctorId="+diagOrderListItemResult.getDoctorId()+"&templateId="+jsonObject.get("templateId")+"&skuId="+queryDataMap.get(diagOrderListItemResult.getDiagId() + "").getSkuId();

                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("再次加入");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("再次加入");
                    button.setJumpUrl(jumpUrl);
                    button.setCode(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
                    diagOrderListItemResult.getExtendInfo().put(DiagListJumpUrlEnum.ADD_AGAIN_URL.getCode(), jumpUrl);
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 检查诊断订单是否满足指定条件。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断订单列表的DTO对象。
     * @return 如果诊断订单满足指定条件，则返回true；否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagOrderListItemResult.getDiagType())){
            if (CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(queryDiagListDTO.getCancelStatus())
                    || CancelStatusEnum.CANCELED.getCancelStatus().equals(queryDiagListDTO.getCancelStatus())
            ) {
                return true;
            }else if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())){
                return true;
            }
        }
        return false;
    }
}