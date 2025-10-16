package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.health.management.platform.employee.export.dto.terse.UserServicePackageStandardDTO;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.newnethp.diag.review.center.export.dto.VenderInfoDTO;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/10/25 00:48
 */
public interface RightsInfoExportRpc {
    /**
     * 是否履约成功
     * @param servicePackId
     * @param userPin
     * @return
     */
    Boolean isApplyServicePackageByConfigSucc(Long servicePackId,String userPin);

    /**
     * 领取会员
     * @param userPin
     * @param servicePackId
     * @param venderId
     * @param type
     * @return
     */
    Boolean receiveVenderMemberServicePackNew(String userPin, Long servicePackId, Long venderId,String type);

    /**
     * 查导诊语
     * @param servicePackId
     * @return
     */
    VenderInfoDTO getVenderInfoByServicePackId(Long servicePackId);

    /**
     * 判断用户是否新人
     * @param userPin
     * @return
     */
    Boolean isNewUser(String userPin);

    /**
     * 查询单个用户服务包详情
     * @param userPin     用户pin
     * @param servicePackageId 服务包ID
     * @return
     */
    UserServicePackageStandardDTO queryStandardUserServicePackageInfo(String userPin,Long servicePackageId);


    /**
     * 兑换真实plus权益
     * @param userPin
     * @return
     */
    UserServicePackageDTO exchangeRealPlusRight(String userPin);

}
