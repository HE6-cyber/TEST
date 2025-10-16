package com.jd.newnethp.diag.front.center.service.rpc.benefical;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author wufeifan5
 * @date 2022-08-11 10:56
 */
public interface RightItemRecordServiceRpc {

    /**
     * 根据权益id查询绑定医生
     * @param beneficialId 权益id
     * @return
     */
    List<EquityCategoryDoctorDTO> getItemDoctorInfo(Long beneficialId);
}
