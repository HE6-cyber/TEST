package com.jd.newnethp.diag.front.center.service.utils;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.ContentReplacementEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.impl.PatientSurveyPlanServiceImpl;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Map;


@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ContentReplacementUtilTest{

    @InjectMocks
    private ContentReplacementUtil contentReplacementUtil;

    @Test
    public void getContent(){
        Map<String,Object> contextMap = Maps.newHashMap();
        contextMap.put("diagId",1234566666555L);

        String content = contentReplacementUtil.getContentByConfig(contextMap, ContentReplacementEnum.CONTENT_REPLACEMENT_2.getId(),"{\n" +
                "  \"1\": {\n" +
                "    \"content\": \"\"\n" +
                "  },\n" +
                "  \"2\": {\n" +
                "    \"content\": \"'https://m.healthjd.com/s/followup/taskDetail?diagId='+str(diagId)\"\n" +
                "  }\n" +
                "}");
        Assert.assertEquals("https://m.healthjd.com/s/followup/taskDetail?diagId=1234566666555", content);

        content = contentReplacementUtil.getContent(contextMap, "0");
        Assert.assertNull(content);

    }
}