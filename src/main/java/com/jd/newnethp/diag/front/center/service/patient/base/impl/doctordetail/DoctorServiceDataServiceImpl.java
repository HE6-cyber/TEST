package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailTagConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.rpc.review.DoctorFollowExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import javax.annotation.Resource;
import java.util.*;

/**
 * 医生服务统计数据
 * author zhangshaodi
 *
 * @date 2022/9/21 15:50
 */
@Slf4j
@Component("doctorServiceData")
public class DoctorServiceDataServiceImpl implements DoctorDetailServiceUnit {
    /**
     * 医生加关注服务
     */
    @Resource
    private DoctorFollowExportRpc doctorFollowExportRpc;
    @Resource
    private DuccUtil duccUtil;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;
    @Autowired
    private DoctorFeedbackInfoService doctorFeedbackInfoService;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorServiceData", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {

        // 脚本化改造
        if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctor_home_page_doctor_data_switch", true)) {
            log.info("doctor_detail_frame_doctorServiceData->进入到脚本化新逻辑！pin={}", queryDoctorDetailParam.getPin());
            Map<String, Object> params = new HashMap<>();
            params.put("doctorDetail", doctorDetail);
            params.put("doctorDetailResponse", doctorDetailResponse);
            params.put("doctorDetailConfigModule", doctorDetailConfigModule);
            params.put("queryDoctorDetailParam", queryDoctorDetailParam);
            vegaService.executeScript("DoctorHomePageDoctorDataScript", params);
            return;
        }


        Object doctorHeadConfig = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY);
        if (ObjectUtils.isEmpty(doctorHeadConfig)) {
            log.info("doctor_detail_frame_doctorServiceData, doctorHeadConfig is null");
            return;
        }
        DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(doctorHeadConfig.toString(), DoctorDetailHeadConfig.class);
        log.info("doctor_detail_frame_doctorServiceData, doctorDetailHeadConfig:{}", JsonUtil.toJSONString(doctorDetailHeadConfig));

        List<DoctorServiceDataDTO> doctorServiceDataList = doctorDetailResponse.getDoctorServiceDataList();
        log.info("doctor_detail_frame_doctorServiceData, doctorServiceDataList={}",JsonUtil.toJSONString(doctorServiceDataList));
        if (CollectionUtil.isEmpty(doctorServiceDataList)){
            doctorServiceDataList = new ArrayList<>();
        }

        //设置医生服务统计数据（好评率、接诊人数等）
        setDoctorServiceData(doctorDetail,doctorDetailHeadConfig,doctorServiceDataList);
        // 新的响应时长属性
        Double averageResponseTime = doctorDetail.getAverageResponseTime();
//        if (averageResponseTime != null) {
            DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(doctorDetail.getDoctorId());
            if (responseTimeDTO != null){
                doctorDetailResponse.setAverageResponseTimeDTO(responseTimeDTO);
                // 待废弃，前端逻辑存在问题，这的平均等待时长虽然预警不使用了，但是不能删除，等前端改造后可删除
                doctorServiceDataList.add(new DoctorServiceDataDTO("平均等待", responseTimeDTO.getAverageResponseTime(), responseTimeDTO.getTimeUnit()));
            }
//        }
        //医生纷丝数
        setDoctorFans(doctorDetail,doctorDetailHeadConfig,doctorServiceDataList);
        //从业年限
        setDoctorServiceDataFass(doctorDetail,doctorDetailHeadConfig,doctorServiceDataList);
        doctorDetailResponse.setDoctorServiceDataList(doctorServiceDataList);
    }


    private void setDoctorServiceDataFass(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, List<DoctorServiceDataDTO> doctorServiceDataList) {
        Map param = new HashMap<String,Object>();
        param.put("doctorDetail",doctorDetail);
        param.put("doctorDetailHeadConfig",doctorDetailHeadConfig);
        param.put("doctorServiceDataList",doctorServiceDataList);
        vegaService.getData("setDoctorServiceData", param);
    }


    /**
     * 设置医生服务数据展示信息（好评率、接诊人数）
     * @param doctorDetail 医生基础信息
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setDoctorServiceData(DoctorInfoDetailClientDTO doctorDetail,DoctorDetailHeadConfig doctorDetailHeadConfig,List<DoctorServiceDataDTO> doctorServiceDataList) {
        if (ObjectUtils.isEmpty(doctorDetailHeadConfig.getDoctorServiceDataConfig())) {
            log.info("doctor_detail_frame_doctorServiceData->setDoctorServiceData, serviceDataConfig is null");
            return;
        }
        if (!doctorDetailHeadConfig.getDoctorServiceDataConfig().getShowFlag()) {
            log.info("doctor_detail_frame_doctorServiceData->setDoctorServiceData, showFlag is false");
            return;
        }

        if (Objects.nonNull(doctorDetail.getPatientEvaluationRate())) {
            doctorServiceDataList.add(new DoctorServiceDataDTO("好评率", doctorFeedbackInfoService.patientEvaluationRateProcess(doctorDetail.getPatientEvaluationRate())));
        }else {
            doctorServiceDataList.add(new DoctorServiceDataDTO("好评率", "-"));
        }

        if (Objects.nonNull(doctorDetail.getReceivePatientNum())) {
            String receivePatientNum = doctorFeedbackInfoService.receivePatientNumProcess(doctorDetail.getReceivePatientNum());
            String professionName = "接诊量";
            if (CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList()) && Objects.nonNull(doctorDetail.getProfessionInfoList().get(0))
                    && doctorDetail.getProfessionInfoList().get(0).getProfessionType() != 1) {
                professionName = "咨询量";
            }
            doctorServiceDataList.add(new DoctorServiceDataDTO(professionName, receivePatientNum));
        }

        log.info("doctor_detail_frame_doctorServiceData->setDoctorServiceData, doctorServiceDataList:{}", JsonUtil.toJSONString(doctorServiceDataList));
    }

    /**
     * 设置粉丝数
     * @param doctorDetail
     * @param doctorDetailHeadConfig
     * @param doctorServiceDataList
     */
    private void setDoctorFans(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig,List<DoctorServiceDataDTO> doctorServiceDataList){
        DoctorDetailTagConfig doctorFansTag = doctorDetailHeadConfig.getDoctorFansTag();
        if(doctorFansTag == null || !doctorFansTag.getShowFlag()){
            log.info("doctor_detail_frame_doctorServiceData->doctorFansTag config is null or showFlag is false");
            return;
        }

        try {
            DoctorFollowQueryDTO followQueryDTO = new DoctorFollowQueryDTO();
            followQueryDTO.setDoctorId(doctorDetail.getDoctorId());
            int doctorFansNum = doctorFollowExportRpc.getDoctorFollowUserList(doctorDetail.getDoctorId());
            log.info("doctor_detail_frame_doctorServiceData->doctorFansNum={}",doctorFansNum);
            doctorServiceDataList.add(buildDoctorServiceDataDTO(doctorFansNum,doctorFansTag));
            log.info("doctor_detail_frame_doctorServiceData->setDoctorFans, doctorServiceDataList={}",JsonUtil.toJSONString(doctorServiceDataList));
        } catch (Throwable e) {
            log.error("doctor_detail_frame_doctorServiceData-->setDoctorFans, error:{}", e.getMessage());
        }
    }

    /**
     * 构建 DoctorServiceDataDTO
     * @param doctorFansNum
     * @param doctorFansTag
     * @return
     */
    private DoctorServiceDataDTO buildDoctorServiceDataDTO(int doctorFansNum,DoctorDetailTagConfig doctorFansTag){
        DoctorServiceDataDTO doctorServiceDataDTO = new DoctorServiceDataDTO();
        doctorServiceDataDTO.setContent(doctorFansNum+"");
        doctorServiceDataDTO.setTitle(doctorFansTag.getTagContent());
        return doctorServiceDataDTO;
    }
}
