package com.jd.newnethp.diag.front.center.service.patient.advice.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.impl.ApplyPrescribeNewServiceImpl;
import com.jd.newnethp.diag.front.center.service.prediagguide.check.PreDiagCurrencyCheck;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;
import java.util.Map;


@RunWith(PowerMockRunner.class)
@PrepareForTest({ApplyPrescribeNewServiceImpl.class})
@PowerMockIgnore("javax.management.*")
public class AdviceConfigServiceImplTest{


    @InjectMocks
    private AdviceConfigServiceImpl adviceConfigService;

    @Mock
    private ProductInfoRpc productInfoRpc;


    @Mock
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Mock
    private DuccUtil duccUtil;

    @Test
    public void queryDdKeFuTransferPlugin(){
        String drugSkuId = "100012044529";
        PowerMockito.when(productInfoRpc.getSkuInfoVO(Mockito.anyString())).thenReturn(this.getSkuInfoVO());
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.anyString(),Mockito.anyString())).thenReturn("{}");
        PowerMockito.when(productInfoRpc.getGoodsType(Mockito.anyLong())).thenReturn(10);
        PowerMockito.when(adviceConfigQueryExportRpc.queryAdviceByMaterial(Mockito.anyList())).thenReturn(this.getAdviceAssociateDTOList());
        List<Map<String, Object>> maps = adviceConfigService.queryDdKeFuTransferPlugin(drugSkuId, null);
        Assert.assertNotNull(maps);

    }

    private List<AdviceAssociateDTO> getAdviceAssociateDTOList(){
        String adviceAssociateDTOList = "[{\"cardList\":[{\"cardType\":3,\"configId\":1031400592812169,\"sort\":3,\"subTitle\":\"药品药效、用法用量，转执业药师\",\"tenantId\":\"JD8888\",\"title\":\"转接免费药师咨询\"},{\"cardType\":4,\"configId\":1031400592812169,\"copyWriting\":\"免费咨询药师\",\"imgUrl\":\"jfs/t1/189464/30/29774/4030/6369ccf7E85f117c6/545e62e84dd5ea5d.png\",\"sort\":4,\"subTitle\":\"药品药效、用法用量，问执业药师\",\"tenantId\":\"JD8888\",\"title\":\"免费咨询药师\"}],\"channel\":4,\"configId\":1031400592812169,\"configLocation\":2,\"configName\":\"商详客服-医药OTC-221103\",\"configType\":3,\"dataConfig\":0,\"endTime\":1767110400000,\"extJson\":\"{\\\"guessAskDataSource\\\":2,\\\"imGuideFastDiagTag\\\":\\\"0\\\",\\\"preGuideFastDiagTag\\\":\\\"0\\\",\\\"preGuideFastDiagText\\\":\\\"\\\",\\\"preGuideTitleBarColor\\\":\\\"#00B2C4\\\"}\",\"guessAskDataSource\":2,\"imGuideFastDiagTag\":\"0\",\"introduceCardUrl\":\"jfs/t1/166038/30/33239/36538/637d6fffEd717a25e/60d279b54b60aa66.png\",\"material\":\"21919\",\"materialList\":[{\"configId\":1031400592812169,\"configType\":3,\"material\":\"21919\",\"operationType\":10}],\"operationType\":10,\"payType\":0,\"preGuideFastDiagTag\":\"0\",\"preGuideFastDiagText\":\"\",\"preGuideTitleBarColor\":\"#00B2C4\",\"serviceSku\":9988252,\"startTime\":1667404800000,\"useStatus\":1}]";
        return JsonUtil.parseObject(adviceAssociateDTOList,new TypeReference<List<AdviceAssociateDTO>>(){});

    }

    private SkuInfoVO getSkuInfoVO(){
        String skuInfo = "{\n" +
                "        \"canUseDQ\":1,\n" +
                "        \"canUseJQ\":1,\n" +
                "        \"cid\":13604,\n" +
                "        \"cid1\":12218,\n" +
                "        \"cid2\":13598,\n" +
                "        \"itemId\":\"-1\",\n" +
                "        \"shopId\":\"1000325645\",\n" +
                "        \"skuId\":\"100012044529\",\n" +
                "        \"venderId\":1000325645\n" +
                "    }";
        return JsonUtil.parseObject(skuInfo,SkuInfoVO.class);

    }
}