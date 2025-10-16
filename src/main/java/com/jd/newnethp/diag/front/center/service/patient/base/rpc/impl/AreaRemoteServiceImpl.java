package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.AreaRemoteService;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.AreaDTO;
import com.jd.pop.nethp.base.export.service.AreaQueryExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 区域信息查询
 *
 * @author jinxin25
 * @date 2019-01-02 10:25
 */
@Service
public class AreaRemoteServiceImpl implements AreaRemoteService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * areaQueryExportService
     */
    @Resource
    private AreaQueryExportService areaQueryExportService;

    /**
     * 获取热门城市
     *
     * @return List<AreaDTO>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-AreaQueryExportService.getHotCityList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AreaDTO> getHotCityList() {
        logger.info("AreaRemoteServiceImpl-->getHotCityList|rpc call com.jd.pop.nethp.base.export.service.AreaQueryExportService.getHotCityList");
        JsfResult<List<AreaDTO>> jsfResult = areaQueryExportService.getHotCityList();
        logger.info("AreaRemoteServiceImpl-->getHotCityList|rpc call com.jd.pop.nethp.base.export.service.AreaQueryExportService.getHotCityList, result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess() && !CollectionUtil.isEmpty(jsfResult.getData())) {
            return jsfResult.getData();
        }
        return null;
    }

    /**
     * 获取全国省份
     *
     * @return List<AreaDTO>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-AreaQueryExportService.getAllProvinces", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AreaDTO> getAllProvinces() {
        logger.info("AreaRemoteServiceImpl-->getHotCityList|rpc call com.jd.pop.nethp.base.export.service.AreaQueryExportService.getAllProvinces");
        JsfResult<List<AreaDTO>> jsfResult = areaQueryExportService.getAllProvinces();
        logger.info("AreaRemoteServiceImpl-->getHotCityList|rpc call com.jd.pop.nethp.base.export.service.AreaQueryExportService.getAllProvinces, result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess() && !CollectionUtil.isEmpty(jsfResult.getData())) {
            return jsfResult.getData();
        }
        return null;
    }

    /**
     * 根据省id获取该省全部市
     *
     * @param provinceId
     * @return List<AreaDTO>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-AreaQueryExportService.getCityListByProvince", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AreaDTO> getCityListByProvince(Integer provinceId) {
        logger.info("AreaRemoteServiceImpl-->getHotCityList|rpc call com.jd.pop.nethp.base.export.service.AreaQueryExportService.getCityListByProvince, provinceId:{}", provinceId);
        JsfResult<List<AreaDTO>> jsfResult = areaQueryExportService.getCityListByProvince(provinceId);
        logger.info("AreaRemoteServiceImpl-->getHotCityList|rpc call com.jd.pop.nethp.base.export.service.AreaQueryExportService.getCityListByProvince, result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess() && !CollectionUtil.isEmpty(jsfResult.getData())) {
            return jsfResult.getData();
        }
        return null;
    }
}




























