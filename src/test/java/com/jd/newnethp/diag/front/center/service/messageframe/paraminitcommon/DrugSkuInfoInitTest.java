package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DrugSkuInfo;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * 单元测试
 *
 * @author chailin6
 * @date 2023-07-19 10:17
 */
public class DrugSkuInfoInitTest {
    @Mock
    Logger logger;
    @InjectMocks
    DrugSkuInfoInit drugSkuInfoInit;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInitData_NormalFlow() throws Exception {
        MessageDataMap messageDataMap = Mockito.mock(MessageDataMap.class);

        String businessDataStr = "{\"medicineInfo\":\"奈玛特韦片/利托那韦片组合包装0.15g*20片+0.1g*10片X1、\",\"phoneCountryCode\":\"86\",\"merchantId\":\"8888\",\"businessB2cKey\":\"2145574140001190\",\"drugSkuInfos\":[{\"skuName\":\"辉瑞 Paxlovid 奈玛特韦片/利托那韦片组合包装 （150mg*4片/100mg*2片）*5板/盒\",\"price\":2080.00,\"num\":1,\"drugImgUrl\":\"jfs/t1/110827/7/19171/27499/63984ab9E70a82b2f/b397adf6a6b84f2e.jpg\",\"skuId\":100050597983}],\"symptomInfo\":\"\",\"popRxDrugParamList\":[{\"skuName\":\"辉瑞 Paxlovid 奈玛特韦片/利托那韦片组合包装 （150mg*4片/100mg*2片）*5板/盒\",\"price\":2080.00,\"drugImgUrl\":\"jfs/t1/110827/7/19171/27499/63984ab9E70a82b2f/b397adf6a6b84f2e.jpg\",\"shopId\":\"8888\",\"shopType\":\"1\",\"drugNum\":1,\"skuId\":\"100050597983\"}],\"diseaseInfo\":\"您好，我想购买辉瑞 奈玛特韦片/利托那韦片组合包装，并已满足当前药品的购药条件。\"}";
        when(messageDataMap.get(MessageDataInitEnum.COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey())).thenReturn(JsonUtil.parseObject(businessDataStr));

        DrugSkuInfo result = (DrugSkuInfo) drugSkuInfoInit.initData(null, null, messageDataMap);
        System.out.println(JsonUtil.toJSONString(result));

        assert result != null && !StringUtil.hasBlank(result.getSkuId(), result.getSkuName(), result.getDrugImgUrl(), result.getPrice());
    }

    @Test
    public void testInitData_BusinessDataNull() throws Exception {
        MessageDataMap messageDataMap = Mockito.mock(MessageDataMap.class);
        when(messageDataMap.get(MessageDataInitEnum.COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey())).thenReturn(null);

        DrugSkuInfo result = (DrugSkuInfo) drugSkuInfoInit.initData(null, null, messageDataMap);
        System.out.println(result);

        assert result == null;
    }

    @Test
    public void testInitData_DrugSkuInfosEmpty() throws Exception {
        MessageDataMap messageDataMap = Mockito.mock(MessageDataMap.class);

        String businessDataStr = "{\"medicineInfo\":\"奈玛特韦片/利托那韦片组合包装0.15g*20片+0.1g*10片X1、\",\"phoneCountryCode\":\"86\",\"merchantId\":\"8888\",\"businessB2cKey\":\"2145***1190\",\"symptomInfo\":\"\",\"popRxDrugParamList\":[{\"skuName\":\"辉瑞 Paxlovid 奈玛特韦片/利托那韦片组合包装 （150mg*4片/100mg*2片）*5板/盒\",\"price\":2080.00,\"drugImgUrl\":\"jfs/t1/110827/7/19171/27499/63984ab9E70a82b2f/b397adf6a6b84f2e.jpg\",\"shopId\":\"8888\",\"shopType\":\"1\",\"drugNum\":1,\"skuId\":\"100***3\"}],\"diseaseInfo\":\"您好，我想购买辉瑞 奈玛特韦片/利托那韦片组合包装，并已满足当前药品的购药条件。\"}";
        when(messageDataMap.get(MessageDataInitEnum.COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey())).thenReturn(JsonUtil.parseObject(businessDataStr));

        DrugSkuInfo result = (DrugSkuInfo) drugSkuInfoInit.initData(null, null, messageDataMap);
        System.out.println(result);

        assert result == null;
    }

    @Test
    public void testInitData_ParametersMissing() throws Exception {
        MessageDataMap messageDataMap = Mockito.mock(MessageDataMap.class);

        String businessDataStr = "{\"medicineInfo\":\"奈玛特韦片/利托那韦片组合包装0.15g*20片+0.1g*10片X1、\",\"phoneCountryCode\":\"86\",\"merchantId\":\"8888\",\"businessB2cKey\":\"2145574140001190\",\"drugSkuInfos\":[{\"price\":2080.00,\"num\":1,\"drugImgUrl\":\"jfs/t1/110827/7/19171/27499/63984ab9E70a82b2f/b397adf6a6b84f2e.jpg\",\"skuId\":100050597983}],\"symptomInfo\":\"\",\"popRxDrugParamList\":[{\"skuName\":\"辉瑞 Paxlovid 奈玛特韦片/利托那韦片组合包装 （150mg*4片/100mg*2片）*5板/盒\",\"price\":2080.00,\"drugImgUrl\":\"jfs/t1/110827/7/19171/27499/63984ab9E70a82b2f/b397adf6a6b84f2e.jpg\",\"shopId\":\"8888\",\"shopType\":\"1\",\"drugNum\":1,\"skuId\":\"100050597983\"}],\"diseaseInfo\":\"您好，我想购买辉瑞 奈玛特韦片/利托那韦片组合包装，并已满足当前药品的购药条件。\"}";
        when(messageDataMap.get(MessageDataInitEnum.COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey())).thenReturn(JsonUtil.parseObject(businessDataStr));

        DrugSkuInfo result = (DrugSkuInfo) drugSkuInfoInit.initData(null, null, messageDataMap);
        System.out.println(result);

        assert result != null;
    }


    @Test
    public void testExecutePriority() throws Exception {
        Integer result = drugSkuInfoInit.executePriority();
        assertEquals(MessageDataInitEnum.DRUG_SKU_INFO.getOrder(), result);
    }

    @Test
    public void testGetKey() throws Exception {
        String result = drugSkuInfoInit.getKey();
        assertEquals(MessageDataInitEnum.DRUG_SKU_INFO.getKey(), result);
    }
}
