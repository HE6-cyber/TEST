package com.jd.newnethp.diag.front.center.script.doctordetail;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.DoctorWorkStatusService;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO;
import com.jd.newnethp.diag.review.center.export.service.DoctorFollowExport;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 医生详情-医生状态
 */
public class DoctorDetailVegaDoctorStatus extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DoctorFollowExport doctorFollowExport;
    @Autowired
    private DoctorWorkStatusService doctorWorkStatusService;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorDetailVegaDoctorTag script binging={}", JsonUtil.toJSONString(binding));

        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaDoctorTag script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }

        QueryDoctorDetailParam requestParam = new QueryDoctorDetailParam();
        if (Objects.nonNull(binding.getVariable("requestParam"))) {
            requestParam = (QueryDoctorDetailParam) binding.getVariable("requestParam");
            logger.info("DoctorDetailVegaDoctorTag script requestParam = {}", JsonUtil.toJSONString(requestParam));
        }

        // 获取医生头像配置
        String headInfoConfigKey = DoctorDetailConstant.DOCTOR_DETAIL_COMPONENTS_CONFIG_PREFIX+DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY;
        String headInfoConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, headInfoConfigKey);
        if (StringUtil.isEmpty(headInfoConfigString)) {
            return result;
        }
        DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(headInfoConfigString, DoctorDetailHeadConfig.class);
        logger.info("DoctorDetailVegaDoctorTag script->doctorDetailHeadConfig:{}", JsonUtil.toJSONString(doctorDetailHeadConfig));

        // 设置关注状态
        this.setFollowStatus(doctorDetailHeadConfig,  requestParam, result);
        // 设置医生工作状态
        this.setWorkStatus(originalDoctorDetail, doctorDetailHeadConfig, result);
        // 设置邀请开通服务状态
        this.setServiceInviteStatus(originalDoctorDetail, requestParam, result);

        return result;
    }

    /**
     * 设置关注状态
     *
     * @param doctorDetailHeadConfig 配置
     * @param requestParam 入参
     * @param result 返回对象
     */
    private void setFollowStatus(DoctorDetailHeadConfig doctorDetailHeadConfig, QueryDoctorDetailParam requestParam, Map<String, Object> result) {
        if (ObjectUtils.isEmpty(doctorDetailHeadConfig.getDoctorFollowStatusConfig())) {
            logger.info("DoctorDetailVegaDoctorTag script->setFollowStatus, doctorFollowStatusConfig is null");
            return;
        }
        if (!doctorDetailHeadConfig.getDoctorFollowStatusConfig().getShowFlag()) {
            logger.info("DoctorDetailVegaDoctorTag script->setFollowStatus, showFlag is false");
            return;
        }
        result.put("followed", false);
        if ((null == requestParam) || StringUtil.hasBlank(requestParam.getPin()) || (null == requestParam.getDoctorId())) {
            logger.info("DoctorDetailVegaDoctorTag script->setFollowStatus, queryFollowedParam is null");
            return;
        }
        DoctorFollowDTO doctorFollowDTO = new DoctorFollowDTO();
        doctorFollowDTO.setUserPin(requestParam.getPin());
        doctorFollowDTO.setDoctorId(requestParam.getDoctorId());
        try {
            Result<Boolean> isFollowedResult = doctorFollowExport.isFollowed(doctorFollowDTO);
            logger.info("DoctorDetailVegaDoctorTag script->setFollowStatus,isFollowedResult:{}", JsonUtil.toJSONString(isFollowedResult));
            if (null != isFollowedResult && (isFollowedResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {
                result.put("followed", isFollowedResult.getData());
            }
        } catch (Throwable e) {
            logger.error("DoctorDetailVegaDoctorTag script->setFollowStatus,error:{}", e.getMessage());
        }
    }

    /**
     * 设置医生工作状态
     *
     * @param originalDoctorDetail 医生详情
     * @param doctorDetailHeadConfig 配置信息
     * @param result 返回对象
     */
    private void setWorkStatus(DoctorInfoDetailClientDTO originalDoctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, Map<String, Object> result) {
        //仅全职医生设置工作状态
        if (!Integer.valueOf(2).equals(originalDoctorDetail.getJobType())) {
            logger.info("DoctorDetailVegaDoctorTag script->setWorkStatus, doctor is part-timer");
            return;
        }
        if (ObjectUtils.isEmpty(doctorDetailHeadConfig.getDoctorWorkStatusConfig())) {
            logger.info("DoctorDetailVegaDoctorTag script->setWorkStatus, doctorWorkStatusConfig is null");
            return;
        }
        if (!doctorDetailHeadConfig.getDoctorWorkStatusConfig().getShowFlag()) {
            logger.info("DoctorDetailVegaDoctorTag script->setWorkStatus, showFlag is false");
            return;
        }
        //获取医生工作状态
        Integer workStatus = doctorWorkStatusService.queryDoctorWorkStatus(originalDoctorDetail.getDoctorPin());
        logger.info("DoctorDetailVegaDoctorTag script->setWorkStatus, workStatus:{}", workStatus);
        result.put("workStatus", workStatus);
        //如果医生状态不是“开诊”时，返回提示文案
        if (!FrontConstant.DOCTOR_WORK_STATUS_WORKING.equals(workStatus)) {
            result.put("offlinePrompt", doctorDetailHeadConfig.getDoctorWorkStatusConfig().getOfflinePrompt());
        }
    }

    /**
     * 设置邀请状态
     *
     * @param originalDoctorDetail 医生详情
     * @param requestParam 入参
     * @param result 返回对象
     */
    private void setServiceInviteStatus(DoctorInfoDetailClientDTO originalDoctorDetail, QueryDoctorDetailParam requestParam, Map<String, Object> result) {
        //根据key获取邀请数据
        String inviteData = jimRedisService.get(RedisConstant.INVITE_DOCTOR_PREFIX_KEY + requestParam.getPin() + originalDoctorDetail.getDoctorId());
        //根据缓存中数据是否为空，设置邀请状态
        result.put("serviceInviteStatus", StringUtil.isNotBlank(inviteData));
        logger.info("DoctorDetailVegaDoctorTag script->setWorkStatus, pin:{}, doctorId:{}, inviteStatus:{}", requestParam.getPin(), originalDoctorDetail.getDoctorId(), StringUtil.isNotBlank(inviteData));
    }
}
