package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import java.math.BigDecimal;

/**
 * 问诊单列表删除钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("deleteButtonCheckRule")
public class DeleteButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 如果是预约加号
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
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
//                    buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
                    returnResult = true;
                }
                // 预约成功
                else if (status.equals(AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode())) {
//                    buttonList.add(DiagOrderListButtonEnum.DELETE.getCode());
                    returnResult = true;
                }
            }
        }
        // 如果是随访SKU化一期
        else if(DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)){
            //没有删除按钮，10.5王纯丽增加删除按钮
            // 订单状态（取其他组件重新计算的订单状态）
            String orderStatus = diagOrderListItemResult.getOrderStatus();
            //删除按钮: 完成、取消、已退款 所有问诊均可删除
            if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                    || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                    || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus)
            ) {
                returnResult = true;
            }
        }else {
            // 订单状态（取其他组件重新计算的订单状态）
            String orderStatus = diagOrderListItemResult.getOrderStatus();
            //删除按钮: 完成、取消、已退款 所有问诊均可删除
            if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                    || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                    || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus)
            ) {
                returnResult = true;
            }
        }
        log.info("DeleteButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
    /**
     * 计算预约加号的状态
     * 1 已经预约 等待医生接单 cancelStatus为0并且dbdiagnoseStatus为1
     * 2 预约成功 请及时就诊 cancelStatus为0并且dbdiagnoseStatus为2
     * 3 预约关闭 医生拒绝 cancelStatus为42并且cancelCode为12
     * 4 预约关闭 医生取消（停诊） cancelStatus为42并且cancelCode为13
     * 5 预约关闭 医生超时未结单 cancelStatus为42并且cancelCode为12并且cancelReasonCode为25
     * 6 预约已经取消 cancelStatus为42并且cancelCode为11
     * 7 就诊已经完成 cancelStatus为0并且dbdiagnoseStatus为11
     * @param queryDiagListDTO
     * @return AddNumDiagStatusEnum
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

    /**
     * 计算订单状态
     *
     * @param info 问诊单详情
     * @return 订单状态
     */
    private DiagOrderStatusEnum calculateDiagOrderStatus(QueryDiagListDTO info) {
        //问诊状态
        Integer diagnoseStatus = info.getDiagnoseStatus();
        //支付状态
        Integer payStatus = info.getPayStatus();
        //取消状态
        Integer cancelStatus = info.getCancelStatus();
        //取消分两大类,已取消:41,42 未取消:0,39,40,43,而且应该支持白名单,也就是说如果是不在这个范围的状态就不应该兼容
        //是否已经取消 41,42
        boolean canceled = CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus);
        //是否未取消 0,39,40,43
        boolean notCanceled = CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.APPLY_CANCEL.getCancelStatus().equals(cancelStatus)
                || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(cancelStatus) || CancelStatusEnum.CANCEL_FAILED.getCancelStatus().equals(cancelStatus);

        //正常问诊单状态 diag = 1,2,11,15,17
        boolean normalDiagStatus = DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus) || DiagStatusEnum.WAIT_DOCTOR_ASSIGNED.getDiagnoseStatus().equals(diagnoseStatus)
                || DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus) || DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)
                || DiagStatusEnum.CONFIRMED.getDiagnoseStatus().equals(diagnoseStatus);

        //1.待支付 diag = 1,2,11,15,17 && pay=81 && cancel=0,39,40,43
        if (normalDiagStatus && PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus) && notCanceled) {
            return DiagOrderStatusEnum.WAIT_PAY;
        }

        //2.2-定向单(待接诊) diag=1,15 && pay=82 && cancel=0,39,40,43
        if ((DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus) || DiagStatusEnum.CONFIRMED.getDiagnoseStatus().equals(diagnoseStatus))
                && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.WAIT_DIAG;
        }

        //3.问诊中(diag=2#pay=82#cancel=0,39,40,43)
        if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)
                && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.IN_DIAG;
        }

        //4.已完成 diag=11 && cancel=0,39,40,43
        if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.FINISH_DIAG;
        }

        //6.退款中(pay=82 && cancel=41,42)
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus) && canceled) {
            return DiagOrderStatusEnum.IN_REFUND;
        }

        //已退款状态
        if (normalDiagStatus && PayStatusEnum.REFUND.getPayStatus().equals(payStatus)) {
            //0元单返回已取消
            if(info.getOrderSum() != null && info.getOrderSum().compareTo(new BigDecimal(0)) == 0){
                return DiagOrderStatusEnum.CANCELED;
            }else {//7.已退款(diag=1,2,11,15,17 && pay=83)
                return DiagOrderStatusEnum.FINISH_REFUND;
            }
        }

        //5.已取消 cancel=41,42
        if (canceled) {
            return DiagOrderStatusEnum.CANCELED;
        }
        return null;
    }


}
