package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.business.platform.jcf.common.UMPUtils;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ServerTraceConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ColorRequest;
import com.jd.newnethp.diag.front.center.common.utils.GwRequestUtil;
import com.jd.newnethp.diag.front.center.service.utils.param.ServerTraceParam;
import com.jd.stream.server.sdk.api.HttpTrackReporter;
import com.jd.stream.server.sdk.api.ReporterOuterAPI;
import com.jd.stream.server.sdk.config.HttpReportConfiguration;
import com.jd.stream.server.sdk.model.Forcebot;
import com.jd.stream.server.sdk.model.ServerTrack;
import com.jd.stream.server.sdk.support.ReportCallback;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author liliting1
 * @Date 2024/8/20
 * @Description: 服务上报
 * @Version 1.0
 */
@Slf4j
public class ServerTrackUtils {

    // 可以根据业务需求有多个不同的ReporterOuterAPI对象，请保持HttpTrackReporter进程中单例
    private ReporterOuterAPI reporterOuterAPI;


    private final static HttpTrackReporter httpTrackReporter;

    static {
        HttpReportConfiguration myConfig = new HttpReportConfiguration();
        //超时时间，单位毫秒
        myConfig.setCallTimeout(800L);
        myConfig.setMaxReadyTracks(1000000L);
        myConfig.setRetryOnConnectionFailure(true);
        httpTrackReporter = new HttpTrackReporter(myConfig);
    }


    public ServerTrackUtils() {
        reporterOuterAPI = new ReporterOuterAPI(httpTrackReporter, ReportCallback.NOTHING_REPORT_CALLBACK, Forcebot.DEBUG);
    }

    /**
     * 上报数据平台
     * @param serverTraceParam
     */
    public void report(ServerTraceParam serverTraceParam){
        try {
            ServerTrack.Header header = ServerTrack.Header.create(serverTraceParam.getStationId(), serverTraceParam.getEventId(), serverTraceParam.getDeviceId(), serverTraceParam.getUserPin());
            ServerTrack serverTrack = ServerTrack.init(header, serverTraceParam.getRequestId());
            serverTrack.addParams(serverTraceParam.getParams());
            serverTrack.addComms(serverTraceParam.getComms());
            //log.info("ServerTrackUtils#report -> param,serverTrack={}",serverTrack);
            reporterOuterAPI.report(serverTrack, new ReportCallback(){

                @Override
                public void success(String message) {
                    log.info("ServerTrackUtils#report -> success,上报成功,message={}",message);
                }
                @Override
                public void fail(String errorCode, String errorMessage) {
                    log.error("ServerTrackUtils#report -> fail,上报失败errorCode={},errorMessage={}",errorCode,errorMessage);
                    UMPUtils.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR,String.format("seo提单上报异常,logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                }
            }, Forcebot.ONLINE);

        }catch (Throwable e){
            log.error("ServerTrackUtils#report -> error",e);
        }
    }

    public static void main(String[] args) {
        String json = "{\"eid\":\"74UQLSDWQZJ5WVIRS7MBQD3TINIGCF3D4U5F7WM23R2B4D3UQWSDZWZU3DKZVBIU5PE7S3J23QS5I4KQLHO7DOE42U\",\"referer\":\"https://m.healthjd.com/\"," +
                "\"agent\":\"jdapp;android;13.2.2;;;M/5.0;appBuild/99724;ef/1;ep/%7B%22hdid%22%3A%22JM9F1ywUPwflvMIpYPok0tt5k9kW4ArJEU3lfLhxBqw%3D%22%2C%22ts%22%3A1724210612199%2C%22ridx%22%3A-1%2C%22cipher%22%3A%7B%22sv%22%3A%22CJC%3D%22%2C%22ad%22%3A%22YzS2Y2HvEQSmZQTvYtvuEG%3D%3D%22%2C%22od%22%3A%22ZwG4YJSyZWCjEJPvDs00DtG4BJrwDtujDwS3YtDrZJvsCzc1%22%2C%22ov%22%3A%22CzC%3D%22%2C%22ud%22%3A%22YzS2Y2HvEQSmZQTvYtvuEG%3D%3D%22%7D%2C%22ciphertype%22%3A5%2C%22version%22%3A%221.2.0%22%2C%22appname%22%3A%22com.jingdong.app.mall%22%7D;jdSupportDarkMode/0;Mozilla/5.0 (Linux; Android 13; RMO-AN00 Build/HONORRMO-AN00; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/89.0.4389.72 MQQBrowser/6.2 TBS/046283 Mobile Safari/537.36\",\"X-WAAP\":\"level=0;\"" +
                ",\"wsmAccessLevel\":\"3\",\"gfid\":\"NHPFCoreSubmitOrder_defaultSubmitOrderGW\",\"clientVersion\":\"\",\"body\":\"{\\\"source\\\":\\\"1\\\",\\\"channel\\\":2,\\\"payType\\\":4,\\\"businessScene\\\":\\\"297\\\",\\\"diseaseDesc\\\":\\\"伤口长4.5\\\",\\\"needRx\\\":\\\"1\\\",\\\"paramExtendData\\\":{\\\"configId\\\":\\\"1263227163752453\\\",\\\"configType\\\":\\\"3\\\",\\\"drugskuId\\\":\\\"100096396453\\\",\\\"hy_entry\\\":\\\"SXY_AskDoc\\\",\\\"inquiryGuideScene\\\":\\\"12\\\",\\\"material\\\":\\\"12603\\\",\\\"needRx\\\":\\\"1\\\",\\\"quickAnswer\\\":\\\"true\\\",\\\"saveSession\\\":\\\"true\\\",\\\"sid\\\":\\\"\\\",\\\"sourceId\\\":\\\"1\\\",\\\"un_area\\\":\\\"13_1112_46666_57804\\\"" +
                ",\\\"drugSkuId\\\":\\\"100096396453\\\",\\\"wxminiSource\\\":\\\"\\\"},\\\"businessExtendData\\\":\\\"{\\\\\\\"configId\\\\\\\":\\\\\\\"1263227163752453\\\\\\\",\\\\\\\"configType\\\\\\\":\\\\\\\"3\\\\\\\",\\\\\\\"drugskuId\\\\\\\":\\\\\\\"100096396453\\\\\\\",\\\\\\\"hy_entry\\\\\\\":\\\\\\\"SXY_AskDoc\\\\\\\",\\\\\\\"inquiryGuideScene\\\\\\\":\\\\\\\"12\\\\\\\",\\\\\\\"material\\\\\\\":\\\\\\\"12603\\\\\\\",\\\\\\\"needRx\\\\\\\":\\\\\\\"1\\\\\\\",\\\\\\\"quickAnswer\\\\\\\":\\\\\\\"true\\\\\\\",\\\\\\\"saveSession\\\\\\\":\\\\\\\"true\\\\\\\",\\\\\\\"sid\\\\\\\":\\\\\\\"\\\\\\\",\\\\\\\"sourceId\\\\\\\":\\\\\\\"1\\\\\\\",\\\\\\\"un_area\\\\\\\":\\\\\\\"13_1112_46666_57804\\\\\\\",\\\\\\\"userExperienceQuickDiag\\\\\\\":true,\\\\\\\"patientAddress\\\\\\\":\\\\\\\"6Ol9NoEheyJJZCI6MjA0OTMxNTE4MiwiSWRQcm92aW5jZSI6MTMsIklkQ2l0eSI6MTExMiwiSWRUb3duIjo1NzgwNCwiSWRBcmVhIjo0NjY2NiwiTmFtZSI6IuW6hOeHlSIsIldoZXJlIjoi5bGx5Lic5rOw5a6J5biC5rOw5bGx5Yy65rOw5YmN6KGX6YGT5rip5rOJ5Lic5Yy6MTflj7fmpbzlm5vljZXlhYMiLCJhZGRyZXNzRGV0YWlsIjoi5rip5rOJ5Lic5Yy6MTflj7fmpbzlm5vljZXlhYMiLCJsb25naXR1ZGUiOiIxMTcuMTQ2MTYiLCJsYXRpdHVkZSI6IjM2LjIwMzk3NiIsIkNvb3JkVHlwZSI6IiIsImFkZHJlc3NEZWZhdWx0IjpmYWxzZSwiRW1haWwiOiIiLCJlbWFpbCI6IiIsImFyZWFDb2RlIjoiIiwicG9zdENvZGUiOiIiLCJyZXRUYWciOjIsInRhZ1NvdXJjZSI6MX80=\\\\\\\"}\\\"}\",\"umg\":\"50\",\"wsm\":\"1\",\"X-WSM\":\"level=0;\",\"functionId\":\"NHPFCoreSubmitOrder_defaultSubmitOrderGW\",\"pin\":\"jd_HDUFNKYduvSS\",\"clusterName\":\"api.m.jd.com\",\"alias\":\"yanfa03_online_lf,yanfa03_online_ht,yanfa03_online_lf,yanfa03_online_lf,yanfa03_online_lf\",\"client\":\"\",\"__jda\":\"98075014.17242100303172095307949.1724210030.1724210030.1724210030.1\"," +
                "\"Cookie\":\"pt_pin=jd_HDUFNKYduvSS; pwdt_id=jd_HDUFNKYduvSS; pt_key=app_openAAJmxVlqADBXQOKU9ExZGC2rx9D1VSjh0xNUlvREFMhj2F_7j8IfspGm4fCxxNPz-iBPe8ujkB4; sid=; 3AB9D23F7A4B3C9B=74UQLSDWQZJ5WVIRS7MBQD3TINIGCF3D4U5F7WM23R2B4D3UQWSDZWZU3DKZVBIU5PE7S3J23QS5I4KQLHO7DOE42U; __jda=98075014.17242100303172095307949.1724210030.1724210030.1724210030.1; __jdc=98075014; __jdv=98075014%7Ckong%7Ct_1000170135%7Ctuiguang%7Cnotset%7C1718869967705; loginWQBiz=nethp-diag; 3AB9D23F7A4B3CSS=jdd0374UQLSDWQZJ5WVIRS7MBQD3TINIGCF3D4U5F7WM23R2B4D3UQWSDZWZU3DKZVBIU5PE7S3J23QS5I4KQLHO7DOE42UAAAAMROL3AVFYAAAAADXZGQMIUJKWH6IX; " +
                "_gia_d=1; __jdb=98075014.3.17242100303172095307949|1.1724210030; pre_session=JwIg3qnP8TrtVEPRgjGGr+M5tygLGr01|78; pre_seq=6; mba_sid=54.45; mba_muid=17242100303172095307949.54.1724210643728; __jd_ref_cls=MInternetHospital_AssistantFirstSend; seoRecordFrom=百度\"," +
                "\"ip\":\"111.36.243.58\",\"urg\":\"-99999999\",\"upg\":\"103\",\"h-Accept-Language\":\"zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7\"," +
                "\"port\":\"5329\",\"appid\":\"jd_nethp_patient_h5\",\"X-API-Request-Id\":\"10188050560-112679-1724210645472\",\"location\":\"中国_山东_泰安_移动\"}";
            Map map = JsonUtil.parseObject(json,Map.class);
            ServerTrackUtils serverTrackUtils = new ServerTrackUtils();
            ColorRequest jsfGwRequest = new ColorRequest(map);
            String cookie = jsfGwRequest.getCookie();
            String userAgent = jsfGwRequest.getUserAgent();
            String cookieValueByName = GwRequestUtil.getCookieValueByName(cookie, ServerTraceConstant.SEO_RECORD_FROM, false);
            //表明是seo来源
            if (StringUtil.isNotEmpty(cookieValueByName)){
                System.out.println(1);
                String deviceNumFromRequest = DeviceNumUtil.getDeviceNumFromRequest(DeviceNumUtil.getAgent(map));
                String pin = jsfGwRequest.getPin();
                ServerTraceParam serverTraceParam = new ServerTraceParam();
                serverTraceParam.setUserPin(pin);
                serverTraceParam.setDeviceId(deviceNumFromRequest);
                String requestId = jsfGwRequest.getRequestId();
                serverTraceParam.setRequestId(requestId);
                serverTraceParam.setEventId(ServerTraceConstant.SEO_SUBMIT_ORDER_EVENTID);
                serverTraceParam.setStationId(ServerTraceConstant.STATION_ID);
                long diagId = 1111;
                long orderId = 2222;
                Map<String,Object> params = new HashMap<>();
                params.put("diagId",diagId);
                params.put("orderId",orderId);
                params.put("seoRecordFrom",cookieValueByName);
                params.put("ua",userAgent);
                serverTraceParam.setParams(params);
                //线上参数测试
                String paramJson = "{\"deviceId\":\"IFNhZmFyaS82MDQuMQ==\",\"eventId\":\"MInternetHospitalSeo_SEOPage_PlaceOrder\",\"params\":{\"orderId\":299911808651,\"seoRecordFrom\":\"m05dt7su-f1b3411a-ad14-43fa-99bb-9133403b509d%2524%2524%2524%2524%2524%2524https%253A%252F%252Ftjhealth.jd.com%252Fcontent%252F991366990387201\",\"diagId\":226393439769125},\"requestId\":\"10192334113-153841-1724337227224\",\"stationId\":\"ja2024_735027\",\"userPin\":\"qyia4527\"}\n";
                serverTraceParam = JsonUtil.parseObject(paramJson,ServerTraceParam.class);
                serverTrackUtils.report(serverTraceParam);
                System.out.println(2+"--"+JsonUtil.toJSONString(serverTraceParam));
                System.exit(1);
         }

    }

}
