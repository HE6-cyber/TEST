package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 医生查询
 * @author zhangkai317
 * @data 2024年12月22日
 */
public class SubmitOrderCardQueryDoctorInfoAndServiceScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryDoctorInfoAndServiceScript.class);
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Long doctorId = paramVal.getDoctorId();
        if(Objects.isNull(doctorId)){
            return null;
        }
        DoctorDetailClientParam queryDoctorDetailParam = new DoctorDetailClientParam();
        queryDoctorDetailParam.setDoctorId(doctorId);
        queryDoctorDetailParam.setStatus(-1);
        queryDoctorDetailParam.setTenantId("JD8888");
        queryDoctorDetailParam.setOnSellStatus(Boolean.TRUE);
        queryDoctorDetailParam.setBusinessTypeList(Lists.newArrayList(0));
        Map<String,Object> result = Maps.newConcurrentMap();
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(queryDoctorDetailParam);
        if(Objects.isNull(doctorInfoDetailClientDTO)){
            return null;
        }
        List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
        if(CollectionUtil.isEmpty(doctorServiceInfoClientDTO)){
            return null;
        }
        // 如果入参传入了skuId则按照skuId
        Map<String, DoctorServiceInfoClientDTO> doctorInfoDetailServiceMap;
        Map<String, DoctorServiceInfoClientDTO> doctorInfoDetailServiceOfSkuMap;
        if(Objects.nonNull(paramVal.getSkuId())){
            doctorInfoDetailServiceMap = doctorServiceInfoClientDTO.stream()
                    .filter(d -> Objects.equals(d.getSkuId(), paramVal.getSkuId()))
                    .collect(Collectors.
                            toMap(sku -> sku.getServiceTypeId() + "_" + sku.getBusinessTypeId() + "_" + sku.getSceneCode(), Function.identity(),(existing, replacement) -> existing));
            doctorInfoDetailServiceOfSkuMap = doctorServiceInfoClientDTO.stream()
                    .filter(d -> Objects.equals(d.getSkuId(), paramVal.getSkuId()))
                    .collect(Collectors.
                            toMap(sku -> String.valueOf(sku.getSkuId()), Function.identity()));
        }else{
            doctorInfoDetailServiceMap = doctorServiceInfoClientDTO.stream()
                    .collect(Collectors.
                            toMap(sku -> sku.getServiceTypeId() + "_" + sku.getBusinessTypeId() + "_" + sku.getSceneCode(), Function.identity(),(existing, replacement) -> existing));
            doctorInfoDetailServiceOfSkuMap = doctorServiceInfoClientDTO.stream()
                    .collect(Collectors.
                            toMap(sku -> String.valueOf(sku.getSkuId()), Function.identity()));
        }
        doctorInfoDetailClientDTO.setDoctorServiceInfoClientDTO(null);
        if(MapUtils.isEmpty(doctorInfoDetailServiceMap) || MapUtils.isEmpty(doctorInfoDetailServiceOfSkuMap)){
            return null;
        }
        result.put("doctorInfoDetail",doctorInfoDetailClientDTO);
        result.put("doctorInfoDetailServiceMap",doctorInfoDetailServiceMap);
        result.put("doctorInfoDetailServiceOfSkuMap",doctorInfoDetailServiceOfSkuMap);
        return result;
    }
}
