package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import static org.mockito.Mockito.*;

/**
 * 单元测试
 *
 * @author chailin6
 * @date 2023-05-19 15:00
 */
public class ParseGenShortUrlAndEncodeImplTest {
    @Mock
    Logger logger;
    @Mock
    ShortUrlService shortUrlService;
    @InjectMocks
    ParseGenShortUrlAndEncodeImpl parseGenShortUrlAndEncodeImpl;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        String expected = "http://localhost:8080/1234";
        String realUrl = "http://localhost";
        String suffixUrlToBeEncode = "test";
        String url = realUrl + suffixUrlToBeEncode;
        when(shortUrlService.getShortUrl(url)).thenReturn(expected);

        // 正常
        String result = parseGenShortUrlAndEncodeImpl.execute(
                realUrl + "," + suffixUrlToBeEncode,
                null);
        Assert.assertEquals(expected + " ", result);

        // 少传参数
        result = parseGenShortUrlAndEncodeImpl.execute(
                realUrl + suffixUrlToBeEncode,
                null);
        Assert.assertEquals("", result);

        // 短链抛异常
        when(shortUrlService.getShortUrl(url)).thenThrow(new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "com.jd.shorturl.api.jsf.ShortUrlService.generateURLFastest error"));
        result = parseGenShortUrlAndEncodeImpl.execute(
                realUrl + "," + suffixUrlToBeEncode,
                null);
        Assert.assertEquals(" ", result);
    }
}
