package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSON;
import com.googlecode.aviator.AviatorEvaluator;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ValidateFilterTest {

    @Test
    public void cookieProcessTest(){
        String s = "!Render::loginWQBiz=nethp-diag; __jdv=98075014%7Cdirect%7C-%7Cnone%7C-%7C1657846414189; __jda=98075014.16578464141881688873438.1657846414.1657846414.1657846414.1; __jdc=98075014; mba_muid=16578464141881688873438; mb2c_deviceid=H5_DEV_C4EA2C28-6CD4-4CFB-9625-26849DA087F9; pt_key=AAJi0Lq9ADB1C_9qZXgybQnTwpmcItD6QuS5iq1LI2DhkWHZiwceeDYyrs7LXPIG1UJikRc5p5I; pt_pin=jd_7ce4c823f0904; pt_token=dwz2jtdi; pwdt_id=jd_7ce4c823f0904; sfstoken=tk01ma6a01b54a8sMSsyeDMrMjFlXDZZBGiE0zz+YPdFON48xMj4lSj/tjW8hK0ABLSksu15FPVpj1LAG79/HXpHmV3m; __jdb=98075014.2.16578464141881688873438|1.1657846414; mba_sid=16578464141909642787187446870.2";
        List<String> originData = Arrays.asList(s.split("; "));
        System.out.println("originData"+ JSON.toJSONString(originData));
        Map<String, String> result = new HashMap<>();
        originData.forEach(data -> {
            String[] d = data.split("=");
            result.put(d[0], d[1]);
        });
        System.out.println("result="+JSON.toJSONString(result));
    }

    @Test
    public void aviatorTest(){
        String map = "{\"referer\":\"https://m.healthjd.com/\",\"agent\":\"Mozilla/5.0 (X11; Linux armv71) AppleWebKit/532.7 (KHTML, like Gecko) Chrome/98.0.4833.85 Safari/532.7 Edg/96.0.4737.74\",\"keywords\":{\"hospitalId\":15010074672,\"isSettled\":0},\"cookie\":\"!Render::loginWQBiz=nethp-diag; __jdv=98075014%7Cdirect%7C-%7Cnone%7C-%7C1657846414189; __jda=98075014.16578464141881688873438.1657846414.1657846414.1657846414.1; __jdc=98075014; mba_muid=16578464141881688873438; mb2c_deviceid=H5_DEV_C4EA2C28-6CD4-4CFB-9625-26849DA087F9; pt_key=AAJi0Lq9ADB1C_9qZXgybQnTwpmcItD6QuS5iq1LI2DhkWHZiwceeDYyrs7LXPIG1UJikRc5p5I; pt_pin=jd_7ce4c823f0904; pt_token=dwz2jtdi; pwdt_id=jd_7ce4c823f0904; sfstoken=tk01ma6a01b54a8sMSsyeDMrMjFlXDZZBGiE0zz+YPdFON48xMj4lSj/tjW8hK0ABLSksu15FPVpj1LAG79/HXpHmV3m; __jdb=98075014.2.16578464141881688873438|1.1657846414; mba_sid=16578464141909642787187446870.2\",\"clientversion\":\"\",\"clustername\":\"api.m.jd.com\",\"ip\":\"36.44.73.30\",\"channel\":3,\"gfid\":\"NHPFCorePatientIndex_SearchDoctorList\",\"body\":\"{\\\"pageIndex\\\":2,\\\"pageSize\\\":20,\\\"channel\\\":3,\\\"lat\\\":null,\\\"lon\\\":null,\\\"keyWords\\\":{\\\"hospitalId\\\":15010074672,\\\"isSettled\\\":0}}\",\"wsm\":\"0\",\"functionid\":\"NHPFCorePatientIndex_SearchDoctorList\",\"x-api-request-id\":\"192109512-10504-1667884851427\",\"port\":\"38638\",\"appid\":\"jd_nethp_patient_h5\",\"pagesize\":20,\"alias\":\"yanfa03_online\",\"client\":\"\",\"pageindex\":2,\"location\":\"中国_陕西_西安_电信\"}";
        String elString = "pageindex==2";
        Map<String, Object> maps = JSON.parseObject(map);
        Boolean result = (Boolean) AviatorEvaluator.execute(elString, maps, true);
        System.out.println(result);
    }

    @Test
    public void aviatorTest2(){
        //String map = "{\"inquiryGuideScene\":14,\"diseaseDescYn\":\"N\",\"selectPatintYn\":\"N\",\"couponPopupYn\":\"N\"}";
        //String map = "{\"inquiryGuideScene\":\"\",\"diseaseDescYn\":\"N\",\"selectPatintYn\":\"N\",\"couponPopupYn\":\"N\"}";
        String map = "{\"diseaseDescYn\":\"N\",\"selectPatintYn\":\"N\",\"couponPopupYn\":\"N\"}";
        String elString ="inquiryGuideScene == '' || inquiryGuideScene == nil || inquiryGuideScene == 14";
        //String elString = "!((inquiryGuideScene != '' && inquiryGuideScene != 14) || (diseaseDescYn == 'N' && selectPatintYn == 'N' && couponPopupYn == 'Y'))";
        Map<String, Object> maps = JSON.parseObject(map);
        Boolean result = (Boolean) AviatorEvaluator.execute(elString, maps, true);
        System.out.println(result);
    }
}
