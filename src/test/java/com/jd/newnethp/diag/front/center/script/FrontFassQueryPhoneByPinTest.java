//package com.jd.newnethp.diag.front.center.script;
//
//import com.alibaba.fastjson.JSONObject;
//import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
//import com.jd.newnethp.diag.front.center.common.enums.LoadType;
//import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
//import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import com.jd.ump.profiler.CallerInfo;
//import com.jd.user.sdk.export.domain.UserBasicInfoVo;
//import com.sun.org.apache.xml.internal.security.utils.Base64;
//import groovy.lang.Binding;
//import org.apache.commons.lang3.RandomStringUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.internal.util.MockUtil;
//import org.powermock.api.mockito.PowerMockito;
//import org.powermock.core.classloader.annotations.PowerMockIgnore;
//import org.powermock.core.classloader.annotations.PrepareForTest;
//import org.powermock.modules.junit4.PowerMockRunner;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import javax.crypto.Cipher;
//import java.io.ByteArrayOutputStream;
//import java.security.Key;
//import java.security.KeyFactory;
//import java.security.spec.X509EncodedKeySpec;
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @className: QueryPhoneBypin
// * @description: 通过用户pin获取用手机号并加密
// * @author: guoyi11
// * @date: 2023/5/16
// **/
//@RunWith(PowerMockRunner.class)
//@PrepareForTest({MockUtil.class})
//@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
//public class FrontFassQueryPhoneByPinTest extends SingletonScript {
//
//    @Test
//    public void test(){
//        Binding binding = new Binding();
//        binding.setVariable("pin","testPin");
//        run(binding);
//    }
//
//    private Logger logger = LoggerFactory.getLogger(getClass());
//    /**
//     * 手机号加密的公钥，私钥在阿瑞斯的添加就诊人接口
//     */
//    private  static final String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDB99yhFVwpWBDgaYR3Nv5OKPPWL+sj7XZQvqxrZZvPdonxrvzAaROE1Rc6o8LgoMJjnps/nN2U12zA7ksYmO7WeoD9xo5mqHt1AbrYCrLJg4hn2tsXHFWcHB3xC5DEkOd0Gc2FjLBXfC/utEYPJwraEAtEAKrS/7JvycbzNbmcVQIDAQAB";
//
//    @Mock
//    private UserInfoSDKService userInfoSDKService;
//
//    @Override
//    public Object run(Binding binding) {
//        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.script.FrontFassQueryPhoneByPin");
//        logger.info("FrontFassQueryPhoneByPin script binging={}", JSONObject.toJSONString(binding));
//        try {
//            Map<String, Object> result = new HashMap<>();
//            Map param = binding.getVariables();
//            //获取手机号
//            String userPin = (String) binding.getVariable("pin");
//            //null
//            if (StringUtils.isBlank(userPin)) {
//                return null;
//            }
//            PowerMockito.when(userInfoSDKService.getUserBasicInfoByPin(Mockito.any(),Mockito.any())).thenReturn(getUserBasicInfoVo());
//            UserBasicInfoVo userBasicInfo = userInfoSDKService.getUserBasicInfoByPin(userPin, LoadType.COMMON);
//            System.out.println("**********" + JSONObject.toJSONString(userBasicInfo));
//            if (null == userBasicInfo || StringUtils.isBlank(userBasicInfo.getMobile())) {
//                logger.info("FrontFassQueryPhoneByPin userBasicInfo or mobile is null");
//                return null;
//            }
//            //加密
//            String offset = RandomStringUtils.randomAlphanumeric(6);
//            try {
//                String encryptMobile = encryptWithOffsetByPublicKey(userBasicInfo.getMobile(),"",publicKey);
//                result.put("encryptMobile",encryptMobile);
//                result.put("phone",maskMobile(userBasicInfo.getMobile()));
//                System.out.println("**********" + JSONObject.toJSONString(result));
//                return result;
//            } catch (Exception e) {
//                UmpUtil.getInstance().error(callerInfo);
//                logger.info("FrontFassQueryPhoneByPin encrypt mobile error", e);
//            }
//        } finally {
//            UmpUtil.getInstance().end(callerInfo);
//        }
//        return null;
//    }
//
//
//    private UserBasicInfoVo getUserBasicInfoVo() {
//        UserBasicInfoVo vo = new UserBasicInfoVo();
//        vo.setMobile("15826547895");
//        return vo;
//    }
//
//    /**
//     * 加密算法RSA
//     */
//    private static final String KEY_ALGORITHM = "RSA";
//
//    /**
//     * RSA最大加密明文大小
//     */
//    private static final int MAX_ENCRYPT_BLOCK = 117;
//
//
//    /**
//     * @param data      待加密数据
//     * @param offset    偏移量
//     * @param publicKey 公钥
//     * @return
//     * @description: 根据公钥和偏移量对数据进行加密（把偏移量加在原数据之前）
//     */
//    public String encryptWithOffsetByPublicKey(String data, String offset, String publicKey) throws Exception {
//        //如果偏移量不为空则把偏移量加在原数据前
//        if (offset != null && offset.trim().length() != 0) {
//            data = offset + data;
//        }
//
//        ByteArrayOutputStream out = null;
//        String encryption = null;
//        try {
//            byte[] dataByte = data.getBytes();
//            byte[] keyBytes = decode(publicKey);
//            X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(keyBytes);
//            KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
//            Key publicK = keyFactory.generatePublic(x509KeySpec);
//            // 对数据加密
//            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
//            cipher.init(Cipher.ENCRYPT_MODE, publicK);
//            int inputLen = dataByte.length;
//            out = new ByteArrayOutputStream();
//            int offSet = 0;
//            byte[] cache;
//            int i = 0;
//            // 对数据分段加密
//            while (inputLen - offSet > 0) {
//                if (inputLen - offSet > MAX_ENCRYPT_BLOCK) {
//                    cache = cipher.doFinal(dataByte, offSet, MAX_ENCRYPT_BLOCK);
//                } else {
//                    cache = cipher.doFinal(dataByte, offSet, inputLen - offSet);
//                }
//                out.write(cache, 0, cache.length);
//                i++;
//                offSet = i * MAX_ENCRYPT_BLOCK;
//            }
//            byte[] encryptedData = out.toByteArray();
//            encryption = encode(encryptedData);
//        } catch (Exception e) {
//            logger.error("encryptWithOffsetByPublicKey encrypt Exception",e);
//            throw e;
//        } finally {
//            try {
//                if (null != out) {
//                    out.close();
//                }
//            } catch (Exception oe) {
//                logger.error("encryptWithOffsetByPublicKey close Exception",oe);
//                throw oe;
//            }
//        }
//        return encryption;
//    }
//
//
//    /** */
//    /**
//     * <p>
//     * 二进制数据编码为BASE64字符串
//     * </p>
//     */
//    public static String encode(byte[] bytes) throws Exception {
//        return new String(Base64.encode(bytes));
//    }
//
//    public static byte[] decode(String base64) throws Exception {
//        return Base64.decode(base64.getBytes());
//    }
//
//    /**
//     * 手机号掩码
//     */
//    public static String maskMobile(String phone) {
//        int phoneLength = 11;
//        if (phone == null || phone.length() != phoneLength) {
//            return null;
//        }
//        return mask(3, 7, phone);
//    }
//
//    /**
//     * 字符串掩码
//     * @param start
//     * @param end
//     * @param value
//     * @return
//     */
//    public static String mask(int start, int end, String value) {
//        boolean flag = value == null || value.length() == 0 || start < 0 || end < 0 || end < start;
//        if (flag) {
//            return null;
//        }
//        StringBuilder sb = new StringBuilder(value);
//        StringBuilder s = new StringBuilder();
//        int length = end - start;
//        for (int i = 0; i < length; i++) {
//            s.append("*");
//        }
//        return sb.replace(start, end, s.toString()).toString();
//    }
//}
