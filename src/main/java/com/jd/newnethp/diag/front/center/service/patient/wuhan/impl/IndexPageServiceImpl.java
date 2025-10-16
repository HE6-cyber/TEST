package com.jd.newnethp.diag.front.center.service.patient.wuhan.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AdmissionDetailsDTO;
import com.jd.newnethp.diag.front.center.service.patient.wuhan.IndexPageService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 请填写类的描述
 *
 * @author chaijin12
 * @date 2020-01-30 17:45
 */
@Service
public class IndexPageServiceImpl implements IndexPageService {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * jimdb服务
     */
    @Resource
    private JimRedisService jimRedisService;

    @AngelEyeInvoker(description = "获取缓存中的订单数据")
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.IndexPageServiceImpl.getAdmissionDetails", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AdmissionDetailsDTO getAdmissionDetails() {
        AdmissionDetailsDTO admissionDetailsDTO = null;
        try{
            Date start = new Date();
            String admission = jimRedisService.get("image_text_common_and_fast_diag_doctor_reply");
            Date end = new Date();
            long castTime = end.getTime()-start.getTime();
            logger.info("IndexPageServiceImpl->getAdmissionDetails:获取rides缓存key:image_text_common_and_fast_diag_doctor_reply,value:{},耗时：{}",admission,castTime);
            List<HashMap> admissionDetailList = JsonUtil.parseArray(admission, HashMap.class);
            List<String> admissionInfo = new ArrayList<>(admissionDetailList.size());
            for (int i = 0; i < admissionDetailList.size(); i++) {
                Map map =  admissionDetailList.get(i);
                String pName = encodeName(map.get("patientName").toString());
                String dName = map.get("doctorName").toString();
                if(!StringUtils.isBlank(pName)&&!StringUtils.isBlank(dName)){
                    //王** 在接受 吕燕燕医生的专业咨询  医生加黑
                    admissionInfo.add(pName+" 在接受 <span>"+dName+"</span>医生的专业咨询");
                }
            }
            admissionDetailsDTO = new AdmissionDetailsDTO();
            admissionDetailsDTO.setSize(admissionInfo.size());
            admissionDetailsDTO.setTimestamp((new Date()).getTime()+"");
            Collections.shuffle(admissionInfo);
            admissionDetailsDTO.setAdmissionDetails(admissionInfo);
            return admissionDetailsDTO;
        }catch (Exception e){
            admissionDetailsDTO= null;
            logger.error("IndexPageServiceImpl->getAdmissionDetails:获取缓存信息异常：",e);
        }
        if(admissionDetailsDTO==null){
            admissionDetailsDTO.setSize(0);
            admissionDetailsDTO.setTimestamp((new Date()).getTime()+"");
            admissionDetailsDTO.setAdmissionDetails(new ArrayList<>());
        }
        return admissionDetailsDTO;
    }

    /**
     * 取姓名的第一个字，加两个*
     * @param name
     * @return
     */
    private String encodeName(String name){
        if(StringUtils.isBlank(name)){
            return null;
        }
        if(name.length()>0){
            String Asterisk=name.substring(0,1);
            return Asterisk+"**";
        }
        return null;
    }


}
