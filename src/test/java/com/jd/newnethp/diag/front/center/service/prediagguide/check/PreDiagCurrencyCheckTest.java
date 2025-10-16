package com.jd.newnethp.diag.front.center.service.prediagguide.check;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;


@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PreDiagCurrencyCheckTest{
    @InjectMocks
    private PreDiagCurrencyCheck preDiagCurrencyCheck;

    @Test
    public void getPreDiagExecuteCheck(){

        Map<String,Object> paramParam = Maps.newHashMap();
        AdviceAssociateDTO adviceAssociateDTO = new AdviceAssociateDTO();
        adviceAssociateDTO.setPayType(1);
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        JSONObject config = getConfig();
        preDiagCurrencyCheck.getPreDiagExecuteCheck(paramParam,contextMap,config);
    }

    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagCurrencyCheck\",\n" +
                "      \"checkList\": [\n" +
                "        {\n" +
                "          \"checkType\": 2,\n" +
                "          \"checkRule\": \"adviceAssociateDTO!=nil\",\n" +
                "          \"errorCode\": \"500001\",\n" +
                "          \"errorMsg\": \"运营配置为空请检查\"\n" +
                "        }\n" +
                "      ]\n" +
                "    }");
    }

}