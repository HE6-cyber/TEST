package com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain;

import com.alibaba.fastjson.JSONObject;
import com.jd.laf.binding.annotation.JsonConverter;
import com.jd.laf.config.spring.annotation.LafValue;
import lombok.Data;
import org.springframework.stereotype.Component;

@Data
public class DiagnoseBubbleConf {

    @Data
    public static class BubbleConf{
        private ImgConf plus;
        private ImgConf newUser;
    }

    @Data
    public static class ImgConf{
        private String tipImg;
        private Integer bubbleType;
    }

    /**
     * 问诊气泡配置
     */
    public static BubbleConf getDefaultConf(){
        BubbleConf result = new BubbleConf();
        ImgConf plus = new ImgConf();
        plus.setTipImg("https://img13.360buyimg.com/imagetools/jfs/t1/33044/7/16271/3269/63047fc0Eed8b1bd3/e29dd6ce60cbe811.png");
        plus.setBubbleType(1);
        ImgConf newUser = new ImgConf();
        newUser.setTipImg("https://img12.360buyimg.com/imagetools/jfs/t1/144448/29/28938/3048/63047fc0Ec0aa2d01/58dbb9c6c7a96f9a.png");
        newUser.setBubbleType(2);
        result.setPlus(plus);
        result.setNewUser(newUser);
        return result;
    }
}
