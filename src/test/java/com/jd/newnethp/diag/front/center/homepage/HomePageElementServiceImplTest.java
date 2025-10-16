package com.jd.newnethp.diag.front.center.homepage;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.script.homepage.FrontFassHomePageScript;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

/**
 * @author lijingyi30
 * @date 2023-09-12 15:52
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class HomePageElementServiceImplTest {
    @InjectMocks
    private FrontFassHomePageScript fass;
    @Mock
    private DuccUtil duccUtil;
    @Test
    public void getHomePageElementListTest(){
        Map map = new HashMap();
        PowerMockito.when(duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM,"JD8888_H5Index", Map.class, map)).thenReturn(JsonUtil.parseObject(getDuccConfig(), new TypeReference<Map<String, Map<String, Object>>>(){}));
        System.out.println(JsonUtil.toJSONString(fass.run(getBinding())));;
    }
    private Binding getBinding(){
        Binding binding = new Binding();
        binding.setVariable("tenantId","JD8888");
        binding.setVariable("pageKey","H5Index");
        return binding;
    }
    private String getDuccConfig(){
        return  "{\n" +
                "\"app顶部楼层\": {\n" +
                "\"backgroundImg\": \"https://img30.360buyimg.com/nethpim/s750x00_jfs/t1/137758/21/31688/20770/63786195E3ddf051d/ed282245874617d4.png\"\n" +
                "},\n" +
                "\"H5页面顶部楼层\": {\n" +
                "\"backgroundImg\": \"https://img30.360buyimg.com/nethpim/s750x00_jfs/t1/137758/21/31688/20770/63786195E3ddf051d/ed282245874617d4.png\",\n" +
                "\"jumpUrl\": \"https://pro.m.jd.com/mall/active/41acEegJN75YBdPMGSi1hCerfZew/index.html?babelChannel=ttt3\",\n" +
                "\"leftIcon\": \"value\",\n" +
                "\"copywrite\": \"国家卫健委认证机构 · 7000万用户选择\",\n" +
                "\"rightIcon\": \"value\"\n" +
                "},\n" +
                "\"专家在线和极速问诊楼层楼层\": {\n" +
                "\"wenzhenList\": [\n" +
                "{\n" +
                "\"title\": \"专家在线\",\n" +
                "\"subTitle\": \"三甲名医坐诊\",\n" +
                "\"icon\": \"https://img11.360buyimg.com/babel/jfs/t1/168666/39/35904/8471/64103b0bFf00f8ecf/8e8607d03bda36b3.png\",\n" +
                "\"jumpUrl\": \"https://laputa.healthjd.com/outpatientHallPre/OutpatientHall/home\"\n" +
                "},\n" +
                "{\n" +
                "\"title\": \"极速问诊\",\n" +
                "\"subTitle\": \"30秒快速响应\",\n" +
                "\"icon\": \"https://img11.360buyimg.com/babel/jfs/t1/173928/3/32983/8641/640ad3e6F15270c84/8c772031ba2e5928.png\",\n" +
                "\"jumpUrl\": \"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\"\n" +
                "}\n" +
                "],\n" +
                "\"menzhenList\": [\n" +
                "{\n" +
                "\"img\": \"https://img11.360buyimg.com/imagetools/jfs/t1/220445/16/30224/106510/64911684F37748c0e/cf3527cde23693ab.png\",\n" +
                "\"jumpUrl\": \"https://pro.m.jd.com/mall/active/2ytku9Kk1AkHypz9pf6ubyY5TCco/index.html?babelChannel=ttt39&showhead=no\"\n" +
                "},\n" +
                "{\n" +
                "\"img\": \"https://img14.360buyimg.com/imagetools/jfs/t1/72367/33/21407/32609/6445e254F9aaf0d72/d60680ab6df69abd.png\",\n" +
                "\"jumpUrl\": \"https://pro.m.jd.com/mall/active/2prYC1mPgcxyehckXxz4RRSPpbX1/index.html?babelChannel=ttt11&hy_entry=SkinHospital_Hyhome&showhead=no\"\n" +
                "}\n" +
                "]\n" +
                "},\n" +
                "\"找医生楼层\": {\n" +
                "\"title\": \"找医生\",\n" +
                "\"tab1\": \"按医生\",\n" +
                "\"tab2\": \"按医院\"\n" +
                "},\n" +
                "\"百宝箱楼层\": {\n" +
                "\"boxList\": [\n" +
                "{\n" +
                "\"icon\": \"jfs/t1/52855/30/18513/11274/62959064Ed26aec15/b028b500c9288a56.png\",\n" +
                "\"title\": \"问中医\",\n" +
                "\"jumpUrl\": \"https://pro.m.jd.com/mall/active/3fsgFJPUDBhUpQKRGuPwEUcurx7n/index.html?babelChannel=ttt73\"\n" +
                "}\n" +
                "]\n" +
                "}\n" +
                "}";
    }
    private JSONObject getJsonObject(){
        Map map = new HashMap<>();
        map.put("referer","https://im.healthjd.com/");
        map.put("agent","Mozilla/5.0 (iPhone; CPU iPhone OS 13_2_3 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/13.0.3 Mobile/15E148 Safari/604.1");
        map.put("cookie","3AB9D23F7A4B3C9B=6V6YC4GU7TZ7H265CLMUUIAEHXXFCUMRY7BJT2IZQHKIZ6SNKM5TAP3D766SY6FNTDM5L56KCRPPBK36XNBXKUZZSE; loginWQBiz=nethp-diag; __jdv=98075014%7Cdirect%7C-%7Cnone%7C-%7C1693471518995; __jdc=98075014; mba_muid=16934715189921949441219; pt_key=AAJk8FNKADAGr8QWHRQNUC4BkWERE0vExj7x3ByYnNa6qg4VfvPHbT0Mlbg4rHV6nE6PmjBSoSQ; pt_pin=jd_UlIOaXXioJAh; pwdt_id=jd_UlIOaXXioJAh; eid=c94bb329-d1e4-4635-b1ce-4aac4f6a2c94; pt_token=cccinihi; sfstoken=tk01me5de1d5da8sMisxKzFKbDhwr0bXbmQHwwCQplstPcwE68N6jw+4Gm9M3wOXadO9MEZMqUbtGmhIZhzdGElHsYQn; __jda=98075014.16934715189921949441219.1693471518.1693539505.1693548451.5; 3AB9D23F7A4B3CSS=jdd036V6YC4GU7TZ7H265CLMUUIAEHXXFCUMRY7BJT2IZQHKIZ6SNKM5TAP3D766SY6FNTDM5L56KCRPPBK36XNBXKUZZSEAAAAMKJ5NJSDQAAAAACCDBKPH62C2XTIX; __jdb=98075014.2.16934715189921949441219|5.1693548451; mba_sid=16935484518611654722681302076.2; __jd_ref_cls=MInternetHospital_Inquiry_ManualFollowupCardExpo");
        map.put("ip","10.253.2.61");
        map.put("gfid","NHPFPageSupportExport_pageSupport");
        map.put("body","{\"pageType\": \"H5\"}");
        JsfGwRequest jsfGwRequest = new JsfGwRequest(map);
        String body = jsfGwRequest.getBody();
        JSONObject jsonObject = JsonUtil.parseObject(body);
        return jsonObject;
    }
}
