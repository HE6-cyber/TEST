package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @author xuheng
 * @Classname ReAskButtonFass
 * @Description 问诊单列表-重新提问按钮
 * @Date 2025/9/16 09:37
 */
public class ReAskButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 该方法用于根据诊断订单列表项结果和查询数据构建“重新提问”按钮，并将按钮信息添加到诊断订单列表项结果中。
     * @param binding 绑定对象，包含了执行上下文中的变量
     * @return 该方法不返回任何值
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
                    String extendKey = "askAgainUrl";
                    String jumpUrl = "https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1";
                    if (com.jd.newnethp.trade.center.export.core.enums.OrderSourceEnum.FINANCIAL_MEMBER.getId().equals(diagOrderListItemResult.getSource())) {
                        jumpUrl = "https://myhealth.jd.com/jkgl/list";
                    }else if (Objects.nonNull(diagOrderListItemResult.getDiagType()) && Objects.equals(diagOrderListItemResult.getDiagType(),40025)) {
                        jumpUrl = "https://laputa.healthjd.com/netph/questionAndanswer/index";
                    }

                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("重新提问");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("重新提问");
                    button.setJumpUrl(jumpUrl);
                    button.setCode(DiagOrderListButtonEnum.RE_ASK.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.RE_ASK.getCode());
                    if (StringUtil.isNotBlank(extendKey)){
                        diagOrderListItemResult.getExtendInfo().put(extendKey, jumpUrl);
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
     * 检查诊断订单是否满足重新提问的条件。
     * @param diagOrderListItemResult 诊断订单列表项结果对象，包含订单状态和诊断类型等信息。
     * @param queryDiagListDTO 查询诊断列表的DTO对象，包含供应商ID、接诊医生ID和业务场景等信息。
     * @return 如果订单状态为已完成、已取消或已退款，并且供应商ID不属于指定范围，诊断类型不属于指定范围，且满足极速诊断的条件，则返回true；否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        String orderStatus = diagOrderListItemResult.getOrderStatus();
        Integer diagType = diagOrderListItemResult.getDiagType();
        InnerBusinessData innerBusinessDataInfo = queryDiagListDTO.getInnerBusinessDataInfo();
        if ((DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus))) {

            if (!VenderIdEnum.ANDING.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.HNZYY.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.NANKAI.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.WEICAI.getTenantType().equals(queryDiagListDTO.getTenantType())) {

                if (!DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
                        && !DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {

                    if (DiagCheckUtil.checkExtremeSpeedDiag(diagType)) {
                        // 一病多问（40025）完成显示重新提问
                        if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagType)){
                            return true;
                        }
                        // 非一病多问（40025）
                        else {
                            // 如果没有接诊，且业务场景值非家医，显示重新提问
                            if (queryDiagListDTO.getReceptionDoctorId() == null) {
                                if (innerBusinessDataInfo != null && innerBusinessDataInfo.getBusinessScene() != null) {
                                    if (!Arrays.asList(295,296).contains(innerBusinessDataInfo.getBusinessScene())) {
                                        return true;
                                    }
                                } else {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
}
