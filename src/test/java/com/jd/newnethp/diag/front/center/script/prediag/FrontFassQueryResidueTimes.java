package com.jd.newnethp.diag.front.center.script.prediag;

import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.trade.center.export.core.enums.DiagChangeNumEnum;
import com.jd.newnethp.trade.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.trade.center.export.core.param.DiagChangeNumParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 查询新增疾病描述、修改电话预约、修改手机号剩余次数
 */
public class FrontFassQueryResidueTimes extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;

    /**
     * 可新增疾病描述资料次数
     */
    private static final Integer ADD_DISEASE_DESC_TIMES = 5;
    /**
     * 可修改预约时间次数
     */
    private static final Integer MODIFY_DATE_TIMES = 5;
    /**
     * 可修改手机号次数
     */
    private static final Integer MODIFY_PHONE_TIMES = 5;
    /**
     * 预约时间结束～预约时间+24小时可以修改1次可修改预约时间/手机号次数
     */
    private static final Integer APPOINTMENT_TIME_END_TIMES = 1;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassQueryResidueTimes script binging={}", JsonUtil.toJSONString(binding));

        Map<String, Object> result = new HashMap<>();

        Map param = binding.getVariables();
        if (MapUtils.isEmpty(param) || Objects.isNull(param.get("diagId")) || Objects.isNull(param.get("pin")) || Objects.isNull(param.get("type"))) {
            logger.error("FrontFassQueryResidueTimes script param is null");
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryResidueTimes_ERROR, String.format("查询变更次数参数异常, pin=%s, diagId=%s, type=%s, logId=%s", param.get("pin"), param.get("diagId"), param.get("type"), MDC.get(SystemConstant.RX_LOGID)));
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        DiagChangeNumParam diagChangeNumParam = JsonUtil.parseObject(JsonUtil.toJSONString(param), DiagChangeNumParam.class);

        int residueTimes = 0;
        // 补充资料剩余次数
        if (Objects.equals(diagChangeNumParam.getType(), DiagChangeNumEnum.DISEASE_DESC_SUPPLEMENT.getType())) {
            DiagDetailDTO diagDetail = diagDetailExportRpc.getNethpDiagDetailByDiagId(diagChangeNumParam.getDiagId(), param.get("pin").toString());
            if(diagDetail == null || diagDetail.getDiagInfoDTO() == null
                    || Objects.equals(diagDetail.getDiagInfoDTO().getDiagnoseStatus(), DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus())
                    || !diagDetail.getDiagInfoDTO().getCancelStatus().equals(CancelStatusEnum.DEFAULT.getCancelStatus())){
                DiagInfoDTO diagInfoDTO = diagDetail.getDiagInfoDTO();
                if(Objects.equals(diagInfoDTO.getDiagnoseStatus(), DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus())){
                    result.put("toastText", "订单已结束，暂不支持补充资料");
                }
                if(!diagInfoDTO.getCancelStatus().equals(CancelStatusEnum.DEFAULT.getCancelStatus())){
                    result.put("toastText", "订单已取消，暂不支持补充资料");
                }
                //问诊取消或结束了次数直接归零
                residueTimes = 0;
            } else {
                diagChangeNumParam.setUserPin(param.get("pin").toString());
                Integer residueTimesResult = diagInfoQueryExportRpc.queryDataChangeNum(diagChangeNumParam);
                if (Objects.isNull(residueTimesResult) || residueTimesResult < 0) {
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryResidueTimes_ERROR, String.format("补充资料查询变更次数异常, pin=%s, diagId=%s, type=%s, logId=%s", param.get("pin"), param.get("diagId"), param.get("type"), MDC.get(SystemConstant.RX_LOGID)));
                    residueTimes = 0;
                } else {
                    residueTimes = ADD_DISEASE_DESC_TIMES - residueTimesResult;
                }
            }
            logger.info("FrontFassQueryResidueTimes script pin={} 添加资料记录剩余次数={}", param.get("pin"), residueTimes);
        }
        // 修改预约电话剩余次数
        if (Objects.equals(diagChangeNumParam.getType(), DiagChangeNumEnum.PATIENT_CHANGE_PHONE.getType())) {
            diagChangeNumParam.setUserPin(param.get("pin").toString());
            Integer residueTimesResult = diagInfoQueryExportRpc.queryDataChangeNum(diagChangeNumParam);
            if (Objects.isNull(residueTimesResult) || residueTimesResult < 0) {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryResidueTimes_ERROR, String.format("修改手机查询变更次数异常, pin=%s, diagId=%s, type=%s, logId=%s", param.get("pin"), param.get("diagId"), param.get("type"), MDC.get(SystemConstant.RX_LOGID)));
                residueTimes = 0;
                result.put("toastText", "很抱歉，您的修改电话次数已用完");
            } else {
                residueTimes = MODIFY_PHONE_TIMES - residueTimesResult;
                if (residueTimes < 1) {
                    result.put("toastText", "很抱歉，您的修改电话次数已用完");
                }
            }
            logger.info("FrontFassQueryResidueTimes script pin={} 修改电话剩余次数={}", param.get("pin"), residueTimes);
        }
        // 修改预约时间剩余次数
        if (Objects.equals(diagChangeNumParam.getType(), DiagChangeNumEnum.PATIENT_CHANGE_APPOINTMENT.getType())) {
            DiagDetailDTO diagDetail = diagDetailExportRpc.getNethpDiagDetailByDiagId((Long) param.get("diagId"), (String) param.get("pin"));
            if (Objects.isNull(diagDetail) || Objects.isNull(diagDetail.getDiagInfoDTO())) {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryResidueTimes_ERROR, String.format("修改预约时间剩余次数查询问诊单异常, pin=%s, diagId=%s, type=%s, logId=%s", param.get("pin"), param.get("diagId"), param.get("type"), MDC.get(SystemConstant.RX_LOGID)));
                logger.error("FrontFassQueryResidueTimes script pin={} diagId={} 修改预约时间-未查询到相关问诊单！", param.get("pin"), param.get("diagId"));
                residueTimes = 0;
                result.put("toastText", "很抱歉，您的改约次数已用完");
            } else {
                DiagInfoDTO diagInfoDTO = diagDetail.getDiagInfoDTO();
                long currentTimeMillis = System.currentTimeMillis();
                // 预约时间开始前，笔能修改5次
//                if (diagInfoDTO.getAppointmentTime().getTime() > currentTimeMillis) {
//                    diagChangeNumParam.setUserPin(param.get("pin").toString());
//                    Integer residueTimesResult = diagInfoQueryExportRpc.queryDataChangeNum(diagChangeNumParam);
//                    if (Objects.isNull(residueTimesResult) || residueTimesResult < 0) {
//                        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryResidueTimes_ERROR, String.format("预约时间开始前，修改预约时间查询变更次数异常, pin=%s, diagId=%s, type=%s, logId=%s", param.get("pin"), param.get("diagId"), param.get("type"), MDC.get(SystemConstant.RX_LOGID)));
//                        residueTimes = 0;
//                        result.put("toastText", "很抱歉，您的改约次数已用完");
//                    } else {
//                        residueTimes = MODIFY_DATE_TIMES - residueTimesResult;
//                        if (residueTimes < 1) {
//                            result.put("toastText", "很抱歉，您的改约次数已用完");
//                        }
//                    }
//                }
                // 服务时长 15分钟兜底
                long telephoneServiceLength = 15 * 60 * 1000;
                if (Objects.nonNull(diagInfoDTO.getInnerBusinessDataInfo()) && Objects.nonNull(diagInfoDTO.getInnerBusinessDataInfo().getTelephoneServiceLength())) {
                    telephoneServiceLength = diagInfoDTO.getInnerBusinessDataInfo().getTelephoneServiceLength() * 1000;
                    logger.info("FrontFassQueryResidueTimes script telephoneServiceLength is {}", telephoneServiceLength);
                }
                // 预约时间
                long appointmentTime = diagInfoDTO.getAppointmentTime().getTime();
                // 预约到期时间=预约时间+服务时长
                long appointmentEndTime = appointmentTime+telephoneServiceLength;
                logger.info("FrontFassQueryResidueTimes script appointmentTime={}, appointmentEndTime={}", appointmentTime, appointmentEndTime);
                // 预约时间内不可修改
                if (appointmentTime <= currentTimeMillis && appointmentEndTime > currentTimeMillis) {
                    logger.info("FrontFassQueryResidueTimes script 预约时间到预约到期时间内，已到预约时间，暂不支持修改，如咨询未完成，您可主动回拨");
                    residueTimes = 0;
                    result.put("toastText", "已到预约时间，暂不支持修改，如咨询未完成，您可主动回拨");
                } else {
                    diagChangeNumParam.setUserPin(param.get("pin").toString());
                    Integer residueTimesResult = diagInfoQueryExportRpc.queryDataChangeNum(diagChangeNumParam);
                    if (Objects.isNull(residueTimesResult) || residueTimesResult < 0) {
                        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryResidueTimes_ERROR, String.format("预约时间结束～预约时间+24小时可以修改1次，修改预约时间查询变更次数异常, pin=%s, diagId=%s, type=%s, logId=%s", param.get("pin"), param.get("diagId"), param.get("type"), MDC.get(SystemConstant.RX_LOGID)));
                        residueTimes = 0;
                        result.put("toastText", "很抱歉，您的改约次数已用完");
                    } else {
                        residueTimes = MODIFY_DATE_TIMES - residueTimesResult;
                        if (residueTimes < 1) {
                            result.put("toastText", "很抱歉，您的改约次数已用完");
                        }
                    }
                }
            }
            logger.info("FrontFassQueryResidueTimes script pin={} diagId={} 修改预约时间剩余次数={}", param.get("pin"), param.get("diagId"), residueTimes);
        }

        result.put("residueTimes", Math.max(residueTimes, 0));
        result.put("type", diagChangeNumParam.getType());
        logger.info("FrontFassQueryResidueTimes script result={}，pin={}, type={}", JsonUtil.toJSONString(result), param.get("pin"), param.get("type"));
        return result;
    }
}
