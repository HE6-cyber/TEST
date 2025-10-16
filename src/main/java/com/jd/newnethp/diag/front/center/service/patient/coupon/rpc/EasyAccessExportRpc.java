package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.settlement.purse.export.dto.EasyAccessBeneficialDTO;

/**
 * 互联网医院绿通服务
 *
 * @author chaijin12
 * @date 2020-04-14 16:20
 */
public interface EasyAccessExportRpc {

    /**
     * 互联网医院绿通服务
     * https://cf.jd.com/pages/viewpage.action?pageId=282520392
     * @param easyAccessBeneficialDTO
     * @return
     */
    Boolean decrEasyAccessOutpatientDepatment(EasyAccessBeneficialDTO easyAccessBeneficialDTO);

    /**
     * 权益包查询
     * https://cf.jd.com/pages/viewpage.action?pageId=292545723
     * @param userPin
     * @param packageId
     * @return
     */
    JsfResult queryUserExternalBeneficialPackage(String userPin, Long packageId,Integer categoryCode);

}
