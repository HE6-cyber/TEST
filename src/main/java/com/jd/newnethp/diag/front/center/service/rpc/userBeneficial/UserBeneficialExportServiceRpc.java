package com.jd.newnethp.diag.front.center.service.rpc.userBeneficial;

import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.param.UserOwnerServicePackageParam;
import com.jd.health.management.platform.employee.export.param.UserServicePackageDoctorsParam;

import java.util.List;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/10/26 23:13
 */
public interface UserBeneficialExportServiceRpc {

    /**
     * //权益绑定医生  参数1:userPin  参数2:用户权益id:beneficialId  参数3:医生id
     * @return
     */
    Boolean bindDoctor(String userPin, Long beneficialId, Long doctorId);

    /**
     * 根据医生Id等条件查询进行中的权益服务
     * @param userServicePackageDoctorsParam
     * @return
     */
    List<UserServicePackageAllFieldDTO> queryPackageByPatientAndDoctorIds(UserServicePackageDoctorsParam userServicePackageDoctorsParam);

    /**
     * 查询用户服务包详情
     * @param userOwnerServicePackageParam
     * @return
     */
    UserServicePackageAllFieldDTO queryUserServicePackageDetail(UserOwnerServicePackageParam userOwnerServicePackageParam);

}