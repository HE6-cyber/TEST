package com.jd.newnethp.diag.front.center.service.rpc.doctorpatient;

import com.jd.nethp.doctor.diag.doctorpatient.export.crm.dto.GetQrCodeImageDTO;
import com.jd.nethp.doctor.diag.doctorpatient.export.crm.param.GetQrCodeImageParam;

/**
 * 获取二维码接口
 */
public interface QrCodeExportRpc {

    /**
     * 获取二维码图片
     * @param param
     * @return
     */
    GetQrCodeImageDTO getQrCodeImage(GetQrCodeImageParam param);
}
