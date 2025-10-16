package com.jd.newnethp.diag.front.center.service.patient.color;

import com.jd.newnethp.diag.front.center.export.dto.ProvinceDTO;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/1/14 18:24
 */
public interface AddressService {
    /**
     * 获取省市县
     * @return
     */
    List<ProvinceDTO> getAddress();
    /**
     * 删除省市县缓存
     * @return
     */
    Boolean deleteAddressCatch();
}
