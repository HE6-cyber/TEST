package com.jd.newnethp.diag.front.center.script.hospital;

import cn.hutool.core.util.ObjectUtil;
import com.jd.abtest.sdk.utils.http.HttpJdkWrap;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.PhoneV2Util;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataRelationQueryClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchQueryListClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.mapdata.MapDataSearchQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.mapdata.NethpMapDataInfoSearchQueryClient;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Classname FrontFassQueryInstitutionDataInfo
 * @Description 查找记忆地图机构信息
 */
public class FrontFassQueryInstitutionDataInfo extends SingletonScript {
    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;
    @Autowired
    private DuccUtil duccUtil;

    private final static String SCENE = "HospitalBuildDoctorList";
    @Autowired
    private DoctorListService doctorListService;

    private final String MAPDATA_FLAGCODE_PREFIX= "MapData_FlagCode_";
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassQueryInstitutionDataInfo-->binding={}",JsonUtil.toJSONString(binding));
        Map result = new HashMap();
        try {
            HospitalListParam param = new HospitalListParam();
            param.setTenantId((String) binding.getVariable("tenantId"));
            param.setInstitutionId(Long.parseLong((String) binding.getVariable("institutionId")));
            param.setMapId((String) binding.getVariable("mapProjectId"));
            param.setPageIndex(1);
            param.setPageSize(1);
            HospitalListResultDTO hospitalListResultDTO = hospitalBaseSearchGWExportRpc.queryMapDataRelationInfoList(param);
            logger.info("FrontFassQueryInstitutionDataInfo-->hospitalListResultDTO={}",JsonUtil.toJSONString(hospitalListResultDTO));
            if(ObjectUtil.isNotEmpty(hospitalListResultDTO)){
                HospitalFrontDTO hospitalDTO = hospitalListResultDTO.getHospitalDTOList().get(0);
                List<HospitalFlagDTO> flagDTOS = hospitalDTO.getHospitalFlagSearchDTOList();
                Map<String,String> mapping = new HashMap<>();
                mapping = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.MEMORY_MAP_ICON_MAPPING,Map.class,mapping);
                if(CollectionUtil.isNotEmpty(flagDTOS)){
                    Iterator<HospitalFlagDTO> iterator = flagDTOS.iterator();
                    while (iterator.hasNext()) {
                        HospitalFlagDTO hospitalFlagDTO = iterator.next();
                        if(MapUtils.isNotEmpty(mapping)){
                            String code = hospitalFlagDTO.getFlagCode().replace(MAPDATA_FLAGCODE_PREFIX,"");
                            if(mapping.get(code) != null){
                                hospitalFlagDTO.setIcon(mapping.get(code));
                            }
                        }
                        if ((MAPDATA_FLAGCODE_PREFIX + "9").equals(hospitalFlagDTO.getFlagCode())) {
                            iterator.remove();
                        }
                    }
                }
                queryDoctorInfo((String) binding.getVariable("pin"),hospitalDTO);
                result.put("data",hospitalDTO);
            }

        } catch (Exception e) {
            logger.error("FrontFassQueryInstitutionDataInfo#run error", e);
        }
        return result;
    }
    private void queryDoctorInfo(String userPin,HospitalFrontDTO hospitalDTO){
        if (ObjectUtil.isNotEmpty(hospitalDTO)){
            if (CollectionUtil.isEmpty(hospitalDTO.getDoctorList())){
                return;
            }
            List<String> collect1 = hospitalDTO.getDoctorList().stream().filter(dr -> dr.getDoctorInfo()!= null && StringUtil.isNotEmpty(dr.getDoctorInfo().getTenantId())).map(dr -> dr.getDoctorInfo().getTenantId()).collect(Collectors.toList());
            logger.info("FrontFassQueryInstitutionDataInfo-->queryDoctorInfo collect1={}",JsonUtil.toJSONString(collect1));
            String tenantId = null;
            if (CollectionUtil.isNotEmpty(collect1)){
                tenantId = collect1.get(0);
            }
            if (StringUtil.isEmpty(tenantId)){
                return;
            }
            String finalTenantId = tenantId;
            Long hospitalId = hospitalDTO.getHospitalId();
            List<Long> collect = hospitalDTO.getDoctorList().stream().filter(dr -> dr.getDoctorInfo()!= null && dr.getDoctorInfo().getDoctorId() != null).map(dr -> dr.getDoctorInfo().getDoctorId()).collect(Collectors.toList());
            logger.info("FrontFassQueryInstitutionDataInfo-->queryDoctorInfo collect={}",JsonUtil.toJSONString(collect));
            if (CollectionUtil.isEmpty(collect)){
                return;
            }

            int pageSize = collect.size();
            try {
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
                    hospitalDTO.setDoctorList(doctorListResultDTO.getDoctorList());
                }
            } catch (Throwable e) {
                logger.error("FrontFassQueryInstitutionDataInfo--> commonQueryDoctorList.error 执行异常,hospitalId:{}", hospitalId, e);
            } finally {
                LogSDKUtil.setTraceIdNull();
            }
        }
    }

}
