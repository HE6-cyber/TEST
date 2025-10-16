package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.hospital.EntityTagRelationExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagRelationClientDTO;
import com.jdh.nethp.doctor.base.client.param.relation.EntityTagRelationParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 医生主页京东优选专家banner组件
 * 只返回是否展示标记
 * @author pengdeman
 */
public class DoctorDetailExpertBannerScript extends SingletonScript {

    @Autowired
    private EntityTagRelationExportServiceRpc entityTagRelationExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        if (Objects.isNull(binding.getVariable("originalDoctorDetail"))) {
            logger.info("DoctorDetailExpertBannerScript->doctorDetail入参为空！");
            return null;
        }
        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
        if (Objects.isNull(doctorDetail.getDoctorId())) {
            logger.info("DoctorDetailExpertBannerScript->doctorDetail.getDoctorId()为空！");
            return null;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("vipRecommendedDoctor", Boolean.FALSE);
        EntityTagRelationParam entityTagRelationParam = new EntityTagRelationParam();
        entityTagRelationParam.setTagId("10682");
        entityTagRelationParam.setEntityType(2);
        entityTagRelationParam.setTagType(3);
        entityTagRelationParam.setEntityIdList(Collections.singletonList(doctorDetail.getDoctorId().toString()));
        List<EntityTagRelationClientDTO> entityTagRelationList = entityTagRelationExportServiceRpc.queryEntityTagInfoList("DoctorDetailExpertBannerScript", entityTagRelationParam);
        if (CollectionUtils.isEmpty(entityTagRelationList)) {
            logger.info("DoctorDetailExpertBannerScript->queryEntityTagInfoList->未查到实体标签信息！entityTagRelationParam={}", JsonUtil.toJSONString(entityTagRelationParam));
            return result;
        }
        result.put("vipRecommendedDoctor", Boolean.TRUE);
        return result;
    }
}
