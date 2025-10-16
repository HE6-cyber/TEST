package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.nethp.corporate.marketing.c.export.marketing.doctorboard.dto.DoctorTwReceptDiagDurationDTO;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.WaitReceptTimeDTO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorDiagAvgDurationExportServiceRpc;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting1
 * @Date 2024/3/5
 * @Description: 医生等待时长
 * @Version 1.0
 */
@Component
public class PreDiagWaitDoctorReceptInit extends AbstractPreDiagGuideCodeInitComponent {

    @Resource
    private DoctorDiagAvgDurationExportServiceRpc doctorDiagAvgDurationExportServiceRpc;

    @Resource
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;


    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DIAG_DOCTOR_WAIT_RECEPT;
    };

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object doctorId = preDiagGuideBaseParam.findParamVal("doctorId",Object.class);
        if(Objects.isNull(doctorId)){
            return null;
        }
        DoctorTwReceptDiagDurationDTO doctorPersonTwReceptDiagDurationDTO = doctorDiagAvgDurationExportServiceRpc.queryPersonTwReceptDuration(Long.valueOf(doctorId.toString()));
        if (doctorPersonTwReceptDiagDurationDTO == null ){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        int flag = TimeUtil.timeJudge();
        BigDecimal personAverageDuration = null;
        BigDecimal levelAverageDuration = null;
        if (Objects.equals(flag,1)){
            personAverageDuration = doctorPersonTwReceptDiagDurationDTO.getPersonDayAverageDuration();
            levelAverageDuration = doctorPersonTwReceptDiagDurationDTO.getLevelDayAverageDuration();
        }else if (Objects.equals(flag,2)){
            personAverageDuration = doctorPersonTwReceptDiagDurationDTO.getPersonNightAverageDuration();
            levelAverageDuration = doctorPersonTwReceptDiagDurationDTO.getLevelNightAverageDuration();
        } else if (Objects.equals(flag,3)){
            personAverageDuration = doctorPersonTwReceptDiagDurationDTO.getPersonMidnightAverageDuration();
            levelAverageDuration = doctorPersonTwReceptDiagDurationDTO.getLevelMidnightAverageDuration();
        }
        if (personAverageDuration == null){
            return null;
        }
        WaitReceptTimeDTO waitReceptTimeDTO = new WaitReceptTimeDTO();
        waitReceptTimeDTO.setTimeFlag(flag);
        waitReceptTimeDTO.setLevelAverageDuration(levelAverageDuration);
        waitReceptTimeDTO.setPersonAverageDuration(personAverageDuration);
        DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTime(personAverageDuration.doubleValue());
        if(Objects.isNull(responseTimeDTO)){
            return null;
        }
        StringBuilder stringBuilder = new StringBuilder();
        String waitTimeText = stringBuilder.append(responseTimeDTO.getAverageResponseTime()).append(responseTimeDTO.getTimeUnit()).toString();
        waitReceptTimeDTO.setWaitTimeText(waitTimeText);
        context.put(PreDiagGuideConstant.DOCTOR_WAIT_RECEPT_TIME, waitReceptTimeDTO);

        return context;
    }
}
