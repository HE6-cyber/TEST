package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.utils.ObjectUtils;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DiagInfoUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.newnethp.trade.center.identify.export.service.DoctorPatientExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 查询医患问诊单信息RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorPatientExportRpcImpl implements DoctorPatientExportRpc {

    @Resource
    private DoctorPatientExport doctorPatientExport;

    @Resource
    private DuccUtil duccUtil;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * 订单服务rpc
     */
    @Autowired
    private OrderServiceRpc orderServiceRpc;



    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.trade.impl.DoctorPatientExportRpcImpl.queryDiagIdList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Long> queryDiagIdList(QueryDoctorPatientDiagParam param) {
        try {
            log.info("DoctorPatientExportRpcImpl#queryDiagIdList->param={}", JsonUtil.toJSONString(param));
            JsfResult<List<Long>> jsfResult = doctorPatientExport.queryDiagIdList(param, RxClientUtil.getNhpClientInfo());
            log.info("DoctorPatientExportRpcImpl#queryDiagIdList->result={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            log.error("DoctorPatientExportRpcImpl#queryDiagIdList->error=", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.trade.impl.DoctorPatientExportRpcImpl.queryDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Map<String, Object>> queryDiagInfoList(QueryDoctorPatientDiagParam param) {
        try {
            log.info("DoctorPatientExportRpcImpl#queryDiagInfoList->param={}", JsonUtil.toJSONString(param));
            //查询的tradeCenter但是被透传到orderCenter所以需要传token
            JsfResult<List<Map<String, Object>>> jsfResult = doctorPatientExport.queryDiagInfoList(param, RxClientUtil.getNhpClientInfoForOrderCenterWithToken());
            log.info("DoctorPatientExportRpcImpl#queryDiagInfoList->result={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                List<Map<String, Object>> data = jsfResult.getData();
                if (CollectionUtil.isNotEmpty(data)) {
                    data.forEach(DiagInfoUtil::setDoctorMsg);
                }
                return data;
            }
        } catch (Exception e) {
            log.error("DoctorPatientExportRpcImpl#queryDiagInfoList->error=", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 处理过程由于只能获得docId 所以需要转换。
     * docId 置换 doctorPin，doctorPin再查出所有的docId,才能符合订单中台接口要求
     * @yinqikuo
     *
     * @param patientPin
     * @param doctorId
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.trade.impl.DoctorPatientExportRpcImpl.queryDiagAfterOrder", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Map<String, Object>> queryDiagAfterOrder(String patientPin, Long doctorId) {
        log.info("DoctorPatientExportRpcImpl->queryDiagAfterOrder|patientPin={}, doctorId={}", patientPin, doctorId);
        List<Map<String, Object>> diagInfoList = new ArrayList<>();

        try {
            QueryDoctorPatientDiagParam param = new QueryDoctorPatientDiagParam();
            param.setUserPin(patientPin);
            param.setDoctorId(doctorId);
            List<Integer> diagTypeList = new ArrayList<>();
            diagTypeList.add(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
            // 打开开关 则走新逻辑 doctorId 查询 医生pin ，然后使用pin 查询
            Boolean booleanConfig = duccUtil
                    .getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_PATIENT_QUERY_DIAG_AFTER_ORDER_SWITCH, false);
            if (booleanConfig) {
                DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                doctorDetailClientParam.setDoctorId(doctorId);
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
                // 如果医生的数据或者pin为空不查询订单
                if (Objects.isNull(doctorBaseInfoClientDTO) || StringUtil.isBlank(doctorBaseInfoClientDTO.getPin())) {
                    return diagInfoList;
                }
                DiagQueryParam diagQueryParam = new DiagQueryParam();
                diagQueryParam.setUserPin(patientPin);
                diagQueryParam.setTenantType(doctorBaseInfoClientDTO.getTenantId());
                diagQueryParam.setDiagTypes(diagTypeList);
                diagQueryParam.setDoctorPin(doctorBaseInfoClientDTO.getPin());
                List<DiagInfoDTO> diagInfoDTOS = orderServiceRpc.queryMultipleCacheList(diagQueryParam);
                if (CollectionUtils.isEmpty(diagInfoDTOS)) {
                    return diagInfoList;
                }
                List<FilterConfig> afterImageTextFilter = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_IMAGE_TEXT_FILTER,FilterConfig.class);

                if (ObjectUtils.isNotEmpty(afterImageTextFilter)) {
                    Optional<FilterConfig> configOptional = afterImageTextFilter.stream().filter(filterConfig ->
                            param.getDoctorId().equals(filterConfig.getDoctorId())
                                    && param.getUserPin().equals(filterConfig.getUserPin())
                    ).findFirst();

                    if (configOptional.isPresent()) {
                        diagInfoDTOS = diagInfoDTOS.stream().filter(diagId -> !configOptional.get().getDiagIdList().contains(diagId.getPlatformDiagId())).collect(Collectors.toList());
                    }
                }
                if (CollectionUtils.isEmpty(diagInfoDTOS)) {
                    return diagInfoList;
                }
                for (DiagInfoDTO diagInfoDTO : diagInfoDTOS) {
                    diagInfoList.add(objectToMap(diagInfoDTO));
                }
                return diagInfoList;
            } else {
                Map<String, Object> extraParam = Maps.newHashMapWithExpectedSize(8);
                extraParam.put("diagTypeList", diagTypeList);
                param.setExtraParams(extraParam);
                param.setType(2);
                JsfResult<List<Map<String, Object>>> jsfResult = doctorPatientExport.queryDiagInfoList(param, RxClientUtil.getNhpClientInfoForOrderCenterWithToken());
                if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                    List<Map<String, Object>> data = jsfResult.getData();
                    if (CollectionUtil.isNotEmpty(data)) {
                        data.forEach(DiagInfoUtil::setDoctorMsg);
                    }
                    log.info("DoctorPatientExportRpcImpl->queryDiagAfterOrder|result:{}", JsonUtil.toJSONString(data));
                    return data;

                }
            }
        } catch (Exception e) {
            log.error("DoctorPatientExportRpcImpl->queryDiagAfterOrder->error=", e);
        }
        return diagInfoList;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.trade.impl.DoctorPatientExportRpcImpl.queryDiagAfterOrderByDp", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagInfoDTO> queryDiagAfterOrderByDp(String patientPin, Long doctorId, String doctorPin) {
        DiagQueryParam diagQueryParam = new DiagQueryParam();
        diagQueryParam.setUserPin(patientPin);
        diagQueryParam.setTenantType(TenantTypeEnum.JD_JD.getCode());
        List<Integer> diagTypeList = new ArrayList<>();
        diagTypeList.add(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
        diagQueryParam.setDiagTypes(diagTypeList);
        diagQueryParam.setDoctorPin(doctorPin);
        List<DiagInfoDTO> diagInfoDTOS = orderServiceRpc.queryMultipleCacheList(diagQueryParam);
        if (CollectionUtils.isEmpty(diagInfoDTOS)) {
            return null;
        }
        List<FilterConfig> afterImageTextFilter = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_IMAGE_TEXT_FILTER,FilterConfig.class);
        if (ObjectUtils.isNotEmpty(afterImageTextFilter)) {
            Optional<FilterConfig> configOptional = afterImageTextFilter.stream().filter(filterConfig ->
                    doctorId.equals(filterConfig.getDoctorId())
                            && patientPin.equals(filterConfig.getUserPin())
            ).findFirst();
            if (configOptional.isPresent()) {
                diagInfoDTOS = diagInfoDTOS.stream().filter(diagId -> !configOptional.get().getDiagIdList().contains(diagId.getPlatformDiagId())).collect(Collectors.toList());
                diagInfoDTOS.forEach(DiagInfoUtil::setDoctorMsg);
            }
        }
        return diagInfoDTOS;
    }

    /**
     * 对象转化为Map
     *
     * @param obj
     * @return
     * @throws Exception
     */
    public static Map<String, Object> objectToMap(Object obj) throws Exception {
        if (obj == null) {
            return null;
        }
        Map<String, Object> map = new HashMap<>();
        Field[] declaredFields = obj.getClass().getDeclaredFields();
        for (Field field : declaredFields) {
            field.setAccessible(true);
            map.put(field.getName(), field.get(obj));
        }

        return map;
    }

    private static class FilterConfig {
        private Long doctorId;
        private String userPin;
        private List<Long> diagIdList;

        public Long getDoctorId() {
            return doctorId;
        }

        public void setDoctorId(Long doctorId) {
            this.doctorId = doctorId;
        }

        public String getUserPin() {
            return userPin;
        }

        public void setUserPin(String userPin) {
            this.userPin = userPin;
        }

        public List<Long> getDiagIdList() {
            return diagIdList;
        }

        public void setDiagIdList(List<Long> diagIdList) {
            this.diagIdList = diagIdList;
        }
    }
}
