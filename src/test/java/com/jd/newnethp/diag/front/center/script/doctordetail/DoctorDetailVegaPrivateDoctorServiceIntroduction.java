package com.jd.newnethp.diag.front.center.script.doctordetail;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 私人医生服务说明
 * author zhangshaodi
 *
 * @date 2023/5/10 20:01
 */
public class DoctorDetailVegaPrivateDoctorServiceIntroduction extends SingletonScript {
    @Override
    public Object run(Binding binding) {

        logger.info("DoctorDetailVegaDoctorDesc script binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaDoctorDesc script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }

        String doctorGoodAt = originalDoctorDetail.getDoctorGoodAt();

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("title","邀请您加入私人医生服务");
        jsonObject.put("goodAt","我专业擅长:"+doctorGoodAt);
        jsonObject.put("introduction","将为您提供专属、长期、稳定的照护和伴随；您的健康或疾病问题，可以找我交流。");

        //非医时标题和说明要修改
        Integer professionType = originalDoctorDetail.getProfessionInfoList().get(0).getProfessionType();
        if(professionType != 1){
            jsonObject.put("title","邀请您加入会员服务");
            jsonObject.put("introduction","为您提供专属健康方案，在服务周期内为您提供健康咨询服务，陪伴您一起成长。");
        }
        result.put("serviceIntroduction",jsonObject);
        logger.info("DoctorDetailVegaDoctorDesc script result= {}", JsonUtil.toJSONString(result));
        return result;
    }
}
