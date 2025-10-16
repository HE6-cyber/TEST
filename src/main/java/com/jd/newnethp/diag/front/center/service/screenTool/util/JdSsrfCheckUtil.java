package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @ClassName JdSsrfCheckUtil
 * @Author gaoyanguo3
 * @Description
 * @Date 18:35 2025/7/7
 **/
@Component
@Slf4j
public class JdSsrfCheckUtil {


    @Autowired
    private DuccUtil duccUtil;

    /**
     * url检查
     *
     * @param url
     * @return
     * @throws MalformedURLException
     */
    public  boolean jdSsrfCheck(String url) {
        try {
            URL urlObj = new URL(url);
            //定义请求协议白名单列表
            String[] allowProtocols = new String[]{"http", "https"};
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_jd_ssrf_url_check_config","{}");
            Map<String,Object>  jdSsrfMap = JsonUtil.parseObject(config,Map.class);
            // 获取域名白名单列表
            List<String> allowDomains = (List<String>) jdSsrfMap.getOrDefault("allowDomains", new ArrayList<>());

            // 获取端口白名单列表
            List<Integer> allowPorts = (List<Integer>) jdSsrfMap.getOrDefault("allowPorts", Arrays.asList(80, 443));

            boolean ssrfCheck = false, protocolCheck = false, domainCheck = false;

            // 首先进行协议校验，若协议校验不通过，SSRF校验不通过
            String protocol = urlObj.getProtocol();
            for (String item : allowProtocols) {
                if (protocol.equals(item)) {
                    protocolCheck = true;
                    break;
                }
            }

            // 协议校验通过后，再进行域名校验，反之不进行域名校验，SSRF校验不通过
            if (protocolCheck) {
                String host = urlObj.getHost();
                for (String domain : allowDomains) {
                    if (matchDomain(host, domain)) {
                        domainCheck = true;
                        break;
                    }
                }
            }

            // 域名校验通过后，再进行端口校验，反之不进行端口校验，SSRF校验不通过
            if (domainCheck) {
                int port = urlObj.getPort();
                if (port == -1) {
                    port = urlObj.getDefaultPort();
                }
                for (Integer item : allowPorts) {
                    if (item == port) {
                        ssrfCheck = true;
                        break;
                    }
                }
            }

            return ssrfCheck;
        } catch (Throwable ex) {
            log.info("com.jd.newnethp.diag.front.center.service.screenTool.util.JdSsrfCheckUtil ex", ex);
            return true;
        }


    }


    private boolean matchDomain(String host, String pattern) {
        if (pattern.startsWith("*.")) {
            // 通配符域名匹配
            String domainPattern = pattern.substring(2);
            return host.endsWith(domainPattern);
        } else {
            // 精确匹配
            return host.equals(pattern);
        }
    }
}
