package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.vo.CmpJsfResult;
import com.jd.cmp.soa.vo.CmpPictureVO;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpPictureDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 根据坑位ID查询素材
 *
 * @author dupenglun
 * @date 2021-12-13 10:56
 */
@Slf4j
@Service("pitPicture")
public class QueryPicturesByPitFloorElementService implements FloorElementService {

    /**
     * 泛化调用服务
     */
    @Autowired
    private GenericService genericService;

    /**
     * 获取坑位素材
     */
    private static final String PIT_PICTURES_GENERIC_ID = "21";

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.QueryPicturesByPitFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        //坑位ID不能为空
        if (map.get("pitId") == null) {
            log.info("QueryPicturesByPitFloorElementService-->getElement pitId is null");
            return null;
        }
        Object element = null;
        GenericDTO genericDTO = new GenericDTO();
        //泛化标识
        genericDTO.setGenericId(PIT_PICTURES_GENERIC_ID);
        JSONObject paramsJson = new JSONObject();
        List params = Arrays.asList(map.get("pitId").toString());
        paramsJson.put("pitId", params);
        //参数
        genericDTO.setGenericParam(paramsJson.toJSONString());
        Map<String,Object> resMap = genericService.getGenericResult(genericDTO);
        if (resMap != null && resMap.get("resKey") != null){
            log.info("QueryPicturesByPitFloorElementService-->getElement resKey:{}", JsonUtil.toJSONString(resMap.get("resKey")));

            List<CmpPictureVO> cmpPictureVOS = (List<CmpPictureVO>) resMap.get("resKey");
            Collections.sort(cmpPictureVOS, Comparator.comparing(CmpPictureVO::getMaterialSort));
            element = cmpPictureVOS;
        }
        return element;
    }

    private Object getRealTypeResult(Object result) throws ClassNotFoundException {
        Map<String,Object> map=((Map)result);//泛化调用结果类型为map类型，必须转为原始类型
        String className= String.valueOf(map.get("class"));//原始类型
        String json = JSON.toJSONString(result);
        return JSON.parseObject(json, Class.forName(className));
    }
}
