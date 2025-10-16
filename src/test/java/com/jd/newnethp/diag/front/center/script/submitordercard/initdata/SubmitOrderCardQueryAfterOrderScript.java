package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生查询
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryAfterOrderScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryAfterOrderScript.class);
    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        DoctorDiagDTO doctorDiag = context.findContextVal("doctorInfo",DoctorDiagDTO.class);
        if(Objects.isNull(doctorDiag)){
            return null;
        }
        Map<String,Object> result = Maps.newConcurrentMap();
        List<Map<String, Object>> afterOrder = doctorPatientExportRpc.queryDiagAfterOrder(paramVal.getUserPin(),doctorDiag.getDoctorId());
        if(CollectionUtil.isNotEmpty(afterOrder)){
            result.put("havaAfterOrder",Boolean.TRUE);
        }
        return result;
    }
}
