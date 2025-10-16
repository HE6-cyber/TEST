//package com.jd.newnethp.diag.front.center;
//
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.newnethp.diag.front.center.script.Get483DiagScript;
//import groovy.lang.Binding;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@RunWith(MockitoJUnitRunner.class)
//public class Get483DiagScriptTest {
//
//    @InjectMocks
//    private Get483DiagScript get483DiagScript;
//
//    @Test
//    public void nhfEnterDiagOpenInputBox() {
//        Map<String, Object> param = new HashMap<>();
//        param.put("pin", "136382977-275369");
//        new Binding(param);
//        final Object result = get483DiagScript.run(new Binding(param));
//        System.out.println(JsonUtil.toJSONString(result));
//    }
//
//}
