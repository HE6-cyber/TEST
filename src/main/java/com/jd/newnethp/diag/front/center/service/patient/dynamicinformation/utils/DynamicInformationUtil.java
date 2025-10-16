package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.utils;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.PageComponentV3DTO;
import org.slf4j.Logger;
import java.lang.reflect.Field;
import java.util.*;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/2/20 11:06
 */
public class DynamicInformationUtil {
    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(DynamicInformationUtil.class);

    /**
     * 参数替换
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @param originalSource
     * @param obj
     * @return
     */

    public static String paramDeal(PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO,String originalSource,Object obj){
        String returnResult = "";
        try {
            List<String> keys = pageComponentV3DTO.getKey();

            if(CollectionUtil.isEmpty(keys)){
                logger.info("DynamicInformationUtil#paramDeal key is null");
                return originalSource;
            }
            else {
                Map<String, Object> map = objectToMap(obj);
                String source = originalSource;
                for(String key : keys){
                    logger.info("DynamicInformationUtil#paramDeal key ={}",key);
                    String value = "";
                    if(map.containsKey(key)){
                        value = map.get(key)+"";
                    }else {
                        //获取配置的值
                        value = getFadeValue(key, dynamicInformationConfigV3DTO);
                        logger.info("DynamicInformationUtil#paramDeal value ={}",value);
                        if(StringUtil.isBlank(value)){
                            continue;
                        }
                    }
                    //处理文案
                    source = dealCopyWritingV3(source,key,value,pageComponentV3DTO);
                }
                returnResult = source;

            }
        }catch (Exception e){
            logger.error("DynamicInformationUtil#paramDeal error",e);
        }
        return returnResult;
    }

    /**
     * 处理文案
     * @param source
     * @param key
     * @param value
     * @param pageComponentV3DTO
     * @return
     */

    public static String dealCopyWritingV3(String source, String key, String value, PageComponentV3DTO pageComponentV3DTO){
        MaskDTO maskDTO = pageComponentV3DTO.getMaskMap().get(key);
        logger.info("DynamicInformationUtil#dealCopyWriting key={},maskDTO={}",key, JsonUtil.toJSONString(maskDTO));
        String maskValue = getMask(value,maskDTO);
        //防止掩码处理后数据为null导致空指针异常
        if (StringUtil.isBlank(maskValue)){
            return "";
        }
        source = source.replace("{"+key+"}",maskValue);
        return  source;
    }
    /**
     * 把类转化成Map
     * @param obj
     * @return
     * @throws IllegalAccessException
     */
    public static Map<String, Object> objectToMap(Object obj) throws IllegalAccessException {
        Map<String, Object> map = new HashMap<String,Object>();
        if(obj == null){
            return map;
        }
        Class<?> clazz = obj.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            String fieldName = field.getName();
            map.put(fieldName, field.get(obj));
        }
        return map;
    }

    /**
     * 获取假的value
     * @param key
     * @param dynamicInformationConfigV3DTO
     * @return
     * @throws IllegalAccessException
     */

    public static String getFadeValue(String key, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO) throws IllegalAccessException {
        Map<String, Object> dynamicInformationConfigMap = objectToMap(dynamicInformationConfigV3DTO);

        Object object = dynamicInformationConfigMap.get("dynamicParam");
        Map<String,List<String>> map = (Map<String,List<String>>) object;
        List<String> params = map.get(key);
        if(CollectionUtil.isEmpty(params)){
            return "";
        }
        int keyIndex = new Random().nextInt(params.size());
        return params.get(keyIndex);
    }


    public static void main(String[] args) throws IllegalAccessException {
        String aa = "{\n" +
                "    \"defaultNickName\":\"jd666\",\n" +
                "    \"serviceType\":{\n" +
                "        \"0\":\"图文咨询\",\n" +
                "        \"1\":\"图文咨询\",\n" +
                "        \"3\":\"电话咨询\"\n" +
                "    },\n" +
                "    \"dynamicParam\":{\n" +
                "        \"serviceName\":[\n" +
                "            \"图文咨询\",\n" +
                "            \"电话问诊\"\n" +
                "        ],\n" +
                "        \"physicalPurchaseData\":[\n" +
                "            \"刚完成了听力测评\",\n" +
                "            \"刚购买了999感冒灵\",\n" +
                "            \"刚获得了8000健康能量\",\n" +
                "            \"刚完成了AI肤质评测\",\n" +
                "            \"刚完成体质测评\",\n" +
                "            \"刚购买了汤臣倍健蛋白粉\",\n" +
                "            \"刚完成了免疫力测评\",\n" +
                "            \"刚购买了东阿阿胶\",\n" +
                "            \"刚购买了swisse泡腾片\",\n" +
                "            \"刚购买了防晒口罩\",\n" +
                "            \"刚购买了儿童口罩10只装\",\n" +
                "            \"刚购买了swisse护肝片\",\n" +
                "            \"刚获得了汪氏蜂蜜\",\n" +
                "            \"刚购买了善存维c片\",\n" +
                "            \"刚购买了免洗凝胶\",\n" +
                "            \"刚购买了大麦养生茶\",\n" +
                "            \"刚购买了N95口罩\",\n" +
                "            \"刚购买了薄荷21天代餐\"\n" +
                "        ],\n" +
                "        \"userPins\":[\n" +
                "            \"u_539ffb122e42d\",\n" +
                "            \"jd_6aae71c3b92a4\",\n" +
                "            \"jd_pTjLfOCxFPuF\",\n" +
                "            \"小鱼_zouy\",\n" +
                "            \"116789844-122436\",\n" +
                "            \"183143492-96681451\",\n" +
                "            \"jd_5c176f971c752\",\n" +
                "            \"shenyiyao\",\n" +
                "            \"jd_KsfmSTzfuVdy\",\n" +
                "            \"墨子峰\",\n" +
                "            \"jd_6de2057f2f3eb\",\n" +
                "            \"jd_711c8bc34fc60\",\n" +
                "            \"jd_vWgSkHycrMbB\",\n" +
                "            \"1234567890ace\",\n" +
                "            \"jd_UlIOaXXioJAh\",\n" +
                "            \"jd_7bcff2f106055\",\n" +
                "            \"915718229_m\",\n" +
                "            \"java部落\",\n" +
                "            \"文苑四舍的未然\",\n" +
                "            \"804197416_m\",\n" +
                "            \"jd_SookOYmpTlMS\",\n" +
                "            \"jd_7fc22bc4bd5c6\",\n" +
                "            \"jd_gyUihABbyvXc\",\n" +
                "            \"wdSrFneJTAEKSg\",\n" +
                "            \"jd_4fd1088e04b9c\",\n" +
                "            \"nannanls\",\n" +
                "            \"jd_unlpWojNKpzs\",\n" +
                "            \"jd_52dd80452fb95\",\n" +
                "            \"jd_CrrydHnikqyh\",\n" +
                "            \"jd_HGZsjEpTMqCc\",\n" +
                "            \"238703274-245235\"\n" +
                "        ],\n" +
                "        \"doctorName\":[\n" +
                "            \"张明林\",\n" +
                "            \"邹余\",\n" +
                "            \"高相峰\",\n" +
                "            \"朱冰花\",\n" +
                "            \"黄行\",\n" +
                "            \"沈益瑶\",\n" +
                "            \"林万盛\",\n" +
                "            \"赵峰\",\n" +
                "            \"朱明贵\",\n" +
                "            \"许彬\",\n" +
                "            \"苗珣\",\n" +
                "            \"计相坤\",\n" +
                "            \"李丽婷\",\n" +
                "            \"郭凯琳\",\n" +
                "            \"张帆\",\n" +
                "            \"任明\",\n" +
                "            \"乔忠祥\",\n" +
                "            \"王莉\",\n" +
                "            \"王屹\",\n" +
                "            \"刘江山\",\n" +
                "            \"李胜男\",\n" +
                "            \"汪微\",\n" +
                "            \"庞金宝\",\n" +
                "            \"范鹏\",\n" +
                "            \"王艳伟\",\n" +
                "            \"吴柏钊\",\n" +
                "            \"陶聪\",\n" +
                "            \"马双亮\"\n" +
                "        ]\n" +
                "    }\n" +
                "}";

        DynamicInformationConfigV3DTO last30GoodEvaluation = JsonUtil.parseObject(aa, new TypeReference<DynamicInformationConfigV3DTO>() {});

        String fadeValue = getFadeValue("serviceName", last30GoodEvaluation);
        System.out.println("fadeValue="+fadeValue);


    }



    /**
     * 获取掩码信息
     * maskDTO没配时  默认不掩码
     * @param sourceData
     * @param maskDTO
     * @return
     */
    public static String getMask(String sourceData, MaskDTO maskDTO){
        if(maskDTO == null){
            return sourceData;
        }
        return MaskUtil.maskWithStartNum(maskDTO.getMaskStart(), maskDTO.getMaskEnd(), sourceData,maskDTO.getStartNum());
    }
}
