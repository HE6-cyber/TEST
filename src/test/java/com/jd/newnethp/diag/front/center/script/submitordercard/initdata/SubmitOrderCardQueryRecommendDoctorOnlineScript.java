package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ActiveDoctorExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 查询推荐医生在线状态
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryRecommendDoctorOnlineScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryRecommendDoctorOnlineScript.class);

    @Autowired
    private ActiveDoctorExportRpc activeDoctorExportRpc;
    @Autowired
    private DoctorWorkStatusExportServiceRpc doctorWorkStatusExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        NethpDoctorCombinedDTO recommendDoctorInfo = context.findContextVal("recommendDoctorInfo",NethpDoctorCombinedDTO.class);
        List<Long> doctorIdList = new ArrayList<>();
        List<Integer> jobTypes = Lists.newArrayList();
        if(Objects.nonNull(recommendDoctorInfo)){
            doctorIdList.add(recommendDoctorInfo.getDocId());
            jobTypes.add(recommendDoctorInfo.getJobType());
        }
        NethpDoctorCombinedDTO recommendVideoDoctorInfo = context.findContextVal("recommendVideoDoctorInfo",NethpDoctorCombinedDTO.class);
        if(Objects.nonNull(recommendVideoDoctorInfo)){
            doctorIdList.add(recommendVideoDoctorInfo.getDocId());
            jobTypes.add(recommendVideoDoctorInfo.getJobType());
        }
        if(CollectionUtil.isEmpty(doctorIdList)){
            return null;
        }
        Map<String,Object> reslut = Maps.newConcurrentMap();
        Map<String,Object> onlineResult = Maps.newConcurrentMap();
        if(jobTypes.size()==1 || jobTypes.stream().distinct().count()<=1){
            if(Objects.equals(recommendDoctorInfo.getJobType(),2)){
                Map<Long, Boolean> job2DoctorOnline = doctorWorkStatusExportServiceRpc.queryDcotorActive(doctorIdList);
                setOnline(job2DoctorOnline,onlineResult);
            }else{
                Map<Long, Boolean> job1DoctorOnline = activeDoctorExportRpc.queryDcotorActive(doctorIdList);
                setOnline(job1DoctorOnline,onlineResult);
            }
        }else{
            Map<Long, Boolean> job1DoctorOnline = activeDoctorExportRpc.queryDcotorActive(doctorIdList);
            Map<Long, Boolean> job2DoctorOnline = doctorWorkStatusExportServiceRpc.queryDcotorActive(doctorIdList);
            setOnline(job1DoctorOnline,onlineResult);
            setOnline(job2DoctorOnline,onlineResult);
        }
        reslut.put("doctorOnline",onlineResult);
        return reslut;
    }

    private void setOnline(Map<Long, Boolean> queryDcotorActiveResult,Map<String,Object> result){
        if(MapUtils.isNotEmpty(queryDcotorActiveResult)){
            for (Map.Entry<Long, Boolean> entry : queryDcotorActiveResult.entrySet()) {
                if(Objects.nonNull(entry.getValue())){
                    result.put(entry.getKey().toString(),entry.getValue());
                }
            }
        }

    }
}
