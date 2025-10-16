//package com.jd.newnethp.diag.front.center.service.vega.faas;
//
//import com.alibaba.fastjson.JSONObject;
//import com.google.common.collect.Maps;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
//import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
//import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
//import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
//import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.ReviewDiagExportServiceRpc;
//import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
//import groovy.lang.Binding;
//import junit.framework.TestCase;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.internal.util.MockUtil;
//import org.powermock.api.mockito.PowerMockito;
//import org.powermock.core.classloader.annotations.PrepareForTest;
//import org.powermock.modules.junit4.PowerMockRunner;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Objects;
//import java.util.concurrent.ConcurrentMap;
//
//@RunWith(PowerMockRunner.class)
//@PrepareForTest({MockUtil.class})
//public class PageSupportReviewSubLayerInitScriptTest extends TestCase {
//
//    @Mock
//    ReviewDiagExportServiceRpc reviewDiagExportServiceRpc;
//
//    @InjectMocks
//    PageSupportReviewSubLayerInitScript script;
//
//    @Mock
//    private GrayscaleService grayscaleService;
//
//    private Binding binding;
//    private String rxDataOfJunit1 = null;
//    private String rxDataOfJunit2 = "{}";
//    // 非空，diagType=10005 pushFlag=null
//    private String rxDataOfJunit3 = null;
//    // 非空，diagType=10005 pushFlag=false
//    private String rxDataOfJunit4 = null;
//    // 非空，diagType=10007，非移动端，pushFlag=false
//    private String rxDataOfJunit5 = null;
//    // 非空，diagType=10007，移动端，pushFlag=false
//    private String rxDataOfJunit6 = null;
//    // 非空，diagType=10007，非移动端，pushFlag=true
//    private String rxDataOfJunit7 = null;
//    // 非空，diagType=10007，移动端，pushFlag=true
//    private String rxDataOfJunit8 = null;
//    private String rxDataOfJunit9 = "123";
//    private String rxDataOfJunit10 = null;
//    private static PageTouchstoneResult touchstoneResultFalse = new PageTouchstoneResult();
//    private static PageTouchstoneResult touchstoneResultTrue = new PageTouchstoneResult();
//
//
//    @Before
//    public void init() {
//        touchstoneResultFalse.setGrayscaleResultBool(false);
//        touchstoneResultTrue.setGrayscaleResultBool(true);
////        binding = new Binding();
////        DiagInfoDTO dto = new DiagInfoDTO();
////        dto.setPlatformDiagId(123456L);
////        dto.setSid("sid123456");
////
////        PageSupportContext pageSupportContext = new PageSupportContext();
////        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
////        binding.setVariable("param", pageSupportContext);
//
//        Map rxMap = new HashMap<>();
//        rxMap.put("diagType", 10005);
//        rxDataOfJunit3 = JsonUtil.toJSONString(rxMap);
//
//        rxMap.put("pushFlag", false);
//        rxDataOfJunit4 = JsonUtil.toJSONString(rxMap);
//
//        rxMap.put("diagType", 10007);
////        pageSupportContext.put("channel", 1);
//        rxDataOfJunit5 = JsonUtil.toJSONString(rxMap);
//
//        rxMap.put("diagType", 10007);
////        pageSupportContext.put("channel", 2);
//        rxDataOfJunit6 = JsonUtil.toJSONString(rxMap);
//
//        rxMap.put("pushFlag", true);
////        pageSupportContext.put("channel", 1);
//        rxDataOfJunit7 = JsonUtil.toJSONString(rxMap);
//
////        pageSupportContext.put("channel", 2);
//        rxDataOfJunit8 = JsonUtil.toJSONString(rxMap);
//        rxMap.remove("diagType");
//        rxDataOfJunit10 = JsonUtil.toJSONString(rxMap);
//    }
//
//    public void testTestRunJunit0() {
//        binding = new Binding();
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit1);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit1() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit1);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit2() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit2);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit3() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit3);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultFalse);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // 灰度结果为不会度，结果为null
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit4() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit4);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultTrue);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // pushflag为fales，结果为null
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit5() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit5);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultFalse);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // pushflag为fales，结果为null
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit6() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit6);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultTrue);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // pushflag为fales，结果为null
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit7() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(null);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultFalse);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // pushFlag为true，且不灰度，结果非空
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit8() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit8);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultTrue);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // pushFlag为true，且灰度，结果非空
//        Assert.assertNotNull(o);
//    }
//    public void testTestRunJunit8_1() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit8);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultFalse);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // pushFlag为true，且灰度，结果非空
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit9() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit9);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultTrue);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // pushFlag为true，且灰度，结果非空
//        Assert.assertNull(o);
//    }
//
//    public void testTestRunJunit10() {
//        binding = new Binding();
//        DiagInfoDTO dto = new DiagInfoDTO();
//        dto.setPlatformDiagId(123456L);
//        dto.setSid("sid123456");
//        dto.setUserPin("testerPin");
//
//        PageSupportContext pageSupportContext0 = new PageSupportContext();
//        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
//        pageSupportContext0.setContextParam(contextMap);
//        pageSupportContext0.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, dto);
//        binding.setVariable("param", JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext0)));
//        PowerMockito.when(reviewDiagExportServiceRpc.queryReviewDiaglayer(123456L, "sid123456")).thenReturn(rxDataOfJunit10);
//        PowerMockito.when(grayscaleService.pageTouchstone("testerPin", "ImReviewSubLayerDialog", null, false)).thenReturn(touchstoneResultTrue);
//        script.run(binding);
//
//        JSONObject pageSupportContextJsonObject = (JSONObject) binding.getVariable("param");
//        PageSupportContext pageSupportContext = pageSupportContextJsonObject.toJavaObject(PageSupportContext.class);
//        Object o = pageSupportContext.find(PageSupportConstant.RX_REVIEW_LAYER_DATA, Object.class);
//        // pushFlag为true，且灰度，结果非空
//        Assert.assertNull(o);
//    }
//
//
//}