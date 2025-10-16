package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 金刚位-医院词落地页医院信息
 *
 * @author dupenglun
 * @date 2021-08-05 14:09
 */
@Service("JGWHospital")
public class JGWHospitalFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private GenericService genericService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.JGWHospitalFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("hospitalId") == null) {
            logger.info("JGWHospitalFloorElementService-->getElement param is null");
            return null;
        }
        Object element = null;
        GenericDTO genericDTO = new GenericDTO();
        //泛化标识
        genericDTO.setGenericId("11");
        JSONObject paramsJson = new JSONObject();
        List params = Arrays.asList(map.get("hospitalId").toString());
        paramsJson.put("hospitalId", params);
        //参数
        genericDTO.setGenericParam(paramsJson.toJSONString());
        Map<String,Object> resMap = genericService.getGenericResult(genericDTO);
        if (resMap != null && resMap.get("resKey") != null){
            com.jd.pop.nethp.base.export.dto.HospitalDTO hospitalDTO =
                    JsonUtil.parseObject(resMap.get("resKey").toString(), com.jd.pop.nethp.base.export.dto.HospitalDTO.class);
            if (StringUtil.isNotEmpty(hospitalDTO.getIntroduction())) {
                hospitalDTO.setIntroduction(hospitalDTO.getIntroduction().length() > 500 ? hospitalDTO.getIntroduction().substring(0, 500) : hospitalDTO.getIntroduction());
            }
            element = hospitalDTO;
        }
        return element;
    }
}
