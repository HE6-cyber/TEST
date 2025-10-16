package com.jd.newnethp.diag.front.center.script.hospital;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.common.domain.SelectValueSub;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Classname HospitalBuildDoctorList
 * @Description 构建医院下医生列表数据
 * @Date 2023/6/12 2:52 下午
 * @Created by xuheng
 */
public class HospitalBuildDoctorListVega extends SingletonScript {

    private final static String SCENE = "HospitalBuildDoctorList";
    @Autowired
    private DoctorListService doctorListService;

    @Resource
    private ExecutorService doctorThreadPoolTaskExecutor;
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 服务类型code
     */
    private final String SERVICE_TYPE_CODE= "mapDataServiceType";

    private final String MAPDATA_FLAGCODE_PREFIX= "MapData_FlagCode_";
    /**
     * 问诊加号的value
     */
    private static final String WZJH_VALUE = "MapData_FlagCode_9";

    @Override
    public Object run(Binding binding) {
        logger.info("HospitalBuildDoctorListVega-->inter");
        Map scriptConfig = new HashMap();
        try {
            Boolean booleanConfig = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.VEGA_HOSPITALBUILDDOCTORLISTVEGA_SWITCH, false);
            if(!binding.hasVariable("param")){
                return scriptConfig;
            }
            Object paramObj = binding.getVariable("param");
            String value = "";
            HospitalListParam param = new HospitalListParam();
            if(Objects.nonNull(paramObj)){
                param = (HospitalListParam) paramObj;
                value = getSelectValue(param.getSearchTabList());
            }
            //只有问诊加号才展示医生列表
            if (BooleanUtils.isFalse(booleanConfig) || !WZJH_VALUE.equals(value)){
                logger.info("HospitalBuildDoctorListVega run switch is false");
                List<HospitalFrontDTO> hospitalDTOList = (List<HospitalFrontDTO>) binding.getVariable("hospitalDTOList");
                if (CollectionUtil.isNotEmpty(hospitalDTOList)){
                    for (HospitalFrontDTO dto : hospitalDTOList) {
                        if (dto == null){
                            continue;
                        }
                        dto.setDoctorList(null);
                    }
                }
                return scriptConfig;
            }

            Object hospitalDTOListObj = binding.getVariable("hospitalDTOList");
            if (Objects.isNull(paramObj) || Objects.isNull(hospitalDTOListObj)) {
                logger.error("HospitalBuildDoctorListVega paramObj or hospitalDTOListObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            List<HospitalFrontDTO> hospitalList = (List<HospitalFrontDTO>) hospitalDTOListObj;


            List<CompletableFuture<Map<Long,List<DoctorListItemDTO>>>> completableFutureList = new ArrayList<>();

            if (CollectionUtil.isNotEmpty(hospitalList)){
                for (HospitalFrontDTO dto : hospitalList) {

                    if (CollectionUtil.isEmpty(dto.getDoctorList())){
                        continue;
                    }
                    List<String> collect1 = dto.getDoctorList().stream().filter(dr -> dr.getDoctorInfo()!= null && StringUtil.isNotEmpty(dr.getDoctorInfo().getTenantId())).map(dr -> dr.getDoctorInfo().getTenantId()).collect(Collectors.toList());
                    String tenantId = null;
                    if (CollectionUtil.isNotEmpty(collect1)){
                        tenantId = collect1.get(0);
                    }
                    if (StringUtil.isEmpty(tenantId)){
                        continue;
                    }
                    final String finalTenantId = tenantId;
                    final Long hospitalId = dto.getHospitalId();
                    List<Long> collect = dto.getDoctorList().stream().filter(dr -> dr.getDoctorInfo()!= null && dr.getDoctorInfo().getDoctorId() != null).map(dr -> dr.getDoctorInfo().getDoctorId()).collect(Collectors.toList());
                    if (CollectionUtil.isEmpty(collect)){
                        continue;
                    }

                    final String logId = MDC.get(SystemConstant.RX_LOGID);
                    final String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
                    final int pageSize = collect.size();
                    final String userPin = param.getUserPin();
                    CompletableFuture<Map<Long, List<DoctorListItemDTO>>> completableFuture = CompletableFuture.supplyAsync(() -> {
                        Map<Long, List<DoctorListItemDTO>> map = new HashMap<>();
                        try {
                            LogSDKUtil.setTraceId(logId, traceId);
                            CommonQueryDoctorListParam commonQueryDoctorListParam = new CommonQueryDoctorListParam();
                            commonQueryDoctorListParam.setPin(userPin);
                            commonQueryDoctorListParam.setChannel(DiagChannelEnum.MP.getChannel());
                            commonQueryDoctorListParam.setPageIndex(1);
                            commonQueryDoctorListParam.setPageSize(pageSize);
                            commonQueryDoctorListParam.setUseScene(SCENE);
                            commonQueryDoctorListParam.setDoctorIds(collect);
                            Map<String, Object> extendInfo = new HashMap<>();
                            extendInfo.put("tenantType", finalTenantId);
                            commonQueryDoctorListParam.setExtendInfo(extendInfo);
                            DoctorListResultDTO doctorListResultDTO = doctorListService.commonQueryDoctorList(commonQueryDoctorListParam);
                            if (doctorListResultDTO != null && CollectionUtil.isNotEmpty(doctorListResultDTO.getDoctorList())) {
                                map.put(hospitalId, doctorListResultDTO.getDoctorList());
                            }
                        } catch (Throwable e) {
                            logger.error("HospitalBuildDoctorListVega--> commonQueryDoctorList.error 执行异常,hospitalId:{}", hospitalId, e);
                        } finally {
                            LogSDKUtil.setTraceIdNull();
                        }
                        return map;
                    }, doctorThreadPoolTaskExecutor);
                    completableFutureList.add(completableFuture);

                }
            }

            Map<Long, List<DoctorListItemDTO>> hospDocMap = new HashMap<>();
            for (CompletableFuture<Map<Long, List<DoctorListItemDTO>>> completableFuture : completableFutureList) {
                try {
                    Map<Long, List<DoctorListItemDTO>> map = completableFuture.get(300, TimeUnit.MILLISECONDS);
                    if (MapUtils.isNotEmpty(map)){
                        hospDocMap.putAll(map);
                    }
                } catch (Exception e) {
                    logger.error("HospitalBuildDoctorListVega -> setHospDocMap --> future.get", e);
                    Profiler.businessAlarm("UmpCustom_HospitalBuildDoctorListVega_error", String.format("HospitalBuildDoctorListVega FutureTask.get error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                }
            }

            logger.info("HospitalBuildDoctorListVega -> setHospDocMap --> future.map.size={}", hospDocMap.size());
            for (HospitalFrontDTO dto : hospitalList) {
                List<DoctorListItemDTO> doctorListItemDTOS = hospDocMap.get(dto.getHospitalId());
                if (CollectionUtil.isNotEmpty(doctorListItemDTOS)){
                    dto.setDoctorList(doctorListItemDTOS);
                }
            }
        } catch (Exception e) {
            logger.error("HospitalBuildDoctorListVega#run error", e);
            Profiler.businessAlarm("UmpCustom_HospitalBuildDoctorListVega_error", String.format("HospitalBuildDoctorListVega error,执行预案=http://taishan.jd.com/emergency/detail?planId=3564, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return scriptConfig;
    }

    private String getSelectValue(List<SearchTab> searchTabList){
        if( CollectionUtil.isEmpty(searchTabList)){
            return "";
        }
        String value = "";
        for (SearchTab searchInfo : searchTabList){
            if(SERVICE_TYPE_CODE.equals(searchInfo.getTabCode())){
                List<SearchTab.SelectValue>  selectValues = searchInfo.getSelectValues();
                for (SearchTab.SelectValue selectValue : selectValues){
                    if(selectValue.isSelected() && ("9".equals(selectValue.getValue())) || "2".equals(selectValue.getValue()) || "10".equals(selectValue.getValue())){
                        return MAPDATA_FLAGCODE_PREFIX+selectValue.getValue();
                    }
                }
            }
        }
        return value;
    }
}
