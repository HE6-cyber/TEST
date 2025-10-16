package com.jd.newnethp.diag.front.center.service.script.feedbackinfo;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.corporate.marketing.c.export.marketing.doctorboard.dto.DoctorTwReceptDiagDurationDTO;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorDiagAvgDurationExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 医生平均接诊时长处理脚本
 *
 * @author pengdeman
 */
public class AverageResponseTimeScript extends SingletonScript {

    @Resource
    private DoctorDiagAvgDurationExportServiceRpc doctorDiagAvgDurationExportServiceRpc;

    @Override
    public Object run(Binding binding) {

        DoctorAverageResponseTimeDTO result = new DoctorAverageResponseTimeDTO("-", "", "平均等待", "", 0);

        if (!binding.hasVariable("doctorId")) {
            logger.error("AverageResponseTimeScript->doctorId is null!");
            return result;
        }
        Long doctorId = (Long) binding.getVariable("doctorId");
        Boolean isWeekend = TimeUtil.isWeekend();
        //Boolean isWeekend = true;
        int timeRange = TimeUtil.timeJudge();

        DoctorTwReceptDiagDurationDTO doctorTwReceptDiagDuration = doctorDiagAvgDurationExportServiceRpc.queryPersonTwReceptDuration(doctorId);
        if (Objects.isNull(doctorTwReceptDiagDuration)){
            logger.error("AverageResponseTimeScript->通过医生id没有查出接诊时长信息!接口：doctorDiagAvgDurationExportServiceRpc.queryPersonTwReceptDuration，医生id=》{}", doctorId);
            return result;
        }

        // 取“平均接诊时长”或者“医生平均回复时长”中最长的时间
        BigDecimal personDayAverage = null;

        // 根据时间段设置工作日和周末的平均时长
        BigDecimal workdayAverageDuration = getAverageDuration(doctorTwReceptDiagDuration, timeRange, false);
        BigDecimal workdayAverageReplyDuration = getAverageReplyDuration(doctorTwReceptDiagDuration, timeRange, false);
        BigDecimal weekendAverageDuration = getAverageDuration(doctorTwReceptDiagDuration, timeRange, true);
        BigDecimal weekendAverageReplyDuration = getAverageReplyDuration(doctorTwReceptDiagDuration, timeRange, true);

        if (!isWeekend) {
            personDayAverage = getMaxDuration(workdayAverageDuration, workdayAverageReplyDuration, doctorId);
        } else {
            personDayAverage = getMaxDuration(weekendAverageDuration, weekendAverageReplyDuration, doctorId);
            if (Objects.isNull(personDayAverage)) {
                personDayAverage = getMaxDuration(workdayAverageDuration, workdayAverageReplyDuration, doctorId);
            }
        }

        if (Objects.isNull(personDayAverage)) {
            logger.info("AverageResponseTimeScript->医生id=》{} 处理后响应时长为空！是否周末={}, 时段={}, 等待时长信息={}", doctorId, isWeekend, timeRange, JsonUtil.toJSONString(doctorTwReceptDiagDuration));
            return result;
        }

        if (personDayAverage.compareTo(new BigDecimal(999999)) == 0) {
            logger.info("AverageResponseTimeScript->如果平均响应时长为999999特殊情况返回null！personDayAverage={}", personDayAverage);
            result = new DoctorAverageResponseTimeDTO("-", "", "平均等待", "", personDayAverage.doubleValue());
        } else if (personDayAverage.compareTo(new BigDecimal(15)) <= 0) {
            result = new DoctorAverageResponseTimeDTO("15", "分钟", "平均等待", "", personDayAverage.doubleValue());
        } else if (personDayAverage.compareTo(new BigDecimal(30)) <= 0) {
            result = new DoctorAverageResponseTimeDTO("30", "分钟", "平均等待", "", personDayAverage.doubleValue());
        } else if (personDayAverage.compareTo(new BigDecimal(60)) <= 0) {
            result = new DoctorAverageResponseTimeDTO("1", "小时", "平均等待", "", personDayAverage.doubleValue());
        } else if (personDayAverage.compareTo(new BigDecimal(120)) <= 0) {
            result = new DoctorAverageResponseTimeDTO("2", "小时", "平均等待", "", personDayAverage.doubleValue());
        } else {
            // 大于2小时，向上取整
            int hours = (int) Math.ceil(personDayAverage.doubleValue() / 60.0);
            result = new DoctorAverageResponseTimeDTO(hours + "", "小时", "平均等待", "", personDayAverage.doubleValue());
        }

        this.logPrint(timeRange, isWeekend, doctorTwReceptDiagDuration, result);
        return result;
    }

    /**
     * 获取平均响应时间
     * @param doctorTwReceptDiagDuration 响应时长接口返回数据
     * @param timeRange 时间段 1白天 2晚上 3凌晨
     * @param isWeekend 是否周末 true是 false否
     * @return 工作日平均响应时长
     */
    private BigDecimal getAverageDuration(DoctorTwReceptDiagDurationDTO doctorTwReceptDiagDuration, int timeRange, boolean isWeekend) {
        switch (timeRange) {
            case 1:
                return isWeekend ? doctorTwReceptDiagDuration.getPersonWeekendDayAverageDuration()
                        : doctorTwReceptDiagDuration.getPersonDayAverageDuration();
            case 2:
                return isWeekend ? doctorTwReceptDiagDuration.getPersonWeekendNightAverageDuration()
                        : doctorTwReceptDiagDuration.getPersonNightAverageDuration();
            case 3:
                return isWeekend ? doctorTwReceptDiagDuration.getPersonWeekendMidnightAverageDuration()
                        : doctorTwReceptDiagDuration.getPersonMidnightAverageDuration();
            default:
                return null;
        }
    }

    /**
     * 获取平均回复时间
     * @param doctorTwReceptDiagDuration 响应时长接口返回数据
     * @param timeRange 时间段 1白天 2晚上 3凌晨
     * @param isWeekend 是否周末 true是 false否
     * @return 工作日平均回复时长
     */
    private BigDecimal getAverageReplyDuration(DoctorTwReceptDiagDurationDTO doctorTwReceptDiagDuration, int timeRange, boolean isWeekend) {
        switch (timeRange) {
            case 1:
                return isWeekend ? doctorTwReceptDiagDuration.getPersonWeekendDayReplyDuration()
                        : doctorTwReceptDiagDuration.getPersonDayAverageReplyDuration();
            case 2:
                return isWeekend ? doctorTwReceptDiagDuration.getPersonWeekendNightReplyDuration()
                        : doctorTwReceptDiagDuration.getPersonNightAverageReplyDuration();
            case 3:
                return isWeekend ? doctorTwReceptDiagDuration.getPersonWeekendMidnightReplyDuration()
                        : doctorTwReceptDiagDuration.getPersonMidnightAverageReplyDuration();
            default:
                return null;
        }
    }

    /**
     * 获取最大的响应时间
     * @param averageDuration 响应时长
     * @param averageReplyDuration 回复时长
     * @param doctorId 医生id
     * @return 最大的响应时间
     */
    private BigDecimal getMaxDuration(BigDecimal averageDuration, BigDecimal averageReplyDuration, Long doctorId) {
        if (Objects.isNull(averageDuration) && Objects.isNull(averageReplyDuration)) {
            logger.info("AverageResponseTimeScript->医生的工作日平均接诊时长和平均回复时长属性均为空，doctorId={}", doctorId);
            return null;
        }
        if (Objects.nonNull(averageDuration) && Objects.nonNull(averageReplyDuration)) {
            return averageDuration.compareTo(averageReplyDuration) >= 0 ? averageDuration : averageReplyDuration;
        }
        return Objects.isNull(averageDuration) ? averageReplyDuration : averageDuration;
    }



    private void logPrint(int timeRange, Boolean isWeekend, DoctorTwReceptDiagDurationDTO doctorTwReceptDiagDuration, DoctorAverageResponseTimeDTO result) {
        if (isWeekend) {
            if (timeRange == 1) {
                logger.info("AverageResponseTimeScript->医生id=》{}, 当前为周末-白天时段，周末白天平均接诊时长=》{}，周末白天平均回复时长=》{}，工作日白天平均接诊时长=》{}，工作日白天平均回复时长=》{}，结果数据=》{}",
                        doctorTwReceptDiagDuration.getDoctorId(), doctorTwReceptDiagDuration.getPersonWeekendDayAverageDuration(), doctorTwReceptDiagDuration.getPersonWeekendDayReplyDuration(),
                        doctorTwReceptDiagDuration.getPersonDayAverageDuration(), doctorTwReceptDiagDuration.getPersonDayAverageReplyDuration(), JsonUtil.toJSONString(result));
            } else if (timeRange == 2) {
                logger.info("AverageResponseTimeScript->医生id=》{}, 当前为周末-晚上时段，周末晚上平均接诊时长=》{}，周末晚上平均回复时长=》{}，工作日晚上平均接诊时长=》{}，工作日晚上平均回复时长=》{}，结果数据=》{}",
                        doctorTwReceptDiagDuration.getDoctorId(), doctorTwReceptDiagDuration.getPersonWeekendNightAverageDuration(), doctorTwReceptDiagDuration.getPersonWeekendNightReplyDuration(),
                        doctorTwReceptDiagDuration.getPersonNightAverageDuration(), doctorTwReceptDiagDuration.getPersonNightAverageReplyDuration(), JsonUtil.toJSONString(result));
            } else if (timeRange == 3) {
                logger.info("AverageResponseTimeScript->医生id=》{}, 当前为周末-凌晨时段，周末凌晨平均接诊时长=》{}，周末凌晨平均回复时长=》{}，工作日凌晨平均接诊时长=》{}，工作日凌晨平均回复时长=》{}，结果数据=》{}",
                        doctorTwReceptDiagDuration.getDoctorId(), doctorTwReceptDiagDuration.getPersonWeekendMidnightAverageDuration(), doctorTwReceptDiagDuration.getPersonWeekendMidnightReplyDuration(),
                        doctorTwReceptDiagDuration.getPersonMidnightAverageDuration(), doctorTwReceptDiagDuration.getPersonMidnightAverageReplyDuration(), JsonUtil.toJSONString(result));
            }
        } else {
            if (timeRange == 1) {
                logger.info("AverageResponseTimeScript->医生id=》{}, 当前为工作日-白天时段，工作日白天平均接诊时长=》{}，工作日白天平均回复时长=》{}，结果数据=》{}",
                        doctorTwReceptDiagDuration.getDoctorId(), doctorTwReceptDiagDuration.getPersonDayAverageDuration(), doctorTwReceptDiagDuration.getPersonDayAverageReplyDuration(), JsonUtil.toJSONString(result));
            } else if (timeRange == 2) {
                logger.info("AverageResponseTimeScript->医生id=》{}, 当前为工作日-晚上时段，工作日晚上平均接诊时长=》{}，工作日晚上平均回复时长=》{}，结果数据=》{}",
                        doctorTwReceptDiagDuration.getDoctorId(), doctorTwReceptDiagDuration.getPersonNightAverageDuration(), doctorTwReceptDiagDuration.getPersonNightAverageReplyDuration(), JsonUtil.toJSONString(result));
            } else if (timeRange == 3) {
                logger.info("AverageResponseTimeScript->医生id=》{}, 当前为工作日-凌晨时段，工作日凌晨平均接诊时长=》{}，工作日凌晨平均回复时长=》{}，结果数据=》{}",
                        doctorTwReceptDiagDuration.getDoctorId(), doctorTwReceptDiagDuration.getPersonMidnightAverageDuration(), doctorTwReceptDiagDuration.getPersonMidnightAverageReplyDuration(), JsonUtil.toJSONString(result));
            }
        }
    }
}
