package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PlusExChangeSpecialInquiryCouponTest {


    @Test
    public void testRun() throws Exception {

        String plusExChangeConverted = "    {\n" +
                "        \"title\": \"您有PLUS问诊权益可抵10元\",\n" +
                "        \"subTitle\": \"\",\n" +
                "        \"buttonCopy\": {\n" +
                "            \"button1\": \"暂不兑换\",\n" +
                "            \"button2\": \"确认兑换\"\n" +
                "        },\n" +
                "        \"bottomCopy\": \"升级需扣减1次PLUS问诊权益，兑换后不可退还\",\n" +
                "        \"photoUrl\": \"https://img14.360buyimg.com/imagetools/jfs/t1/52270/9/21418/116208/646db85fF2b6a191e/7aecce35f58a24c0.png\"\n" +
                "    }";

        Map<String, Object> map = JsonUtil.parseObject(plusExChangeConverted, new TypeReference<Map<String, Object>>() {
        });

        Assert.assertEquals("replaceMeWithExpectedResult", map);
    }


}

