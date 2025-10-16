package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Classname recommendHospitalFloor
 * @Description 推荐医院楼层
 * @Date 2021/5/12 5:27 PM
 * @Created by xuheng
 */
@Service("floorElement")
public class NethpFloorElement implements FloorElementService {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private GenericService genericService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.NethpFloorElement.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        //获取楼层策略配置
        String pin = map.get("pin") == null ? null : map.get("pin").toString();
        String floorElementKey = map.get("floorElementKey").toString();
        String stringConfig = duccUtil.getStringConfig(DuccResource.FLOORELEMENT_SYSTEM, floorElementKey,"");

        List<JSONObject> jsonObjects = JsonUtil.parseArray(stringConfig, JSONObject.class);


        //推荐算法
        String recommendScene = null;

        Object element = null;
        if (pin != null){
            if (CollectionUtil.isNotEmpty(jsonObjects)){
                for (JSONObject object : jsonObjects) {
                    //灰度切量
                    Boolean rate = cuttingFlowRate(pin, object.getString("rate"));
                    if (rate){

                        recommendScene = object.getString("recommendScene");
                        element = priGenericService(object,map,pin);
                        break;
                    }
                }
            }
        }

        if (element == null){
            recommendScene = null;
            if (CollectionUtil.isNotEmpty(jsonObjects)){
                for (JSONObject object : jsonObjects) {
                    String channel = object.getString("channel");
                    if ("ALL".equals(channel)){
                        element = priGenericService(object,map,pin);
                        break;
                    }
                }
            }
        }

        //楼层元素曝光上报
        Map<String, Object> businessMap = new HashMap<>();
        businessMap.put("inParam", JsonUtil.toJSONString(map));
        businessMap.put("recommendScene", recommendScene);
        businessMap.put("outParam", element);
        LogSDKUtil.addCountMonitor("com.jd.newnethp.diag.front.center-floorElement.getElement", floorElementKey, businessMap);
        return element;

    }

    private Object priGenericService(JSONObject object, Map map, String pin) {
        Object element = null;
        GenericDTO genericDTO = new GenericDTO();
        //泛化标识
        genericDTO.setGenericId(object.getString("genericId"));
        //参数
        genericDTO.setGenericParam(map.get("param").toString());
        //用户信息
        genericDTO.setPin(pin);
        Map<String,Object> resMap = genericService.getGenericResult(genericDTO);

        //获取结果
        String resKey = object.getString("resKey");

        if (resMap != null && resMap.get(resKey) != null){
            element = resMap.get(resKey);

        }
        return element;
    }


    /**
     * 切流量
     */
    private  Boolean cuttingFlowRate(String pin, String userRatio){

        Boolean hasJoinNewSystem = false;
        try {
            if (StringUtil.isEmpty(pin)){
                return false;
            }
            int i = userRatio.lastIndexOf("&");
            String baimindan = userRatio.substring(0,i);

            if (StringUtil.isNotBlank(baimindan) && StringUtil.isNotEmpty(pin) && baimindan.contains(pin)){
                return true;
            }

            String retio = userRatio.substring(i+1);


            Integer shuntNum = StringUtil.isNotBlank(retio) ? Integer.valueOf(retio) : 0;
            if(shuntNum >= 1000){
                return true;
            }


            int userPinHashCode = pin.hashCode();
            int absUserPinHashCode = Math.abs(userPinHashCode);
            int numUserPin = absUserPinHashCode % 1000;
            hasJoinNewSystem = numUserPin < shuntNum;
            logger.info("FloorElementService.cuttingFlowRate,pin={},hasJoinNewSystem={}", pin, hasJoinNewSystem);
        } catch (Exception e) {
            logger.info("FloorElementService.cuttingFlowRate, unknown error!! pin={}", pin, e);
        }
        return hasJoinNewSystem;
    }
}
