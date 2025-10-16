package com.jd.newnethp.diag.front.center.script.pagesupport;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.common.util.StringEscapeUtils;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * 处方立即购买+去购物车按钮
 * @date 2023-04-25 01:34
 */
public class PageSupportRxButtonInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportRxButtonInit.class);

    /**
     * grayscaleService
     */
    @Resource
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        JSONObject map = new JSONObject();
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject rxPageSupportImResultJson = contextParam.getJSONObject("rxPageSupportImResult");
        if(Objects.isNull(rxPageSupportImResultJson)){
            return null;
        }
        JSONArray buttonList = rxPageSupportImResultJson.getJSONArray("button");
        if(CollectionUtil.isEmpty(buttonList)){
            return null;
        }
        JSONArray rxButtonList = new JSONArray();
        String rxExpiry = null;
        //jumpUrl增加转义符
        for (Object buttonObj : buttonList) {
            JSONObject buttonJson = JsonUtil.parseObject(JsonUtil.toJSONString(buttonObj));
            buttonJson.put("jumpUrl", StringEscapeUtils.escapeJava(buttonJson.getString("jumpUrl")));
            rxButtonList.add(buttonJson);
            //获取处方有限期，list中每个值是一样的，获取其中随意一个即可
            if(StringUtil.isNotBlank(buttonJson.getString("rxExpiry"))) {
                rxExpiry = buttonJson.getString("rxExpiry");
            }
        }
        map.put("text", "处方已开具");
        map.put("rxExpiryTitle", "距处方失效仅剩：");
        map.put("rxExpiry", rxExpiry);
        //查看购药单按钮
        Object medicineInfo = rxButtonList.stream().filter(item -> Objects.equals(JsonUtil.parseObject(JsonUtil.toJSONString(item)).getString("businessId"), "button-1030")).findFirst().orElse(null);
        //立即购买按钮
        Object medicineBuy = rxButtonList.stream().filter(item -> Objects.equals(JsonUtil.parseObject(JsonUtil.toJSONString(item)).getString("businessId"), "button-1020")).findFirst().orElse(null);
        //去购物车按钮
        Object medicineCart = rxButtonList.stream().filter(item -> Objects.equals(JsonUtil.parseObject(JsonUtil.toJSONString(item)).getString("businessId"), "button-1010")).findFirst().orElse(null);
        if(medicineInfo == null && medicineBuy == null && medicineCart == null){
            return null;
        }
        //立即购买+去购物车-当用户未点击继续沟通时的样式
        JSONArray bigOperaBttonList = new JSONArray();
        if(medicineCart != null){
            bigOperaBttonList.add(medicineCart);
        }
        if(medicineBuy != null){
            bigOperaBttonList.add(medicineBuy);
        }
        if(CollectionUtil.isNotEmpty(bigOperaBttonList)){
            map.put("bigOperaBttonList", bigOperaBttonList);
        }
        //心智强化二期时不需要改变按钮名称了，保持和大图标一致，但是前端要求该字段保留，所有赋值同样的数据
        if(CollectionUtil.isNotEmpty(bigOperaBttonList)){
            map.put("smallOperaBttonList", bigOperaBttonList);
        }
        if(medicineInfo != null){
            //查看订单详情按钮
            JSONArray checkMedicineList = new JSONArray();
            checkMedicineList.add(medicineInfo);
            map.put("checkMedicineList", checkMedicineList);
        }
        return map;
    }
}
