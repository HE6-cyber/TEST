package com.jd.newnethp.diag.front.center.service.rpc.doctorList;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jdh.nethp.doctor.base.client.dto.yellow.YellowPageDoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.yellow.YellowPageDoctorListQueryClientParam;

/**
 * @author lijingyi30
 * @date 2023-12-19 11:04
 */
public interface YellowPageDoctorInfoSearchRpc {
    Pagination<YellowPageDoctorInfoClientDTO> queryDoctorInfoFromEsWithPage(YellowPageDoctorListQueryClientParam var1);
}
