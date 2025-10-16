package com.jd.newnethp.diag.front.center.script.doctorfilterbar;

import com.alibaba.fastjson.JSONObject;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AreaDTO;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.service.api.LngLatService;
import groovy.lang.Binding;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.Objects;

/**
 * 获取定位城市
 * @author yaohongwei1
 * @date 2023/5/6 10:55
 */
public class DoctorFilterBarGpsCity extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    private static final String clientid = "625568e0bb4b50d355b6b0bcafb7c62f";

    private static final String configUrl= "http://lbscc.m.jd.local/index";

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorFilterBarGpsCity script->binging={}", JsonUtil.toJSONString(binding));

        String businessSource = null;
        if (Objects.nonNull(binding.getVariable("businessSource"))) {
            businessSource = (String) binding.getVariable("businessSource");
        }
        if (Objects.equals("suyuHospital", businessSource)) {
            logger.info("DoctorFilterBarGpsCity->宿豫医院不展示地区信息！");
            return null;
        }

        String gis = null;
        DoctorFilterBarDTO doctorFilterBarDTO = null;
        if (Objects.nonNull(binding.getVariable("gis"))) {
            gis = (String) binding.getVariable("gis");
        }
        if (Objects.nonNull(binding.getVariable("doctorFilterBarDTO"))) {
            doctorFilterBarDTO = (DoctorFilterBarDTO) binding.getVariable("doctorFilterBarDTO");
        }

        // 定位城市
        AreaDTO gpsCity = new AreaDTO();
        if (!StringUtils.isEmpty(gis)) {
            gpsCity = getLocationCity(gis);
        }
        doctorFilterBarDTO.setGpsCity(gpsCity);

        logger.info("DoctorFilterBarGpsCity doctorFilterBarDTO={}", JsonUtil.toJSONString(doctorFilterBarDTO));
        return doctorFilterBarDTO;
    }


    /**
     * 定位城市
     * @param gis
     * @return
     */
    private AreaDTO getLocationCity(String gis) {
        if (StringUtils.isEmpty(gis)) {
            return null;
        }
        //获取定位城市
        AreaDTO gpsCity = new AreaDTO();
        try {
            //gps服务切换，下次上线一尺else内容
            if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GPS_SERVICE_SWITCH, false)) {
                JSONObject jsonObject = JsonUtil.parseObject(gis);
                P2pServiceRequest request = new P2pServiceRequest();
                Double lng = jsonObject.getDouble("lng");
                Double lat = jsonObject.getDouble("lat");
                if (lng != null && lat != null) {
                    request.setLongitude(lng);
                    request.setLatitude(lat);
                    request.setLbsType(LbsTypeEnum.JD_TYPE);
                    Division divisionByP2p = lbsServiceRpc.getDivisionByP2p(request);
                    if (divisionByP2p != null) {
                        gpsCity.setId(Integer.valueOf(divisionByP2p.getCityId()));
                        gpsCity.setName(divisionByP2p.getCity());
                    }
                }
            } else {
                boolean config = LngLatService.initConfig(clientid, configUrl);
                logger.info("DoctorFilterBarGpsCity getDoctorFilterBar gps{}", config);

                if (config) {
                    String gps = LngLatService.getResult(gis);
                    logger.info("DoctorFilterBarGpsCity getDoctorFilterBar gps{}", gps);
                    if (StringUtils.isNotBlank(gps)) {
                        gpsCity.setId(JSONObject.parseObject(gps).getInteger("cityid"));
                        gpsCity.setName(JSONObject.parseObject(gps).getString("city"));
                    }
                }
            }
        } catch (Exception e) {
            logger.error("DoctorFilterBarGpsCity getDoctorFilterBar getGpsCityError", e);
        }
        return gpsCity;
    }
}
