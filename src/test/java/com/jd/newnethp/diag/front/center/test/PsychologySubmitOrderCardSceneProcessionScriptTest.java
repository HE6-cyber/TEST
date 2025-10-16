package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardExtendedParamConstant;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.script.submitordercard.PsychologySubmitOrderCardSceneProcessionScript;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.CardProcessorParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.CardProcessorResult;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorConstant;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorContext;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;


@RunWith(MockitoJUnitRunner.class)
public class PsychologySubmitOrderCardSceneProcessionScriptTest {
    @InjectMocks
    private PsychologySubmitOrderCardSceneProcessionScript psychologySubmitOrderCardSceneProcessionScript;

    @Mock
    private IntentIdentificationExportRpc intentIdentificationExportRpc;
    @Mock
    private GrayscaleService grayscaleService;

    /**
     * 试金石新流程+线下看过医生场景测试
     */
    @Test
    public void testRun1(){
        CardProcessorResult processorResult = new CardProcessorResult();
        processorResult.setCardScene("118_psychology");
        SubmitOrderCardParam cardParam = new SubmitOrderCardParam();
        cardParam.setDiseaseDesc("心情沮丧，容易发怒");
        processorResult.setSubmitOrderCardParam(cardParam);
        SubmitOrderCardParam submitOrderCardParam = new SubmitOrderCardParam();
        submitOrderCardParam.setUserPin("zhangsan");
        Map map = new HashMap();
        map.put(SubmitOrderCardExtendedParamConstant.OFFLINE_HAVE_SEEN_DOCTOR, true);
        submitOrderCardParam.setExtendedParam(map);
        CardProcessorParam cardProcessorParam = CardProcessorParam.builder().submitOrderCardParam(submitOrderCardParam).build();
        SubmitOrderCardParamProcessorContext context = SubmitOrderCardParamProcessorContext.builder().cardProcessorResult(processorResult).cardProcessorParam(cardProcessorParam).build();

        Binding binding = new Binding();
        binding.setVariable(SubmitOrderCardParamProcessorConstant.CONTEXT_PARAM_KEY, context);
        Mockito.when(grayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getGrayResult());
        psychologySubmitOrderCardSceneProcessionScript.run(binding);
        Assert.assertEquals("118_psychology_haveSeenDoctor", context.getCardProcessorResult().getCardScene());
    }

    /**
     * 试金石新流程+线下没有看过医生场景测试
     */
    @Test
    public void testRun2(){
        CardProcessorResult processorResult = new CardProcessorResult();
        processorResult.setCardScene("118_psychology");
        SubmitOrderCardParam cardParam = new SubmitOrderCardParam();
        cardParam.setDiseaseDesc("心情沮丧，容易发怒");
        processorResult.setSubmitOrderCardParam(cardParam);
        SubmitOrderCardParam submitOrderCardParam = new SubmitOrderCardParam();
        submitOrderCardParam.setUserPin("zhangsan");
        Map map = new HashMap();
        map.put(SubmitOrderCardExtendedParamConstant.OFFLINE_HAVE_SEEN_DOCTOR, false);
        submitOrderCardParam.setExtendedParam(map);
        CardProcessorParam cardProcessorParam = CardProcessorParam.builder().submitOrderCardParam(submitOrderCardParam).build();
        SubmitOrderCardParamProcessorContext context = SubmitOrderCardParamProcessorContext.builder().cardProcessorResult(processorResult).cardProcessorParam(cardProcessorParam).build();

        Binding binding = new Binding();
        binding.setVariable(SubmitOrderCardParamProcessorConstant.CONTEXT_PARAM_KEY, context);
        Mockito.when(grayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getGrayResult());
        psychologySubmitOrderCardSceneProcessionScript.run(binding);
        Assert.assertEquals("118_psychology_notSeenDoctor", context.getCardProcessorResult().getCardScene());
    }

    private PageTouchstoneResult getGrayResult() {
        PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setGrayscaleResultString("B");
        return pageTouchstoneResult;
    }

    private Map<String,Object> buildIntentIdentificationResult(){
        Map<String,Object> result = new HashMap<>();
        result.put("result",1);
        return result;
    }

    /**
     * 走到旧实验
     */
    @Test
    public void testRun3(){
        CardProcessorResult processorResult = new CardProcessorResult();
        processorResult.setCardScene("118_psychology");
        SubmitOrderCardParam cardParam = new SubmitOrderCardParam();
        cardParam.setDiseaseDesc("心情沮丧，容易发怒");
        processorResult.setSubmitOrderCardParam(cardParam);
        SubmitOrderCardParam submitOrderCardParam = new SubmitOrderCardParam();
        submitOrderCardParam.setUserPin("zhangsan");
        CardProcessorParam cardProcessorParam = CardProcessorParam.builder().submitOrderCardParam(submitOrderCardParam).build();
        SubmitOrderCardParamProcessorContext context = SubmitOrderCardParamProcessorContext.builder().cardProcessorResult(processorResult).cardProcessorParam(cardProcessorParam).build();

        Binding binding = new Binding();
        binding.setVariable(SubmitOrderCardParamProcessorConstant.CONTEXT_PARAM_KEY, context);
        Mockito.when(intentIdentificationExportRpc.intentIdentification(Mockito.any())).thenReturn(null);
        Mockito.when(grayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getGrayAResult());
        psychologySubmitOrderCardSceneProcessionScript.run(binding);
        Assert.assertEquals("118", context.getCardProcessorResult().getCardScene());
    }

    private PageTouchstoneResult getGrayAResult() {
        PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setGrayscaleResultString("A");
        return pageTouchstoneResult;
    }
}