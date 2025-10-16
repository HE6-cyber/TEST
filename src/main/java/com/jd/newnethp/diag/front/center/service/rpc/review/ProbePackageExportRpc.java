package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.in.diag.export.probepackage.dto.ProbePackageDTO;

/**
 * 根据会话ID查询追问包信息
 * @return 追问包返回的出参对象
 */
public interface ProbePackageExportRpc {

    /**
     * 根据医生id和userPin查询资料
     * @param userPin
     * @param sid
     * @return
     */
    ProbePackageDTO queryProbePackage(String userPin, String sid,String tenantType,Integer packageType);
    Pagination<ProbePackageDTO> queryProbePackagePage(String sid, String tenantType);

    /**
     * 判断医生PIN是否在白名单中
     * @param doctorPin 网关接口入参
     * @return 追问包返回的出参对象
     */
    Boolean judgeDoctorPinInWhiteList(String doctorPin);

}
