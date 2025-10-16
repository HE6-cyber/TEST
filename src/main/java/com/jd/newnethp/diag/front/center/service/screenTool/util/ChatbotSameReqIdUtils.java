package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.jim.cli.util.MD5Utils;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.StringJoiner;

/**
 * @ClassName ChatbotSameReqIdUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 16:37 2025/9/5
 **/
@Slf4j
public class ChatbotSameReqIdUtils {

    public static  String  genSameReqId(String streamChatId,Object key){
        if (StringUtil.isBlank(streamChatId)){
            return null;
        }
        if (Objects.isNull(key)){
            return null;
        }
        String  keyStr = JsonUtil.toJSONString(key);
        String  md5Str = MD5Utils.shaHex(keyStr);
        StringJoiner joiner =new StringJoiner(":");
        joiner.add(streamChatId).add(md5Str);
        return joiner.toString();
    }
}
