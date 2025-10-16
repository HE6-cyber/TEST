package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author zhangshibo13
 * @description: 医生主页 - 患者日记通天塔跳转url地址
 * @date 2022-03-17
 */
@Slf4j
@Component("doctorPatientDiary")
public class DoctorPatientDiaryUnitImpl implements DoctorDetailServiceUnit {
    
    /**
     * 配置中心
     */
    @Resource
    private DuccUtil duccUtil;
    
    /**
     * DOCTORID
     */
    private static final String DOCTORID = "doctorId";
    
    /**
     * URL
     */
    private static final String URL = "url";
    
    /**
     * 组装相关业务数据
     *
     * @param doctorDetail             医生基础信息
     * @param doctorDetailResponse     医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     * @param queryDoctorDetailParam   查询参数
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorPatientDiary", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        log.info("doctor_detail_frame_doctorPatientDiary->start");
        //1、从ducc获取患者日记url
        String diaryUrlConfig =  duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_DIARY_URL, "");
        log.info("doctor_detail_frame_doctorPatientDiary->从ducc获取配置的跳转diaryUrlConfig：{}",diaryUrlConfig);
        
        String diaryUrl = filterDiaryUrl(diaryUrlConfig,doctorDetail.getDoctorId());
        log.info("doctor_detail_frame_doctorPatientDiary->从ducc获取配置的跳转diaryUrl：{}",diaryUrl);
        
        //2、放入返回值中DoctorDetailConfigDTO doctorDetailResponse中
        doctorDetailResponse.setPatientDiaryUrl(diaryUrl);
    }
    
    /**
     * filterDiaryUrl
     *
     * @param diaryUrlConfig 日记url配置
     * @param doctorId       医生ID
     * @return {@link String}
     */
    private String filterDiaryUrl(String diaryUrlConfig, Long doctorId) {
        //[{"doctorId":"1323123123","url":"xxxx"},{"doctorId":"2312312312","url":"xxxx"},{"doctorId":"1231234231","url":"xxxx"}]
        try{
            JSONArray diaryUrlArray = JSON.parseArray(diaryUrlConfig);
            if(Objects.nonNull(diaryUrlArray) && Boolean.FALSE.equals(diaryUrlArray.isEmpty())){
                String doctorIdStr = String.valueOf(doctorId);
                for (int i = 0;i < diaryUrlArray.size();i++){
                    JSONObject doctorUrlObj = diaryUrlArray.getJSONObject(i);
                    String duccDoctorId = doctorUrlObj.getString(DOCTORID);
                    if(doctorIdStr.equals(duccDoctorId)){
                        return doctorUrlObj.getString(URL);
                    }
                }
            }
            log.warn("doctor_detail_frame_doctorPatientDiary->filterDiaryUrl 解析ducc配置，ducc没有找到当前医生id:{}对应的url",doctorId);
            return StringUtils.EMPTY;
        }catch (Exception e){
            log.error("doctor_detail_frame_doctorPatientDiary->filterDiaryUrl 解析ducc配置，获取医生对应的日记url错误",e);
            return StringUtils.EMPTY;
        }
    }
}


