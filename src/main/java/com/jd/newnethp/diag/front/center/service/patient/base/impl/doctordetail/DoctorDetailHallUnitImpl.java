package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallAppointStatusEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.PatientHallDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorStoreDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 医生主页门诊大厅服务能力
 * 改组件已经弃用！！！
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/14 10:05 上午
 */
@Deprecated
@Slf4j
@Component("doctorDetailHall")
public class DoctorDetailHallUnitImpl implements DoctorDetailServiceUnit {

    /**
     * 切量为100%时,未登录也执行灰度
     * c的hashcode对100取模为99
     */
    private static final String GRAY_PIN = "c";

    /**
     * 灰度工具
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 门诊大厅服务
     */
    @Autowired
    private PatientHallService patientHallService;

    /**
     * ducc工具
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 组装相关业务数据
     *
     * @param doctorDetail             医生基础信息
     * @param doctorDetailResponse     医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     * @param queryDoctorDetailParam   查询条件
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorDetailHall", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse,
                                      DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        log.info("doctor_detail_frame_doctorDetailHall->begin!!!");
        // 根据pin获取灰度结果,不配置灰度逻辑则跳过、pin不在灰度范围则跳过
        String userPin = StringUtil.isEmpty(queryDoctorDetailParam.getPin()) ? GRAY_PIN : queryDoctorDetailParam.getPin();
        boolean isGrayPin = grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_HALL_SWITCH, userPin, false);
        if (Boolean.FALSE.equals(isGrayPin)) {
            return;
        }
        // 执行门诊大厅信息组装逻辑
        // 获取医生门诊大厅服务配置
        String hallServiceConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_DOCTOR_SERVICE, "");
        if (StringUtil.isEmpty(hallServiceConfig)) {
            log.error("doctor_detail_frame_doctorDetailHall->buildDoctorDetailInfo failed,the ducc config of patient_hall_doctor_service is null,doctorId:{}",
                    queryDoctorDetailParam.getDoctorId());
            return;
        }
        List<PatientHallBO.ServiceBO> doctorServiceBoList = JsonUtil.parseArray(hallServiceConfig, PatientHallBO.ServiceBO.class);
        // 转换医生门诊大厅服务,优先选择电话服务信息: 2-视频,3-电话
        List<Services> servicesList =
                PatientHallAssembler.convertServiceDTOS(doctorDetail.getDoctorServiceInfoClientDTO(), doctorServiceBoList);
        if (CollectionUtil.isEmpty(servicesList)) {
            log.info("doctor_detail_frame_doctorDetailHall->buildDoctorDetailInfo end,the doctor does not open hall service,doctorId:{}", queryDoctorDetailParam.getDoctorId());
            return;
        }
        Services services = servicesList.stream().max(Comparator.comparing(Services::getServiceTypeId)).orElse(new Services());

        // 批量查询医生号源信息,筛选出有可约号源的部分
        HallDoctorParam hallDoctorParam = new HallDoctorParam();
        hallDoctorParam.setDoctorId(doctorDetail.getDoctorId());
        List<HallDoctorStoreDTO> doctorStoreDTOS = patientHallService.queryDoctorStoreList(hallDoctorParam);
        doctorStoreDTOS = doctorStoreDTOS.stream()
                .filter(s -> HallAppointStatusEnum.RESERVATION_ING.getStatus().equals(s.getAppointStatus()))
                .collect(Collectors.toList());
        if (CollectionUtil.isEmpty(doctorStoreDTOS)) {
            log.info("doctor_detail_frame_doctorDetailHall->buildDoctorDetailInfo end,the doctor open hall service,but have no hall stores,doctorId:{}",
                    queryDoctorDetailParam.getDoctorId());
            return;
        }

        // 构造门诊大厅信息
        PatientHallDetailDTO patientHallDetailDTO = new PatientHallDetailDTO();
        patientHallDetailDTO.setDoctorStoreList(doctorStoreDTOS);
        patientHallDetailDTO.setServiceLength(services.getLimitTime());
        patientHallDetailDTO.setSkuPrice(
                StringUtil.isEmpty(services.getCurrentPrice()) ? null : Double.valueOf(services.getCurrentPrice()));
        doctorDetailResponse.setPatientHallDetail(patientHallDetailDTO);
        log.info("doctor_detail_frame_doctorDetailHall->DoctorDetailHallUnitImpl buildDoctorDetailInfo success,doctorId:{}", queryDoctorDetailParam.getDoctorId());
    }
}
