package com.jd.newnethp.diag.front.center.service.patient.lrj;

import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.PageIndexUserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.LrjSyncDataParam;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2019-11-20 17:33
 */
public interface RightsCardRemoteService {

    /**
     * 查询老年机权益
     * @param userPin
     * @return
     */
    PageIndexUserBeneficialDTO queryUsableOldPeopleBeneficial(String userPin);

    /**
     * @return 权益ID
     */
    Boolean shouhubaoAppSyncData(LrjSyncDataParam lrjSyncDataParam);
}
