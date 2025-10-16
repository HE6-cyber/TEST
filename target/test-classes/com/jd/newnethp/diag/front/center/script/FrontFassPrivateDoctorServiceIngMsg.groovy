package com.jd.newnethp.diag.front.center.script


import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import org.apache.commons.collections.MapUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.util.CollectionUtils

import java.util.stream.Collectors

/**
 * @author zhangkai317
 * @date 2023年10月18日
 * 进行中私人医生
 */
public class FrontFassPrivateDoctorServiceIngMsg extends SingletonScript {

    @Autowired
    private MemberInfoExportRpc memberInfoExportRpc;

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object run(Binding binding){
        logger.info("FrontFassPrivateDoctorServiceIng -> run,binding:{}",JsonUtil.toJSONString(binding));
        Map<String, Object> param = (HashMap<String, Object>) binding.getVariables();
        if (MapUtils.isEmpty(param)) {
            logger.info("FrontFassPrivateDoctorServiceIng#run -> 组件缺少上下文信息param");
            return null;
        }
        logger.info("FrontFassPrivateDoctorServiceIng -> body:{}",JsonUtil.toJSONString(param));
        String userPin = param.get("pin") as String
        Long doctorId = param.get("doctorId") as Long
        if(StringUtil.isBlank(userPin) || Objects.isNull(doctorId)){
            return null
        }
        return getMsg(doctorId,userPin);
    }

    /**
     * 查私人医生服务（只查新私人医生服务）
     * @param diagInfo
     * @return
     */
    private Map<String,Object> getMsg(Long doctorId,String userPin){
        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setPatientPin(userPin);
        memberInfoQueryDTO.setDoctorId(doctorId);
        memberInfoQueryDTO.setQueryType(3);
        memberInfoQueryDTO.setMemberTypeList(Lists.newArrayList(2,4));

        //查私人医生服务
        List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        logger.info("FrontFassPrivateDoctorServiceIng memberInfoDTOS:{}", JsonUtil.toJSONString(memberInfoDTOS));
        if(CollectionUtils.isEmpty(memberInfoDTOS)){
            return null;
        }

        //服务上的患者是否删除
        List<PatientBaseInfoDTO> patientInfoList = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin)
        logger.info("FrontFassPrivateDoctorServiceIng patientInfoList:{}", JsonUtil.toJSONString(patientInfoList));
        if(CollectionUtil.isEmpty(patientInfoList)){
            return null;
        }
        Map<Long, PatientBaseInfoDTO> patientMap = patientInfoList.stream()
                .collect(Collectors.toMap(PatientBaseInfoDTO::getPatientId, patient -> patient));

        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(doctorId);
        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, nhpClientInfo);

        Date nowDate = new Date();
        List<MemberInfoDTO> memberList = memberInfoDTOS.stream().filter(memberInfoDTO -> {
            Date memberStartTime = memberInfoDTO.getMemberStartTime();
            Date memberEndTime = memberInfoDTO.getMemberEndTime();
            boolean memberEndTimeBeforeNowDate = TimeUtil.isTimeBetweenAppointTime(nowDate,memberStartTime,memberEndTime);
            // 老私人医生
            if(Objects.equals(memberInfoDTO.getMemberType(),2)){
                return memberEndTimeBeforeNowDate && memberInfoDTO.getStatus() == 1;
            }else{
                return memberEndTimeBeforeNowDate && memberInfoDTO.getStatus() == 1 && patientMap.containsKey(memberInfoDTO.getPatientId());
            }
        }).sorted(Comparator.comparing(MemberInfoDTO::getMemberEndTime)).collect(Collectors.toList());

        // 取最先到期的
        MemberInfoDTO mem = memberList.get(0);
        Map<String,Object> msgMap = Maps.newHashMap();
        msgMap.put("title",(doctorBaseInfoClientDTO.getProfessionType() == 1 ? "私人医生" : "会员服务") + "进行中");
        msgMap.put("validityPeriod","有效期至"+ DateUtil.formatDate(mem.getMemberEndTime(), "yyyy.MM.dd"));
        msgMap.put("jumpurlText","去使用")
        msgMap.put("jumpUrl",memberList.size() > 1 ? "https://m.healthjd.com/s/my/inquiry":"https://im.healthjd.com/im/?diagId="+mem.getDiagId())
        return msgMap;
    }
}
