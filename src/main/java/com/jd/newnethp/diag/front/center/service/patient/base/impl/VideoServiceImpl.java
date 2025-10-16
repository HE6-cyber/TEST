package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorScheduleQueryParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.AbstractPhoneService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.schedule.client.domain.ScheduleClientParam;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service("videoDiagnoseService")
public class VideoServiceImpl extends AbstractPhoneService {

    private Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * vegaEngine
     */
    @Autowired
    private VegaService vegaService;
    @Override
    protected DoctorServiceQueryClientParam buildParam(DoctorServiceParam param) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = super.buildParam(param);
        doctorServiceQueryClientParam.setServiceGroupList(Lists.newArrayList(2, 2007));
        try {
            Map<String, Object> scriptParam = new HashMap<>();
            scriptParam.put("param", param);
            scriptParam.put("doctorServiceQueryClientParam", doctorServiceQueryClientParam);
            vegaService.executeScript("VideoDiagQueryServiceBuildParamVega", scriptParam);
        } catch (Throwable e) {
            logger.error("VideoServiceImpl->buildParam,error", e);
        }
        return doctorServiceQueryClientParam;
    }

    @Override
    protected ScheduleClientParam buildScheduleParam(DoctorScheduleQueryParam doctorScheduleQueryParam) {
        ScheduleClientParam result = super.buildScheduleParam(doctorScheduleQueryParam);
        result.setItemType(2);
        return result;
    }

    @Override
    protected List<DoctorPhoneDiagDTO> queryService(DoctorServiceParam param, List<DoctorOpenServiceClientDTO> list) {
        List<DoctorPhoneDiagDTO> result = super.queryService(param, list);
        if(CollectionUtil.isNotEmpty(result)){
            //根据入参的skuid过滤判断当前要返回的服务的类型
            Integer businessScene = result.stream().filter(x -> Objects.equals(param.getSkuId(), x.getSkuId())).map(DoctorPhoneDiagDTO::getBusinessScene).findFirst().orElse(null);
            result = result.stream().filter(x -> Objects.equals(x.getBusinessScene(), businessScene)).collect(Collectors.toList());
        }
        result.forEach(p -> {
            if (param.getBeneficialId() != null && param.getBeneficialId() > 0) {
                p.setBusinessScene(369);
            } else {
                if(!Objects.equals(p.getBusinessScene(), 680)){
                    p.setBusinessScene((p.getProfessionType() != null && p.getProfessionType() != 1) ? 320 : 69);
                }
            }
        });

        Map<String, Object> scriptParam = new HashMap<>();
        scriptParam.put("param", param);
        scriptParam.put("doctorPhoneDiagDTOList", result);
        vegaService.executeScript("VideoDiagQueryServiceVega", scriptParam);
        return result;
    }
}
