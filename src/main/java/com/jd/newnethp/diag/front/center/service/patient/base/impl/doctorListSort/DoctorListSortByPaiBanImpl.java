package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorListSort;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.b2c.commoncenter.safelog.Logger;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeTransformationEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSortRuleUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.ScheduleTemplateExportClientRPC;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.schedule.client.domain.DoctorEarliestScheduleStatusDTO;
import com.jdh.nethp.schedule.client.domain.ScheduleClientParam;
import groovy.util.logging.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijingyi30
 * @date 2023-05-09 19:31
 */
@Slf4j
@Service("doctorListSortByPaiBan")
public class DoctorListSortByPaiBanImpl implements DoctorListSortRuleUnit {
    /**
     * 查找医生排班顺序
     */
    @Autowired
    private ScheduleTemplateExportClientRPC scheduleTemplateExportClientRPC;
    /**
     * logger
     */
    private org.slf4j.Logger logger = LogUtil.getLogger(getClass());
    //按照排班顺序排序
    @Override
    @JProfiler(jKey = "doctorListSort_DoctorListSortByPaiBanImpl_doctorSort", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Long> doctorSort(Long benefitId,List<Long> doctorIds, UserBeneficialDTO userBeneficialDTO,List<DoctorListItemDTO> doctorListItemDTOS){
        try {
            Integer diagType = UserBeneficialUtil.getDiagType(userBeneficialDTO);
            //如果不属于普通电话或普通视频
            if (diagType == null) {
                logger.error("DoctorListSortByPaiBanImpl.doctorSort -> 权益详情中没有问诊类型！");
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
                        String.format("服务包支持多医生列表中，查找到的权益信息diagType错误, logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return doctorIds;
            }
            DiagTypeTransformationEnum diagTypeTransformationEnum = DiagTypeTransformationEnum.fromType(diagType);
            if (ObjectUtils.isEmpty(diagTypeTransformationEnum)) {
                logger.error("DoctorListSortByPaiBanImpl.doctorSort -> 权益详情中的问诊类型不在枚举类中！");
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
                        String.format("服务包支持多医生列表中，查找到的权益详情的diagType不在枚举类中, logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return doctorIds;
            }
            Integer serviceType = diagTypeTransformationEnum.getServiceType();
            List<DoctorEarliestScheduleStatusDTO> doctorEarliestScheduleStatusDTOS = aysnBatchQueryDoctorEarliestSchedule(benefitId, doctorIds, serviceType, doctorListItemDTOS);
            List<Long> newDoctorIds = doctorEarliestScheduleStatusDTOS.stream().map(DoctorEarliestScheduleStatusDTO::getOriginOrgId).collect(Collectors.toCollection(LinkedList::new));
            logger.info("DoctorListSortByPaiBanImpl.doctorSort -> doctorIds={}", JsonUtil.toJSONString(doctorIds));
            return newDoctorIds;
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
                    String.format("服务包支持多医生列表查找排班医生信息时异常！ logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
            logger.error("DoctorListSortByPaiBanImpl.doctorSort -> 查找排班医生信息时异常", e);
        }
        return doctorIds;
    }
    private List<DoctorEarliestScheduleStatusDTO> aysnBatchQueryDoctorEarliestSchedule(Long benefitId,List<Long> doctorIds, Integer serviceType,List<DoctorListItemDTO> doctorListItemDTOS){
        Future<List<DoctorEarliestScheduleStatusDTO>> future = batchQueryDoctorEarliestSchedule(benefitId, doctorIds, serviceType, doctorListItemDTOS,MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID));
        try {
            //超时时间
            List<DoctorEarliestScheduleStatusDTO> doctorEarliestScheduleStatusDTOS = future.get(300, TimeUnit.MILLISECONDS);
            logger.info("DoctorListSortByPaiBanImpl.aysnQueryMultipleOrderRpc,doctorEarliestScheduleStatusDTOS={}",doctorEarliestScheduleStatusDTOS);
            return doctorEarliestScheduleStatusDTOS;
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("服务包支持多医生主页查进行中订单超时！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
            logger.error("DoctorListSortByPaiBanImpl.aysnQueryMultipleOrderRpc,查医生排班表超时！");
            return null;
        }

    }
    @Async("threadPoolTaskExecutor")
    private Future<List<DoctorEarliestScheduleStatusDTO>> batchQueryDoctorEarliestSchedule(Long benefitId,List<Long> doctorIds, Integer serviceType,List<DoctorListItemDTO> doctorListItemDTOS, String logId, String traceId) {
        try{
            //设置logId traceId
            LogSDKUtil.setTraceId(logId, traceId);
            List<DoctorEarliestScheduleStatusDTO> doctorEarliestScheduleStatusDTOS = scheduleTemplateExportClientRPC.batchQueryDoctorEarliestSchedule(benefitId, doctorIds, serviceType, doctorListItemDTOS);
            return new AsyncResult<>(doctorEarliestScheduleStatusDTOS);
        }catch (Exception e){
            logger.error("DoctorListSortByPaiBanImpl#batchQueryDoctorEarliestSchedule -> 执行异常", e);
            return new AsyncResult<>(null);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }

}
