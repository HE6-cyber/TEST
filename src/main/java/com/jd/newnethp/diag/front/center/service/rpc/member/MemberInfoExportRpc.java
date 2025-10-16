package com.jd.newnethp.diag.front.center.service.rpc.member;

import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;

import java.util.List;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/10/26 22:55
 */
public interface MemberInfoExportRpc {

    /**
     * 插入复诊会员权益
     * @param var1
     * @return
     */
    Boolean insert(MemberInfoDTO var1);

    /**
     * 根据userPin doctorId查会员信息
     * @param memberInfoQueryDTO
     * @return
     */
    List<MemberInfoDTO> queryMultiDimensionByCondition(MemberInfoQueryDTO memberInfoQueryDTO);

}