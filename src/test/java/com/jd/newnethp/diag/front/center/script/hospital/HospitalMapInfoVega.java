package com.jd.newnethp.diag.front.center.script.hospital;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Classname HospitalBuildDoctorList
 * @Description 根据地图项目ID查询项目名
 * @Date 2023/6/12 2:52 下午
 * @Created by xuheng
 */
public class HospitalMapInfoVega extends SingletonScript {
    @JsfActuator(export = "com.jdh.nethp.doctor.base.client.service.basedict.BaseDictionarySearchExportClient",isDynamicAlias = true, alias = "${com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient.alias}",isDynamicToken = true, token = "${com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient.token}")
    //@JsfActuator(export = 'com.jdh.nethp.doctor.base.client.service.basedict.BaseDictionarySearchExportClient',isDynamicAlias = true, alias = '${com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient.alias}',isDynamicToken = true, token = '${com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient.token}')
    private JsfActuatorProxy jsfBaseDictionarySearchExportClient;
    private String[] parameterTypes = new String[]{"com.jdh.nethp.doctor.base.client.dto.baseinfo.NethpBaseDictClientDTO"};
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Object run(Binding binding) {
        logger.info("HospitalMapInfoVega-->inter binding={}",JsonUtil.toJSONString(binding));
        Boolean booleanConfig = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.VEGA_HOSPITALMAPINFOVEGA_SWITCH, false);
        if (BooleanUtils.isFalse(booleanConfig)){
            logger.info("HospitalMapInfoVega run switch is false");
            return getDefaultMap();
        }
        if (!binding.hasVariable("tenantId") || !binding.hasVariable("mapId")) {
            logger.error("HospitalMapInfoVega tenantId or mapId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            Object tenantId = binding.getVariable("tenantId");
            Object mapId = binding.getVariable("mapId");

            // 参数对象
            Map param = new HashMap();
            param.put("tenantCode", tenantId);
            param.put("type", "mapDataProject");
            param.put("code", mapId+"");
            Object[] args = new Object[]{param};
            Object jsfResultObj = jsfBaseDictionarySearchExportClient.generalizationInvoke("queryOneDictionaryByCode", parameterTypes, args);
            logger.info("HospitalMapInfoVega->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj));
            if (Objects.isNull(jsfResultObj)) {
                logger.error("HospitalMapInfoVega->run,发生错误,rpc未返回结果，logId={},tenantId:{}, mapId:{}", MDC.get(SystemConstant.RX_LOGID),tenantId, mapId);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("HospitalMapInfoVega rpc未返回结果, logId=%s, rpc未返回结果", MDC.get(SystemConstant.RX_LOGID)));
                return null;
            }
            JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
            if (Objects.equals(jsonObject.getString("code"), "0000")) {
                return jsonObject.getJSONObject("data");
            } else {
                logger.error("HospitalMapInfoVega->run,发生错误,logId={},tenantId:{}, mapId:{}, error:{}", MDC.get(SystemConstant.RX_LOGID),tenantId, mapId, jsonObject.get("msg"));
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("HospitalMapInfoVega error,rpc结果错误,执行预案=http://taishan.jd.com/emergency/detail?planId=3562, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), jsonObject.get("msg")));
                return null;
            }
        } catch (Exception e) {
            logger.error("HospitalMapInfoVega->run error,logId={}", MDC.get(SystemConstant.RX_LOGID),e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("HospitalMapInfoVega error, 执行预案=http://taishan.jd.com/emergency/detail?planId=3562, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));

        }
        return null;
    }

    private Object getDefaultMap() {
        Map map = new HashMap();
        map.put("name","疾病地图");
        return map;
    }
}
