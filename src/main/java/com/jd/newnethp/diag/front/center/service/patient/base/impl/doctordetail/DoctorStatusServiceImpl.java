package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.DoctorWorkStatusService;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO;
import com.jd.newnethp.diag.review.center.export.service.DoctorFollowExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2021-04-25 15:42
 */
@Slf4j
@Component("doctorStatus")
public class DoctorStatusServiceImpl implements DoctorDetailServiceUnit {

    /**
     * 医生加关注服务
     */
    @Resource
    private DoctorFollowExport doctorFollowExport;

    /**
     * 医生状态服务
     */
    @Resource
    private DoctorWorkStatusService doctorWorkStatusService;

    @Resource
    private JimRedisService jimRedisService;

    /**
     * 组装医生状态相关信息
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorStatus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        log.info("doctor_detail_frame_doctorStatus->start");
        Object doctorHeadConfig = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY);
        if (ObjectUtils.isEmpty(doctorHeadConfig)) {
            log.info("doctor_detail_frame_doctorStatus->doctorHeadConfig is null");
            return;
        }
        DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(doctorHeadConfig.toString(), DoctorDetailHeadConfig.class);
        //设置关注状态
        setFollowStatus(doctorDetailResponse, doctorDetailHeadConfig,  queryDoctorDetailParam);
        //设置医生工作状态
        setWorkStatus(doctorDetail,  doctorDetailResponse,  doctorDetailHeadConfig);
        //设置邀请开通服务状态
        setServiceInviteStatus(doctorDetail,  doctorDetailResponse,  queryDoctorDetailParam);
        log.info("doctor_detail_frame_doctorStatus->end");
    }

    /**
     * 设置关注状态
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     * @param queryDoctorDetailParam 查询入参信息
     */
    private void setFollowStatus(DoctorDetailConfigDTO doctorDetailResponse,
                                 DoctorDetailHeadConfig doctorDetailHeadConfig, QueryDoctorDetailParam queryDoctorDetailParam) {
        if (ObjectUtils.isEmpty(doctorDetailHeadConfig.getDoctorFollowStatusConfig())) {
            log.info("doctor_detail_frame_doctorStatus->setFollowStatus, doctorFollowStatusConfig is null");
            return;
        }
        if (!doctorDetailHeadConfig.getDoctorFollowStatusConfig().getShowFlag()) {
            log.info("doctor_detail_frame_doctorStatus->setFollowStatus, showFlag is false");
            return;
        }
        doctorDetailResponse.setFollowed(false);
        if ((null == queryDoctorDetailParam) || StringUtil.hasBlank(queryDoctorDetailParam.getPin()) || (null == queryDoctorDetailParam.getDoctorId())) {
            log.info("doctor_detail_frame_doctorStatus->setFollowStatus, queryFollowedParam is null");
            return;
        }
        DoctorFollowDTO doctorFollowDTO = new DoctorFollowDTO();
        doctorFollowDTO.setUserPin(queryDoctorDetailParam.getPin());
        doctorFollowDTO.setDoctorId(queryDoctorDetailParam.getDoctorId());
        try {
            Result<Boolean> isFollowedResult = doctorFollowExport.isFollowed(doctorFollowDTO);
            log.info("doctor_detail_frame_doctorStatus->setFollowStatus,isFollowedResult:{}", JsonUtil.toJSONString(isFollowedResult));
            if (null != isFollowedResult && (isFollowedResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {
                Boolean isFollowed = isFollowedResult.getData();
                doctorDetailResponse.setFollowed(isFollowed);
            }
        } catch (Throwable e) {
            log.error("doctor_detail_frame_doctorStatus->setFollowStatus,error:{}", e.getMessage());
        }

    }

    /**
     * 设置医生工作状态
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setWorkStatus(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailHeadConfig doctorDetailHeadConfig) {
        //仅全职医生设置工作状态
        if (!Integer.valueOf(2).equals(doctorDetail.getJobType())) {
            log.info("doctor_detail_frame_doctorStatus->setWorkStatus, doctor is part-timer");
            return;
        }
        if (ObjectUtils.isEmpty(doctorDetailHeadConfig.getDoctorWorkStatusConfig())) {
            log.info("doctor_detail_frame_doctorStatus->setWorkStatus, doctorWorkStatusConfig is null");
            return;
        }
        if (!doctorDetailHeadConfig.getDoctorWorkStatusConfig().getShowFlag()) {
            log.info("doctor_detail_frame_doctorStatus->setWorkStatus, showFlag is false");
            return;
        }
        //获取医生工作状态
        Integer workStatus = doctorWorkStatusService.queryDoctorWorkStatus(doctorDetail.getDoctorPin());
        log.info("doctor_detail_frame_doctorStatus->setWorkStatus, workStatus:{}", workStatus);
        doctorDetailResponse.setWorkStatus(workStatus);
        //如果医生状态不是“开诊”时，返回提示文案
        if (!FrontConstant.DOCTOR_WORK_STATUS_WORKING.equals(workStatus)) {
            doctorDetailResponse.setOfflinePrompt(doctorDetailHeadConfig.getDoctorWorkStatusConfig().getOfflinePrompt());
        }
    }

    /**
     * 设置邀请医生开通服务状态
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param queryDoctorDetailParam 接口请求入参
     */
    private void setServiceInviteStatus(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, QueryDoctorDetailParam queryDoctorDetailParam) {
        if (StringUtil.hasBlank(queryDoctorDetailParam.getPin())) {
            doctorDetailResponse.setServiceInviteStatus(true);
        }
        //根据key获取邀请数据
        String inviteData = jimRedisService.get(RedisConstant.INVITE_DOCTOR_PREFIX_KEY + queryDoctorDetailParam.getPin() + queryDoctorDetailParam.getDoctorId());
        //根据缓存中数据是否为空，设置邀请状态
        if (StringUtil.hasBlank(inviteData)) {
            doctorDetailResponse.setServiceInviteStatus(false);
        } else {
            doctorDetailResponse.setServiceInviteStatus(true);
        }
        log.info("doctor_detail_frame_doctorStatus->setWorkStatus, pin:{}, doctorId:{}, inviteStatus:{}", queryDoctorDetailParam.getPin(),
                queryDoctorDetailParam.getDoctorId(), doctorDetailResponse.getServiceInviteStatus());
    }
}
