package com.jd.newnethp.diag.front.center.service.rpc.benefical;

import com.jd.health.management.platform.employee.export.dto.RightPackageShareRecordRpcDTO;
import com.jd.health.management.platform.employee.export.param.RightPackageShareParam;

import java.util.List;

/**
 * @Author liliting1
 * @Date 2025/6/25
 * @Description: 权益共享
 * @Version 1.0
 */
public interface RightPackageShareExportServiceRpc {


    /**
     * 查询用户服务包绑定的患者档案（权益共享给哪些患者）
     * @param userPin
     * @param servicePackageRecordId
     * @return
     */
    List<RightPackageShareRecordRpcDTO> getRightPackageShareList(String userPin, Long servicePackageRecordId);


    /**
     * 对指定的服务包绑定某个患者档案
     * @param packageShareParam
     * @return
     */
    Boolean bindPatientFiles(RightPackageShareParam packageShareParam) ;


    /**
     * 解绑某个患者档案
     * @param packageShareParam
     * @return
     */
    Boolean unbindPatientFiles(RightPackageShareParam packageShareParam);


}
