package com.jd.newnethp.diag.front.center.service.patient.hospital.impl;

import com.jd.healthy.hospital.jsf.DoctorServiceJsf;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.open.platform.spi.hospital.HospitalService;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.enums.VenderServiceNameEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.hospital.dto.*;
import com.jd.newnethp.diag.front.center.service.patient.hospital.PrivateDoctorInfoService;
import com.jd.newnethp.diag.front.center.service.patient.hospital.enums.ApwEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.standard.DoctorServicesDTO;
import com.jd.pop.nethp.base.export.dto.standard.HospitalDoctorDTO;
import com.jd.pop.nethp.base.export.dto.standard.HospitalDoctorServicesDTO;
import com.jd.pop.nethp.base.export.param.standard.DoctorQueryParam;
import com.jd.pop.nethp.base.export.service.standard.HospitalDoctorExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 私域医生相关信息Service
 *
 * @author madekai
 * @date 2020-02-13 14:43
 */
@Service
public class PrivateDoctorInfoServiceImpl implements PrivateDoctorInfoService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private HospitalService hospitalService;

    @Resource
    private HospitalDoctorExportService hospitalDoctorExportService;

    @Resource
    private DoctorServiceJsf doctorServiceJsf;

    @Resource
    private DuccUtil duccUtil;

    private String[] weekDays = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
    /**
     * 上架状态
     */
    private final static Integer ON_SELL=8;

    @Override
    @JProfiler(jKey = "newnethp.diag.front.center.service.patient.hospital.impl.PrivateDoctorInfoServiceImpl.getDoctorHospitalDoctorByVender", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorDetailDTO getDoctorHospitalDoctorByVender(Long doctorId, Long venderId) {
        logger.info("PrivateDoctorInfoServiceImpl->getDoctorHospitalDoctorServicesDTO,入参doctorId={},venderId={}", doctorId, venderId);
        JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo("newnethp.diag.front.center.service.patient.hospital.impl.PrivateDoctorInfoServiceImpl.getDoctorHospitalDoctorByVender", null);
        JsfResult<HospitalDoctorServicesDTO> jsfResult = hospitalDoctorExportService.getDetailByDoctorId( venderId, doctorId,jsfClientInfo);
        logger.info("PrivateDoctorInfoServiceImpl->getDoctorHospitalDoctorServicesDTO,结果doctorId={},jsfResult={}", doctorId, JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess()) {
            return toPrivateDoctorDetail(jsfResult.getData(),venderId);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp.diag.front.center.service.patient.hospital.impl.PrivateDoctorInfoServiceImpl.queryRegistration", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map queryRegistration(Long doctorId, Long secondDepartmentId) {
        Map map = new HashMap();
        map.put("doctorId", doctorId);
        map.put("departmentId",secondDepartmentId);
        logger.info("DoctorServiceImpl->queryRegistration,before,doctorId:{},request:{}", doctorId, JsonUtil.toJSONString(map));
        com.jd.medicine.b2c.base.export.domain.JsfResult<Map<String, Object>> result = doctorServiceJsf.visitScheduleById(map);
        logger.info("DoctorServiceImpl->queryRegistration,after:{}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() == null || result.getData().size() == 0) {
            logger.info("DoctorServiceImpl->queryRegistration,查询失败!");
            throw new BusinessException(AppBusinessErrorCode.QUERY_REGISTRATION_ERROR);
        }
        return result.getData();
    }

    @Override
    public VisitScheduleResultDTO getVisitSchedule(Long venderId, Long doctorId, Long deptId) {
        //排班开始日期、结束日期由ducc控制？
        Integer scheduleDays = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DUCC_KEY_ANDING_DOCTOR_SCHEDULE_DAYS, 13);
        String startDate = DateUtil.getDate();
        String endDate = DateUtil.formatDate(DateUtil.addDays(new Date(), scheduleDays), "yyyy-MM-dd");
        logger.info("PrivateDoctorInfoServiceImpl-->getVisitSchedule,venderId:{} doctorId:{} deptId:{} startDate:{} endDate:{}", venderId, doctorId, deptId, startDate, endDate);
        Result<String> result = hospitalService.getVisitSchedule(venderId, deptId, doctorId, startDate, endDate);
        logger.info("PrivateDoctorInfoServiceImpl-->getVisitSchedule,result:{}", JsonUtil.toJSONString(result));
        if (result == null || !result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) || StringUtil.isBlank(result.getData())) {
            return null;
        }
        VisitScheduleResultDTO visitScheduleResultDTO = JsonUtil.parseObject(result.getData(), VisitScheduleResultDTO.class);
        if(CollectionUtil.isEmpty(visitScheduleResultDTO.getVisitSchedules())){
            return null;
        }
        Map<String, VisitScheduleDTO> visitScheduleMap = buildVisitScheduleMap(doctorId, deptId, scheduleDays);
        for(VisitScheduleDTO visitScheduleDTO:visitScheduleResultDTO.getVisitSchedules()){
            VisitScheduleDTO visitSchedule = visitScheduleMap.get(visitScheduleDTO.getVisitDate());
            visitSchedule.setHasSchedule((visitSchedule.getHasSchedule() == 1 || visitScheduleDTO.getHasSchedule() == 1) ? 1 : 0);
            if (StringUtil.isNotEmpty(visitScheduleDTO.getVisitCode())) {
                visitSchedule.setVisitCode(visitSchedule.getVisitCode().concat(StringUtil.isEmpty(visitSchedule.getVisitCode()) ? "" : ",").concat(visitScheduleDTO.getVisitCode()));
            }
            visitSchedule.setRemainNum(visitSchedule.getRemainNum() + (visitScheduleDTO.getRemainNum() == null ? 0 : visitScheduleDTO.getRemainNum()));
        }
        visitScheduleResultDTO.setVisitSchedules(new ArrayList<>(visitScheduleMap.values()));
        return visitScheduleResultDTO;
    }

    @Override
    public VisitPeriodResultDTO getVisitPeriod(Long venderId, String visitCode, String visitDate) {
        String[] visitCodeArray = visitCode.split(",");
        VisitPeriodResultDTO visitPeriodResultDTO = new VisitPeriodResultDTO();
        visitPeriodResultDTO.setVisitCode(visitCode);
        visitPeriodResultDTO.setVisitDate(visitDate);
        for (String code : visitCodeArray) {
            logger.info("PrivateDoctorInfoServiceImpl-->getVisitPeriod,visitCode:{}", code);
            Result<String> result = hospitalService.selectVisitPeriod(venderId, code, visitDate, null);
            logger.info("PrivateDoctorInfoServiceImpl-->getVisitPeriod,result:{}", JsonUtil.toJSONString(result));
            if (result == null || !result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) || StringUtil.isBlank(result.getData())) {
                continue;
            }
            VisitPeriodResultDTO visitPeriodResult = JsonUtil.parseObject(result.getData(), VisitPeriodResultDTO.class);
            if(CollectionUtil.isEmpty(visitPeriodResult.getPeriod())){
                continue;
            }
            transferVisitPeriodResult(visitPeriodResult, code);
            if (visitPeriodResultDTO.getPeriod() == null) {
                visitPeriodResultDTO.setPeriod(visitPeriodResult.getPeriod());
            } else {
                List<VisitPeriodDTO> visitPeriodList = visitPeriodResultDTO.getPeriod();
                visitPeriodList.addAll(visitPeriodResult.getPeriod());
            }
        }
        return sortVisitPeriodResult(visitPeriodResultDTO);
    }

    @Override
    public DoctorVenderDTO getDoctorVenderBySkuId(Long skuId) {
        JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo("newnethp.diag.front.center.service.patient.hospital.impl.PrivateDoctorInfoServiceImpl.getDoctorVenderBySkuId", null);
        DoctorQueryParam doctorQueryParam = new DoctorQueryParam();
        doctorQueryParam.setSkuId(skuId);
        logger.info("PrivateDoctorInfoServiceImpl-->getDoctorInfoWithService,doctorQueryParam:{}", JsonUtil.toJSONString(doctorQueryParam));
        JsfResult<HospitalDoctorDTO> jsfResult = hospitalDoctorExportService.getDoctorInfoWithService(doctorQueryParam, jsfClientInfo);
        logger.info("PrivateDoctorInfoServiceImpl->getDoctorInfoWithService,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess() && jsfResult.getData() != null) {
            return toDoctorVenderDTO(jsfResult.getData());
        }
        return null;
    }

    private DoctorVenderDTO toDoctorVenderDTO(HospitalDoctorDTO hospitalDoctorDTO){
        DoctorVenderDTO doctorVenderDTO = new DoctorVenderDTO();
        doctorVenderDTO.setDoctorId(hospitalDoctorDTO.getDoctorId());
        doctorVenderDTO.setVenderId(hospitalDoctorDTO.getVenderId());
        doctorVenderDTO.setProductCode("SYHNZY");
        return doctorVenderDTO;
    }

    /**
     * 私域
     * 主数据医生详情与export接口出参转换
     *
     * @param dto
     * @return
     */
    private DoctorDetailDTO toPrivateDoctorDetail(HospitalDoctorServicesDTO dto,Long venderId) {
        if (dto == null) {
            return null;
        }

        List<DoctorServicesDTO> doctorServicesDTOS = dto.getDoctorServicesDTOS();
        DoctorServicesDTO firstDto = new DoctorServicesDTO();
        if (doctorServicesDTOS != null && doctorServicesDTOS.size() > 0) {
            firstDto = doctorServicesDTOS.get(0);
        }

        DoctorDetailDTO doctor = new DoctorDetailDTO();
        doctor.setDescription(dto.getIntro());
        //doctor.setFrom(dto.getHospitalGradeName());
        doctor.setHospitalName(dto.getHospitalName());
        doctor.setImageUrl(dto.getHeadPic());
        //doctor.setIsFanzhenfeiStr(isFanzhenfeiStr);
        doctor.setName(dto.getName());
        doctor.setPefer(dto.getGoodAt());
        doctor.setPrice(firstDto.getSkuPrice() != null ? firstDto.getSkuPrice().toString() : null);
        doctor.setSectionName(dto.getSecondDepartmentName());
        //私域没有名医的概念
        doctor.setStar(false);
        doctor.setTeacherId(dto.getDoctorId());
        doctor.setTeacherTitle(dto.getTitleName());
        doctor.setTeamId(dto.getHospitalId());
        try {
            doctor.setSecondDepartId(Long.valueOf(dto.getSecondDepartmentId()));
        } catch (Exception e) {
            logger.info("DoctorServiceImpl->toPrivateDoctorDetail,医生二级科室为空!");
        }

        doctor.setSecondDepartName(dto.getSecondDepartmentName());

        //补全北京cf文档的字段
        doctor.setDoctorSex(dto.getGender()+"");
        doctor.setDoctorHeadPic(dto.getHeadPic());
        doctor.setDoctorTitleId(dto.getTitleId());
        doctor.setHospitalId(dto.getHospitalId());
        doctor.setHospitalGradeId(dto.getHospitalGradeId());
        doctor.setHospitalGradeName(dto.getHospitalGradeName());
        doctor.setDepartmentId(dto.getFirstDepartmentId());
        //私域没有名医的概念
        doctor.setFamous(false);
        doctor.setPatientEvaluationRate(dto.getPatientEvaluationRate());
        doctor.setReceivePatientNum(dto.getReceivePatientNum());
        doctor.setAverageResponseTime(dto.getAverageResponseTime());

        List<Services> sersList = new ArrayList<>();
        doctor.setServiceList(sersList);
        if (doctorServicesDTOS != null) {
            for (DoctorServicesDTO item : doctorServicesDTOS) {
                try {
                    if (!item.getOnsellStatus().equals(ON_SELL)) {
                        continue;
                    }
                    Services sers = new Services();
                    sers.setCurrentPrice(item.getSkuPrice() != null ? item.getSkuPrice().toString() : null);
                    sers.setJdPrice(item.getSkuPrice().toString());
                    sers.setServiceTypeId(Integer.valueOf(item.getServiceType()));
                    sers.setServiceTypeName(ServiceTypeEnum.getNameFromId(Integer.valueOf(item.getServiceType())));
                    sers.setSkuId(item.getSkuId());
                    sers.setBusinessTypeId(item.getBusinessType());
                    sers.setSkuImg(item.getSkuImg());
                    sers.setSkuName(item.getSkuName());
                    sers.setOriginPrice(item.getOriginPrice() == null ? null : item.getOriginPrice().toString());
                    sers.setServiceName(getServiceName(item));
                    if (VenderIdEnum.HNZYY.getId().equals(venderId)){
                        sers.setLimitTime(3);
                    }
                    sers.setOnSellStatus(Integer.valueOf(item.getOnsellStatus()));
                    sersList.add(sers);
                } catch (Exception e) {
                    logger.info("DoctorServiceImpl->toPrivateDoctorDetail,该item规划错误!item:{}",JsonUtil.toJSONString(item));
                }
            }
        }
        addDiagTypeAndTime(sersList);
        return doctor;
    }


    /**
     * 添加问诊类型名称 和时长
     *
     * @param services
     * @return
     */
    private List<Services> addDiagTypeAndTime(List<Services> services){
        if (CollectionUtils.isEmpty(services)){
            return services;
        }
        for (Services service : services) {
            if(service.getServiceTypeId() == null || service.getBusinessTypeId() == null){
                continue;
            }
            DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromSerAndBusType(service.getServiceTypeId(), service.getBusinessTypeId());
            if(diagTypeEnum == null){
                continue;
            }
            service.setDiagTypeName(diagTypeEnum.getAlias());
            if(StringUtils.isEmpty(service.getDiagTime())) {
                if (diagTypeEnum.getId().equals(DiagTypeEnum.IMAGE_TEXT_COMMON.getId())) {
                    // 图文
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_IMAGE_TEXT));
                }
                if (diagTypeEnum.getId().equals(DiagTypeEnum.PHONE.getId())) {
                    // 电话
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_PHONE));
                }
                if (diagTypeEnum.getId().equals(DiagTypeEnum.VIDEO.getId())) {
                    // 视频
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_VIDEO));
                }
                if (diagTypeEnum.getId().equals(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId())) {
                    // 专家团队
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_EXPERT_TEAM));
                }
                if (diagTypeEnum.getId().equals(DiagTypeEnum.PLUS_SIGN_DIAG.getId())) {
                    // 预约加号
                    service.setDiagTime(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.LIVER_PLUS_SIGN));
                }
            }
        }
        return services;
    }

    private String getServiceName(DoctorServicesDTO doctorServicesDTO) {
        VenderServiceNameEnum venderServiceNameEnum = VenderServiceNameEnum.fromParam(doctorServicesDTO.getVenderId(), doctorServicesDTO.getServiceType(), doctorServicesDTO.getBusinessType());
        if (venderServiceNameEnum != null) {
            return venderServiceNameEnum.getServiceName();
        }
        ServiceTypeEnum serviceTypeEnum = ServiceTypeEnum.fromId(doctorServicesDTO.getServiceType());
        if (serviceTypeEnum != null) {
            return serviceTypeEnum.getName();
        }
        return null;
    }

    private Map<String, VisitScheduleDTO> buildVisitScheduleMap(Long doctorId, Long deptId,Integer scheduleDays) {
        Date now = new Date();
        Map<String, VisitScheduleDTO> map = new LinkedHashMap<>();
        for (int i = 0; i <= scheduleDays; i++) {
            Date date = DateUtil.addDays(now, i);
            String visitDate = DateUtil.formatDate(date, "yyyy-MM-dd");
            String formatedVisitDate = DateUtil.formatDate(date, "M/dd");

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            String weekDay = weekDays[calendar.get(Calendar.DAY_OF_WEEK) - 1];

            VisitScheduleDTO visitScheduleDTO = new VisitScheduleDTO();
            visitScheduleDTO.setDeptId(deptId);
            visitScheduleDTO.setDoctorId(doctorId);
            visitScheduleDTO.setHasSchedule(0);
            visitScheduleDTO.setVisitDate(visitDate);
            visitScheduleDTO.setFormatedVisitDate(formatedVisitDate);
            visitScheduleDTO.setWeekDay(weekDay);
            visitScheduleDTO.setRemainNum(0);
            visitScheduleDTO.setVisitCode("");
            map.put(visitDate, visitScheduleDTO);
        }
        return map;
    }

    private void transferVisitPeriodResult(VisitPeriodResultDTO visitPeriodResult, String visitCode) {
        for (VisitPeriodDTO visitPeriodDTO : visitPeriodResult.getPeriod()) {
            ApwEnum apwEnum = ApwEnum.fromCode(visitPeriodDTO.getApw());
            visitPeriodDTO.setApwDesc(apwEnum == null ? null : apwEnum.getDesc());
            visitPeriodDTO.setVisitCode(visitCode);
        }
    }

    private VisitPeriodResultDTO sortVisitPeriodResult(VisitPeriodResultDTO visitPeriodResultDTO){
        if(CollectionUtil.isNotEmpty(visitPeriodResultDTO.getPeriod())){
            Collections.sort(visitPeriodResultDTO.getPeriod());
        }
        return visitPeriodResultDTO;
    }
}
