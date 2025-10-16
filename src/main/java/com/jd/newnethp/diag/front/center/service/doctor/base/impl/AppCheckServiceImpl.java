package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.doctor.center.export.core.dto.AppVersionQueryParam;
import com.jd.newnethp.diag.doctor.center.export.core.dto.AppVesionInfoDTO;
import com.jd.newnethp.diag.doctor.center.export.core.service.common.JdDotorAppCommonExport;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.AppCheckService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author wangmeng247
 * @date 2020/1/4 16:06:03
 */
@Service
public class AppCheckServiceImpl implements AppCheckService {
    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    JdDotorAppCommonExport jdDotorAppCommonExport;


    @Resource
    private DuccUtil duccUtil;

    /**
     * 检查app版本信息
     *
     * @param appVersionQueryParam
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.AppCheckServiceImpl.checkAppVersion", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public AppVesionInfoDTO checkAppVersion(AppVersionQueryParam appVersionQueryParam) {
        logger.info("AppCheckServiceImpl-->checkAppVersion-->appVersionQueryParam:{}",JsonUtil.toJSONString(appVersionQueryParam));
        Result<AppVesionInfoDTO> result = jdDotorAppCommonExport.checkAppVersion(appVersionQueryParam);
        logger.info("AppCheckServiceImpl-->checkAppVersion-->result:{}",JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
            return result.getData();
        }
        return null;
    }

    @Override
    public boolean checkStyleByTime() {
        try {
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_APP_START_TIME_AND_END_TIME_KEY, "");
            logger.info("AppCheckServiceImpl-->checkStyleByTime-->result:{}",JsonUtil.toJSONString(stringConfig));
            if(StringUtil.isBlank(stringConfig)){
                return false;
            }
            String[] strings = stringConfig.split(",");
            if(strings == null  || strings.length != 2){
                return false;
            }
            String startTimeS = strings[0];
            String endTimeS = strings[1];
            Date startTime = DateUtil.parseDateWithPatterns(startTimeS, "yyyy-MM-dd HH:mm:ss");
            Date endTime = DateUtil.parseDateWithPatterns(endTimeS, "yyyy-MM-dd HH:mm:ss");
            int i = DateUtil.compareDate(new Date(), startTime);
            int j = DateUtil.compareDate(endTime, new Date());
            if(i == 1 && j == 1){
                return true;
            }
            return false;
        } catch (Throwable e) {
            logger.error("AppCheckServiceImpl-->checkStyleByTime-->error", e);
            return false;
        }
    }
}
