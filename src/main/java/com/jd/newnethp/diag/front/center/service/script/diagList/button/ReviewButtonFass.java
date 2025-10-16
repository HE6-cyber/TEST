package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum;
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
 * @Classname ReviewButtonFass
 * @Description 问诊单列表-复诊按钮
 * @Date 2025/9/15 16:54
 */
public class ReviewButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 在诊断列表中添加复诊按钮。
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
                    String review = "review";
                    String jumpUrl = "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=" + diagOrderListItemResult.getDoctorId();
                    if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagOrderListItemResult.getDiagType())){
                        jumpUrl = "https://m.healthjd.com/s/gradedConsultation?orderId="+diagOrderListItemResult.getOrderId()+"&diagId="+diagOrderListItemResult.getDiagId();
                        review = "reviewDiagTypeUrl";
                    }
                    //补充订单复诊-跳转链接
                    if (ServiceTypeEnum.SUPPLEMENT.getId().equals(diagOrderListItemResult.getServiceType())){
                        jumpUrl = "https://m.healthjd.com/s/addorderdetail?orderId="+diagOrderListItemResult.getOrderId();
                        review = "reviewServiceTypeUrl";
                    }
                    //千人千价主单-跳转链接
                    if (Objects.equals(queryDataMap.get(diagOrderListItemResult.getDiagId()+"").getInnerBusinessDataInfo().getBusinessScene(),650)){
                        jumpUrl = "https://m.healthjd.com/s/?c=1";
                        review = "review";
                    }

                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("复诊");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("复诊");
                    button.setCode(DiagOrderListButtonEnum.REVIEW.getCode());
                    button.setJumpUrl(jumpUrl);
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.REVIEW.getCode());
                    diagOrderListItemResult.getExtendInfo().put(review,jumpUrl);
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 检查诊断订单状态是否符合条件，决定是否显示复诊按钮。
     * @param diagOrderListItemResult 诊断订单列表项结果对象，包含订单的状态信息。
     * @param queryDiagListDTO 查询诊断列表的DTO对象，包含查询条件和业务数据信息。
     * @return 如果订单状态符合显示复诊按钮的条件，则返回true；否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Integer status = convertAddNumDiagnoseStatus(queryDiagListDTO);
        if (status != null) {
            diagOrderListItemResult.setOrderStatus(status.toString());
            // 医生拒绝，医生取消，医生未接单，患者取消
            if (status.equals(AddNumDiagStatusEnum.DOCTOR_REJECT.getCode())
                    || status.equals(AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode())
                    || status.equals(AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode())
                    || status.equals(AddNumDiagStatusEnum.PATIENT_CANCEL.getCode())
                    || status.equals(AddNumDiagStatusEnum.SUCCESS_END.getCode())
            ) {
                return true;
            }
        }


        boolean reviewButtonShieldFlag =  (
                Arrays.asList(359).contains(diagOrderListItemResult.getBusinessScene())
                        &&
                        (
                                CancelStatusEnum.CANCELED.getCancelStatus().equals(diagOrderListItemResult.getCancelStatus())
                                        ||
                                        CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagOrderListItemResult.getCancelStatus())
                        )
                        &&
                        !(
                                DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagOrderListItemResult.getDiagStatus())
                                        ||
                                        DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagOrderListItemResult.getDiagStatus())
                        )
        );

        // 医生未注销 展示复诊
        if (!reviewButtonShieldFlag && queryDiagListDTO.getInnerBusinessDataInfo() != null
                && (StringUtil.isNotEmpty(queryDiagListDTO.getInnerBusinessDataInfo().getSid()) || StringUtil.isNotEmpty(queryDiagListDTO.getInnerBusinessDataInfo().getGid()))
                && !DiagOrderConstants.DOCTOR_CANCEL_STATUS.equals(diagOrderListItemResult.getStatus())) {
            return true;
        }
        return false;
    }

    /**
     * 将QueryDiagListDTO对象中的诊断状态和取消状态转换为添加号诊断状态。
     * @param queryDiagListDTO 包含诊断状态、取消状态、取消原因代码等信息的DTO对象。
     * @return 转换后的添加号诊断状态码。
     */
    private Integer convertAddNumDiagnoseStatus(QueryDiagListDTO queryDiagListDTO) {
        Integer cancelStatus = queryDiagListDTO.getCancelStatus();
        Integer diagnoseStatus = queryDiagListDTO.getDiagnoseStatus();
        Integer cancelCode = queryDiagListDTO.getCancelCode();
        Integer cancelReasonCode = queryDiagListDTO.getCancelReasonCode();
        // 非取消
        if (CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)) {
            if (DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode();
            } else if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode();
            } else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.SUCCESS_END.getCode();
            }
        }
        // 取消
        else {
            if (CancelCodeEnum.USER_DIAG.getCancelCode().equals(cancelCode)) {
                return AddNumDiagStatusEnum.PATIENT_CANCEL.getCode();
            } else if (CancelCodeEnum.REJECT_DIAG.getCancelCode().equals(cancelCode)) {
                if (CancelReasonCodeEnum.NO_REPLY.getCode().equals(cancelReasonCode)) {
                    return AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode();
                } else {
                    return AddNumDiagStatusEnum.DOCTOR_REJECT.getCode();
                }
            } else if (CancelCodeEnum.BACK_DIAG.getCancelCode().equals(cancelCode)) {
                return AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode();
            }
        }
        return  0;
    }
}
