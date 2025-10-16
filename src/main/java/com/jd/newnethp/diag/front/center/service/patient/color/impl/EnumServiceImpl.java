package com.jd.newnethp.diag.front.center.service.patient.color.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.color.EnumService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * 获取枚举详情
 * author zhangshaodi
 *
 * @date 2021/12/24 16:47
 */
@Service
public class EnumServiceImpl implements EnumService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Map<String,Map<String,String>> getEnumDetail(String enumType) {
        Map<String,Map<String,String>> resultMap = new HashMap();

        String enumDetail = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENUM_DETAIL, "");
        logger.info("EnumServiceImpl-->getEnumDetail enumDetail={}",enumDetail);
        if(!StringUtil.isBlank(enumDetail)){
            JSONObject enumDetailObject = JSONObject.parseObject(enumDetail);


            logger.info("EnumServiceImpl-->getEnumDetail enumDetailObject={}", JsonUtil.toJSONString(enumDetailObject));
            if(enumDetailObject != null){
                if("all".equals(enumType)){
                    Set<String> enumTypes = enumDetailObject.keySet();

                    for (String enumKey:enumTypes){
                        TreeMap<String, String> anEnum = getEnum(enumDetailObject, enumKey);
                        resultMap.put(enumKey,anEnum);
                    }

                }else {
                    TreeMap<String, String> anEnum = getEnum(enumDetailObject, enumType);
                    resultMap.put(enumType,anEnum);
                }
            }
        }
        logger.info("EnumServiceImpl-->getEnumDetail enumType={}",JsonUtil.toJSONString(enumType));
        return resultMap;
    }

    public TreeMap<String,String> getEnum(JSONObject enumDetailObject,String enumType){
        TreeMap<String,String> map = new TreeMap<String,String>();
        String enumTypeObject = enumDetailObject.getString(enumType);
        if(!StringUtil.isBlank(enumTypeObject) ){
            map = JsonUtil.parseObject(enumTypeObject, TreeMap.class);
        }
        return map;
    }

    public static void main(String[] args) {

        Map<String,Map<String,String>> map=new HashMap<>();

        Map<String,String> map1 = new TreeMap<String,String>();
        map1.put("01","汉族");
        map1.put("02","蒙古族");
        Map<String,String> map2 = new TreeMap<String,String>();
        map2.put("1","无业人员");
        map2.put("2","退(离)休人员");

        map.put("national",map1);
        map.put("occupation",map2);
        System.out.println(map);
    }
}
