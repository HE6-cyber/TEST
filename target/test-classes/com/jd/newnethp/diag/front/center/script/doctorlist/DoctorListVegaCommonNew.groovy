package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import groovy.lang.Binding;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @className: DoctorListVegaCommon
 * @description: 医生列表里通用（混合）类
 * 1；返回医生首页的地址，eg：卫材和私域跳转地址不同
 * @author: guoyi11
 * @date: 2023/5/25
 **/
public class DoctorListVegaCommonNew extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Value('${ducc-env}')
    private String env;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorListVegaCommon script binging={}", JsonUtil.toJSONString(binding));
        // 返回数据结构 Map<医生id字符串类型，Map<属性名，属性值>>
        Map<String, Map<String, Object>> result = new HashMap<>();

        // 搜索返回的医生列表信息
        List<DoctorListItemDTO> doctorListItemDtos = null;
        if (Objects.nonNull(binding.getVariable("doctorItemList"))) {
            doctorListItemDtos = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            logger.info("DoctorListVegaServiceShow script doctorListItemDtos = {}", JsonUtil.toJSONString(doctorListItemDtos));
        }
        if (CollectionUtil.isEmpty(doctorListItemDtos)) {
            return result;
        }

        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            //url
            String url = getLinkUrl(binding,doctorListItemDto);
            if (StringUtils.isNotEmpty(url)) {
                Map<String, Object> map = new HashMap<>();
                map.put("doctorHomeUrl", url);
                logger.info("DoctorListVegaServiceShow.filterServiceInfo doctorId:{}, map:{}",doctorListItemDto.getDoctorId(), JsonUtil.toJSONString(map));

                result.put(doctorListItemDto.getDoctorId().toString(), map);
            }
        }
        logger.info("DoctorListVegaServiceShow.result result:{}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 获取跳转url
     * @return
     */
    private String getLinkUrl( Binding binding,DoctorListItemDTO doctorListItemDto) {
        // 医生信息
        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (Objects.nonNull(binding.getVariable("doctorListSearchSuppor"))) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
            logger.info("DoctorListVegaCommon script doctorListSearchSuppor = {}", JsonUtil.toJSONString(doctorListSearchSuppor));
        }
        if (Objects.isNull(doctorListSearchSuppor)) {
            return null;
        }
        QueryDoctorListParam doctorListParamDTO =  doctorListSearchSuppor.getQueryDoctorListParam();
        if (Objects.isNull(doctorListParamDTO)) {
            return null;
        }

        //租户
        String tenantId = doctorListParamDTO.getTenantId();
        if(StringUtils.isNotBlank(tenantId) && tenantId.contains(",")) {
            //公域租户支持私域医生查询
            tenantId = "JD8888";
        }
        if (StringUtils.isBlank(tenantId)) {
            //默认用公域跳转链接
            tenantId = "JD8888";
        }

        String linkUrlConfig = getLinkUrlConfig();
        logger.info("DoctorListVegaCommon-getLinkUrl linkUrlConfig={}",linkUrlConfig);
        JSONObject jsonObject = JSONObject.parseObject(linkUrlConfig);
        JSONObject allUrl = jsonObject.getJSONObject(tenantId);
        if (null == allUrl) {
            logger.info("DoctorListVegaCommon-getLinkUrl 没有当前租户的配置，tenantId={}",tenantId);
            return null;
        }
        String url =  allUrl.getString(env);
        if (StringUtils.isBlank(url)) {
            logger.info("DoctorListVegaCommon-getLinkUrl 没有当前环境的配置，tenantId={}，env={}",tenantId,env);
            return null;
        }
        url = ParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONStringWithDateFormat(doctorListItemDto));
        url = url.replaceAll("\"", "");
        logger.info("DoctorListVegaCommon-getLinkUrl-url={}",url);
        return url;
    }

    /**
     * 获取租户url配置
     * @return
     */
    private String getLinkUrlConfig() {
        /***
         * grovvy 中doctorId=\${doctorId}
         */

        return "{\n" +
                "    \"JD8888\":{\n" +
                "        \"yfb\":\"https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=\${doctorId}\",\n" +
                "        \"production\":\"https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=\${doctorId}\"\n" +
                "    },\n" +
                "    \"JD1000\":{\n" +
                "        \"yfb\":\"https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=\${doctorId}\",\n" +
                "        \"production\":\"https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=\${doctorId}\"\n" +
                "    }\n" +
                "}";
    }
}
