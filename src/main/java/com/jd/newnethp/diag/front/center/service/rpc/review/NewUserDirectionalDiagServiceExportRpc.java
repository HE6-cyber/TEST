package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.review.center.export.dto.DirectionalDiagNewUserDataDTO;

import java.util.List;

/**
 * 根据用户PIN查询是否是下过人医付费定向单或者诊后报道单
 *
 * @author liuxioaye9
 */
public interface NewUserDirectionalDiagServiceExportRpc {

    /**
     * 根据用户PIN查询是否下过人医付费定向单或者诊后报道单
     * @param directionalDiagNewUserDataDTO 包含用户PIN的数据传输对象。
     * @return 如果查询成功，返回包含查询结果的数据传输对象；否则返回null。
     */
    DirectionalDiagNewUserDataDTO queryDirectionalDiagInfoByUserPin(DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO) ;

    /**
     * 根据用户PIN和时间范围查询用户下的定向问诊数据
     * @param directionalDiagNewUserDataDTO
     * @return
     */
    List<DirectionalDiagNewUserDataDTO> queryPreDirectionalDiagListByUserPin(DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO);

}
