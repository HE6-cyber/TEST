package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DepartDto;
import com.jd.newnethp.diag.front.center.common.utils.CommonBeanUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.DepartRecommendParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DepartRecommendDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.DepartRecommendService;
import com.jd.newnethp.diag.front.center.service.utils.DeviceNumUtil;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import com.jdh.nethp.doctor.base.client.service.department.DepartmentInfoSearchExportClient;
import com.jd.nethp.model.center.export.service.DepartRecommendExport;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author hexushuai@jd.com
 * @version 1.0.0
 * @description 科室推荐rpc查询服务实现
 * @date 2022/3/24 10:32 上午
 */
@Service
public class DepartRecommendServiceImpl implements DepartRecommendService {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private DepartRecommendExport departRecommendExport;

    @Resource
    private DepartmentInfoSearchExportClient departmentInfoSearchExportClient;

    @Override
    public List<DepartRecommendDTO> queryDepartRecommendList(DepartRecommendParamDTO departRecommendParamDTO) {
        List<DepartRecommendDTO> departRecommendDTOList = Lists.newLinkedList();
        try {
            //获取推荐的科室列表
            Map paramMap = Maps.newHashMap();
            // 首页改版二期-登录后置，无pin放入设备号
            if (StringUtil.isNotBlank(departRecommendParamDTO.getPin())) {
                paramMap.put("pin", departRecommendParamDTO.getPin());
            } else {
                String deviceNo = DeviceNumUtil.getDeviceNumFromRequest(departRecommendParamDTO.getAgent());
                if (StringUtil.isNotBlank(deviceNo)) {
                    paramMap.put("deviceNo", deviceNo);
                }
            }
            JsfResult<List<DepartDto>> listJsfResult = departRecommendExport.recommendJdDoctorDepart(departRecommendParamDTO.getSceneCode(), paramMap);
            logger.info("DepartRecommendServiceImpl.queryDepartRecommendList recommendJdDoctorDepart-result:{}", JsonUtil.toJSONString(listJsfResult));
            if (Objects.isNull(listJsfResult) || CollectionUtils.isEmpty(listJsfResult.getData())) {
                return Lists.newArrayList();
            }
            List<DepartDto> departDtoList = listJsfResult.getData();
            //获取科室主数据列表
            TenantLineDepartQuery tenantLineDepartQuery = new TenantLineDepartQuery();
            tenantLineDepartQuery.setTenantCode(departRecommendParamDTO.getTenantCode());
            JsfResult<List<TenantLineDepartClientDTO>> tenantDepartResult = departmentInfoSearchExportClient.queryTenantLineDepartsByQuery(tenantLineDepartQuery);
            logger.info("DepartRecommendServiceImpl.queryDepartRecommendList queryTenantLineDepartsByQuery-result:{}", JsonUtil.toJSONString(tenantDepartResult));
            if (Objects.isNull(tenantDepartResult) || CollectionUtils.isEmpty(tenantDepartResult.getData())) {
                return Lists.newArrayList();
            }
            List<TenantLineDepartClientDTO> tenantLineDepartClientList = tenantDepartResult.getData();
            Map<Long, TenantLineDepartClientDTO> departMap = tenantLineDepartClientList.stream().collect(Collectors.toMap(TenantLineDepartClientDTO::getId, Function.identity(), (key1, key2) -> key2));
            logger.info("DepartRecommendServiceImpl.queryDepartRecommendList departMap-result:{}", JsonUtil.toJSONString(departMap));
            for (DepartDto departDto: departDtoList) {
                if (Objects.nonNull(departDto.getDepartId()) && Objects.nonNull(departMap.get(Long.parseLong(departDto.getDepartId())))) {
                    TenantLineDepartClientDTO  tenantLineDepartClientDTO = departMap.get(Long.parseLong(departDto.getDepartId()));
                    DepartRecommendDTO departRecommendDTO = CommonBeanUtil.copyBeanProperties(DepartRecommendDTO.class, tenantLineDepartClientDTO);
                    departRecommendDTO.setDepartId(departDto.getDepartId());
                    JSONObject extAttrJson = JsonUtil.parseObject(tenantLineDepartClientDTO.getExtAttr());
                    logger.info("DepartRecommendServiceImpl.queryDepartRecommendList extAttrJson:{}",extAttrJson);
                    if(Objects.nonNull(extAttrJson) && extAttrJson.containsKey("fastDiagIcon")){
                        String fastDiagIcon = extAttrJson.getString("fastDiagIcon");
                        departRecommendDTO.setIconUrl(StringUtil.isNotBlank(fastDiagIcon) ? fastDiagIcon : "");
                    }
                    departRecommendDTOList.add(departRecommendDTO);
                } else {
                  logger.error("DepartRecommendServiceImpl.queryDepartRecommendList error, departDto.getDepartId()={}", departDto.getDepartId());
                }
            }
        } catch (Throwable e) {
            logger.error("DepartRecommendServiceImpl.queryDepartRecommendList,error=", e);
        }
        logger.info("DepartRecommendServiceImpl.queryDepartRecommendList departRecommendDTOList-result:{}", JsonUtil.toJSONString(departRecommendDTOList));
        return departRecommendDTOList;
    }
}
