package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.service.impl.WechatNoticeSelectServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.wechat.WechatExportRpc;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

/**
 * @author songyuntong1
 * @date 2022-09-19 21:27
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({WechatNoticeSelectServiceImpl.class})
@PowerMockIgnore("javax.management.*")
public class ParseNoticeWechatAppIdImplTest {

    @InjectMocks
    private ParseNoticeWechatAppIdImpl parseNoticeWechatAppId;
    @InjectMocks
    private WechatNoticeSelectServiceImpl wechatNoticeSelectService;
    @Mock
    private JimRedisService jimRedisService;
    @Mock
    private WechatExportRpc wechatExportRpc;
    @Mock
    private DuccUtil duccUtil;


    @Before
    public void setField(){
        Whitebox.setInternalState(parseNoticeWechatAppId,WechatNoticeSelectServiceImpl.class,wechatNoticeSelectService);
    }

    @Test
    public void execute(){
//        ArrayList<String> appList = Lists.newArrayList("wx86d0797d34f56442", "wx405077c71110dad9", "wx13ea7f0bc6505ca1");
        ArrayList<String> appList = Lists.newArrayList("wx86d0797d34f56442", "1", "1");
        Mockito.when(jimRedisService.get(Mockito.any())).thenReturn("");
        Mockito.when(jimRedisService.setEx("user_notice_wechat_userPin_tong", JsonUtil.toJSONString(appList),2L, TimeUnit.DAYS)).thenReturn(true);
        Mockito.when(wechatExportRpc.getWXUserInfoListByPin("tong")).thenReturn(appList);
        Mockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.getConfig());
        String param = "tong,wx86d0797d34f56442,default";
        String execute = parseNoticeWechatAppId.execute(param, null);
        System.out.println(StringUtil.equals(execute, "true"));
    }

    private String getConfig(){
        return "{\n" +
                "  \"applets\": [\n" +
                "    {\n" +
                "      \"appId\": \"wx86d0797d34f56442\",\n" +
                "      \"appName\": \"京东互联网医院\",\n" +
                "      \"msgType\": 2,\n" +
                "      \"priority\": 1,\n" +
                "      \"type\": 3\n" +
                "    },\n" +
                "    {\n" +
                "      \"appId\": \"wx405077c71110dad9\",\n" +
                "      \"appName\": \"京东健康JDH\",\n" +
                "      \"msgType\": 2,\n" +
                "      \"priority\": 2,\n" +
                "      \"type\": 3\n" +
                "    },\n" +
                "    {\n" +
                "      \"appId\": \"wx13ea7f0bc6505ca1\",\n" +
                "      \"appName\": \"京东健康诊后服务\",\n" +
                "      \"msgType\": 2,\n" +
                "      \"priority\": 3,\n" +
                "      \"type\": 3\n" +
                "    }\n" +
                "  ],\n" +
                "  \"default\": [\n" +
                "    {\n" +
                "      \"appId\": \"wx86d0797d34f56442\",\n" +
                "      \"appName\": \"互联网医院小程序\",\n" +
                "      \"msgType\": 2,\n" +
                "      \"priority\": 1,\n" +
                "      \"type\": 3\n" +
                "    },\n" +
                "    {\n" +
                "      \"appId\": \"wx405077c71110dad9\",\n" +
                "      \"appName\": \"京东健康JDH\",\n" +
                "      \"msgType\": 2,\n" +
                "      \"priority\": 2,\n" +
                "      \"type\": 3\n" +
                "    },\n" +
                "    {\n" +
                "      \"appId\": \"wx13ea7f0bc6505ca1\",\n" +
                "      \"appName\": \"京东健康诊后服务\",\n" +
                "      \"msgType\": 2,\n" +
                "      \"priority\": 3,\n" +
                "      \"type\": 3\n" +
                "    }\n" +
                "  ],\n" +
                "  \"oldFirst\": [\n" +
                "    {\n" +
                "      \"appId\": \"wx405077c71110dad9\",\n" +
                "      \"appName\": \"京东健康JDH\",\n" +
                "      \"msgType\": 2,\n" +
                "      \"priority\": 2,\n" +
                "      \"type\": 3\n" +
                "    },\n" +
                "    {\n" +
                "      \"appId\": \"wx13ea7f0bc6505ca1\",\n" +
                "      \"appName\": \"京东健康诊后服务\",\n" +
                "      \"msgType\": 2,\n" +
                "      \"priority\": 1,\n" +
                "      \"type\": 3\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }

}