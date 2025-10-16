package com.jd.newnethp.diag.front.center.service.doctor.base;

import com.jd.newnethp.diag.doctor.center.export.core.dto.AppVersionQueryParam;
import com.jd.newnethp.diag.doctor.center.export.core.dto.AppVesionInfoDTO;

/**
 * @author wangmeng247
 * @date 2020/1/4 16:04:44
 */
public interface AppCheckService {

    /**
     * 检查app版本信息
     * @param appVersionQueryParam
     * @return
     */
    AppVesionInfoDTO checkAppVersion(AppVersionQueryParam appVersionQueryParam);


    boolean checkStyleByTime();
}
