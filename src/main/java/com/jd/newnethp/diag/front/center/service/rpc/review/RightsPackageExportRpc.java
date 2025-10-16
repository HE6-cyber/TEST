package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/23 19:05
 */
public interface RightsPackageExportRpc {

    /**
     * 发送追问包
     * @param rightsPackageDTO
     * @return
     */
    Long addFollowUpPackage(RightsPackageDTO rightsPackageDTO);

    /**
     * 查追问包详情
     * @param rightsPackageDTO
     * @return
     */
    FollowUpPackageDTO getFollowUpPackageRestInfo(RightsPackageDTO rightsPackageDTO);

    /**
     * 批量查询追问包
     * @param sids
     * @param tenantType
     * @return
     */
    List<RightsPackageDTO> getFollowUpPackageBatch(List<String> sids, String tenantType);

    /**
     * 删除指定追问包
     * @param rightsPackageDTO
     * @return
     */
    Boolean delAppointFollowUpPackage(RightsPackageDTO rightsPackageDTO);

}
