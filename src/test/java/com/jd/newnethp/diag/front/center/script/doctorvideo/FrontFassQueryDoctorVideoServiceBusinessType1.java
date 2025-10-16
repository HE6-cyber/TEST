package com.jd.newnethp.diag.front.center.script.doctorvideo;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scheduletemplate.ScheduleTemplateExportClientRpc;
import com.jd.newnethp.diag.front.center.service.scheduletemplate.ScheduleTemplateService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jdh.nethp.schedule.client.domain.PersonalDoctorScheduleClientParam;
import com.jdh.nethp.schedule.client.domain.ScheduleMergedClientParam;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateClientDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

public class FrontFassQueryDoctorVideoServiceBusinessType1 extends SingletonScript {


    @Autowired
    private ScheduleTemplateExportClientRpc scheduleTemplateExportClientRpc;

    @Autowired
    private ScheduleTemplateService scheduleTemplateService;

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;


    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    private static final Map<Integer,Long> propMap = Maps.newHashMap();

    static {
        // 次卡
        propMap.put(8002002,145265404149793L);
        // 月度会员
        propMap.put(8002001,137322354966561L);
    }
    /**
     * 医生id
     */
    private static final Integer DOCTOR_TYPE = 33;

    private static final Integer SERVICE_TYPE = 2;

    private static final Integer BUSINESS_TYPE = 0;

    private static final String SCENE_CODE = "privateDoctorNew";
    @Override
    public Object run(Binding binding) {
        Map<String,Object> result = Maps.newHashMap();
        logger.info("FrontFassQueryDoctorVideoServiceBusinessType1-->run,param:{}", JsonUtil.toJSONString(binding));
        DoctorServiceParam doctorServiceParam = (DoctorServiceParam) binding.getProperty("param");
        logger.info("FrontFassQueryDoctorVideoServiceBusinessType1-->run,param:{}", JsonUtil.toJSONString(doctorServiceParam));
        UserBeneficialDTO userBeneficialDTO = (UserBeneficialDTO)binding.getVariable("userBeneficialDTO");
        if(Objects.isNull(userBeneficialDTO)){
            userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(doctorServiceParam.getUserPin(), doctorServiceParam.getBeneficialId());
        }
        if(Objects.isNull(userBeneficialDTO)){
            return result;
        }
        if(!Objects.equals(userBeneficialDTO.getBeneficialProvider(),208)){
            return result;
        }
        List<RightPropsRelationDTO> rightProps = userBeneficialDTO.getRightProps();
        if(CollectionUtil.isEmpty(rightProps)){
            return result;
        }
        Integer memberType = userBeneficialDTO.getServicePackageTypeVersion();
        if(Objects.isNull(memberType)){
            memberType = 8002001;
        }
        Long phoneLength = Objects.isNull(propMap.get(memberType)) ? 137322354966561L : propMap.get(memberType);
        RightPropsRelationDTO rightPropsRelationDTO = rightProps.stream()
                .filter(r -> Objects.equals(r.getPropId(), phoneLength))
                .findFirst()
                .orElse(null);
        if(Objects.isNull(rightPropsRelationDTO)){
            return result;
        }

        DoctorSKUDTO virtualDoctorSku = doctorInfoForSearchExportServiceRpc.getVirtualDoctorSku(DOCTOR_TYPE, SERVICE_TYPE, BUSINESS_TYPE, SCENE_CODE);
        // 获取时长
        String minuteStr = rightPropsRelationDTO.getPropvalueName();
        Integer minute = Integer.valueOf(minuteStr);
        List<DoctorPhoneDiagDTO> doctorPhoneDiagDTOS = new ArrayList<>();
        DoctorPhoneDiagDTO doctorPhoneDiagDTO = new DoctorPhoneDiagDTO();
        doctorPhoneDiagDTO.setSkuId(virtualDoctorSku.getSkuId());
        doctorPhoneDiagDTO.setPrice(BigDecimal.ZERO);
        doctorPhoneDiagDTO.setPayPrice(BigDecimal.ZERO);
        doctorPhoneDiagDTO.setBusinessScene(499); //普通电话问诊服务
        doctorPhoneDiagDTO.setServiceLength(minute);
        doctorPhoneDiagDTO.setServiceDesc("一次视频服务，最长" + minuteStr + "分钟");
        doctorPhoneDiagDTO.setBeneficialId(String.valueOf(doctorServiceParam.getBeneficialId()));
        doctorPhoneDiagDTO.setPrivateDoctorParentOrderId(String.valueOf(userBeneficialDTO.getOrderId()));
        doctorPhoneDiagDTO.setPrivateDoctorPatientId(userBeneficialDTO.getVicePin());
        Map<String,Object> operationTypes = Maps.newHashMap();
        operationTypes.put("hideCoupon",1);
        operationTypes.put("deletePatientJump",1);
        doctorPhoneDiagDTO.setOperationTypes(operationTypes);
        // 获取排班信息 获取最近可预约时间
        PersonalDoctorScheduleClientParam scheduleClientParam = new PersonalDoctorScheduleClientParam();
        LocalDateTime todayZero = LocalDateTime.now().with(LocalTime.MIN);
        Date formDay = Date.from(todayZero.atZone(ZoneId.systemDefault()).toInstant());
        scheduleClientParam.setFromDay(formDay);
        scheduleClientParam.setBusinessTypeId(1102); // 医生端需要传的  电话问诊业务类型  固定1102
        // 返回的时间是7天的  从选择的时间加7天 就是结束的时间
        Date toDate = DateUtil.addDays(formDay, 7);
        scheduleClientParam.setToDay(toDate);
        scheduleClientParam.setOriginOrgId(String.valueOf(doctorServiceParam.getDoctorId()));
        scheduleClientParam.setToken("ab321d");
        scheduleClientParam.setItemType(2);
        scheduleClientParam.setTenantId(StringUtil.isNotBlank(doctorServiceParam.getTenantId()) ? doctorServiceParam.getTenantId(): "JD8888");
        scheduleClientParam.setOriginItemId(String.valueOf(doctorServiceParam.getBeneficialId()));
        scheduleClientParam.setUserPin(doctorServiceParam.getUserPin());
        List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS = null;
//        List<String> userPinList = new ArrayList<>();
//        userPinList.add("1012651198_m");
//        if (userPinList.contains(doctorServiceParam.getUserPin())) {
        scheduleTemplateClientDTOS = scheduleTemplateExportClientRpc.queryScheduleTemplateUsefulMerged(buildScheduleMergedClientParam(doctorServiceParam));
//        }else {
//            scheduleTemplateClientDTOS = scheduleTemplateExportClientRpc.queryPrivateDoctorScheduleTemplate(scheduleClientParam);
//        }
        String recentlySchedule = scheduleTemplateService.baseRecentlySchedule(scheduleTemplateClientDTOS,minute);
        doctorPhoneDiagDTO.setRecentlySchedule(recentlySchedule);
        doctorPhoneDiagDTOS.add(doctorPhoneDiagDTO);
        result.put("result",doctorPhoneDiagDTOS);
        return result;
    }

    private ScheduleMergedClientParam buildScheduleMergedClientParam(DoctorServiceParam doctorServiceParam) {
        // 获取排班信息 获取最近可预约时间
        ScheduleMergedClientParam scheduleClientParam = new ScheduleMergedClientParam();
        LocalDateTime todayZero = LocalDateTime.now().with(LocalTime.MIN);
        Date formDay = Date.from(todayZero.atZone(ZoneId.systemDefault()).toInstant());
        scheduleClientParam.setFromDay(formDay);
        scheduleClientParam.setBusinessTypeId(1102); // 医生端需要传的  电话问诊业务类型  固定1102
        // 返回的时间是7天的  从选择的时间加7天 就是结束的时间
        Date toDate = DateUtil.addDays(formDay, 7);
        scheduleClientParam.setToDay(toDate);
        scheduleClientParam.setOriginOrgId(String.valueOf(doctorServiceParam.getDoctorId()));
        scheduleClientParam.setToken("ab321d");
        scheduleClientParam.setItemType(2);
        scheduleClientParam.setTenantId(StringUtil.isNotBlank(doctorServiceParam.getTenantId()) ? doctorServiceParam.getTenantId(): "JD8888");
        scheduleClientParam.setOriginItemId(String.valueOf(doctorServiceParam.getBeneficialId()));
        scheduleClientParam.setUserPin(doctorServiceParam.getUserPin());
        //1、查询私人医生排班
        scheduleClientParam.setScheduleType(1);
        return scheduleClientParam;
    }
}
