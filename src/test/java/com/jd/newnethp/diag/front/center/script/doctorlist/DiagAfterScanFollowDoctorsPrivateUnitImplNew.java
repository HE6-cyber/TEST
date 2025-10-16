package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.DiagRelationDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 私人医生处理
 * @author zhangkai317
 * @data 2023年04月24日16:38:59
 */
public class DiagAfterScanFollowDoctorsPrivateUnitImplNew extends SingletonScript {
    @Autowired
    private MemberInfoExportRpc memberInfoExportRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("DiagAfterScanFollowDoctorsPrivateUnitImplNew--> 私人医生处理");

        CallerInfo callerInfoUnit = UmpUtil.getInstance().start("doctor_list_frame_faas_diagAfterScanFollowDoctorsPrivateUnit");
        // 入参
        DoctorListSearchSupportDTO doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
        try{
            // 原始医生数据
            Map<Long, DoctorDetailInfoDTO> doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
            if(StringUtil.isBlank(doctorListSearchSuppor.getPin())){
                return null;
            }
            // 获取所有的医生ids
            List<Long> doctorIds = new ArrayList<>(doctorInfoMap.keySet());
            // 查询老私人医生
            Map<String, Object> paramContext = doctorListSearchSuppor.getParamContext();
            return this.getPrivateDoctor(paramContext,doctorListSearchSuppor.getPin(),doctorIds);
        }catch (Exception e){
            UmpUtil.getInstance().error(callerInfoUnit);
        }finally {
            UmpUtil.getInstance().end(callerInfoUnit);
        }
        return null;
    }

    private Map<String,Map<String,Object>> getPrivateDoctor(Map<String, Object> paramContext,String patientPin,List<Long> doctorIdList){

        if(MapUtils.isEmpty(paramContext)){
            return null;
        }
        Map<Long, DiagRelationDTO> doctorDiagRelationMap = (Map<Long, DiagRelationDTO>)paramContext.get("doctorDiagRelationMap");
        if(MapUtils.isEmpty(doctorDiagRelationMap)){
            return null;
        }

        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(patientPin);

        if(CollectionUtil.isEmpty(intHosPatientInfoDTOS)){
            return null;
        }

        Set<Long> patientIds = intHosPatientInfoDTOS.stream()
                .map(IntHosPatientInfoDTO::getPatientId)
                .collect(Collectors.toSet());
        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setQueryType(5);
        memberInfoQueryDTO.setPatientPin(patientPin);
        memberInfoQueryDTO.setDoctorIdList(doctorIdList);
        memberInfoQueryDTO.setMemberTypeList(Lists.newArrayList(2,4));
        List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);

        if(CollectionUtil.isEmpty(memberInfoDTOS)){
            return null;
        }
        Map<Long, List<MemberInfoDTO>> memberInfoDTODoctorPinMap = new HashMap<>();
        memberInfoDTOS.stream()
                .sorted(Comparator.comparing(MemberInfoDTO::getMemberEndTime))
                .forEach(memberInfoDTO ->
                        memberInfoDTODoctorPinMap.computeIfAbsent(memberInfoDTO.getDoctorId(), k -> new ArrayList<>())
                                .add(memberInfoDTO)
                );

        logger.info("DiagAfterScanFollowDoctorsPrivateUnitImplNew->getPrivateDoctor,memberInfoDTODoctorPinMap:{}",JsonUtil.toJSONString(memberInfoDTODoctorPinMap));
        Map<String,Map<String,Object>> memberInfoDTODoctorIdMap = Maps.newHashMap();
        Date date = new Date();
        // 处理map
        doctorDiagRelationMap.values().forEach(d -> {
            List<MemberInfoDTO> memberInfoDTO = memberInfoDTODoctorPinMap.get(d.getDoctorId());
            if (CollectionUtil.isNotEmpty(memberInfoDTO)) {
                memberInfoDTO.stream()
                        .filter(mem -> mem.getMemberStartTime().getTime() <= date.getTime() &&
                                mem.getMemberEndTime().getTime() >= date.getTime() &&
                                Objects.equals(d.getDoctorPin(), mem.getDoctorPin()) &&
                                patientIds.contains(mem.getPatientId()))
                        .findFirst()
                        .ifPresent(mem -> {
                            Map<String, Object> dataMap = Maps.newHashMap();
                            dataMap.put("isPrivateDoctor", true);
                            dataMap.put("createTime", mem.getMemberStartTime());
                            dataMap.put("privateDoctorImage", "https://img14.360buyimg.com/imagetools/jfs/t1/65840/33/26567/2395/645a39c9F8242a21f/d8313a63b36ee9e2.png");
                            dataMap.put("expiryDateText", "有效期至："+DateUtil.formatDate(mem.getMemberEndTime(), "yyyy.MM.dd"));
                            memberInfoDTODoctorIdMap.put(String.valueOf(d.getDoctorId()), dataMap);
                        });
            }
        });

        logger.info("DiagAfterScanFollowDoctorsPrivateUnitImplNew->getPrivateDoctor,memberInfoDTODoctorIdMap:{}", JsonUtil.toJSONString(memberInfoDTODoctorIdMap));
        return memberInfoDTODoctorIdMap;
    }
}
