package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.messageframe.checkfunction.AddNumRemindCheckFunctionImpl;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.apache.commons.lang3.ArrayUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


/**
 * addNumRemindCheckFunction单测
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class AddNumRemindCheckFunctionTest {

    @InjectMocks
    private AddNumRemindCheckFunctionImpl addNumRemindCheckFunctionImpl;

    @Test
    public void executeRule(){
        String s = "{\n" +
                "            \"param\":{\n" +
                "                \"userPin\":\"chiliad\",\n" +
                "                \"diagEventParam\":{\n" +
                "                    \"serviceType\":4,\n" +
                "                    \"eventContent\":\"{\\\"businessData\\\":\\\"{\\\\\\\"timeEnd\\\\\\\":1676692800000,\\\\\\\"treatmentLocation\\\\\\\":\\\\\\\"临床心理科二病区\\\\\\\",\\\\\\\"timeStart\\\\\\\":1676680200000,\\\\\\\"phoneCountryCode\\\\\\\":\\\\\\\"86\\\\\\\",\\\\\\\"hospitalId\\\\\\\":15010080423,\\\\\\\"segment\\\\\\\":1,\\\\\\\"scheduleDay\\\\\\\":1676649600000,\\\\\\\"registerType\\\\\\\":1,\\\\\\\"hospitalName\\\\\\\":\\\\\\\"淄博市精神卫生中心\\\\\\\",\\\\\\\"scheduleId\\\\\\\":3817278407684}\\\",\\\"businessId\\\":\\\"[DIAGID]220879904553687\\\",\\\"businessScene\\\":71,\\\"businessSence\\\":71,\\\"businessType\\\":19,\\\"channel\\\":2,\\\"diagId\\\":220879904553687,\\\"diagType\\\":40019,\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1000223},{\\\"affiliationName\\\":\\\"名医汇\\\",\\\"affiliation\\\":28,\\\"id\\\":1014872},{\\\"affiliationName\\\":\\\"百度\\\",\\\"affiliation\\\":4,\\\"id\\\":1026896},{\\\"affiliation\\\":40,\\\"id\\\":1080642},{\\\"affiliation\\\":70,\\\"id\\\":1106570},{\\\"affiliation\\\":64,\\\"id\\\":1117996},{\\\"affiliation\\\":434,\\\"id\\\":1326813},{\\\"affiliation\\\":436,\\\"id\\\":1364177}],\\\"doctorPin\\\":\\\"jd_qSGsSZSbAkaU\\\",\\\"eventId\\\":506039904015525,\\\"eventTime\\\":\\\"2023-02-17 13:43:24\\\",\\\"eventType\\\":\\\"DIAG_REPLY\\\",\\\"firstDepartmentCode\\\":69,\\\"firstDepartmentName\\\":\\\"精神心理科\\\",\\\"operateMan\\\":\\\"11.26.185.19\\\",\\\"operateSource\\\":\\\"DOCTOR\\\",\\\"orderId\\\":261228576969,\\\"orderTime\\\":\\\"2023-02-17 13:43:05\\\",\\\"orderType\\\":135,\\\"secondDepartmentCode\\\":7300087,\\\"secondDepartmentName\\\":\\\"精神科\\\",\\\"serviceType\\\":4,\\\"sid\\\":\\\"dyf2-c2e331d4808e8748b186068d50af7141\\\",\\\"status\\\":1,\\\"subsystemDiagSource\\\":1,\\\"tenantType\\\":\\\"JD8888\\\",\\\"topic\\\":\\\"NethpDiagEvent\\\",\\\"userPin\\\":\\\"chiliad\\\",\\\"venderId\\\":8888}\",\n" +
                "                    \"orderId\":261228576969,\n" +
                "                    \"operateSource\":\"DOCTOR\",\n" +
                "                    \"businessId\":\"[DIAGID]220879904553687\",\n" +
                "                    \"eventType\":\"DIAG_REPLY\",\n" +
                "                    \"operateMan\":\"11.26.185.19\",\n" +
                "                    \"userPin\":\"chiliad\",\n" +
                "                    \"diagType\":40019,\n" +
                "                    \"eventTime\":\"2023-02-17 13:43:24\",\n" +
                "                    \"businessType\":19,\n" +
                "                    \"doctorPin\":\"jd_qSGsSZSbAkaU\",\n" +
                "                    \"diagId\":220879904553687,\n" +
                "                    \"status\":1\n" +
                "                },\n" +
                "                \"diagId\":220879904553687\n" +
                "            },\n" +
                "            \"businessId\":\"FM_add_num_remind_sms\",\n" +
                "            \"eventType\":\"DIAG_REPLY\",\n" +
                "            \"event\":\"diag\",\n" +
                "            \"class\":\"com.jdh.nethp.message.frame.domain.SendMessageData\"\n" +
                "        }";
        SendMessageData sendMessageData = JsonUtil.parseObject(s, SendMessageData.class);
        Boolean aBoolean = addNumRemindCheckFunctionImpl.exeCuteRule(sendMessageData, new MessageConfig());

        System.out.println("aBoolean=" + aBoolean);
        Assert.assertNotNull(aBoolean);
    }

}