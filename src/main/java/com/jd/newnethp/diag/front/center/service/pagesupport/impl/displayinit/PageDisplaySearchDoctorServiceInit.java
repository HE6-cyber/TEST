package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 医生服务查询
 * @author zhangkai317
 * @date 2022年07月25日16:42:13
 */
@Component("pageDisplaySearchDoctorServiceInit")
public class PageDisplaySearchDoctorServiceInit implements PageDisplayInitData {

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {

        Long doctorId = pageDisplayContext.find("doctorId",Long.class);
        Long skuId = pageDisplayContext.find("skuId",Long.class);
        if(Objects.isNull(doctorId) || Objects.isNull(skuId)){
            return;
        }
        DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setSkuId(skuId);
        clientParam.setDocId(doctorId);
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
        if(Objects.isNull(doctorServiceInfoClientDTO)){
            return;
        }
        if(!DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfoClientDTO.getOnSellStatus())){
            return;
        }
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_DOCTOR_SERVICE_INFO,doctorServiceInfoClientDTO);
    }
}
