package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.common.util.StringUtils;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorStoreDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DoctorStoreParam;
import com.jd.nethp.log.core.utils.ObjectUtils;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallAppointStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallStoreTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorScheduleQueryParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorStoreDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallStorePeriodDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.AbstractDiagnoseService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorStoreExportServiceRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 门诊大厅预约处理
 */
@Slf4j
@Service("storeDiagnoseService")
public class StoreServiceImpl extends AbstractDiagnoseService {

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 医生号源RPC接口
     */
    @Autowired
    private DoctorStoreExportServiceRpc doctorStoreExportRpc;


    @Override
    protected void setRecentlySchedule(DoctorServiceParam param, List<DoctorPhoneDiagDTO> list) {
        //需要去判断是否有排班，如果没有,则都不返回
        HallDoctorParam hallDoctorParam = new HallDoctorParam();
        param.setDoctorId(param.getDoctorId());
        param.setTenantId(param.getTenantId());
        List<HallDoctorStoreDTO> hallDoctorStoreDTOS = queryDoctorStoreList(hallDoctorParam);
        HallStoreTypeEnum storeTypeEnum = PatientHallAssembler.hasScheduleService(hallDoctorStoreDTOS);
        if (storeTypeEnum == null || storeTypeEnum.equals(HallStoreTypeEnum.ALL)) {
            //都为空，正常不可能，先默认返回吧
            setRecentValidDoctorStore(list, hallDoctorStoreDTOS);
            log.info("queryDoctorServiceList end,the storeTypeEnum is  null or ALL,{},result:{}", storeTypeEnum, JsonUtil.toJSONString(list));
            return;
        }

        log.info("queryDoctorServiceList begin,doctorServiceList={},storeTypeEnum={}", JsonUtil.toJSONString(list), storeTypeEnum);
        list = list.stream().filter(item -> {
            return storeTypeEnum.getServiceType().equals(item.getServiceType());
        }).collect(Collectors.toList());

        log.info("queryDoctorServiceList end,doctorServiceList={},storeTypeEnum={}", JsonUtil.toJSONString(list), storeTypeEnum);
        setRecentValidDoctorStore(list, hallDoctorStoreDTOS);
        log.info("queryDoctorServiceList end,the result is:{}", JsonUtil.toJSONString(list));
    }

    @Override
    protected DoctorServiceQueryClientParam buildParam(DoctorServiceParam param) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = super.buildParam(param);
        doctorServiceQueryClientParam.setTenantId(
                StringUtils.isEmpty(param.getTenantId()) ? PatientHallAssembler.TEND_ID : param.getTenantId());
        doctorServiceQueryClientParam.setTurnAllService(true);
        return doctorServiceQueryClientParam;
    }

    @Override
    protected List<DoctorPhoneDiagDTO> queryService(DoctorServiceParam param, List<DoctorOpenServiceClientDTO> list) {
        // 从ducc获取医生服务配置
        String doctorServiceConfig = this.duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_DOCTOR_SERVICE, "");
        List<PatientHallBO.ServiceBO> doctorServiceBoList = JsonUtil.parseArray(doctorServiceConfig, PatientHallBO.ServiceBO.class);
        // 信息转换,并按照场景值排序: 电话-视频
        List<DoctorPhoneDiagDTO> doctorServiceList = PatientHallAssembler.convertDoctorServiceDTOS(list, doctorServiceBoList);
        doctorServiceList.sort(Comparator.comparing(DoctorPhoneDiagDTO::getBusinessScene));
        return doctorServiceList;
    }

    @Override
    public List getDoctorSchedulePlanList(DoctorScheduleQueryParam param) {
        return null;
    }

    private List<HallDoctorStoreDTO> queryDoctorStoreList(HallDoctorParam hallDoctorParam) {
        log.info("queryDoctorStoreList begin,the param is:{}", JsonUtil.toJSONString(hallDoctorParam));
        // 从医生端查询医生号源信息列表
        ClientInfo clientInfo = PatientHallAssembler.buildClientInfo(doctorInfoToken);
        DoctorStoreParam doctorStoreParam = PatientHallAssembler.buildDoctorStoreListParam(hallDoctorParam);
        List<DoctorStoreDto> doctorStoreDTOS = doctorStoreExportRpc.listDoctorStoreInfo(doctorStoreParam, clientInfo);
        // 医生端返回的号源列表是全量的,包含电话+视频,需自行根据条件过滤
        Date tenMinutesLater = DateUtil.addMinutes(new Date(), 10);

        doctorStoreDTOS = doctorStoreDTOS.stream()
                .filter((doctorStore) -> {
                    //去掉当前时间+10分钟 以前的数据
                    return DateUtil.compareDate(doctorStore.getStoreStartTime(), tenMinutesLater) > 0;
                })
                .collect(Collectors.toList());

        if (Objects.nonNull(hallDoctorParam.getServiceType())) {
            doctorStoreDTOS = doctorStoreDTOS.stream()
                    .filter((doctorStore) ->
                            // 判断是不是查询对应的电话和问诊服务的排班
                            HallStoreTypeEnum.ALL.getScheduleService().equals(doctorStore.getScheduleService()) || HallStoreTypeEnum.getScheduleService(hallDoctorParam.getServiceType()).equals(doctorStore.getScheduleService())
                    )
                    .collect(Collectors.toList());
        }

        // 参数转换
        List<HallDoctorStoreDTO> hallReservationDTOS = PatientHallAssembler.convertDoctorStoreDTOS(doctorStoreDTOS);
        // 按照号源日期正序排序,同一日期按照号源开始时间排序
        hallReservationDTOS.sort(Comparator.comparing(HallDoctorStoreDTO::getAppointDate));
        log.info("queryDoctorStoreList end,the result is:{}", JsonUtil.toJSONString(hallReservationDTOS));
        return hallReservationDTOS;
    }

    /**
     * 设置最近可约医生排班
     *
     * @param doctorServiceList
     * @param hallDoctorStoreDTOS
     */
    private void setRecentValidDoctorStore(List<DoctorPhoneDiagDTO> doctorServiceList, List<HallDoctorStoreDTO> hallDoctorStoreDTOS) {
        if (ObjectUtils.isEmpty(doctorServiceList)) {
            return;
        }

        log.info("PatientHallServiceImpl->setRecentValidDoctorStore,doctorServiceList={},hallDoctorStoreDTOS={}", JsonUtil.toJSONStringWithDateFormat(doctorServiceList), JsonUtil.toJSONStringWithDateFormat(hallDoctorStoreDTOS));

        doctorServiceList.forEach(service -> {
            HallStorePeriodDTO recentValidDoctorStore = getRecentValidDoctorStore(hallDoctorStoreDTOS, service.getServiceType());
            log.info("PatientHallServiceImpl->setRecentValidDoctorStore,recentValidDoctorStore={}", JsonUtil.toJSONStringWithDateFormat(recentValidDoctorStore));
            service.setRecentlySchedule(JsonUtil.toJSONStringWithDateFormat(recentValidDoctorStore));
        });
    }

    /**
     * 获取最近可约医生排班
     *
     * @param hallDoctorStoreDTOS
     * @param serviceType
     * @return
     */
    private HallStorePeriodDTO getRecentValidDoctorStore(List<HallDoctorStoreDTO> hallDoctorStoreDTOS, Integer serviceType) {
        log.info("PatientHallServiceImpl->setRecentValidDoctorStore,hallDoctorStoreDTOS={},serviceType={}", JsonUtil.toJSONStringWithDateFormat(hallDoctorStoreDTOS), serviceType);

        if (ObjectUtils.isEmpty(hallDoctorStoreDTOS)) {
            return null;
        }

        for (HallDoctorStoreDTO hallDoctorStoreDTO : hallDoctorStoreDTOS) {
            if (ObjectUtils.isEmpty(hallDoctorStoreDTO)) {
                continue;
            }

            for (HallStorePeriodDTO hallStorePeriodDTO : hallDoctorStoreDTO.getPeriodList()) {
                if (ObjectUtils.isEmpty(hallStorePeriodDTO)) {
                    continue;
                }

                if (!HallStoreTypeEnum.ALL.getScheduleService().equals(hallStorePeriodDTO.getScheduleService())
                        && !HallStoreTypeEnum.getScheduleService(serviceType).equals(hallStorePeriodDTO.getScheduleService())
                ) {
                    continue;
                }

                if (HallAppointStatusEnum.RESERVATION_ING.getStatus().equals(hallStorePeriodDTO.getStoreStatus())) {
                    return hallStorePeriodDTO;
                }
            }
        }

        return null;
    }
}
