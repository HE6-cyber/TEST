package com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ab 切量算法
 */
public class ABUtil {

    /**
     * 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(ABUtil.class);

    /**
     * 校验当前用户是否白名单
     * @param pin 用户pin
     * @param uuid 用户的唯一设备号
     * @param abDuccConfig 切量配置参数，通过ducc配置的json串
     *               {"abRatio":"0-20","abSwitch":true,"blackList":"555555,66666666","whiteList":"11111,22222222"}
     *              abRatio （配20-40代表hash算法值在20到40之间的20%用户）
     * @return true AB内
     */
    public static boolean checkUserInAB(String pin, String uuid, ABDuccConfig abDuccConfig) {
        if (abDuccConfig == null || StringUtils.isEmpty(pin)) {
            logger.debug("#checkAbUserForCommon 未登录，AB外 pin={},uuid={}", pin, uuid);
            return false;
        }
        if (!abDuccConfig.isAbSwitch()) {
            logger.debug("#checkAbUserForCommon 开关关闭，AB外 pin={},uuid={}", pin, uuid);
            return false;
        }
        //黑名单
        Set<String> blackList = abDuccConfig.getBlackList();
        if (blackList != null && !blackList.isEmpty() && blackList.contains(pin)) {
            logger.info("#checkAbUserForCommon 黑名单内，AB外 pin={},uuid={}", pin, uuid);
            return false;

        }

        //白名单
        Set<String> whiteList = abDuccConfig.getWhiteList();
        if (whiteList != null && !whiteList.isEmpty() && whiteList.contains(pin)) {
            logger.info("#checkAbUserForCommon 白名单内，AB内 pin={},uuid={}", pin, uuid);
            return true;

        }

        //流量
        boolean inRate = abTest(uuid, abDuccConfig.getAbRatio());
        if (inRate) {
            logger.info("#checkAbUserForCommon 切量内，AB内 pin={},uuid={}", pin, uuid);
        }else{
            logger.info("#checkAbUserForCommon 切量外，AB外 pin={},uuid={}", pin, uuid);
        }
        return inRate;
    }

    /**
     * 按区间格式类型的配置
     * （配20-40代表hash算法值在20到40之间的20%用户）
     * @param uuid
     * @param rate
     * @return
     */
    public static boolean abTest(String uuid,String rate){
        boolean flag=false;
        try {
            //0代表关闭，100代表打开，这两个值不进行hash计算
            if("0".equals(rate)){
                return false;
            }
            if("100".equals(rate)){
                return true;
            }
            if(StringUtils.isNotEmpty(uuid)){
                int returnDate=hash(uuid,100);
                if(StringUtils.isNotEmpty(rate)){
                    String []revenge=rate.split("-");
                    String regEx = "^(?:0|[1-9][0-9]?|100)-(?:0|[1-9][0-9]?|100)$";
                    Pattern pattern = Pattern.compile(regEx);
                    Matcher matcher = pattern.matcher(rate);
                    if(matcher.matches()){
                        if(returnDate>=Integer.parseInt(revenge[0])&&returnDate<=Integer.parseInt(revenge[1])){
                            flag=true;
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("AbUtil abTestForCommon 校验当前是否白名单用户 error, uuid:{}, rate:{}, ratio:{}", uuid, rate, e);
        }
        return flag;
    }

    /**
     * hash
     */
    private static int hash(String data, int sub) {
        return Math.abs(hash(data)) % sub;
    }

    /**
     * hash
     */
    private static int hash(String data) {
        int seed = 31;          // never change
        byte[] dataBytes = new byte[0];
        try {
            dataBytes = data.getBytes("utf-8");
        } catch (Exception e) {
            logger.error("AbUtil hash error, data:{}, ratio:{}", data, e);
        }
        return hash(dataBytes, 0, dataBytes.length, seed);
    }

    /**
     * hash
     */
    private static int hash(byte[] data, int offset, int length, int seed) {
        int m = 0x5bd1e995;      // never change
        int r = 24;
        int h = seed ^ length;
        int len_4 = length >> 2;

        for (int i = 0; i < len_4; i++) {
            int i_4 = (i << 2) + offset;
            int k = data[i_4 + 3];
            k = k << 8;
            k = k | (data[i_4 + 2] & 0xff);
            k = k << 8;
            k = k | (data[i_4 + 1] & 0xff);
            k = k << 8;
            k = k | (data[i_4 + 0] & 0xff);
            k *= m;
            k ^= k >>> r;
            k *= m;
            h *= m;
            h ^= k;
        }
        int len_m = len_4 << 2;
        int left = length - len_m;
        int i_m = len_m + offset;

        if (left != 0) {
            if (left >= 3) {
                h ^= data[i_m + 2] << 16;
            }
            if (left >= 2) {
                h ^= data[i_m + 1] << 8;
            }
            if (left >= 1) {
                h ^= data[i_m];
            }

            h *= m;
        }

        h ^= h >>> 13;
        h *= m;
        h ^= h >>> 15;
        return h;
    }



    /**
     * 从UA中读取 uuid
     * @param ua
     * @return
     */
    public static String getUuidFromUa(String ua) {
        if(StringUtils.isBlank(ua)|| !ua.startsWith("jdapp")){
            return null;
        }
        //ef 加密 ：标识为ef/1 取值ep/密文
        if(ua.contains("ef/1")){
            try {
                return EncServiceClient.decodeUuidEf(ua);
            } catch (Exception e) {
                logger.error("#getUuidFromUa ef 解密异常！ua={}", ua, e);
                return null;
            }
        }
        //eufv 加密：标识为ef/1  取值
        if (ua.contains("eufv/1")) {
            try {
                String[] split = ua.split(";");
                String uuid = split[4];
                String[] ss = uuid.split("-");
                JDUUIDEncHelper.EncryptResult result = new JDUUIDEncHelper.EncryptResult(ss[0],ss[1]);
                return JDUUIDEncHelper.decrypt(result);
            } catch (Exception e) {
                logger.error("#getUuidFromUa eufv 解密异常！ua={}",ua, e);
                return null;
            }
        }
        //明文 未加密：UA按逗号分割，第五位
        try {
            String[] split = ua.split(";");
            if(split.length>4){
                return split[4];
            }else{
                return null;
            }
        } catch (Exception e) {
            logger.error("#getUuidFromUa  读取uuid明文异常！ua={}",ua, e);
            return null;
        }
    }

    /**
       * 从UA中读取app版本号
       * @param ua
       * jdapp;android;10.2.0;11;1603663643335636-0326337333462626;model/ELZ-AN00;addressid/3001836539;aid/a0fc43ec0b373dbb;oaid/051aa281-315e-4fc4-ab13-58faf3777829;osVer/30;appBuild/90895;partner/jingdong;eufv/1;jdSupportDarkMode/0;Mozilla/5.0 (Linux; Android 11; ELZ-AN00 Build/HONORELZ-AN00; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/77.0.3865.120 MQQBrowser/6.2 TBS/045714 Mobile Safari/537.36
       * jdapp;iPhone;10.2.0;14.4.2;24cd03865b89f483b6b75a0dfa1e3bea6e163a9e;M/5.0;network/wifi;ADID/4F9935AB-19A7-47F5-8C9D-142A91BB6577;model/iPhone13,2;addressid/0;appBuild/8000;jdSupportDarkMode/0;Mozilla/5.0 (iPhone; CPU iPhone OS 14_4_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/15E148;supportJDSHWK/1;
       * @return
       */
    private static String getAppVersionFromUa(String ua){
        if(StringUtils.isBlank(ua)|| !ua.startsWith("jdapp")){
          return null;
        }
        String[] split = ua.split(";");
        if(split.length<3){
          return null;
        }
        return split[2];
    }

    /**
       * 是否在版本号内
       * @param agent
       * @param ruleVersion 规定版本 10.2.6
       * @return
       */
    public static boolean checkInVersion(String agent,String ruleVersion){
        try {
            String appVersion = getAppVersionFromUa(agent);
            if (StringUtils.isBlank(appVersion) || StringUtils.isBlank(ruleVersion)) {
                logger.warn("#checkInVersion 版本号为空！agent={},ruleVersion={}", agent, ruleVersion);
                return false;
            }
            logger.debug("#checkInVersion appVersion={},agent={}",appVersion,agent);
            String[] appSplit = appVersion.split("\\.");
            String[] ruleSplit = ruleVersion.split("\\.");
            int smallCount = appSplit.length < ruleSplit.length ? appSplit.length : ruleSplit.length;
            for(int i=0;i<smallCount;i++){
                int app = Integer.parseInt(appSplit[i]);
                int rule = Integer.parseInt(ruleSplit[i]);
                if(app>rule){
                    return true;
                }else if(app<rule){
                    return false;
                }
            }
            //版本位数为2 比如 "10.2" 和 "10.2.6"
            if(appSplit.length<ruleSplit.length){
                return false;
            }else{
                //版本相等
                return true;
            }
        } catch (Exception e) {
            logger.error("#checkInVersion 判断异常！appVersion={},ruleVersion={}",agent,ruleVersion);
            return false;
        }
    }


    public static void main(String[] args) {
        String ef_android = "jdapp;android;10.2.0;;;appBuild/90895;ef/1;ep/%7B%22hdid%22%3A%22JM9F1ywUPwflvMIpYPok0tt5k9kW4ArJEU3lfLhxBqw%3D%22%2C%22ts%22%3A1633922846640%2C%22ridx%22%3A-1%2C%22cipher%22%3A%7B%22sv%22%3A%22CJO%3D%22%2C%22ad%22%3A%22YJLwYzGzZWCmYtC3C2HsYq%3D%3D%22%2C%22od%22%3A%22CNUnYWOyENOjCzO1ZI00ZwC0BWPsCJCjDJrwYWYzDzc3ENS5%22%2C%22ov%22%3A%22CzK%3D%22%2C%22ud%22%3A%22YJLwYzGzZWCmYtC3C2HsYq%3D%3D%22%7D%2C%22ciphertype%22%3A5%2C%22version%22%3A%221.2.0%22%2C%22appname%22%3A%22com.jingdong.app.mall%22%7D;jdSupportDarkMode/0;Mozilla/5.0 (Linux; Android 11; ELZ-AN00 Build/HONORELZ-AN00; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/77.0.3865.120 MQQBrowser/6.2 TBS/045714 Mobile Safari/537.36";
        System.out.println("ef_android="+getUuidFromUa(ef_android));
        String ef_ios = "jdapp;iPhone;10.2.0;;;M/5.0;appBuild/8000;jdSupportDarkMode/0;ef/1;ep/%7B%22ciphertype%22%3A5%2C%22cipher%22%3A%7B%22ud%22%3A%22CtHtZNKzENY1Ytq5ZtG4C2S2Ytc1YJLuZwOnZJDsZWO2ZJO2C2O5ZG%3D%3D%22%2C%22sv%22%3A%22CJGkDM4y%22%2C%22iad%22%3A%22DOY5EJC1GUSjCJvLDy00D0Y1BJrNEUGjCJGyGJunGuS2DJc3%22%7D%2C%22ts%22%3A1633762207%2C%22hdid%22%3A%22JM9F1ywUPwflvMIpYPok0tt5k9kW4ArJEU3lfLhxBqw%3D%22%2C%22version%22%3A%221.0.3%22%2C%22appname%22%3A%22com.360buy.jdmobileske%22%2C%22ridx%22%3A-1%7D;Mozilla/5.0 (iPhone; CPU iPhone OS 14_4_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/15E148;supportJDSHWK/1;";
        System.out.println("ef_ios="+getUuidFromUa(ef_ios));
        String eufv_android = "jdapp%3Bandroid%3B10.2.4%3B10%3B8363037313630343036303432343-13D2463613632623366623261356%3Bmodel%2FHMA-AL00%3Baddressid%2F3541178607%3Baid%2F13c53d63d29a7262%3Boaid%2F39fff9dc-8dff-e4e2-e2b7-f7ca1f19df75%3BosVer%2F29%3BappBuild%2F91260%3Bpartner%2Fhuaweiharmony%3Beufv%2F1%3BjdSupportDarkMode%2F0%3BMozilla%2F5.0+%28Linux%3B+Android+10%3B+HMA-AL00+Build%2FHUAWEIHMA-AL00%3B+wv%29+AppleWebKit%2F537.36+%28KHTML%2C+like+Gecko%29+Version%2F4.0+Chrome%2F77.0.3865.120+MQQBrowser%2F6.2+TBS%2F045735+Mobile+Safari%2F537.36";
        System.out.println("eufv_android="+getUuidFromUa(eufv_android));

    }


}
