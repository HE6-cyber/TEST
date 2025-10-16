package com.jd.newnethp.diag.front.center.service.patient.afterdiag.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.enums.SubmitOrderBusinessSceneEnum;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.QueryPrescriptionClinicService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 查询开药门诊服务多线程处理
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class QueryPrescriptionClinicServiceImpl implements QueryPrescriptionClinicService {

    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;

    @Override
    @Async("afterDiagPoolTaskExecutor")
    public Future<Map<Long, Boolean>> judgeOpenService(String patientPin, DoctorInfoClientDTO doctorInfo) {
        try {
            Map<Long, Boolean> result = new HashMap<>(8);
            if (CollectionUtil.isEmpty(doctorInfo.getDoctorServiceInfoList())) {
                return new AsyncResult<>(new HashMap<>());
            }
            // 先判断是否开通了开药门诊服务
            List<DoctorServiceInfoClientDTO> filterDoctor = doctorInfo.getDoctorServiceInfoList().stream()
                    .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode()) &&  DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus())))
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(filterDoctor)) {
                log.info("judgeOpenService->have prescription clinic service. patientPin={}, doctorId={}", patientPin, doctorInfo.getDocId());
                result.put(doctorInfo.getDocId(), Boolean.TRUE);
                return new AsyncResult<>(result);
            }
            // 判断有没有0元开药门诊服务（有处方权默认开通此服务）
            boolean judgeRxStatus = Objects.nonNull(doctorInfo.getOperationalOpenRxStatus()) && doctorInfo.getOperationalOpenRxStatus() == 1;
            if (!judgeRxStatus) {
                log.info("judgeOpenService->not zero prescription clinic service. patientPin={}, doctorId={}", patientPin, doctorInfo.getDocId());
                result.put(doctorInfo.getDocId(), Boolean.FALSE);
                return new AsyncResult<>(result);
            }
            // 如果没有患者pin，则是未登陆场景，只判断是否开通0元开药门诊服务即可，不需要是否为首单逻辑
            if (StringUtil.isEmpty(patientPin)) {
                log.info("judgeOpenService->have zero prescription clinic service and userpin is null. patientPin={}, doctorId={}", patientPin, doctorInfo.getDocId());
                result.put(doctorInfo.getDocId(), Boolean.TRUE);
                return new AsyncResult<>(result);
            }
            //查询有没有下过开药门诊的单子(付费和0元开药门诊)
            List<Map<String, Object>> diagInfoList = this.queryDiagOrderByScene(patientPin, doctorInfo.getDocId(), Lists.newArrayList(294, 388));
            if (CollectionUtil.isEmpty(diagInfoList)) {
                log.info("judgeOpenService->have zero prescription clinic service and not 10001 order. patientPin={}, doctorId={}", patientPin, doctorInfo.getDocId());
                result.put(doctorInfo.getDocId(), Boolean.TRUE);
                return new AsyncResult<>(result);
            }
            log.info("judgeOpenService->result is false. patientPin={}, doctorId={}", patientPin, doctorInfo.getDocId());
            result.put(doctorInfo.getDocId(), Boolean.FALSE);
            return new AsyncResult<>(result);
        } catch (Exception e) {
            log.error("judgeOpenService->e=", e);
            return new AsyncResult<>(new HashMap<>(8));
        }
    }

    @Override
    @Async("afterDiagPoolTaskExecutor")
    public Future<Map<Long, Boolean>> judgeOpenServiceNew(String patientPin, DoctorInfoClientDTO doctorInfo) {
        Map<Long, Boolean> result = new HashMap<>(8);
        if (CollectionUtil.isEmpty(doctorInfo.getDoctorServiceInfoList())) {
            return new AsyncResult<>(new HashMap<>());
        }
        // 先判断是否开通了开药门诊服务
        List<DoctorServiceInfoClientDTO> filterDoctor = doctorInfo.getDoctorServiceInfoList().stream()
                .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode()) &&  DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus())))
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(filterDoctor)) {
            log.info("judgeOpenService->have prescription clinic service. patientPin={}, doctorId={}", patientPin, doctorInfo.getDocId());
            result.put(doctorInfo.getDocId(), Boolean.TRUE);
            return new AsyncResult<>(result);
        }
        result.put(doctorInfo.getDocId(), Boolean.FALSE);
        return new AsyncResult<>(result);
    }

    private List<Map<String, Object>> queryDiagOrderByScene(String patientPin, Long doctorId, List<Integer> businessScenes) {
        log.info("QueryPrescriptionClinicServiceImpl->queryDiagOrderByScene->patientPin={}, doctorId={}, businessScenes={}", patientPin, doctorId, JsonUtil.toJSONString(businessScenes));
        List<Map<String, Object>> diagInfoList = null;
        try {
            Map<String, Object> extraParam = Maps.newHashMapWithExpectedSize(8);
            extraParam.put("businessSceneList", businessScenes);
            QueryDoctorPatientDiagParam param = new QueryDoctorPatientDiagParam();
            param.setUserPin(patientPin);
            param.setDoctorId(doctorId);
            param.setExtraParams(extraParam);
            param.setType(4);
            diagInfoList = doctorPatientExportRpc.queryDiagInfoList(param);
        } catch (Exception e) {
            log.error("QueryPrescriptionClinicServiceImpl->queryDiagOrderByScene->error=", e);
        }
        return diagInfoList;
    }
}
