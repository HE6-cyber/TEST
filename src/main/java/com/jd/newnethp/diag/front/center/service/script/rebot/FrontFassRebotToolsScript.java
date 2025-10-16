package com.jd.newnethp.diag.front.center.service.script.rebot;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.monitor.MonitorDataHolder;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctordetail.DoctorDetailInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 用户前台系统调用机器人工具
 *
 * @author pengdeman
 */
public class FrontFassRebotToolsScript extends SingletonScript {
    @Resource
    private DoctorDetailInfoService doctorDetailInfoService;

    @Override
    public Object run(Binding binding) {
        logger.info("RebotToolsScript->入参为={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setDoctorId((Long) binding.getVariable("doctorId"));
        queryDoctorDetailParam.setChannel((Integer) binding.getVariable("channel"));
        if (Objects.nonNull(binding.getVariable("pin"))) {
            queryDoctorDetailParam.setPin((String) binding.getVariable("pin"));
        }
        DoctorDetailConfigDTO dd = doctorDetailInfoService.getDoctorMainDetail(queryDoctorDetailParam);
        if (Objects.nonNull(dd) && Objects.nonNull(dd.getExtendInfo())) {
            MonitorDataHolder.addEvent("FrontFassRebotToolsScript调用结束");
            dd.getExtendInfo().put("eventList", MonitorDataHolder.getEventList());
        }
        MonitorDataHolder.clear();
        result.put("doctorDetailInfo", dd);
        return result;
    }
}
