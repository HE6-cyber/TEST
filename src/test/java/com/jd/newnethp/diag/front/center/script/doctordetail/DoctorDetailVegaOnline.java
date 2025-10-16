package com.jd.newnethp.diag.front.center.script.doctordetail;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ActiveDoctorExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 医生详情-在线状态
 */
public class DoctorDetailVegaOnline extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private ActiveDoctorExportRpc activeDoctorExportRpc;
    @Autowired
    private DoctorWorkStatusExportServiceRpc doctorWorkStatusExportServiceRpc;

    @Override
    public Object run(Binding binding) {

        logger.info("DoctorDetailVegaOnline script binging={}", JsonUtil.toJSONString(binding));

        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaOnline script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }

        Integer jobType = originalDoctorDetail.getJobType();
        logger.info("DoctorDetailVegaOnline script->doctorId={},jobType={}",originalDoctorDetail.getDoctorId(),jobType);
        List<Long> doctorIdList = new ArrayList<>();
        doctorIdList.add(originalDoctorDetail.getDoctorId());
        //全职
        if(jobType == 2){
            Map<Long, Boolean> qzOnlien = doctorWorkStatusExportServiceRpc.queryDcotorActive(doctorIdList);
            if (MapUtils.isNotEmpty(qzOnlien) && Objects.nonNull(qzOnlien.get(originalDoctorDetail.getDoctorId()))) {
                result.put("doctorOnLineStatus", qzOnlien.get(originalDoctorDetail.getDoctorId()));
            }
        }
        //兼职
        if(jobType == 1){
            Map<Long, Boolean> jzOnline = activeDoctorExportRpc.queryDcotorActive(doctorIdList);
            if (MapUtils.isNotEmpty(jzOnline) && Objects.nonNull(jzOnline.get(originalDoctorDetail.getDoctorId()))) {
                result.put("doctorOnLineStatus", jzOnline.get(originalDoctorDetail.getDoctorId()));
            }
        }
        return result;
    }
}
