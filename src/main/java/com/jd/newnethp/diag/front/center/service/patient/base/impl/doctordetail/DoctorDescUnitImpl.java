package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDescDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 医生主页-医生描述信息（擅长、简介）构建
 *
 * @author pengdeman
 * @date 2021-04-15 10:44
 */
@Slf4j
@Component("doctorDesc")
public class DoctorDescUnitImpl implements DoctorDetailServiceUnit {

    @Resource
    private VegaService vegaService;
    @Resource
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorDesc", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse,
                                      DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            Boolean doctorDescSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctor_detail_frame_doctorDesc_switch", false);
            if (doctorDescSwitch) {
                Map<String, Object> param = Maps.newHashMapWithExpectedSize(8);
                param.put("doctorDetail", doctorDetail);
                param.put("queryDoctorDetailParam", queryDoctorDetailParam);
                param.put("doctorDetailResponse", doctorDetailResponse);
                vegaService.executeScript("DoctorDetailDoctorDescribeScript", param);
                return;
            }
            //拿到医生描述配置信息
            List<Map<String, Object>> doctorDescConfig = (List<Map<String, Object>>) doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_DESC_CONFIG_KEY);
            log.info("doctor_detail_frame_doctorDesc->doctorDescConfig: {}", doctorDescConfig);
            if (CollectionUtil.isEmpty(doctorDescConfig)) {
                return;
            }

            String doctorDescConfigString = JsonUtil.toJSONString(doctorDescConfig);

            //构建替换配置信息中的变量的对象
            Map<String, Object> variateParam = new HashMap<>(8);
            if (StringUtils.isNotBlank(doctorDetail.getDoctorGoodAt())) {
                variateParam.put(DoctorDetailConstant.PEFER_CONFIG_KEY, doctorDetail.getDoctorGoodAt().replaceAll("\"", "'"));
            }else {
                variateParam.put(DoctorDetailConstant.PEFER_CONFIG_KEY,"擅长待维护，请耐心等待");
            }
            if (StringUtils.isNotBlank(doctorDetail.getDoctorIntro())) {
                variateParam.put(DoctorDetailConstant.DESCRIPTION_CONFIG_KEY, doctorDetail.getDoctorIntro().replaceAll("\"", "'"));
            }else {
                variateParam.put(DoctorDetailConstant.DESCRIPTION_CONFIG_KEY,"简介待维护，请耐心等待");
            }
            if (StringUtils.isNotBlank(doctorDetail.getScientificResults())) {
                variateParam.put(DoctorDetailConstant.RESEARCH_CONFIG_KEY, doctorDetail.getScientificResults().replaceAll("\"", "'"));
            }
            if (StringUtils.isNotBlank(doctorDetail.getHonors())) {
                variateParam.put(DoctorDetailConstant.HONOR_CONFIG_KEY, doctorDetail.getHonors().replaceAll("\"", "'"));
            }
            if (StringUtils.isNotBlank(doctorDetail.getEducationalAdvancement())) {
                variateParam.put(DoctorDetailConstant.STUDY_CONFIG_KEY, doctorDetail.getEducationalAdvancement().replaceAll("\"", "'"));
            }
            if (StringUtils.isNotBlank(doctorDetail.getSocialEngagement())) {
                variateParam.put(DoctorDetailConstant.JOB_CONFIG_KEY, doctorDetail.getSocialEngagement().replaceAll("\"", "'"));
            }
            if (StringUtils.isNotBlank(doctorDetail.getWorkExperience())) {
                variateParam.put(DoctorDetailConstant.WORK_CONFIG_KEY, doctorDetail.getWorkExperience().replaceAll("\"", "'"));
            }
            String variateParamString = JsonUtil.toJSONString(variateParam);
            log.info("doctor_detail_frame_doctorDesc->variateParamString converBefore: {}", variateParamString);
            //替换配置中的变量
            String replaceResult = ParseParamterUtil.findParamAndReplace(doctorDescConfigString, variateParamString);
            replaceResult = replaceResult.replaceAll("\\\n", "\\\\n");
            log.info("doctor_detail_frame_doctorDesc->replaceResult: {}", replaceResult);
            List<DoctorDescDTO> result = JsonUtil.parseArray(replaceResult, DoctorDescDTO.class);
            doctorDetailResponse.setDoctorDescList(result);
        } catch (Exception e) {
            log.error("doctor_detail_frame_doctorDesc->error=", e);
        }
    }

}
