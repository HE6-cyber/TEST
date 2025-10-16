package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ScreenRecordUtil {

    public static Map<String, Object> getExtMap(ScreenRecordDTO recordDTO) {
        if (Objects.isNull(recordDTO) || StringUtil.isEmpty(recordDTO.getExtInfo())) {
            return new HashMap();
        }
        return JsonUtil.parseObject(recordDTO.getExtInfo(), Map.class);
    }

    public static Object getFromExtInfo(ScreenRecordDTO recordDTO, String key) {
        Map<String, Object> extMap = getExtMap(recordDTO);
        if (extMap.containsKey(key)) {
            return extMap.get(key);
        } else {
            return null;
        }
    }

    public static Object getFromExtInfo(String extInfo, String key) {
        if (StringUtil.isEmpty(extInfo) || StringUtil.isEmpty(key)) {
            return null;
        }
        Map<String, Object> extMap = JsonUtil.parseObject(extInfo, Map.class);
        if (extMap.containsKey(key)) {
            return extMap.get(key);
        } else {
            return null;
        }
    }

    public static String getStringValueFromExtInfo(String extInfo, String key) {
        Object fromExtInfo = getFromExtInfo(extInfo, key);
        if (Objects.nonNull(fromExtInfo)) {
            return fromExtInfo.toString();
        }
        return null;
    }

    public static String getBizCodeFromUrl(ScreenRecordDTO recordDTO) {
        String recordUrl = getStringValueFromExtInfo(recordDTO.getExtInfo(), "url");
        return HttpUtil.getParamFromUrl(recordUrl, "biz");
    }

    public static String getSkuIdFromUrl(ScreenRecordDTO recordDTO) {
        String recordUrl = getStringValueFromExtInfo(recordDTO.getExtInfo(), "url");
        return HttpUtil.getParamFromUrl(recordUrl, "drugskuId");
    }
}
