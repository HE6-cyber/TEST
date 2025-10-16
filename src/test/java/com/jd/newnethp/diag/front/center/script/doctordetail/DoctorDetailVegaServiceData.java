package com.jd.newnethp.diag.front.center.script.doctordetail;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailTagConfig;
import com.jd.newnethp.diag.front.center.service.rpc.review.DoctorFollowExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import java.util.*;

/**
 * 医生详情-医生服务信息
 */
@Deprecated
public class DoctorDetailVegaServiceData extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorFollowExportRpc doctorFollowExportRpc;
    @Autowired
    private DoctorFeedbackInfoService doctorFeedbackInfoService;
    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorDetailVegaServiceData script binging={}", JsonUtil.toJSONString(binding));

        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaServiceData script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }

        // 获取医生头像配置
        String headInfoConfigKey = DoctorDetailConstant.DOCTOR_DETAIL_COMPONENTS_CONFIG_PREFIX+DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY;
        String headInfoConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, headInfoConfigKey);
        if (StringUtil.isEmpty(headInfoConfigString)) {
            return result;
        }
        DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(headInfoConfigString, DoctorDetailHeadConfig.class);
        logger.info("DoctorDetailVegaServiceData script->doctorDetailHeadConfig:{}", JsonUtil.toJSONString(doctorDetailHeadConfig));

        List<DoctorServiceDataDTO> doctorServiceDataList = new ArrayList<>();
        // 设置医生服务统计数据（好评率、接诊人数）
        this.setDoctorServiceData(originalDoctorDetail, doctorDetailHeadConfig, doctorServiceDataList);
        // 新的响应时长属性
        Double averageResponseTime = originalDoctorDetail.getAverageResponseTime();
        if (averageResponseTime != null) {
            DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(originalDoctorDetail.getDoctorId());
            result.put("averageResponseTimeDTO", responseTimeDTO);
        }
        // 医生纷丝数
        this.setDoctorFans(originalDoctorDetail, doctorDetailHeadConfig, doctorServiceDataList);

        result.put("doctorServiceDataList", doctorServiceDataList);

        return result;
    }

    private void setDoctorFans(DoctorInfoDetailClientDTO originalDoctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, List<DoctorServiceDataDTO> doctorServiceDataList) {
        DoctorDetailTagConfig doctorFansTag = doctorDetailHeadConfig.getDoctorFansTag();
        if(doctorFansTag == null || !doctorFansTag.getShowFlag()){
            logger.info("DoctorDetailVegaServiceData script->doctorFansTag config is null or showFlag is false");
            return;
        }
        try {
            DoctorFollowQueryDTO followQueryDTO = new DoctorFollowQueryDTO();
            followQueryDTO.setDoctorId(originalDoctorDetail.getDoctorId());
            int doctorFansNum = doctorFollowExportRpc.getDoctorFollowUserList(originalDoctorDetail.getDoctorId());
            logger.info("DoctorDetailVegaServiceData script->doctorFansNum={}", doctorFansNum);
            DoctorServiceDataDTO doctorServiceDataDTO = new DoctorServiceDataDTO();
            doctorServiceDataDTO.setContent(doctorFansNum+"");
            doctorServiceDataDTO.setTitle(doctorFansTag.getTagContent());
            doctorServiceDataList.add(doctorServiceDataDTO);
            logger.info("DoctorDetailVegaServiceData script->setDoctorFans, doctorServiceDataList={}",JsonUtil.toJSONString(doctorServiceDataList));
        } catch (Throwable e) {
            logger.error("DoctorDetailVegaServiceData script->setDoctorFans, error:{}", e.getMessage());
        }
    }

    /**
     * 设置医生服务数据展示信息（好评率、接诊人数、响应时长等）
     *
     * @param originalDoctorDetail 医生详情
     * @param doctorDetailHeadConfig 配置信息
     * @param doctorServiceDataList 医生服务信息
     */
    private void setDoctorServiceData(DoctorInfoDetailClientDTO originalDoctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, List<DoctorServiceDataDTO> doctorServiceDataList) {
        if (ObjectUtils.isEmpty(doctorDetailHeadConfig.getDoctorServiceDataConfig())) {
            logger.info("DoctorDetailVegaServiceData script->setDoctorServiceData, serviceDataConfig is null");
            return;
        }
        if (!doctorDetailHeadConfig.getDoctorServiceDataConfig().getShowFlag()) {
            logger.info("DoctorDetailVegaServiceData script->setDoctorServiceData, showFlag is false");
            return;
        }

        if (Objects.nonNull(originalDoctorDetail.getPatientEvaluationRate())) {
            doctorServiceDataList.add(new DoctorServiceDataDTO("好评率", doctorFeedbackInfoService.patientEvaluationRateProcess(originalDoctorDetail.getPatientEvaluationRate())));
        }

        if (Objects.nonNull(originalDoctorDetail.getReceivePatientNum())) {
            String receivePatientNum = doctorFeedbackInfoService.receivePatientNumProcess(originalDoctorDetail.getReceivePatientNum());
            String professionName = "接诊量";
            if (CollectionUtil.isNotEmpty(originalDoctorDetail.getProfessionInfoList()) && Objects.nonNull(originalDoctorDetail.getProfessionInfoList().get(0))
                    && originalDoctorDetail.getProfessionInfoList().get(0).getProfessionType() != 1) {
                professionName = "咨询量";
            }
            doctorServiceDataList.add(new DoctorServiceDataDTO(professionName, receivePatientNum));
        }

        logger.info("DoctorDetailVegaServiceData script->setDoctorServiceData, doctorServiceDataList:{}", JsonUtil.toJSONString(doctorServiceDataList));
    }
}
