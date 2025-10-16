package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderStatusEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.rpc.mancenter.SensitiveDiagInfoExportRpc;
import com.jd.newnethp.diag.man.center.export.dto.SensitiveEvaLuaDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * @author xuheng
 * @Classname SetVisiableButtonFass
 * @Description 问诊单列表-设置是否可见按钮
 * @Date 2025/9/16 16:51
 */
public class SetVisiableButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 通过RPC调用获取敏感诊断信息并用于设置问诊单列表中是否可见的按钮。
     */
    @Autowired
    private SensitiveDiagInfoExportRpc sensitiveDiagInfoExportRpc;
    /**
     * 根据诊断信息生成相应的按钮列表
     * @param binding 绑定对象，包含查询Bean和上下文信息
     * @return null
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
                    SensitiveEvaLuaDTO sensitiveEvaLuaDTO = null;
                    try {
                        sensitiveEvaLuaDTO = sensitiveDiagInfoExportRpc.queryDiagDetailByDiagId(diagOrderListItemResult.getDiagId());
                    } catch (Exception e) {
                        // 异常时不影响主流业务
                        logger.error(simpleName+"#buildButtonList#sensitiveDiagInfoExportRpc.queryDiagDetailByDiagId -> has error", e);
                    }
                    if (sensitiveEvaLuaDTO != null && sensitiveEvaLuaDTO.getVisiable()) {
                        DiagListButtonDTO button = new DiagListButtonDTO();
                        button.setSort(2);
                        button.setButtonName("设置不可见");
                        button.setType(DiagListButtonTypeEnum.FRONT_LOGIC.getType());
                        button.setDesc("设置不可见");
                        button.setCode(DiagOrderListButtonEnum.DISVISIABLE.getCode());
                        diagOrderListItemResult.getDiagListButton().add(button);
                        diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.DISVISIABLE.getCode());
                    } else if (sensitiveEvaLuaDTO != null && !sensitiveEvaLuaDTO.getVisiable()) {
                        DiagListButtonDTO button = new DiagListButtonDTO();
                        button.setSort(2);
                        button.setButtonName("设置可见");
                        button.setType(DiagListButtonTypeEnum.FRONT_LOGIC.getType());
                        button.setDesc("设置可见");
                        button.setCode(DiagOrderListButtonEnum.VISIABLE.getCode());
                        diagOrderListItemResult.getDiagListButton().add(button);
                        diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.VISIABLE.getCode());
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
     * 判断诊断订单是否已经完成。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断订单列表DTO对象。
     * @return 如果订单状态为"完成诊断"，则返回true；否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())) {
            return true;
        }
        return false;
    }
}