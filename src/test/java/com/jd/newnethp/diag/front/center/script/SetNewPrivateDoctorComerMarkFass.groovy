package com.jd.newnethp.diag.front.center.script

import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.enums.DoctorServiceEnum
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceMarkDTO
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

import java.util.stream.Collectors

/**
 * 私人医生角标 做两件事
 * 1、设置进行中角标
 * 2、非医时对服务名称修改
 * author zhangshaodi
 * @date 2023/5/10 22:00
 */
class SetNewPrivateDoctorComerMarkFass extends SingletonScript{
    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;


    @Override
    Object run(Binding binding) {

        log.info("SetNewPrivateDoctorComerMarkFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            log.error("SetNewPrivateDoctorComerMarkFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> paramMap = (Map<String, Object>)paramObj;
        Object doctorDetailObject = paramMap.get("doctorDetail");
        if(Objects.isNull(doctorDetailObject)){
            log.error("SetNewPrivateDoctorComerMarkFass doctorDetail is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO)doctorDetailObject;

        Object queryDoctorDetailParamObject = paramMap.get("queryDoctorDetailParam");
        if(Objects.isNull(queryDoctorDetailParamObject)){
            log.error("SetNewPrivateDoctorComerMarkFass queryDoctorDetailParam is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        QueryDoctorDetailParam queryDoctorDetailParam = (QueryDoctorDetailParam)queryDoctorDetailParamObject;

        Object sortedServiceListObject = paramMap.get("sortedServiceList");
        if(Objects.isNull(sortedServiceListObject)){
            log.error("SetNewPrivateDoctorComerMarkFass sortedServiceList is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Collection<Services> sortedServiceList = (Collection<Services>)sortedServiceListObject;
        if (CollectionUtil.isEmpty(sortedServiceList)) {
            return sortedServiceList;
        }
        log.info("SetNewPrivateDoctorComerMarkFass->sortedServiceList={}", JsonUtil.toJSONString(sortedServiceList));

        Collection<Services> returnServiceList = new ArrayList<>();
        for (Services services : sortedServiceList) {
            Integer serviceTypeId = services.getServiceTypeId();
            Integer businessTypeId = services.getBusinessTypeId();
            if (serviceTypeId == null || businessTypeId == null) {
                log.info("SetNewPrivateDoctorComerMarkFass->serviceTypeId  or businessTypeId is null");
                continue;
            }

            if(DoctorServiceEnum.PRIVATE_DOCTOR_NEW.getServiceType().equals(services.getServiceTypeId())
                    && (DoctorServiceEnum.PRIVATE_DOCTOR_NEW.getBusinessType().equals(services.getBusinessTypeId()) ||
                    DoctorServiceEnum.PRIVATE_DOCTOR_OLD.getBusinessType().equals(services.getBusinessTypeId()))){

                //新私人医生需要判断是否是非医
                if(DoctorServiceEnum.PRIVATE_DOCTOR_NEW.getBusinessType().equals(services.getBusinessTypeId())){
                    //非医时服务名和描述要修改
                    Integer professionType = doctorDetail.getProfessionInfoList().get(0).getProfessionType();
                    if(professionType != 1){
                        services.setDesc("私人定制 长期陪伴");
                        services.setServiceTypeName("会员服务");
                    }
                }

                services.setComerMarkType(6);
                //是否有进行中的私人医生服务
                Boolean havePrivateMember = isHavePrivateMember(queryDoctorDetailParam.getPin(),queryDoctorDetailParam.getDoctorId());
                log.info("SetNewPrivateDoctorComerMarkFass havePrivateMember={}",havePrivateMember)
                if(havePrivateMember){
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("服务中"));
                }
            }
            returnServiceList.add(services);
        }
        return returnServiceList;
    }
    /**
     * 是否有进行中的私人医生服务
     * @param userPin
     * @param doctorId
     * @return
     */
    private Boolean isHavePrivateMember(String userPin,Long doctorId){
        /**
         * 判断医患pin之间是否有进行中的私人医生服务：
         * 1、有私人医生服务
         * 2、私人医生服务过期
         * 3、私人医生服务上的患者是否删除
         */

        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setPatientPin(userPin);
        memberInfoQueryDTO.setDoctorId(doctorId);
        memberInfoQueryDTO.setQueryType(3);
        List memberTypeList = new ArrayList<Integer>();
        memberTypeList.add(2);
        memberTypeList.add(4);
        memberInfoQueryDTO.setMemberTypeList(memberTypeList);

        MemberInfoExportRpc memberInfoExportRpc = SpringContextHolder.getBean("memberInfoExportRpcImpl");
        List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        if(CollectionUtil.isEmpty(memberInfoDTOS)){
            return false;
        }

        List<PatientBaseInfoDTO> patientInfoList = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin)
        logger.info("SetNewPrivateDoctorComerMarkFass->isHavePrivateMember, patientInfoList:{}", JsonUtil.toJSONString(patientInfoList));
        if(CollectionUtil.isEmpty(patientInfoList)){
            return null;
        }
        Map<Long, PatientBaseInfoDTO> patientMap = patientInfoList.stream()
                .collect(Collectors.toMap(PatientBaseInfoDTO::getPatientId, patient -> patient));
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

        return CollectionUtil.isNotEmpty(memberList);
    }
}
