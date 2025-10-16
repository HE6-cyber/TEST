package com.jd.newnethp.diag.front.center.service.patient.im;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/23 22:27
 */
public interface RightsPackageFrontService {

    /**
     * 发送追问包
     * @param userPin
     * @param diagId
     * @return
     */
    Boolean addFollowUpPackage(String userPin,Long diagId);
}
