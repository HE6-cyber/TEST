package com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils;

import com.google.common.collect.Maps;
import com.jd.security.phc.serviceclient.*;
import com.jd.security.phc.servicecommon.DecodedDataPacket;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Map;


public class EncServiceClient {
    /**
     * 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(EncServiceClient.class);

    private static ServiceClient instance;

    /**
     * ef 解密
     * @param ua
     * @return
     */
     public static String decodeUuidEf(String ua){
        try {
            Map<String, String> uaItemEncryptMap = getUaItemMap(ua);
            String ep = uaItemEncryptMap.get("ep");
            ep = URLDecoder.decode(ep, "UTF-8");
            Map<String, String> epItemMap = decrypt(ep);
            return epItemMap.get("ud");
        } catch (Exception e) {
            logger.error("#getUuidFromUa ef 解密异常！ua={}", ua, e);
            return null;
        }
    }



    private static Map<String, String> getUaItemMap(String ua) {
        String[] uaItemArray = ua.split(";");
        Map<String, String> uaItemMap = Maps.newHashMap();
        if (uaItemArray != null) {
            for (String uaItem : uaItemArray) {
                if (StringUtils.isEmpty(uaItem)) {
                    continue;
                }
                String[] split = uaItem.split("/");
                if (split.length >= 2) {
                    uaItemMap.put(split[0], split[1]);
                }
            }
        }
        return uaItemMap;
    }

    private static void initClient() throws PHCInvalidInputException, PHCGenericException, PHCCryptoException {
        instance = ServiceClient.getInstance(null, false);
    }

    public static Map<String, String> decrypt(String originalStr) throws PHCInvalidInputException, PHCGenericException, PHCCryptoException, PHCDecryptionException, PHCNoDataKeyException {
        if (instance == null) {
            initClient();
        }
        DecodedDataPacket decodedDataPacket = instance.decryptDataPacket(originalStr);
        if(decodedDataPacket.getData() == null){
            return Maps.newHashMap();
        }
        return decodedDataPacket.getData();
    }


    public static String decode(String url) {
        try {
            if (url == null || url.equals("")){
                return null;
            }
            return URLDecoder.decode(url, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return null;
    }

}
