package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDescDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 医生描述信息构建脚本
 * @author pengdeman
 */
public class DoctorDetailDoctorDescribeScript extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("doctorDetail") || !binding.hasVariable("doctorDetailResponse")) {
            logger.info("DoctorDetailDoctorDescribeScript->入参为空！");
            return null;
        }
        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("doctorDetail");
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailResponse");

        List<DoctorDescDTO> result = new ArrayList<>();
        DoctorDescDTO goodAtDesc = new DoctorDescDTO();
        goodAtDesc.setTitle("专业擅长");
        goodAtDesc.setType("goodAt");
        if (StringUtils.isNotBlank(doctorDetail.getDoctorGoodAt())) {
            goodAtDesc.setContent(doctorDetail.getDoctorGoodAt().replaceAll("\"", "'"));
        }else {
            goodAtDesc.setContent("擅长待维护，请耐心等待");
        }
        result.add(goodAtDesc);

        DoctorDescDTO doctorIntroDesc = new DoctorDescDTO();
        doctorIntroDesc.setTitle("个人简介");
        doctorIntroDesc.setType("doctorResume");
        if (StringUtils.isNotBlank(doctorDetail.getDoctorIntro())) {
            doctorIntroDesc.setContent(doctorDetail.getDoctorIntro().replaceAll("\"", "'"));
        }else {
            doctorIntroDesc.setContent("简介待维护，请耐心等待");
        }
        result.add(doctorIntroDesc);

        if (StringUtils.isNotBlank(doctorDetail.getScientificResults())) {
            DoctorDescDTO scientificResultsDesc = new DoctorDescDTO();
            scientificResultsDesc.setTitle("科研成果");
            scientificResultsDesc.setType("scientificPayoffs");
            scientificResultsDesc.setContent(doctorDetail.getScientificResults().replaceAll("\"", "'"));
            result.add(scientificResultsDesc);
        }

        if (StringUtils.isNotBlank(doctorDetail.getHonors())) {
            DoctorDescDTO honorsDesc = new DoctorDescDTO();
            honorsDesc.setTitle("表彰荣誉");
            honorsDesc.setType("commendationHonor");
            honorsDesc.setContent(doctorDetail.getHonors().replaceAll("\"", "'"));
            result.add(honorsDesc);
        }

        if (StringUtils.isNotBlank(doctorDetail.getEducationalAdvancement())) {
            DoctorDescDTO educationalAdvancementDesc = new DoctorDescDTO();
            educationalAdvancementDesc.setTitle("教育进修");
            educationalAdvancementDesc.setType("educationalAdvancement");
            educationalAdvancementDesc.setContent(doctorDetail.getEducationalAdvancement().replaceAll("\"", "'"));
            result.add(educationalAdvancementDesc);
        }

        if (StringUtils.isNotBlank(doctorDetail.getSocialEngagement())) {
            DoctorDescDTO socialEngagementDesc = new DoctorDescDTO();
            socialEngagementDesc.setTitle("社会任职");
            socialEngagementDesc.setType("socialJob");
            socialEngagementDesc.setContent(doctorDetail.getSocialEngagement().replaceAll("\"", "'"));
            result.add(socialEngagementDesc);
        }

        if (StringUtils.isNotBlank(doctorDetail.getWorkExperience())) {
            DoctorDescDTO workExperienceDesc = new DoctorDescDTO();
            workExperienceDesc.setTitle("工作经历");
            workExperienceDesc.setType("workExperience");
            workExperienceDesc.setContent(doctorDetail.getWorkExperience().replaceAll("\"", "'"));
            result.add(workExperienceDesc);
        }
        doctorDetailResponse.setDoctorDescList(result);
        return null;
    }
}
