package com.jd.newnethp.diag.front.center.service.rpc.address;

import com.jdh.b2c.export.dto.address.AddressInfoDTO;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/25 18:29
 */
public interface AddressInfoExportRpc {
    /**
     * 获取用户地址
     * https://cf.jd.com/pages/viewpage.action?pageId=970504710
     * @param userPin
     * @return
     */
    List<AddressInfoDTO> queryAddressList(String userPin);
}
