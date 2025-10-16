package com.jd.newnethp.diag.front.center.script.doctorphoneservice;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.dto.QueryDoctorPhoneDiagServiceParam;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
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

public class FrontFassQueryDoctorPhoneServiceBusinessType1 extends SingletonScript {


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
        propMap.put(8002002,145265192337441L);
        // 月度会员
        propMap.put(8002001,137322654859297L);
    }
    /**
     * 医生id
     */
    private static final Integer DOCTOR_TYPE = 33;

    private static final Integer SERVICE_TYPE = 3;

    private static final Integer BUSINESS_TYPE = 0;

    private static final String SCENE_CODE = "privateDoctorNew";


    @Override
    public Object run(Binding binding) {
        Map<String,Object> result = Maps.newHashMap();
        logger.info("FrontFassQueryDoctorPhoneServiceBusinessType1-->run,param:{}", JsonUtil.toJSONString(binding));
        QueryDoctorPhoneDiagServiceParam queryDoctorPhoneDiagServiceParam = (QueryDoctorPhoneDiagServiceParam) binding.getProperty("param");
        logger.info("FrontFassQueryDoctorPhoneServiceBusinessType1-->run,param:{}", JsonUtil.toJSONString(queryDoctorPhoneDiagServiceParam));
        UserBeneficialDTO userBeneficialDTO = (UserBeneficialDTO)binding.getVariable("userBeneficialDTO");
        if(Objects.isNull(userBeneficialDTO)){
            userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(queryDoctorPhoneDiagServiceParam.getUserPin(), Long.valueOf(queryDoctorPhoneDiagServiceParam.getBeneficialId()));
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
        Long phoneLength = Objects.isNull(propMap.get(memberType)) ? 137322654859297L : propMap.get(memberType);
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
        doctorPhoneDiagDTO.setBusinessScene(498); //普通电话问诊服务
        doctorPhoneDiagDTO.setServiceLength(minute);
        doctorPhoneDiagDTO.setServiceDesc("一次通话服务，最长" + minuteStr + "分钟");
        doctorPhoneDiagDTO.setBeneficialId(String.valueOf(queryDoctorPhoneDiagServiceParam.getBeneficialId()));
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
        scheduleClientParam.setOriginOrgId(String.valueOf(queryDoctorPhoneDiagServiceParam.getDoctorId()));
        scheduleClientParam.setToken("ab321d");
        scheduleClientParam.setItemType(3);
        scheduleClientParam.setTenantId(queryDoctorPhoneDiagServiceParam.getTenantType());
        scheduleClientParam.setOriginItemId(String.valueOf(queryDoctorPhoneDiagServiceParam.getBeneficialId()));
        scheduleClientParam.setUserPin(queryDoctorPhoneDiagServiceParam.getUserPin());

        List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS = null;
//        List<String> userPinList = Lists.newArrayList("jd_FXrzlszQLXiP","18560623019_p","jd_489bc8e5605a6","hyfront001035",
//                "hyxinren038","lihongdou88");
//        userPinList.add("1012651198_m");
//        if (userPinList.contains(queryDoctorPhoneDiagServiceParam.getUserPin())) {
        scheduleTemplateClientDTOS = scheduleTemplateExportClientRpc.queryScheduleTemplateUsefulMerged(buildScheduleMergedClientParam(queryDoctorPhoneDiagServiceParam));
//        }else {
//            scheduleTemplateClientDTOS = scheduleTemplateExportClientRpc.queryPrivateDoctorScheduleTemplate(scheduleClientParam);
//        }
        String recentlySchedule = scheduleTemplateService.baseRecentlySchedule(scheduleTemplateClientDTOS,minute);
        doctorPhoneDiagDTO.setRecentlySchedule(recentlySchedule);
        doctorPhoneDiagDTOS.add(doctorPhoneDiagDTO);
        result.put("result",doctorPhoneDiagDTOS);
        return result;
    }

    private ScheduleMergedClientParam buildScheduleMergedClientParam(QueryDoctorPhoneDiagServiceParam queryDoctorPhoneDiagServiceParam) {
        // 获取排班信息 获取最近可预约时间
        ScheduleMergedClientParam scheduleClientParam = new ScheduleMergedClientParam();
        LocalDateTime todayZero = LocalDateTime.now().with(LocalTime.MIN);
        Date formDay = Date.from(todayZero.atZone(ZoneId.systemDefault()).toInstant());
        scheduleClientParam.setFromDay(formDay);
        scheduleClientParam.setBusinessTypeId(1102); // 医生端需要传的  电话问诊业务类型  固定1102
        // 返回的时间是7天的  从选择的时间加7天 就是结束的时间
        Date toDate = DateUtil.addDays(formDay, 7);
        scheduleClientParam.setToDay(toDate);
        scheduleClientParam.setOriginOrgId(String.valueOf(queryDoctorPhoneDiagServiceParam.getDoctorId()));
        scheduleClientParam.setToken("ab321d");
        scheduleClientParam.setItemType(3);
        scheduleClientParam.setTenantId(queryDoctorPhoneDiagServiceParam.getTenantType());
        scheduleClientParam.setOriginItemId(String.valueOf(queryDoctorPhoneDiagServiceParam.getBeneficialId()));
        scheduleClientParam.setUserPin(queryDoctorPhoneDiagServiceParam.getUserPin());
        //1、查询私人医生排班
        scheduleClientParam.setScheduleType(1);
        return scheduleClientParam;
    }
}
