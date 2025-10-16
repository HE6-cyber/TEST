package com.jd.newnethp.diag.front.center.test;

import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.limiting.DefaultTokenLimitingManagerImpl;
import com.jd.newnethp.diag.front.center.service.patient.limiting.TokenLimitingManager;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;

import java.util.concurrent.TimeUnit;

/**
 * @author yangqijie
 * @date 2022/1/18 6:14 下午
 **/
public class TokenLimitingManagerTest {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(TokenLimitingManagerTest.class);


    @Test
    public void test() throws Exception {
        Property property = new Property("配置","token_limiting_config",this.getConfig());
        ConfiguratorManager configuratorManager = Mockito.mock(ConfiguratorManager.class);
        Mockito.when(configuratorManager.getProperty(Mockito.anyString(), Mockito.eq("token_limiting_config"))).thenReturn(property);

        DefaultTokenLimitingManagerImpl tokenLimitingManager = new DefaultTokenLimitingManagerImpl();
        tokenLimitingManager.setConfiguratorManager(configuratorManager);
        tokenLimitingManager.afterPropertiesSet();


        TokenLimitingManager.TokenResult tokenResult1 = tokenLimitingManager.applyToken("pin");
        Assert.assertTrue(tokenResult1 != null);
        TokenLimitingManager.TokenResult tokenResult2 = tokenLimitingManager.applyToken("pin");
        Assert.assertTrue(tokenResult2 == null);
    }

    public String getConfig(){
        DefaultTokenLimitingManagerImpl.Config config = new DefaultTokenLimitingManagerImpl.Config();
        config.setCacheMaxSize(10);
        config.setOpen(true);
        config.setPermitsPerSecond(20);
        config.setTokenTtlSeconds(100);
        return JsonUtil.toJSONString(config);
    }

    @Test
    public void test2() throws Exception {
        Property property = new Property("配置","token_limiting_config",this.getConfig());
        ConfiguratorManager configuratorManager = Mockito.mock(ConfiguratorManager.class);
        Mockito.when(configuratorManager.getProperty(Mockito.anyString(), Mockito.eq("token_limiting_config"))).thenReturn(property);

        DefaultTokenLimitingManagerImpl tokenLimitingManager = new DefaultTokenLimitingManagerImpl();
        tokenLimitingManager.setConfiguratorManager(configuratorManager);
        tokenLimitingManager.afterPropertiesSet();

        for(int i = 0;i<15;i++){
            TokenLimitingManager.TokenResult tokenResult1 = tokenLimitingManager.applyToken("pin");
            System.out.println(i+"-----"+tokenResult1);
            TimeUnit.MILLISECONDS.sleep(100);
        }

        for(int i=0;i<15;i++){
            tokenLimitingManager.releaseToken();
        }

        for(int i = 0;i<15;i++){
            TokenLimitingManager.TokenResult tokenResult1 = tokenLimitingManager.applyToken("pin");
            System.out.println(i+"-----"+tokenResult1);
        }
    }

}
