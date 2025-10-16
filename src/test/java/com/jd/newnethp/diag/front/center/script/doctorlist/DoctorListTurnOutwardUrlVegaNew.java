package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Classname DoctorListTurnOutwardUrlVega
 * @Description 医生卡片跳转匹配外链
 * @Date 2023/6/12 5:21 下午
 * @Created by xuheng
 */
public class DoctorListTurnOutwardUrlVegaNew extends SingletonScript {

    /**
     * 不同租户医生跳转链接规则
     */
    private static final Map<String, String> TENANTID_URL = new HashMap<>();
    private static final Map<String, String> TENANTID_URL_YFB = new HashMap<>();
    private static final String DOCTOR_TURNOUTWARDURL = "turnOutwardUrl";
    @Value("${ducc-env}")
//    @Value('${ducc-env}')
    private String env;
    static {
        TENANTID_URL.put("JD1000", "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}");
        TENANTID_URL_YFB.put("JD1000", "https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}");
        TENANTID_URL.put("JD8888", "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}");
        TENANTID_URL_YFB.put("JD8888", "https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}");
    }
    //   static {
//        TENANTID_URL.put('JD1000', 'https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}');
//        TENANTID_URL_YFB.put('JD1000', 'https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}');
//        TENANTID_URL.put('JD8888','https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}');
//        TENANTID_URL_YFB.put('JD8888', 'https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}');
//   }
    @Override
    public Object run(Binding binding) {
        logger.info("DoctorListTurnOutwardUrlVega script binging={}", JsonUtil.toJSONString(binding));
        // 搜索返回的医生列表信息
        List<DoctorListItemDTO> doctorListItemDtos = null;
        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = null;
        if (binding.hasVariable("doctorItemList") && binding.hasVariable("doctorInfoMap")) {
            doctorListItemDtos = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
            logger.info("DoctorListTurnOutwardUrlVega script  = {}", JsonUtil.toJSONString(doctorInfoMap));
        }
        if (CollectionUtil.isEmpty(doctorListItemDtos) || MapUtils.isEmpty(doctorInfoMap)) {
            return null;
        }
        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            DoctorDetailInfoDTO doctorInfoDTO = doctorInfoMap.get(doctorListItemDto.getDoctorId());
            if (doctorInfoDTO == null || StringUtil.isEmpty(doctorInfoDTO.getTenantId())){
                continue;
            }
            String url = getUrl(doctorInfoDTO.getTenantId());
            if (StringUtil.isNotEmpty(url)){
                String prefectUrl = ContentReplaceUtil.getReplaceCompletedContent(url, JsonUtil.toJSONString(doctorInfoDTO));
                doctorListItemDto.getExtendInfo().put(DOCTOR_TURNOUTWARDURL,prefectUrl);
            }
        }
        return null;
    }

    private String getUrl(String tenantId){
        Map<String, String> map = TENANTID_URL;
        if(Objects.equals(env, "yfb")){
            map = TENANTID_URL_YFB;
        }
        String url = map.get(tenantId);
        return url;
    }
}
