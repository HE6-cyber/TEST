package com.jd.newnethp.diag.front.center.script.schedule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Map;

/**
 * @Classname FrontFassGetSchedulePlanDetail
 * @Description 获取指定排班信息
 * @Date 2024/6/24 下午5:26
 * @Created by xuheng
 */
public class FrontFassGetSchedulePlanDetail extends SingletonScript {

    @Resource
    private SchedulePlanExportService schedulePlanExportService;

    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetSchedulePlanDetail-->getSchedulePlanDetail,入参param={}", JsonUtil.toJSONString(binding));
        Long scheduleId = null;
        if (binding.hasVariable("scheduleId")){
            JSONObject jsonObject = new JSONObject(binding.getVariables());
            scheduleId = jsonObject.getLong("scheduleId");
        }
        if (scheduleId == null){
            return null;
        }
        try {
            Result<SchedulePlanDTO> schedulePlanDetail = schedulePlanExportService.getSchedulePlanDetail(scheduleId);
            logger.info("FrontFassGetSchedulePlanDetail-->getSchedulePlanDetail,result={}", JsonUtil.toJSONString(schedulePlanDetail));
            if(schedulePlanDetail != null && schedulePlanDetail.getData() != null ){
                SchedulePlanDTO data = schedulePlanDetail.getData();
                hospitalBaseInfoService.replaceHospital(Arrays.asList(data),Arrays.asList("hospitalName"),String.valueOf(data.getHospitalId()),data.getClass());
                Map map = JsonUtil.parseObject(JsonUtil.toJSONString(data), Map.class);
                return map;
            }
        }catch (Exception e){
            logger.error("FrontFassGetSchedulePlanDetail->getSchedulePlanDetail exception error queryParam={}",JsonUtil.toJSONString(binding),e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR, String.format("查询门诊加号排班异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        throw null;
    }
}
