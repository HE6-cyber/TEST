package com.jd.newnethp.diag.front.center.service.patient.datadecrypt;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DataDecryptDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DataDecryptResultDTO;

/**
 * 数据解密
 * @author zhangkai317
 * @data 2021年08月19日
 */
public interface DataDecryptService {

    /**
     * 解密
     * @param dataDecryptDTO
     * @return
     */
    DataDecryptResultDTO decrypt(DataDecryptDTO dataDecryptDTO);
}
