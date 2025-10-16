package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.NethpDoctorTagRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpDoctorTagQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 查询推荐医生标签
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryRecommendDoctorTagScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryRecommendDoctorTagScript.class);
    @Resource
    private NethpDoctorTagRpc nethpDoctorTagRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        Map<String, Object> recommendDoctor = context.findContextVal("recommendDoctor",Map.class);
        if(Objects.isNull(recommendDoctor)){
            return null;
        }
        Long doctorId = Long.valueOf(recommendDoctor.get("doctorId").toString());
        Map<String,Object> result = Maps.newConcurrentMap();
        NethpDoctorTagQueryParam nethpDoctorTagQueryParam = new NethpDoctorTagQueryParam();
        Set<Long> doctorIds = Sets.newHashSet();
        doctorIds.add(doctorId);
        nethpDoctorTagQueryParam.setDoctorIds(doctorIds);
        try{
            Map<Long, List<EntityTagRelationDTO>> tagMaps = nethpDoctorTagRpc.queryDoctorTagAggList(nethpDoctorTagQueryParam);
            if(MapUtils.isEmpty(tagMaps)){
                return null;
            }
            List<EntityTagRelationDTO> doctorInfoTags = tagMaps.get(Long.valueOf(recommendDoctor.get("doctorId").toString()));
            result.put("recommendDoctorInfoTags",doctorInfoTags);
            return result;
        }catch (Exception e){
            logger.info("SubmitOrderCardQueryDoctorTagScript-->error,doctorId:{}",doctorId,e);
        }
        return null;
    }
}
