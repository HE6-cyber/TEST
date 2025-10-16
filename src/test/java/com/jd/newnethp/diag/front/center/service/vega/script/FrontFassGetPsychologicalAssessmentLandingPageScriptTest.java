package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class FrontFassGetPsychologicalAssessmentLandingPageScriptTest {

    private String config = "{\"id\":\"FhC3PI9n\",\"navigationBarImg\":\"https://m12.360buyimg.com/dripworks/jfs/t1/95923/26/47381/102123/65250a3aF512fdb6c/cd202cfe15381c02.png\",\"topImg\":\"https://m12.360buyimg.com/dripworks/jfs/t1/193013/10/39465/102123/65250a3cFfe1ffe13/4fcdb8fbe834624e.png\",\"servieDetail\":{\"serviceIntroduction\":{\"m1\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/105744/3/40537/86843/65250a40F86b74938/4b1909c876716b39.png\",\"title\":\"喝热水\"},\"m2\":{\"step1\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/177064/35/40361/86843/65250a5aF85988db6/8e91c1e44cfc9b62.png\",\"title\":\"屙屎\",\"subtitle\":\"深入推进\"},\"step2\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/6801/15/28928/86798/65250a56F9424f4c9/026ccba6eb60a349.png\",\"title\":\"二号位\",\"subtitle\":\"手提盒\"},\"step3\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/106462/26/39800/92485/65250a4fF065fcc65/2238c4cf64264f59.png\",\"title\":\"唐人街\",\"subtitle\":\"实体店计划\",\"copywriteList\":{\"0\":{\"copywrite\":\"认识他叫我\"},\"1\":{\"copywrite\":\"说人家\"}}},\"title\":\"额外\",\"subtitle\":\"身体好\"},\"title\":\"投入和\",\"sort\":10},\"evaluation\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/185293/16/39699/109929/65250a5eFf2222988/a955492a3fe1ec54.png\",\"title\":\"收入减少\",\"sort\":20},\"serviceDescription\":{\"title\":\"日间\",\"flowCopywriteList\":{\"0\":{\"copywrite\":\"导入数据\"},\"1\":{\"copywrite\":\"生态环境\"}},\"ruleCopywriteList\":{\"0\":{\"copywrite\":\"时代天街\"},\"1\":{\"copywrite\":\"设计\"}},\"sort\":30}},\"title\":\"哥我换个\",\"subtitle\":\"个人号\",\"beneficialInfo\":{\"title\":\"呵呵\",\"benefitList\":{\"0\":{\"benefitCopywrite\":\"浩特就让我\",\"benefit\":\"入团时间\"},\"1\":{\"benefitCopywrite\":\"的添加\",\"benefit\":\"身体好\"}}}}";

    @InjectMocks
    private FrontFassGetPsychologicalAssessmentLandingPageScript script;

    @Mock
    private DuccUtil duccUtil;

    @Test
    public void testTestRun() {
//        script.setDuccUtil(duccUtil);
        Mockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(config);

        Binding binding = new Binding();
        binding.setVariable("tenantId", "JD8888");
        Object obj = script.run(binding);


        System.out.println(JsonUtil.toJSONString(obj));


    }
}