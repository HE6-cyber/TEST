package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.side.front.export.gdiag.dto.ConsultationInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.NethpGdiagInfoRPC;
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
 * @Classname ShowConsultationFass
 * @Description 问诊单列表-查看会诊报告按钮
 * @Date 2025/9/16 13:46
 */
public class ShowConsultationFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    @Autowired
    private NethpGdiagInfoRPC nethpGdiagInfoRPC;
    /**
     * 该方法用于根据诊断信息生成诊断列表按钮，主要用于在诊断列表中添加查看报告按钮。
     * @param binding 绑定对象，包含了查询bean和上下文信息
     * @return 该方法无返回值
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
                    JSONObject jsonObject = JsonUtil.parseObject(queryDataMap.get(diagOrderListItemResult.getDiagId()+"").getBusinessData());
                    Long gdiagId = jsonObject.getLong("gdiagId");
                    ConsultationInfoDTO consultationDetail = null;
                    try {
                        consultationDetail = nethpGdiagInfoRPC.getConsultationDetail(queryDataMap.get(diagOrderListItemResult.getDiagId()+"").getDoctorPin(), gdiagId);
                    } catch (Exception e) {
                        // 异常时不影响主流业务
                        logger.error(simpleName+"#buildButtonList#nethpGdiagInfoRPC.getConsultationDetail -> has error", e);
                    }
                    if (consultationDetail != null && consultationDetail.getConclusionDiagnosis() != null) {
                        DiagListButtonDTO button = new DiagListButtonDTO();
                        button.setSort(2);
                        button.setButtonName("查看报告");
                        button.setType(DiagListButtonTypeEnum.JUMP_URL_FRONT_LOGIC.getType());
                        button.setDesc("查看报告");
                        button.setCode(DiagOrderListButtonEnum.SHOW_CONSULTATION.getCode());
                        diagOrderListItemResult.getDiagListButton().add(button);
                        diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.SHOW_CONSULTATION.getCode());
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
     * 判断是否满足特定诊断类型和状态的条件。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断列表DTO对象。
     * @return 如果诊断状态为DIAG_FINISH_ALL且诊断类型为IMAGE_TEXT_EXPERT_CONSULTATION，返回true；否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(queryDiagListDTO.getDiagnoseStatus())
                && DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagOrderListItemResult.getDiagType())) {
            return true;
        }
        return false;
    }
}
