package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.alibaba.fastjson.JSON;
import com.jd.nethp.corporate.marketing.c.export.marketing.doctorboard.dto.DoctorTwReceptDiagDurationDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAverageResponseTime;
import com.jd.newnethp.diag.front.center.common.enums.ResponseTimeEnum;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorDiagAvgDurationExportServiceRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 医生平均等待时常实现
 *
 * @author pengdeman
 */
@Service
public class DoctorAverageResponseTimeServiceImpl implements DoctorAverageResponseTimeService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private DoctorDiagAvgDurationExportServiceRpc doctorDiagAvgDurationExportServiceRpc;

    @Override
    public DoctorAverageResponseTimeDTO getResponseTime(Double responseMinute) {
        try {
            DoctorAverageResponseTime result = doGetResponseTime(responseMinute);
            logger.info("DoctorAverageResponseTimeService getResponseTime result={}", JSON.toJSONString(result));
            if (result == null) {
                return null;
            }
            DoctorAverageResponseTimeDTO resultDTO = new DoctorAverageResponseTimeDTO();
            BeanUtils.copyProperties(result, resultDTO);
            resultDTO.setResponseMinute(responseMinute);
            return resultDTO;
        } catch (Exception e) {
            logger.error("DoctorAverageResponseTimeService getResponseTime Error", e);
        }
        return null;
    }

    @Override
    public DoctorAverageResponseTimeDTO getResponseTimeBySeconds(Double responseSeconds) {
        try {
            if (Objects.isNull(responseSeconds)) {
                return null;
            }
            Double responseMinute = responseSeconds / 60;
            return this.getResponseTime(responseMinute);
        } catch (Exception e) {
            logger.error("DoctorAverageResponseTimeService getResponseTimeBySeconds Error", e);
        }
        return null;
    }

    /**
     * 实际获取对象的方法
     * @param responseMinute
     * @return
     */
    private DoctorAverageResponseTime doGetResponseTime(Double responseMinute) {
        /**
         * 业务规则：
         * 等待时长<=15min，文案展示：平均等待 15分钟（维持线上逻辑，文案有变）
         * 15min<等待时长<=30min，向上取整，文案展示：平均等待 30分钟（维持线上逻辑，文案有变）
         * 30min<等待时长<=60min，向上取整，文案展示：平均等待 1小时（维持线上逻辑，文案有变）
         * 60min<等待时长<=120min，向上取整，文案展示：平均等待 2小时（维持线上逻辑，文案有变）
         * 2小时<等待时长x<=24小时，x向上取整，文案展示：平均等待  x小时（新逻辑，文案有变）
         * 等待时长x>24小时，x向上取整，文案展示：平均等待  x小时（新逻辑，文案有变）
         */
        // 处理传入的是null
        if (responseMinute == null) {
            logger.info("DoctorAverageResponseTimeService doGetResponseTime responseMinute isNull");
            return null;
        }

        logger.info("DoctorAverageResponseTimeService doGetResponseTime responseMinute={}", responseMinute);

        // 为避免double精度问题，使用BigDecimal进行大小比较
        BigDecimal paramResponseMinute = new BigDecimal(String.valueOf(responseMinute));
        if(paramResponseMinute.compareTo(new BigDecimal(0)) == 0){
            return ResponseTimeEnum.RESPONSE_TIME_15_MINUTE.getDoctorAverageResponseTime();
        }

        if (paramResponseMinute.compareTo(new BigDecimal(999999)) == 0) {
            logger.info("DoctorAverageResponseTimeService doGetResponseTime responseMinute is {} return null", paramResponseMinute);
            return null;
        }

        // enum 可以处理2小时以内的规则
        for (ResponseTimeEnum responseTimeEnum : ResponseTimeEnum.values()) {
            BigDecimal enumResponseMinute = new BigDecimal(String.valueOf(responseTimeEnum.getResponseTime()));
            if (paramResponseMinute.compareTo(enumResponseMinute) <= 0) {
                return responseTimeEnum.getDoctorAverageResponseTime();
            }
        }

        // 大于2小时，向上取整
        int hours = (int) Math.ceil(responseMinute / 60.0);
        return new DoctorAverageResponseTime(hours + "", "小时", "平均等待", "");
    }

    @Override
    public DoctorAverageResponseTimeDTO getResponseTimeByDoctorId(Long doctorId) {
        DoctorTwReceptDiagDurationDTO doctorTwReceptDiagDurationDTO = doctorDiagAvgDurationExportServiceRpc.queryPersonTwReceptDuration(doctorId);
        try {
            if (doctorTwReceptDiagDurationDTO == null){
                return null;
            }
            int flag = TimeUtil.timeJudge();
            // 取“平均接诊时长”或者“医生平均回复时长”中最长的时间
            BigDecimal personDayAverage = null;
            // 平均接诊时长
            BigDecimal personDayAverageDuration = null;
            // 平均回复时长
            BigDecimal personDayAverageReplyDuration = null;
            if (flag == 1){//白天
                personDayAverageDuration = doctorTwReceptDiagDurationDTO.getPersonDayAverageDuration();
                personDayAverageReplyDuration = doctorTwReceptDiagDurationDTO.getPersonDayAverageReplyDuration();
            }else if (flag == 2){//晚上
                personDayAverageDuration = doctorTwReceptDiagDurationDTO.getPersonNightAverageDuration();
                personDayAverageReplyDuration = doctorTwReceptDiagDurationDTO.getPersonNightAverageReplyDuration();
            }else if(flag == 3){//凌晨
                personDayAverageDuration = doctorTwReceptDiagDurationDTO.getPersonMidnightAverageDuration();
                personDayAverageReplyDuration = doctorTwReceptDiagDurationDTO.getPersonMidnightAverageReplyDuration();
            }
            // 下游接口可能没有返回这个字段
            if (personDayAverageDuration == null && personDayAverageReplyDuration == null){
                return null;
            }
            if(personDayAverageDuration!=null && personDayAverageReplyDuration!=null){
                // 比较大小
                int result = personDayAverageDuration.compareTo(personDayAverageReplyDuration);
                if (result >= 0) {
                    personDayAverage=personDayAverageDuration;
                } else{
                    personDayAverage=personDayAverageReplyDuration;
                }
            }else if (personDayAverageDuration == null && personDayAverageReplyDuration != null){
                personDayAverage=personDayAverageReplyDuration;
            }else if (personDayAverageDuration != null && personDayAverageReplyDuration == null){
                personDayAverage=personDayAverageDuration;
            }
            return this.getResponseTime(personDayAverage.doubleValue());
        } catch (Exception e) {
            logger.error("DoctorAverageResponseTimeService getResponseTimeBySeconds Error", e);
        }
        return null;
    }
}
