package com.jd.newnethp.diag.front.center.service.basedata.impl;

import com.jd.newnethp.diag.front.center.common.constants.ConfigConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.basedata.BaseDataInfoService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author kai.zheng
 * @Description: 主数据相关服务
 * @date 2019-04-16 16:12
 */
@Service
public class BaseDataInfoServiceImpl implements BaseDataInfoService {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * duccUtil ducc配置
     */
    @Resource
    DuccUtil duccUtil;

    /**
     * 获取每个追问包的次数
     *
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp.method.BaseDataInfoServiceImpl.getRightPackageNum", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Integer getRightPackageNum() {
        return duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, ConfigConstants.RIGHTPACKAGE_NUM,3);
    }
}
