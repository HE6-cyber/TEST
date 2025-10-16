package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.service.rpc.doctor.AreaExportClientRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.baseinfo.AreaDTO
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 查询地区的名字
 * 文档地址：https://joyspace.jd.com/pages/xLYMSnpT9DoFd5wjFHc7
 * @author zhangyafeng1
 * @date 2023-07-20 22:27
 */
class QueryAreaNameScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(QueryAreaNameScript.class);
    // 中国的区域编码
    private static final Long AREA_CHINA = 4744;

    @Autowired
    private AreaExportClientRpc areaExportClientRpc;

    @Override
    Object run(Binding binding) {
        Map result = new HashMap();

        String pin = null;
        if (binding.hasVariable("pin")) {
            pin = binding.getVariable("pin") as String;
        }
        // 参数中的省id，必须要传
        Long provinceId = null;
        if (binding.hasVariable("provinceId")) {
            provinceId = binding.getVariable("provinceId") as Long;
        }
        // 参数中的市id，可以不传，当传了的时候省必须要传
        Long cityId = null;
        if (binding.hasVariable("cityId")) {
            try {
                cityId = binding.getVariable("cityId") as Long;
            } catch (NumberFormatException) {
                logger.error("QueryAreaNameScript->run,入参city不是数字,cityId:{}", binding.getVariable("cityId"));
                return result;
            }
        }
        // 参数中的县id，可以不传，当传了的时候省和市必须要传
        Long countyId = null;
        if (binding.hasVariable("countyId")) {
            countyId = binding.getVariable("countyId") as Long;
        }

        logger.info("QueryAddressScript->run,provinceId:{},cityId:{},countyId:{},pin:{}", provinceId, cityId, countyId,pin);

        // 省id没传是有问题的，抛出异常；县id有值但市id没值也是有问题的，抛出异常
        if (Objects.isNull(provinceId) || (Objects.isNull(cityId) && Objects.nonNull(countyId))) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 查省的名字
        if (Objects.isNull(cityId)) {
            // 没有传city，说明当前是要根据省id查省的名字，入参为null查询所有省
            def provinceList = areaExportClientRpc.searchAreaByParam(AREA_CHINA) as List<AreaDTO>;
            def area = provinceList.find   {Objects.equals(provinceId, it.getId())}
            if (Objects.isNull(area)) {
                logger.error("QueryAddressScript->run,入参省id不正确找不到,provinceId:{},cityId:{},countyId:{},pin:{},result:{}", provinceId, cityId, countyId, pin, JsonUtil.toJSONString(result));
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            result.put("areaName", area.getName());
//            logger.info("QueryAddressScript->run,查省,provinceId:{},cityId:{},countyId:{},pin:{},result:{}", provinceId, cityId, countyId, pin, JsonUtil.toJSONString(result));
            return result;

        }
        // 查市的名字
        if (Objects.isNull(countyId)) {
            // 没有传county，说明当前是要根据市id查市的名字，入参为传省id查省下的所有市
            def cityList = areaExportClientRpc.searchAreaByParam(provinceId) as List<AreaDTO>;
            if (CollectionUtil.isEmpty(cityList)) {
                logger.error("QueryAddressScript->run,入参省id不正确查不到市,provinceId:{},cityId:{},countyId:{},pin:{},cityList:{}", provinceId, cityId, countyId, pin, JsonUtil.toJSONString(cityList));
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            def area = cityList.find   {Objects.equals(cityId, it.getId())}
            if (Objects.isNull(area)) {
                logger.error("QueryAddressScript->run,入参市id不正确找不到,provinceId:{},cityId:{},countyId:{},pin:{},cityList:{}", provinceId, cityId, countyId, pin, JsonUtil.toJSONString(cityList));
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            result.put("areaName", area.getName());
            logger.info("QueryAddressScript->run,查市,provinceId:{},cityId:{},countyId:{},pin:{},result:{}", provinceId, cityId, countyId, pin, JsonUtil.toJSONString(result));
            return result;
        }
        // 查县的名字
        // 传了county，说明当前是要根据县id查县的名字，入参为传市id查省下的所有市
        def countyList = areaExportClientRpc.searchAreaByParam(cityId) as List<AreaDTO>;
        if (CollectionUtil.isEmpty(countyList)) {
            logger.error("QueryAddressScript->run,入参市id不正确查不到区县,provinceId:{},cityId:{},countyId:{},pin:{},countyList:{}", provinceId, cityId, countyId, pin, JsonUtil.toJSONString(countyList));
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        def area = countyList.find   {Objects.equals(countyId, it.getId())}
        if (Objects.isNull(area)) {
            logger.error("QueryAddressScript->run,入参区县id不正确找不到,provinceId:{},cityId:{},countyId:{},pin:{},countyList:{}", provinceId, cityId, countyId, pin, JsonUtil.toJSONString(countyList));
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
//        logger.info("QueryAddressScript->run,查县,provinceId:{},cityId:{},countyId:{},pin:{},result:{}", provinceId, cityId, countyId, pin, JsonUtil.toJSONString(result));
        result.put("areaName", area.getName());
        return result
    }
}
