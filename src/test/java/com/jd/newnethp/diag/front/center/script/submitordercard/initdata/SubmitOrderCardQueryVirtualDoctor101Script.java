package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 提单卡查询虚拟医生类型为101的医生信息及其sku
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryVirtualDoctor101Script extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryVirtualDoctor101Script.class);
    @Autowired
    private DuccUtil duccUtil;

    @Resource
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Override
    public Object run(Binding binding) {
        Map<String,Object> result = Maps.newConcurrentMap();
        DoctorDiagDTO doctorDiag = doctorInfoForSearchExportServiceRpc.getVirtualDoctor(101);
        result.put("virtualDoctorType101",doctorDiag);
        result.put("virtualSkuMap101",doctorDiag.getSkus().stream()
                .collect(Collectors.
                        toMap(sku-> sku.getServiceTypeId()+"_"+sku.getBusinessType()+"_"+sku.getSceneCode(), Function.identity())));
        return result;
    }
}
