package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Date;

/**
 * 问诊单列表取消按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/25 20:26
 */
@Slf4j
@Service("cancelButtonCheckRule")
public class CancelButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 如果是预约加号
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
            returnResult = buildButtonListForAddNumDiag(diagOrderListItemResult, queryDiagListDTO);
        }
        // 如果是随访SKU化一期
        else if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            returnResult = buildButtonListForSurveyDiag(diagOrderListItemResult, queryDiagListDTO);
        }
        // 通用处理
        else {
            returnResult = buildButtonList(diagOrderListItemResult, queryDiagListDTO);
        }
        log.info("CancelButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }

    /**
     * 构建按钮列表-预约加号类型订单
     */
    private Boolean buildButtonListForAddNumDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Integer status = convertAddNumDiagnoseStatus(queryDiagListDTO);
        if (status != null) {
            diagOrderListItemResult.setOrderStatus(status.toString());
            // 待接诊
            if (status.equals(AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode())) {
//                buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                return true;
            }
            // 预约成功
            else if (status.equals(AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode())) {
//                buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                return true;
            }
        }
        log.info("CancelButtonCheckRuleServiceImpl#buildButtonListForAddNumDiag -> diagId={}, cancelButtonCheckRule={}", queryDiagListDTO.getPlatformDiagId(), false);
        return false;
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
     * 构建按钮列表-随访类型订单
     */
    private Boolean buildButtonListForSurveyDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        // 订单状态（取组件计算后的订单状态）
        String orderStatus = diagOrderListItemResult.getOrderStatus();
        // 订单取消状态
        Integer orderCancelStatus = queryDiagListDTO.getCancelStatus();

        if (!CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(orderCancelStatus)
                && !CancelStatusEnum.CANCELED.getCancelStatus().equals(orderCancelStatus)
        ) {
            // 待支付（不变）
            if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
//                buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                return true;
            }
        }
        log.info("CancelButtonCheckRuleServiceImpl#buildButtonListForSurveyDiag -> diagId={}, cancelButtonCheckRule={}", queryDiagListDTO.getPlatformDiagId(),false);
        return false;
    }

    /**
     * 构建按钮列表-通用处理
     */
    private Boolean buildButtonList(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 服务类型
        Integer serviceType = queryDiagListDTO.getServiceType();
        // 订单状态（取其他组件重新计算的订单状态）
        String orderStatus = diagOrderListItemResult.getOrderStatus();
        // now
        Long now = System.currentTimeMillis();
        // innerBusinessData
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
        // appointmentTime
        Date appointmentTime = DateUtil.parseDateWithPatterns(queryDiagListDTO.getAppointmentTime(), "yyyy-MM-dd HH:mm:ss");
        // payTime
        Date payTime = DateUtil.parseDateWithPatterns(queryDiagListDTO.getPayTime(), "yyyy-MM-dd HH:mm:ss");

        // 1.取消按钮-----------------------------------------------------------------------------------------------------
        // 1.1 未支付 所有问诊均可取消
        if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
//            buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
            return true;
        }
        // 1.2 待接诊
        else if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)) {
            // 电话问诊在预约前1个小时[可以取消](*)
            if (ServiceTypeEnum.PHONE.getId().equals(serviceType)) {
                if ((appointmentTime.getTime() - now) > ListConstants.DIAG_LIST_PHONE_USER_CANCEL_TIMEOUT) {
//                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                    return true;
                }
            }
            // 视频问诊在预约接诊前都可以取消
            if (ServiceTypeEnum.VIDEO.getId().equals(serviceType) ) {
                if (appointmentTime.getTime() > now) {
//                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                    return true;
                }
            }
            // 40025 医患问答 支付后超过15分钟如果还未接诊则[可以取消](*)
            if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagType)) {
                if ((now - payTime.getTime()) > ListConstants.DIAG_LIST_NOT_DIRECTIONAL_DIAG_TIMEOUT) {
//                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                    return true;
                }
            }
        }
        // 1.3 医生分配中
        else if (DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)) {
            // 极速电话问诊用户五分钟后显示取消按钮
            if (BusinessSceneEnum.FAST_MOBIL_PHONE.getType().equals(innerBusinessData.getBusinessScene()) && payTime != null) {
                if ((now - payTime.getTime()) > ListConstants.DIAG_LIST_QUICK_PHONE_USER_CANCEL) {
//                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                    return true;
                }
            }
            // 图文非定向支付后超过15分钟如果还未分出医生则[可以取消](*)
            if (DiagCheckUtil.checkExtremeSpeedDiag(diagType)) {
                if ((now - payTime.getTime()) > ListConstants.DIAG_LIST_NOT_DIRECTIONAL_DIAG_TIMEOUT) {
//                    buttonList.add(DiagOrderListButtonEnum.CANCEL.getCode());
                    return true;
                }
            }
        }
        log.info("CancelButtonCheckRuleServiceImpl#buildButtonList -> diagId={}, cancelButtonCheckRule={}", queryDiagListDTO.getPlatformDiagId(), false);
        return false;
    }
}
