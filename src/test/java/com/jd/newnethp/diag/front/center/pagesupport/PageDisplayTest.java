package com.jd.newnethp.diag.front.center.pagesupport;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.PageDisplayAdviceConfigInit;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.PageDisplaySkuInfoInit;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PageDisplayTest {

    @InjectMocks
    private PageDisplayAdviceConfigInit pageDisplayAdviceConfigInit;

    @InjectMocks
    private PageDisplaySkuInfoInit pageDisplaySkuInfoInit;


    @Mock
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Mock
    private ProductInfoRpc productInfoRpc;

    @Test
    public void pageDisplayAdviceConfigInit(){
        PageDisplayContext pageDisplayContext = new PageDisplayContext();
        pageDisplayContext.setContextParam(Maps.newConcurrentMap());
        Map<String,Object> param = Maps.newHashMap();
        param.put("drugskuId",100012044529L);
        pageDisplayContext.setParamMap(param);
        PowerMockito.when(productInfoRpc.getSkuInfoVO(Mockito.anyString())).thenReturn(this.getSkuInfoVO());
        PowerMockito.when(productInfoRpc.getGoodsType(Mockito.anyLong())).thenReturn(10);
        pageDisplaySkuInfoInit.initData(pageDisplayContext);
        PowerMockito.when(adviceConfigQueryExportRpc.queryAdviceByMaterial(Mockito.anyList())).thenReturn(this.getAdviceAssociateDTOList());
        pageDisplayAdviceConfigInit.initData(pageDisplayContext);
        Assert.assertNotNull(pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SKU_INFO,SkuInfoVO.class));
        Assert.assertNotNull(pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG,AdviceAssociateDTO.class));
    }

    @Test
    public void pageDisplaySkuInfoInit(){
        PageDisplayContext pageDisplayContext = new PageDisplayContext();
        pageDisplayContext.setContextParam(Maps.newConcurrentMap());
        Map<String,Object> param = Maps.newHashMap();
        param.put("drugskuId",100012044529L);
        pageDisplayContext.setParamMap(param);
        PowerMockito.when(productInfoRpc.getSkuInfoVO(Mockito.anyString())).thenReturn(this.getSkuInfoVO());
        PowerMockito.when(productInfoRpc.getGoodsType(Mockito.anyLong())).thenReturn(10);
        pageDisplaySkuInfoInit.initData(pageDisplayContext);
        Assert.assertNotNull(pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SKU_INFO,SkuInfoVO.class));
    }

    @Test
    public void pageDisplayDirectionalSceneDistributionInit(){

    }

    private List<AdviceAssociateDTO> getAdviceAssociateDTOList(){
        String adviceAssociateDTOList = "[\n" +
                "    {\n" +
                "        \"cardList\":[\n" +
                "            {\n" +
                "                \"cardType\":1,\n" +
                "                \"configId\":945032468296583,\n" +
                "                \"sort\":2,\n" +
                "                \"subTitle\":\"医生卡片1\",\n" +
                "                \"subTitle2\":\"医生卡片2\",\n" +
                "                \"tenantId\":\"JD8888\",\n" +
                "                \"title\":\"医生卡片\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"cardType\":2,\n" +
                "                \"configId\":945032468296583,\n" +
                "                \"sort\":1,\n" +
                "                \"subTitle\":\"非医卡片1\",\n" +
                "                \"subTitle2\":\"非医卡片2\",\n" +
                "                \"tenantId\":\"JD8888\",\n" +
                "                \"title\":\"非医卡片\"\n" +
                "            }\n" +
                "        ],\n" +
                "        \"configId\":945032468296583,\n" +
                "        \"configLocation\":3,\n" +
                "        \"configName\":\"100012044529二合一\",\n" +
                "        \"configType\":1,\n" +
                "        \"endTime\":1661875200000,\n" +
                "        \"material\":\"100012044529\",\n" +
                "        \"payType\":1,\n" +
                "        \"serviceSku\":9708677,\n" +
                "        \"startTime\":1656938340000,\n" +
                "        \"useStatus\":1\n" +
                "    }\n" +
                "]";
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
