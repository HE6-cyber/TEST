package com.jd.newnethp.diag.front.center.service.rightspackage;

import com.jd.health.management.platform.employee.export.dto.terse.UserServicePackageStandardDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;

import java.util.List;

/**
 * 服务包相关-
 * @author wangmeng247
 * @date 2019/7/18 15:11:55
 */
public interface RightsPackageService {

    /**
     * 根据患者PIN和问诊单ID及VIP会员类型查询数据
     * @param memberInfoDTO
     * @return
     */
    MemberInfoDTO queryByPatientPinAndDiagIdAndType(MemberInfoDTO memberInfoDTO);


    /**
     * 根据用户pin+orderId 查询 用户服务包 详情信息
     * @param orderId
     * @param userPin
     * @return
     */
    List<UserServicePackageStandardDTO> queryStandardUserServicePackageByOrderId(Long orderId, String userPin);


}
