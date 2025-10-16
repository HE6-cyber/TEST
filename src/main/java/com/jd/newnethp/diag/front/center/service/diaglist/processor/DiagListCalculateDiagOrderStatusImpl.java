package com.jd.newnethp.diag.front.center.service.diaglist.processor;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListUmpConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.sentinel.adapter.jsf.utils.UmpManager;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 问诊单列表数据加工-计算订单状态
 * @author chenweixu3
 * @date 2023/3/10 2:09 PM
 **/
@Slf4j
@Service("diagListCalculateDiagOrderStatus")
public class DiagListCalculateDiagOrderStatusImpl implements ListDataProcess {

    @Override
    @JProfiler(jKey = "ListDataProcess.diagList.DiagListCalculateDiagOrderStatusImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void process(String queryBean, BeanConfig beanConfig, ListBaseContext context) throws Exception {
        log.debug("DiagListCalculateDiagOrderStatusImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
        if (MapUtils.isEmpty(queryDataMap) || CollectionUtils.isEmpty(processDataList)) {
            return;
        }

        for (DiagOrderListItemResult item : processDataList) {
            DiagOrderStatusEnum diagOrderStatusEnum = calculateDiagOrderStatus(queryDataMap.get(item.getDiagId() + ""));
            log.info("DiagListCalculateDiagOrderStatusImpl diagId={},diagOrderStatusEnum={}",item.getDiagId(),JsonUtil.toJSONString(diagOrderStatusEnum));
            if (diagOrderStatusEnum == null) {
                // 订单状态是必填项,所以如果识别出来需要报警,但是不能影响下一单
                log.error("DiagListCalculateDiagOrderStatusImpl#process -> 订单状态无法识别,diagId:{},diagInfo:{}", item.getDiagId(), JsonUtil.toJSONString(item));
                String alarmContent = String.format("问诊单列表-订单状态不可识别,diagId:%s,logId:%s", item.getDiagId(), MDC.get(SystemConstant.RX_LOGID));
                UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_SHOW_DIAG_LIST_STATUS_ERROR, alarmContent);
            } else {
                item.setOrderStatus(diagOrderStatusEnum.getCode());
                item.setAddNumDiagnoseStatus(convertAddNumDiagnoseStatus(queryDataMap.get(item.getDiagId() + "")));
            }
        }
        log.debug("DiagListCalculateDiagOrderStatusImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
    }

    /**
     *          1    已经预约  等待医生接单        cancelStatus为0并且dbdiagnoseStatus为1
     * 			2	预约成功  请及时就诊         cancelStatus为0并且dbdiagnoseStatus为2
     * 			3	预约关闭  医生拒绝           cancelStatus为42并且cancelCode为12
     * 			4	预约关闭  医生取消（停诊）    cancelStatus为42并且cancelCode为13
     * 			5	预约关闭  医生超时未结单      cancelStatus为42并且cancelCode为12并且cancelReasonCode为25
     * 			6	预约已经取消			      cancelStatus为42并且cancelCode为11
     * 			7	就诊已经完成                 cancelStatus为0并且dbdiagnoseStatus为11
     * @param diagInfo
     * @return
     *
     *
     */
    private Integer convertAddNumDiagnoseStatus(QueryDiagListDTO diagInfo) {
        Integer diagType = diagInfo.getDiagType();
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)){
            Integer cancelStatus = diagInfo.getCancelStatus();
            Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
            Integer cancelCode = diagInfo.getCancelCode();
            Integer cancelReasonCode = diagInfo.getCancelReasonCode();
            //非取消
            if (CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)){
                if (DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode();
                }else if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode();
                }else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)){
                    return AddNumDiagStatusEnum.SUCCESS_END.getCode();
                }
                //取消
            }else {
                if (CancelCodeEnum.USER_DIAG.getCancelCode().equals(cancelCode)){
                    return AddNumDiagStatusEnum.PATIENT_CANCEL.getCode();
                }else if (CancelCodeEnum.REJECT_DIAG.getCancelCode().equals(cancelCode)) {
                    if (CancelReasonCodeEnum.NO_REPLY.getCode().equals(cancelReasonCode)) {
                        return AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode();
                    }
                    return AddNumDiagStatusEnum.DOCTOR_REJECT.getCode();
                }else if (CancelCodeEnum.BACK_DIAG.getCancelCode().equals(cancelCode)){
                    return AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode();
                }
            }
        }

        return  0;
    }


    /**
     * 计算订单状态=
     */
    private DiagOrderStatusEnum calculateDiagOrderStatus(QueryDiagListDTO queryDiagListDTO) {
        if (Objects.isNull(queryDiagListDTO)) {
            return null;
        }
        // 问诊状态
        Integer diagnoseStatus = queryDiagListDTO.getDiagnoseStatus();
        // 支付状态
        Integer payStatus = queryDiagListDTO.getPayStatus();
        // 取消状态
        Integer cancelStatus = queryDiagListDTO.getCancelStatus();
        // 取消分两大类,已取消:41,42 未取消:0,39,40,43,而且应该支持白名单,也就是说如果是不在这个范围的状态就不应该兼容
        // 是否已经取消
        boolean canceled = CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)
                || CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus);
        // 是否未取消
        boolean notCanceled = CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
                || CancelStatusEnum.APPLY_CANCEL.getCancelStatus().equals(cancelStatus)
                || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(cancelStatus)
                || CancelStatusEnum.CANCEL_FAILED.getCancelStatus().equals(cancelStatus);
        // 1.待支付(diag=1,17#pay=81#cancel=0,39,40,43)
        boolean waitPay =
                (
                    DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)
                    || DiagStatusEnum.WAIT_DOCTOR_ASSIGNED.getDiagnoseStatus().equals(diagnoseStatus)
                )
                && PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus)
                && notCanceled;
        if (waitPay) {
            return DiagOrderStatusEnum.WAIT_PAY;
        }
        // 2.待接诊(diag=1,15,17#pay=82#cancel=0,39,40,43)
        // 2.1-非定向单(医生分配中)
        Boolean isNotDirectionalDiag = DiagCheckUtil.checkExtremeSpeedDiag(queryDiagListDTO.getDiagType());
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(),InnerBusinessData.class);
        if (isNotDirectionalDiag || Objects.equals(innerBusinessData.getBusinessScene(),649)) {
            if (
                    (
                        DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)
                        || DiagStatusEnum.WAIT_DOCTOR_ASSIGNED.getDiagnoseStatus().equals(diagnoseStatus)
                    )
                    && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                    && notCanceled
            ) {
                // 一问多答特殊处理
                if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(queryDiagListDTO.getDiagType())) {
                    return DiagOrderStatusEnum.WAIT_DIAG;
                }
                return DiagOrderStatusEnum.IN_TRIAGE_DOCTOR;
            }
        }
        // 2.2-定向单(待接诊)
        if (
                (
                    DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)
                    || DiagStatusEnum.CONFIRMED.getDiagnoseStatus().equals(diagnoseStatus)
                )
                && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && notCanceled
        ) {
            return DiagOrderStatusEnum.WAIT_DIAG;
        }
        // 3.问诊中(diag=2#pay=82#cancel=0,39,40,43)
        if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)
                && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.IN_DIAG;
        }
        // 4.已完成(diag=11#pay=82#cancel=0,39,40,43)
        if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)
                && PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && notCanceled) {
            return DiagOrderStatusEnum.FINISH_DIAG;
        }
        // 5.已取消(pay=81#cancel=41,42)
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus) && canceled) {
            return DiagOrderStatusEnum.CANCELED;
        }
        // 6.退款中(pay=82#cancel=41,42)
        if (PayStatusEnum.PAID.getPayStatus().equals(payStatus) && canceled) {
            return DiagOrderStatusEnum.IN_REFUND;
        }
        // 7.已退款(pay=83)
        if (PayStatusEnum.REFUND.getPayStatus().equals(payStatus)) {
            return DiagOrderStatusEnum.FINISH_REFUND;
        }
        return null;
    }
    
}