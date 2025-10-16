package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.medicine.reservation.center.export.domain.ScheduleQueryDTO;
import com.jd.medicine.reservation.center.export.domain.gw.plus.PlusScheduleDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.DoctorScheduleExport;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DoctorScheduleParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.FirstScheduleDetailParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.TimeSlotScheduleDoctorParam;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallScheduleTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallStoreTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 门诊大厅医生排班实现
 *  https://cf.jd.com/pages/viewpage.action?pageId=833331755，接口3.7、3.8
 * @author liujiangshan1
 * @date 2022-05-24 21:41
 */
@Slf4j
@Service
public class DoctorScheduleHallRpcImpl implements DoctorScheduleHallRpc {

    /**
     * 医生排班服务
     */
    @Autowired
    private DoctorScheduleExport doctorScheduleExport;

    /**
     * 新排班服务
     */
    @Autowired
    private SchedulePlanExportService schedulePlanExportService;

    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleExport.getDoctorScheduleList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorScheduleDetailDto> getDoctorScheduleList(Long doctorId, Date startTime, Date endTime) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_SCEDULE_QUERY_RPC);
        try {
            DoctorScheduleParam param=new DoctorScheduleParam();
            param.setDoctorId(doctorId);
            param.setTenantType(PatientHallAssembler.TEND_ID);
            param.setShelfStatus(1);
            param.setScheduleStatusList(Arrays.asList(2));
            param.setScheduleTimeStart(startTime);
            param.setScheduleTimeEnd(endTime);
            if(endTime == null){
                param.setScheduleTimeEnd(startTime);
            }
            log.info("DoctorScheduleHallRpcImpl-getDoctorScheduleList,rpc call before,param:{}", JsonUtil.toJSONString(param));
            JsfResult<List<DoctorScheduleDetailDto>> result =doctorScheduleExport.getDoctorScheduleList(PatientHallAssembler.buildClientInfo(FrontConstant.APP_ID),param);
            log.info("DoctorScheduleHallRpcImpl-getDoctorScheduleList,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl-getDoctorScheduleList,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new ArrayList<>();
    }

    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleExport.scheduleTimeSlotDoctorNum", mState = {JProEnum.TP, JProEnum.FunctionError})
    public int getActivityDoctorCount(TimeSlotScheduleDoctorParam param) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_SCEDULE_COUNT_QUERY_RPC);
        try {
            if(param == null){
                return 0;
            }
            log.info("DoctorScheduleHallRpcImpl-getActivityDoctorCount,rpc call before,param:{}", JsonUtil.toJSONString(param));
            JsfResult<List<Long>> result =doctorScheduleExport.scheduleTimeSlotDoctorNum(PatientHallAssembler.buildClientInfo(FrontConstant.APP_ID),param);
            log.info("DoctorScheduleHallRpcImpl-getActivityDoctorCount,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && result.getData()!=null && Objects.nonNull(result.getData())) {
                return (int) result.getData().stream().distinct().count();
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl-getDoctorScheduleList,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return 0;
    }

    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleExport.mapDoctorScheduleListForDoctorIdList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, List<DoctorScheduleDetailDto>> mapDoctorScheduleListForDoctorIdList(List<Long> doctorIds, Date startTime, Date endTime) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_SCEDULE_QUERY_DOCTORS_RPC);
        try {
            DoctorScheduleParam param=new DoctorScheduleParam();
            param.setTenantType(PatientHallAssembler.TEND_ID);
            param.setShelfStatus(1);
            param.setScheduleStatusList(Arrays.asList(2));
            param.setScheduleTimeStart(startTime);
            param.setScheduleTimeEnd(endTime);
            param.setDoctorIdList(doctorIds);
            if(endTime == null){
                param.setScheduleTimeEnd(startTime);
            }
            log.info("DoctorScheduleHallRpcImpl-mapDoctorScheduleListForDoctorIdList,rpc call before,param:{}", JsonUtil.toJSONString(param));
            JsfResult<Map<Long, List<DoctorScheduleDetailDto>>> result =doctorScheduleExport.mapDoctorScheduleListForDoctorIdList(PatientHallAssembler.buildClientInfo(FrontConstant.APP_ID),param);
            log.info("DoctorScheduleHallRpcImpl-mapDoctorScheduleListForDoctorIdList,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl-getDoctorScheduleList,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new HashMap<>();
    }

    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleExport.getFirstScheduleDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorScheduleDetailDto getLatestScheduleByDeptAndDay(Date scheduleData,Long firstDepartmentId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_SCEDULE_QUERY_DOCTORS_LATEST);
        try {
            FirstScheduleDetailParam firstScheduleDetailParam=new FirstScheduleDetailParam();
            firstScheduleDetailParam.setScheduleDate(scheduleData);
            firstScheduleDetailParam.setFirstDepartmentId(firstDepartmentId);
            firstScheduleDetailParam.setScheduleServiceList(Arrays.asList(HallScheduleTypeEnum.NORMAL_TEXT.getCode()));
            firstScheduleDetailParam.setScheduleTypeList(Arrays.asList(HallStoreTypeEnum.TEXT.getScheduleService()));
            firstScheduleDetailParam.setTenantType(PatientHallAssembler.TEND_ID);
            log.info("DoctorScheduleHallRpcImpl-getLatestScheduleByDeptAndDay,param:{}",JsonUtil.toJSONString(firstScheduleDetailParam));
            JsfResult<DoctorScheduleDetailDto> doctorScheduleDetailDtoJsfResult=doctorScheduleExport.getFirstScheduleDetail(PatientHallAssembler.buildClientInfo(FrontConstant.APP_ID),firstScheduleDetailParam);
            log.info("DoctorScheduleHallRpcImpl-getLatestScheduleByDeptAndDay,rpc call after,result: {}", JsonUtil.toJSONString(doctorScheduleDetailDtoJsfResult));
            if (Objects.nonNull(doctorScheduleDetailDtoJsfResult) && doctorScheduleDetailDtoJsfResult.isSuccess() && doctorScheduleDetailDtoJsfResult.getData()!=null) {
                return doctorScheduleDetailDtoJsfResult.getData();
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl-getLatestScheduleByDeptAndDay,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleHallRpcImpl.getLatestScheduleByDeptAndSevenDay", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorScheduleDetailDto getLatestScheduleByDeptAndSevenDay(Date scheduleData, Long firstDepartmentId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_SCEDULE_QUERY_DOCTORS_LATEST_SEVEN);
        try {
            DoctorScheduleDetailDto doctorScheduleDetailDto=null;
            for(int i=0;i<7;i++){
                FirstScheduleDetailParam firstScheduleDetailParam=new FirstScheduleDetailParam();
                firstScheduleDetailParam.setScheduleDate(DateUtil.addDays(scheduleData,i+1));
                firstScheduleDetailParam.setFirstDepartmentId(firstDepartmentId);
                firstScheduleDetailParam.setScheduleServiceList(Arrays.asList(HallScheduleTypeEnum.NORMAL_TEXT.getCode()));
                firstScheduleDetailParam.setScheduleTypeList(Arrays.asList(HallStoreTypeEnum.TEXT.getScheduleService()));
                firstScheduleDetailParam.setTenantType(PatientHallAssembler.TEND_ID);
                log.info("DoctorScheduleHallRpcImpl-getLatestScheduleByDeptAndDay,param:{}",JsonUtil.toJSONString(firstScheduleDetailParam));
                JsfResult<DoctorScheduleDetailDto> doctorScheduleDetailDtoJsfResult=doctorScheduleExport.getFirstScheduleDetail(PatientHallAssembler.buildClientInfo(FrontConstant.APP_ID),firstScheduleDetailParam);
                log.info("DoctorScheduleHallRpcImpl-getLatestScheduleByDeptAndDay,rpc call after,result: {}", JsonUtil.toJSONString(doctorScheduleDetailDtoJsfResult));
                if (Objects.nonNull(doctorScheduleDetailDtoJsfResult) && doctorScheduleDetailDtoJsfResult.isSuccess() && doctorScheduleDetailDtoJsfResult.getData()!=null) {
                    return doctorScheduleDetailDtoJsfResult.getData();
                }
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl-getLatestScheduleByDeptAndDay,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleExport.scheduleTimeSlotWithDepartDoctorNum", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, Integer> getDeptActivityDoctorCount(TimeSlotScheduleDoctorParam param) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_SCEDULE_COUNT_QUERY_RPC);
        try {
            if(param == null){
                return Collections.emptyMap();
            }
            log.info("DoctorScheduleHallRpcImpl-getDeptActivityDoctorCount,rpc call before,param:{}", JsonUtil.toJSONString(param));
            JsfResult<Map<Long, List<Long>>> result =doctorScheduleExport.scheduleTimeSlotWithDepartDoctorNum(PatientHallAssembler.buildClientInfo(FrontConstant.APP_ID),param);
            log.info("DoctorScheduleHallRpcImpl-getDeptActivityDoctorCount,rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && result.getData()!=null ) {
                return result.getData().entrySet().stream().collect(Collectors.toMap(item->{return item.getKey();},item->{return item.getValue()==null?0:(int)(item.getValue().stream().distinct().count());},(k1,k2)->{return k1;}));
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl-getDeptActivityDoctorCount,rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return Collections.emptyMap();
    }

    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleExport.scheduleTimeSlotDoctorNum", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Long> scheduleTimeSlotDoctorNum(TimeSlotScheduleDoctorParam timeSlotScheduleDoctorParam) {
        log.info("DoctorScheduleHallRpcImpl#scheduleTimeSlotDoctorNum -> timeSlotScheduleDoctorParam={}", JsonUtil.toJSONString(timeSlotScheduleDoctorParam));
        if (Objects.isNull(timeSlotScheduleDoctorParam)) {
            log.info("DoctorScheduleHallRpcImpl#scheduleTimeSlotDoctorNum -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<List<Long>> result = doctorScheduleExport.scheduleTimeSlotDoctorNum(PatientHallAssembler.buildClientInfo(FrontConstant.APP_ID), timeSlotScheduleDoctorParam);
            log.info("DoctorScheduleHallRpcImpl#scheduleTimeSlotDoctorNum -> result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl#scheduleTimeSlotDoctorNum -> has error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleExport.getSchedulePlanByDoctorId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SchedulePlanDTO> getSchedulePlanByDoctorId(ScheduleQueryDTO scheduleQueryDTO) {
        log.info("DoctorScheduleHallRpcImpl#getSchedulePlanByDoctorId -> ScheduleQueryDTO={}", JsonUtil.toJSONString(scheduleQueryDTO));
        if (Objects.isNull(scheduleQueryDTO)) {
            log.info("DoctorScheduleHallRpcImpl#getSchedulePlanByDoctorId -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            Result<List<SchedulePlanDTO>> schedulePlans = schedulePlanExportService.getSchedulePlanByDoctorId(scheduleQueryDTO);
            log.info("DoctorScheduleHallRpcImpl#getSchedulePlanByDoctorId -> result: {}", JsonUtil.toJSONString(schedulePlans));
            if (Objects.nonNull(schedulePlans)) {
                return schedulePlans.getData();
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl#getSchedulePlanByDoctorId -> has error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     * @function 根据医生ID获取排班计划列表
     * @param scheduleQueryDTO 排班查询DTO对象
     * @returns 排班计划DTO列表，若无数据则返回null
     */
    @Override
    @JProfiler(jKey = "rpc.DoctorScheduleExport.getSchedulePlanListByDoctorId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<PlusScheduleDTO> getSchedulePlanListByDoctorId(ScheduleQueryDTO scheduleQueryDTO) {
        log.info("DoctorScheduleHallRpcImpl#getSchedulePlanListByDoctorId -> ScheduleQueryDTO={}", JsonUtil.toJSONString(scheduleQueryDTO));
        if (Objects.isNull(scheduleQueryDTO)) {
            log.info("DoctorScheduleHallRpcImpl#getSchedulePlanListByDoctorId -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            Result<List<PlusScheduleDTO>> schedulePlans = schedulePlanExportService.getSchedulePlanListByDoctorId(scheduleQueryDTO.getOriginOrgId(),scheduleQueryDTO.getOriginItemId(),buildReservationNhpClientInfo(scheduleQueryDTO.getTenantId()));
            log.info("DoctorScheduleHallRpcImpl#getSchedulePlanListByDoctorId -> result: {}", JsonUtil.toJSONString(schedulePlans));
            if (Objects.nonNull(schedulePlans)) {
                return schedulePlans.getData();
            }
        } catch (Exception e) {
            log.error("DoctorScheduleHallRpcImpl#getSchedulePlanListByDoctorId -> has error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
    /**
     * @function 构建预约Nhp客户端信息
     * @returns 预约Nhp客户端信息对象
     */
    public static ClientInfo buildReservationNhpClientInfo(String tenantId) {
        ClientInfo nhpClientInfo = new ClientInfo();
        nhpClientInfo.setToken(FrontConstant.APP_ID);
        nhpClientInfo.setTenantId(tenantId);
        nhpClientInfo.setBusinessTypeId(1102);
        nhpClientInfo.setConsumerIp(IpUtil.getInet4AddressNoException());
        nhpClientInfo.setConsumerMethod("com.jd.newnethp.diag.front.center.service.rpc.doctor.impl.DoctorScheduleHallRpcImpl.getSchedulePlanListByDoctorId");
        return nhpClientInfo;
    }

}