package com.jd.newnethp.diag.front.center.script.servicePackage;

import com.jd.health.management.platform.employee.export.param.RightPackageShareParam;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightPackageShareExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author liliting1
 * @Date 2025/6/26
 * @Description: 服务包共享权益-解绑一个患者档案
 * @Version 1.0
 */
public class ServicePackageUnBindPatientFiles extends SingletonScript {

    @Resource
    private RightPackageShareExportServiceRpc rightPackageShareExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        try {
            Map variables = binding.getVariables();
            logger.info("ServicePackageUnBindPatientFiles-->inter binding={}", JsonUtil.toJSONString(binding));
            String userPin = "";
            if (variables.containsKey("pin")){
                userPin = (String)variables.get("pin");
            }
            if (!variables.containsKey("servicePackageRecordId")
                    || StringUtil.isEmpty(userPin)
                    || !variables.containsKey("patientId")) {
                logger.info("ServicePackageUnBindPatientFiles#run -> 参数错误 or 用户没有登陆");
                return null;
            }
            Long servicePackageRecordId = (Long) binding.getVariable("servicePackageRecordId");
            Long patientId = (Long) binding.getVariable("patientId");

            RightPackageShareParam packageShareParam = new RightPackageShareParam();
            packageShareParam.setPatientId(patientId);
            packageShareParam.setServicePackageRecordId(servicePackageRecordId);
            packageShareParam.setUserPin(userPin);
            Boolean b = rightPackageShareExportServiceRpc.unbindPatientFiles(packageShareParam);

            Map<String,Object> result = new HashMap<>();
            result.put("result",b);
            return  result;
        }catch (Exception e){
            logger.error("ServicePackageUnBindPatientFiles->run-error",e);
            throw  e;
        }
    }
}
