package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.RecommendServiceDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallStoreVerifyDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallDoctorScheduleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 构建门诊大厅医生服务能力 详情-图文
 *
 * 组件已经弃用！！！
 */
@Deprecated
@Component("serviceHallList")
public class DoctorDetailHallServiceListImpl implements DoctorDetailServiceUnit {

    /**
     * 日志组件
     */
    Logger logger = LoggerFactory.getLogger(DoctorDetailHallServiceListImpl.class);

    /**
     * 门诊大厅排班服务
     */
    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;
    /**
     * 灰度接口
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * ducc工具
     */
    @Autowired
    private DuccUtil duccUtil;
    /**
     * 门诊大厅医生排班服务
     */
    @Autowired
    private PatientHallDoctorScheduleService patientHallDoctorScheduleService;

    /**
     * 组装医生服务信息
     *
     * @param doctorDetail             医生基础信息
     * @param doctorDetailResponse     医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_serviceHallList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            logger.info("doctor_detail_frame_serviceHallList 组件开始");

            /**
             1.判断图文条件
             有排班 & 时间段结束前30分钟 & 并发度未满
             2.配置图文展示信息
             3.构建服务
             */
            // 判断门诊大厅图文问诊
            Date currentDate=new Date();
            //是否有排班
            List<DoctorScheduleDetailDto> scheDuleList=doctorScheduleHallRpc.getDoctorScheduleList(doctorDetail.getDoctorId(),currentDate,null);
            if (CollectionUtil.isEmpty(scheDuleList)){
                logger.info("doctor_detail_frame_serviceHallList->无排班返回");
                return;
            }
            PatientHallBO.TextDoctorConfigBO textDoctorConfigBO = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_TEXT_DOCTOR_COUNT, PatientHallBO.TextDoctorConfigBO.class, new PatientHallBO.TextDoctorConfigBO());
            //时间段结束前30分钟判断
            HallStoreVerifyDTO hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorScheduleList(scheDuleList,textDoctorConfigBO.getShowEndMinute()==null?30:textDoctorConfigBO.getShowEndMinute());
            if (Objects.isNull(hallStoreVerifyDTO)){
                logger.info("doctor_detail_frame_serviceHallList->时间段结束前30分钟返回");
                return;
            }
            //并发度未满
            if (Objects.nonNull(textDoctorConfigBO)){

                logger.info("doctor_detail_frame_serviceHallList->并发度未配置返回");
                boolean isFull = patientHallDoctorScheduleService.isConcurrencyFull(doctorDetail.getDoctorId(),textDoctorConfigBO.getConcurrencyUpper());
                //约满设置为空
                if (isFull){
                    logger.info("doctor_detail_frame_serviceHallList->并发度未满返回");
                    return;
                }
            }

            // 获取医生门诊大厅服务配置
            String hallServiceConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_DOCTOR_TEXT_SERVICE, "");
            if (StringUtil.isEmpty(hallServiceConfig)) {
                logger.info("doctor_detail_frame_serviceHallList->没有配置图文服务,不进行数据构建");
                return;
            }
            List<PatientHallBO.ServiceBO> doctorServiceBoList = JsonUtil.parseArray(hallServiceConfig, PatientHallBO.ServiceBO.class);
            // 转换医生门诊大厅服务,优先选择对应的图文服务
            List<Services> servicesList =
                    PatientHallAssembler.convertServiceDTOS(doctorDetail.getDoctorServiceInfoClientDTO(), doctorServiceBoList);
            if (CollectionUtil.isEmpty(servicesList)) {
                logger.info("doctor_detail_frame_serviceHallList->buildDoctorDetailInfo end,the doctor does not open hall text service,doctorId:{}", queryDoctorDetailParam.getDoctorId());
                return;
            }
            Services services = servicesList.stream().min(Comparator.comparing(Services::getServiceTypeId)).orElse(new Services());

            //推荐服务
            RecommendServiceDTO recommendServiceDTO = new RecommendServiceDTO();
            recommendServiceDTO.setHallServiceList(Arrays.asList(services));
            //返回信息构建
            doctorDetailResponse.setRecommendServiceDTO(recommendServiceDTO);


        } catch (Exception e) {
            logger.error("doctor_detail_frame_serviceHallList->医生服务接口解析失败", e);
        }
    }
}
