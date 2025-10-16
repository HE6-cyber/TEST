package com.jd.newnethp.diag.front.center.pagesupport;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.export.triage.dto.AssignControlDetailQueryResDTO;
import com.jd.newnethp.diag.export.triage.dto.AssignControlQueryDTO;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.PageDisplayAdviceConfigInit;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.PageDisplaySkuInfoInit;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam.ProDiagAdviceConfigInitImpl;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam.ProDiagAssignControolInitImpl;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.AssignControlExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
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

import java.util.List;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ProDIagGuideTest {

    @InjectMocks
    private ProDiagAssignControolInitImpl proDiagAssignControolInit;

    @InjectMocks
    private ProDiagAdviceConfigInitImpl proDiagAdviceConfigInit;


    @Mock
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Mock
    private AssignControlExportRpc assignControlExportRpc;

    @Test
    public void adviceConfigInit(){
        ProDiagGuideContext proDiagGuideContext = new ProDiagGuideContext();
        proDiagGuideContext.setContextParam(Maps.newConcurrentMap());
        Map<String,Object> param = Maps.newHashMap();
        param.put("configId",100012044529L);
        param.put("material","测试111");
        param.put("configType",1);
        proDiagGuideContext.setParamMap(param);
        PowerMockito.when(adviceConfigQueryExportRpc.queryByConfigAndMaterial(Mockito.any(AdviceParamDTO.class))).thenReturn(this.getAdviceAssociateDTO());
        proDiagAdviceConfigInit.initParam(proDiagGuideContext);
        PowerMockito.when(assignControlExportRpc.queryControl(Mockito.any(AssignControlQueryDTO.class))).thenReturn(this.getAssignControlDetailQueryResDTO());
        proDiagAssignControolInit.initParam(proDiagGuideContext);
        System.err.println(JsonUtil.toJSONString(proDiagGuideContext));
        Assert.assertNotNull(proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,AdviceAssociateDTO.class));
        Assert.assertNotNull(proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_PROFESSION_TYPE,Integer.class));
        Assert.assertNotNull(proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_PROFESSION_NAME,String.class));

    }

    private AdviceAssociateDTO getAdviceAssociateDTO(){
        String adviceAssociateDTO = "{\"configId\":949956463182984,\"configLocation\":3,\"configName\":\"邹余测试二\",\"configType\":1,\"endTime\":1657727999000,\"materialList\":[{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问1\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问2\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问3\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问4\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问5\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问6\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问7\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问8\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问9\"},{\"configId\":949956463182984,\"configType\":1,\"material\":\"100018307721\",\"relativeMaterial\":\"邹余导入猜你想问10\"}],\"payType\":0,\"serviceSku\":9631061,\"startTime\":1657598400000,\"useStatus\":1}";
        return JsonUtil.parseObject(adviceAssociateDTO,AdviceAssociateDTO.class);

    }

    private AssignControlDetailQueryResDTO getAssignControlDetailQueryResDTO(){
        String result = "{\"professionTypeList\":[9]}";
        return JsonUtil.parseObject(result,AssignControlDetailQueryResDTO.class);

    }
}
