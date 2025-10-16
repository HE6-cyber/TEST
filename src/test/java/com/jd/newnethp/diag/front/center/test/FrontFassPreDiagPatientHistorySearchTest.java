package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.script.FrontFassPreDiagPatientHistorySearch;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

/**
 * 查询用户补充信息测试接口
 *
 * @author liushang16
 * @description
 * @date 2023/5/30 10:00
 */
@RunWith(MockitoJUnitRunner.class)
public class FrontFassPreDiagPatientHistorySearchTest {

    /**
     * mock依赖服务:患者健康史服务
     */
    @Mock
    private JsfActuatorProxy jsfResourcePatientHistory;

    /**
     * mock依赖服务:患者监控数据服务
     */
    @Mock
    private JsfActuatorProxy jsfResourcePatientMonitor;

    /**
     * mock依赖服务:患者字典资源
     */
    @Mock
    private JsfActuatorProxy jsfResourceDictionary;

    /**
     * 查询用户补充信息服务
     */
    @InjectMocks
    private FrontFassPreDiagPatientHistorySearch frontFassPreDiagPatientHistorySearch;


    /**
     * 测试入口
     */
    @Test
    public void search() {

        //mock数据：健康史
        when(jsfResourcePatientHistory.generalizationInvoke(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);

        //mock数据：用户监控数据
        when(jsfResourcePatientHistory.generalizationInvoke(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);

        //mock数据：用户字典服务
        when(jsfResourceDictionary.generalizationInvoke(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);

        //请求入参
        Map<String, Object> param = new HashMap<>();
        param.put("pin", "jd_534879ab4a34f");
        param.put("patientId", 1174344895610L);

        final Binding binding = new Binding(param);
        Object run = frontFassPreDiagPatientHistorySearch.run(binding);
        System.out.println("查询用户补充信息成功");
    }
}
