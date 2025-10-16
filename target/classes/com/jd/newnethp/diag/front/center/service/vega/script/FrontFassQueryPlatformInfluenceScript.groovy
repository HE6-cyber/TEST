package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.newnethp.diag.front.center.service.doctor.settlement.DoctorIncomeRpc
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import org.springframework.beans.factory.annotation.Autowired


class FrontFassQueryPlatformInfluenceScript extends SingletonScript{

    @Autowired
    private DoctorIncomeRpc doctorIncomeRpc;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    Object run(Binding binding) {
        Map param = new HashMap();
        Long doctorId = binding.getVariable("doctorId") as Long;
        Integer platformInfluence = doctorIncomeRpc.queryPlatformInfluence(doctorId);
        param.put("platformInfluence",platformInfluence);
        param.put("platformInfluenceTitle","平台影响力");
        return param;
    }
}
