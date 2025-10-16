package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimePeriodUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ActiveDoctorExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.diag.client.doctorstatus.dto.BusyIdleDto;
import com.jdh.nethp.doctor.diag.client.doctorstatus.dto.BusyIdleTimeConfigDto;
import com.jdh.nethp.doctor.diag.client.doctorstatus.param.BusyIdleParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 医生在线状态查询
 * author zhangshaodi
 *
 * @date 2022/9/22 10:10
 */
@Slf4j
@Component("doctorOnLine")
public class DoctorOnLineServiceImpl implements DoctorDetailServiceUnit {
    @Autowired
    private ActiveDoctorExportRpc activeDoctorExportRpc;
    @Autowired
    private DoctorWorkStatusExportServiceRpc doctorWorkStatusExportServiceRpc;

    /**
     * 试金石
     */
    @Resource
    private GrayscaleService grayscaleService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private VegaService vegaService;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorOnLine", mState = {JProEnum.TP, JProEnum.FunctionError})
    @AngelEyeInvoker(description = "构建医生详细信息",paraDesc = "doctorDetail#doctorDetailResponse#doctorDetailConfigModule#queryDoctorDetailParam")
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        // 切脚本
        if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctorOnLine_script_switch", true)) {
            Map<String, Object> params = new HashMap<>();
            params.put("queryDoctorDetailParam", queryDoctorDetailParam);
            params.put("doctorDetail", doctorDetail);
            params.put("doctorDetailConfigModule", doctorDetailConfigModule);
            params.put("doctorDetailResponse", doctorDetailResponse);
            vegaService.executeScript("DoctorHomaPageOnlineScript", params);
            return;
        }

        Integer jobType = doctorDetail.getJobType();
        log.info("doctor_detail_frame_doctorOnLine doctorId={},jobType={}",doctorDetail.getDoctorId(),jobType);
        List<Long> doctorIdList = new ArrayList<>();
        doctorIdList.add(doctorDetail.getDoctorId());
        // 医生自己设置的在线或者忙碌
        BusyIdleDto busyIdleDto = new BusyIdleDto();
        try{
            BusyIdleParam busyIdleParam = new BusyIdleParam();
            busyIdleParam.setDoctorPin(doctorDetail.getDoctorPin());
            busyIdleParam.setTenantType(doctorDetail.getTenantId());
            busyIdleDto = doctorWorkStatusExportServiceRpc.queryDoctorCurrentBusyTime(busyIdleParam);
            boolean busyStatus = false;
            if(null!=busyIdleDto && CollectionUtil.isNotEmpty(busyIdleDto.getTodayBusyTime()) && 1==busyIdleDto.getBusyIdleStatus()){
                long nowTime = System.currentTimeMillis();
                for (BusyIdleTimeConfigDto busyIdleTimeConfigDto : busyIdleDto.getTodayBusyTime()){
                    // 判断当前时间在忙碌时间内不
                    if(nowTime <=busyIdleTimeConfigDto.getEndTime() && nowTime >=busyIdleTimeConfigDto.getStartTime()){
                        busyStatus = true;
                        break;
                    }
                }
                List<String> busyDetailTimeUnitList = new ArrayList<>();
                // 创建一个时间段列表
                List<TimePeriodUtil> timePeriods = new ArrayList<>();
                for (BusyIdleTimeConfigDto busyIdleTimeConfigDto : busyIdleDto.getTodayBusyTime()){
                    if(busyIdleTimeConfigDto.getStartTime()==null || busyIdleTimeConfigDto.getEndTime()==null){
                        continue;
                    }
                    // 判断时间是否已过期
                    if(busyIdleTimeConfigDto.getEndTime().compareTo(System.currentTimeMillis())<0){
                        log.info("doctor_detail_frame_doctorOnLine doctorId={},忙碌时间段结束时已过期",doctorDetail.getDoctorId());
                        continue;
                    }
                    // 转换为 LocalDateTime（使用系统默认时区）
                    LocalDateTime dateTimeStart = Instant.ofEpochMilli(busyIdleTimeConfigDto.getStartTime())
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();
                    // 转换为 LocalDateTime（使用系统默认时区）
                    LocalDateTime dateTimeEnd = Instant.ofEpochMilli(busyIdleTimeConfigDto.getEndTime())
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();
                    // 要检查的时间段
                    TimePeriodUtil targetPeriod = new TimePeriodUtil(dateTimeStart,dateTimeEnd);
                    // 检查时间段列表中是否包含这个时间段
                    boolean isNotContained = true;
                    if(CollectionUtil.isNotEmpty(timePeriods)){
                        for (TimePeriodUtil period : timePeriods) {
                            if (period.contains(targetPeriod)) {
                                isNotContained = false;
                                log.info("doctor_detail_frame_doctorOnLine doctorId={},isNotContained1={}",doctorDetail.getDoctorId(), isNotContained);
                                break;
                            }
                            if(targetPeriod.contains(period)){
                                timePeriods.remove(period);
                                log.info("doctor_detail_frame_doctorOnLine doctorId={},isNotContained2={}",doctorDetail.getDoctorId(), isNotContained);
                                break;
                            }
                        }
                        if(!isNotContained){
                            continue;
                        }
                    }
                    timePeriods.add(new TimePeriodUtil(dateTimeStart,dateTimeEnd));
                }
                // 医生忙碌时段
                Map map = new HashMap();
                if(CollectionUtil.isNotEmpty(timePeriods)){
                    // 按起始时间排序
                    timePeriods.sort(Comparator.comparing(TimePeriodUtil::getStartTime));
                    // 合并重叠的时间段
                    List<TimePeriodUtil> timePeriodsNew = new ArrayList<>();
                    TimePeriodUtil prev = timePeriods.get(0);
                    for (int i = 1; i < timePeriods.size(); i++) {
                        TimePeriodUtil curr = timePeriods.get(i);
                        if (prev.getEndTime().equals(curr.getStartTime())) {
                            // 合并
                            prev = new TimePeriodUtil(prev.getStartTime(), curr.getEndTime());
                        } else {
                            timePeriodsNew.add(prev);
                            prev = curr;
                        }
                    }
                    timePeriodsNew.add(prev);
                    for (TimePeriodUtil timePeriodUtil : timePeriodsNew){
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM月dd日 HH:mm");
                        String format1 = timePeriodUtil.getStartTime().format(formatter);
                        String format2 = timePeriodUtil.getEndTime().format(formatter);
                        busyDetailTimeUnitList.add(format1+" 至 "+format2);
                    }
                    map.put("busyStatus",busyStatus);
                    map.put("busyTitleInfo","医生正在忙碌中...");
                    map.put("busyDetailTimeUnit","医生忙碌时段：");
                    map.put("busyDetailTimeUnitList",busyDetailTimeUnitList);
                }
                // 试金石
                PageABTestDTO pageABTestDTO = new PageABTestDTO();
                pageABTestDTO.setPageName("oneHourTwo");
                pageABTestDTO.setPin(queryDoctorDetailParam.getPin());
                pageABTestDTO.setBoolDefaultValue(false);
                PageTouchstoneResult pageTouchstoneResultQianren = grayscaleService.pageTouchstone(pageABTestDTO);
                if(null!=pageTouchstoneResultQianren && null!=pageTouchstoneResultQianren.getBuriedStr()){
                    // 增加棱镜埋点
                    map.put("touchstone_expids",pageTouchstoneResultQianren.getBuriedStr());
                }
                doctorDetailResponse.setBusyInfo(map);
            }
        } catch (Throwable e) {
            log.error("doctor_detail_frame_doctorOnLine-->doctorId={}, error:{}",doctorDetail.getDoctorId(), e.getMessage());
        }
        //全职
        if(jobType == 2){
            // 读取君才自己设置的在线状态
            // 2025-07-04 https://joyspace.jd.com/pages/3qO2YZ957sYgPG2aqEpO?commentId=1890149&selectedId=TbpOswiDtT5T058JBNmZ
            // 新增一种医生自己设置在线状态的接口，这个接口在线的话也算在线。
            if(null!=busyIdleDto && Objects.nonNull(busyIdleDto.getBusyIdleStatus()) && busyIdleDto.getBusyIdleStatus() == 3){
                doctorDetailResponse.setDoctorOnLineStatus(true);
            }else{
                Map<Long, Boolean> result = doctorWorkStatusExportServiceRpc.queryDcotorActive(doctorIdList);
                if (result != null && result.get(doctorDetail.getDoctorId()) != null){
                    doctorDetailResponse.setDoctorOnLineStatus(result.get(doctorDetail.getDoctorId()));
                    return;
                }
            }
        }
        //兼职
        if(jobType == 1){
            if (Objects.nonNull(doctorDetail.getFictitiousFlag()) && Objects.equals(1, doctorDetail.getFictitiousFlag())) {
                log.info("doctor_detail_frame_doctorOnLine->虚拟医生不查询在线状态！");
                return;
            }
            // 读取君才自己设置的在线状态
            // 2025-07-04 https://joyspace.jd.com/pages/3qO2YZ957sYgPG2aqEpO?commentId=1890149&selectedId=TbpOswiDtT5T058JBNmZ
            // 新增一种医生自己设置在线状态的接口，这个接口在线的话也算在线。
            // 先判断医生设置的在线状态 如果有 就不用查咚咚在线状态了
            if(null!=busyIdleDto && Objects.nonNull(busyIdleDto.getBusyIdleStatus()) && busyIdleDto.getBusyIdleStatus() == 3){
                doctorDetailResponse.setDoctorOnLineStatus(true);
            }else{
                Map<Long, Boolean> result = activeDoctorExportRpc.queryDcotorActive(doctorIdList);
                if (result != null && result.get(doctorDetail.getDoctorId()) != null){
                    doctorDetailResponse.setDoctorOnLineStatus(result.get(doctorDetail.getDoctorId()));
                }
            }
        }
    }
}
