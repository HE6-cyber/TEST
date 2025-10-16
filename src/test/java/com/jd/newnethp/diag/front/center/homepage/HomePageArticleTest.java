package com.jd.newnethp.diag.front.center.homepage;

import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.script.homepage.FrontFassHomePageArticleScript;
import com.jd.newnethp.diag.front.center.script.homepage.FrontFassHomePageDiseaseTagScript;
import com.jd.newnethp.diag.front.center.script.homepage.FrontFassHomePageScript;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.CmpArticleJsfServiceRPC;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.CmpLabelServiceRPC;
import groovy.lang.Binding;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


/**
 * @author lijingyi30
 * @date 2023-09-26 11:22
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class HomePageArticleTest {
    @InjectMocks
    private FrontFassHomePageArticleScript fass;
    @Mock
    private CmpArticleJsfServiceRPC cmpArticleJsfServiceRPC;
    public void run(){
        PowerMockito.when(cmpArticleJsfServiceRPC.queryArticles(Mockito.any())).thenReturn(null);
        Binding binding = new Binding();
        fass.run(binding);
    }


}
