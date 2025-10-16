package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @author songyuntong1
 * @date 2022-11-18 12:17
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ParseFunctionAviatorScriptImplTest {

    @InjectMocks
    private ParseFunctionAviatorScriptImpl aviatorScript;

    @Test
    public void testAviator(){
        String param = "if(adviceAssociateDTO==nil)&<&return '';&>&elsif(adviceAssociateDTO.guessAskDataSource==2)&<&return '1';&>&elsif(haveGuessAsk==true)&<&return '2';&>&else&<&return '';&>&";
//        String paramMap = "{\"specialParam\":\"inquiryGuideScene12_v1\",\"userPin\":\"jd_4b240db51459a\",\"patientInfoList\":[{\"age\":\"3个月16天\",\"birthday\":\"2022-08-03 00:00:00\",\"patientId\":12498129127832,\"patientName\":\"三个月内\",\"phone\":\"187****6258\",\"sex\":1,\"verifyStatus\":1},{\"age\":\"7岁\",\"birthday\":\"2015-01-01 00:00:00\",\"patientId\":12495129330606,\"patientName\":\"滴滴答答\",\"phone\":\"187****6258\",\"sex\":1,\"verifyStatus\":1},{\"age\":\"28岁\",\"birthday\":\"1994-08-05 00:00:00\",\"patientId\":56928445665281,\"patientName\":\"杨文扬\",\"phone\":\"187****6258\",\"sex\":2,\"verifyStatus\":3},{\"age\":\"36岁\",\"birthday\":\"1986-04-07 00:00:00\",\"patientId\":12400122738925,\"patientName\":\"胡平\",\"phone\":\"186****8936\",\"sex\":1,\"verifyStatus\":3}],\"fastOrderPrice\":\"0元问医生\",\"helloContent\":\"中午好\",\"haveGuessAsk\":true,\"adviceAssociateDTO\":{\"configName\":\"mx测试导购赋能蛋白粉\",\"guessAskDataSource\":1,\"materialList\":[{\"relativeMaterial\":\"{#word#}的功能\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能1\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能2\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能3\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能4\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能5\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能6\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能7\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能8\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能9\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能10\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能11\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能12\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能13\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能14\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4},{\"relativeMaterial\":\"{#word#}的功能15\",\"material\":\"蛋白粉\",\"configId\":1026976552128131,\"configType\":4}],\"preGuideFastDiagTag\":\"1\",\"channel\":1,\"preGuideFastDiagText\":\"巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉巴拉\",\"configLocation\":2,\"configType\":4,\"useStatus\":1,\"cardList\":[{\"subTitle\":\"23123\",\"configId\":1026976552128131,\"cardType\":2,\"tenantId\":\"JD8888\",\"sort\":2,\"title\":\"2123\"}],\"payType\":0,\"configId\":1026976552128131,\"serviceSku\":9631061,\"startTime\":1666886400000,\"endTime\":1669737600000,\"imGuideFastDiagTag\":\"1\"},\"originalParam\":{\"saveSession\":\"true\",\"material\":\"蛋白粉\",\"configId\":\"1026976552128131\",\"configType\":\"4\",\"inquiryGuideScene\":\"12\"},\"havePatientInfo\":true,\"plusBeneficial\":{\"residueCount\":0}}";
        String paramMap = "";
        String res = aviatorScript.execute(param, paramMap);
        System.out.println(res);


    }

}
