package com.jd.newnethp.diag.front.center.service.script.feedbackinfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;

public class ApplauseRateScriptTest {

    private ApplauseRateScript applauseRateScriptUnderTest;

    @Before
    public void setUp() throws Exception {
        applauseRateScriptUnderTest = new ApplauseRateScript();
    }

    @Test
    public void testRun() throws Exception {
        BigDecimal rateNum = BigDecimal.valueOf(0.6);
        Assert.assertEquals("1", rateNum.setScale(0, BigDecimal.ROUND_UP).toString());

        BigDecimal rateNum1 = BigDecimal.valueOf(99.8);
        Assert.assertEquals("99", rateNum1.setScale(0, BigDecimal.ROUND_DOWN).toString());

        BigDecimal rateNum2 = BigDecimal.valueOf(97.6);
        Assert.assertEquals("98", rateNum2.setScale(0, BigDecimal.ROUND_HALF_UP).toString());
    }
}
