package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.AreaExportClientRpc;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.AreaDTO;
import groovy.lang.Binding;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class QueryAreaNameScriptTest {

    @InjectMocks
    QueryAreaNameScript script;

    @Mock
    AreaExportClientRpc areaExportClientRpc;

    @Rule
    public final ExpectedException exception = ExpectedException.none();

    // 所有省
    private static  List<AreaDTO> allProvinceList = JsonUtil.parseArray("[{\"id\":1,\"name\":\"北京\"},{\"id\":4,\"name\":\"重庆\"},{\"id\":16,\"name\":\"福建\"},{\"id\":24,\"name\":\"贵州\"},{\"id\":19,\"name\":\"广东\"},{\"id\":20,\"name\":\"广西\"},{\"id\":28,\"name\":\"甘肃\"},{\"id\":52993,\"name\":\"港澳\"},{\"id\":5,\"name\":\"河北\"},{\"id\":7,\"name\":\"河南\"},{\"id\":17,\"name\":\"湖北\"},{\"id\":18,\"name\":\"湖南\"},{\"id\":23,\"name\":\"海南\"},{\"id\":10,\"name\":\"黑龙江\"},{\"id\":12,\"name\":\"江苏\"},{\"id\":21,\"name\":\"江西\"},{\"id\":9,\"name\":\"吉林\"},{\"id\":8,\"name\":\"辽宁\"},{\"id\":11,\"name\":\"内蒙古\"},{\"id\":30,\"name\":\"宁夏\"},{\"id\":29,\"name\":\"青海\"},{\"id\":13,\"name\":\"山东\"},{\"id\":6,\"name\":\"山西\"},{\"id\":2,\"name\":\"上海\"},{\"id\":27,\"name\":\"陕西\"},{\"id\":22,\"name\":\"四川\"},{\"id\":3,\"name\":\"天津\"},{\"id\":32,\"name\":\"台湾\"},{\"id\":26,\"name\":\"西藏\"},{\"id\":31,\"name\":\"新疆\"},{\"id\":25,\"name\":\"云南\"},{\"id\":15,\"name\":\"浙江\"},{\"id\":14,\"name\":\"安徽\"}]", AreaDTO.class);
    // 辽宁下的所有市
    private static  List<AreaDTO> liaoNingCityList = JsonUtil.parseArray("[{\"id\":589,\"name\":\"本溪市\"},{\"id\":632,\"name\":\"朝阳市\"},{\"id\":573,\"name\":\"大连市\"},{\"id\":593,\"name\":\"丹东市\"},{\"id\":617,\"name\":\"阜新市\"},{\"id\":584,\"name\":\"抚顺市\"},{\"id\":604,\"name\":\"葫芦岛市\"},{\"id\":598,\"name\":\"锦州市\"},{\"id\":621,\"name\":\"辽阳市\"},{\"id\":613,\"name\":\"盘锦市\"},{\"id\":560,\"name\":\"沈阳市\"},{\"id\":6858,\"name\":\"铁岭市\"},{\"id\":609,\"name\":\"营口市\"},{\"id\":579,\"name\":\"鞍山市\"}]", AreaDTO.class);
    // 鞍山市下的所有区县
    private static  List<AreaDTO> anShanShiCountylist = JsonUtil.parseArray("[{\"id\":581,\"name\":\"海城市\"},{\"id\":3266,\"name\":\"立山区\"},{\"id\":37582,\"name\":\"千山区\"},{\"id\":3264,\"name\":\"铁东区\"},{\"id\":37581,\"name\":\"铁西区\"},{\"id\":580,\"name\":\"台安县\"},{\"id\":583,\"name\":\"岫岩满族自治县\"}]", AreaDTO.class);

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 8L);
        binding.setVariable("pin", "test_pin");
        Object obj = script.run(binding);

        System.out.println("1、正常用例：只传省-----------------------------------");

        binding = new Binding();
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 8L);
        binding.setVariable("city", 579L);
        obj = script.run(binding);
        System.out.println("2、正常用例：传省+市-----------------------------------");

        binding = new Binding();
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 8L);
        binding.setVariable("city", 579L);
        binding.setVariable("county", 580L);
        obj = script.run(binding);
        System.out.println("3、正常用例：传省+市+县-----------------------------------");
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_4() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        System.out.println("4、异常用例：什么都不传-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_5() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;

        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("city", 579L);
        exception.expect(BusinessException.class);
        System.out.println("5、异常用例：只传市-----------------------------------");
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_6() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;

        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("county", 580L);
        System.out.println("6、异常用例：只传县-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_7() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;

        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("city", 579L);
        binding.setVariable("county", 580L);
        System.out.println("7、异常用例：传市+县-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_8() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 8L);
        binding.setVariable("county", 580L);
        System.out.println("8、异常用例：传省+县-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_9() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;

        binding = new Binding();
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 10000L);
        System.out.println("9、异常用例：传省，但是省不是有效id-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_10() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;

        binding = new Binding();
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 10000L);
        binding.setVariable("city", 579L);
        System.out.println("10、异常用例：传省+市，但是省不是有效id-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_11() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;

        binding = new Binding();
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 8L);
        binding.setVariable("city", 579000L);
        System.out.println("11、异常用例：传省+市，但是市不是有效id-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_12() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;

        binding = new Binding();
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 8L);
        binding.setVariable("city", 579099L);
        binding.setVariable("county", 580L);
        System.out.println("12、异常用例：传省+市+县，但是市不是有效id-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton_exception_13() {
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(4744L)).thenReturn(allProvinceList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(8L)).thenReturn(liaoNingCityList);
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579L)).thenReturn(anShanShiCountylist);

        PowerMockito.when(areaExportClientRpc.searchAreaByParam(10000L)).thenReturn(new ArrayList<>());
        PowerMockito.when(areaExportClientRpc.searchAreaByParam(579000L)).thenReturn(anShanShiCountylist);
//        PowerMockito.when(areaExportClientRpc.searchAreaByParam(580000L)).thenReturn(anShanShiCountylist);
        Binding binding = new Binding();

        binding = new Binding();
        Object obj = null;
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        binding.setVariable("province", 8L);
        binding.setVariable("city", 579L);
        binding.setVariable("county", 580000L);
        System.out.println("13、异常用例：传省+市+县，但是县不是有效id-----------------------------------");
        exception.expect(BusinessException.class);
        obj = script.run(binding);
    }
}