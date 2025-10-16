package com.jd.newnethp.diag.front.center.service.rpc.url;

import java.util.List;
import java.util.Map;

/**
 * 更换镁信域名服务
 */
public interface VirtualUserCommomExportRpc {


    /**
     * 将给定url列表中的域名部分替换为pin参数指定的域名，并返回替换后的url列表
     * @param pin 新的域名
     * @param url 待替换域名的url列表
     * @return 替换后的url列表
     */
    Map<String,String> urlChangeDomain(String pin, List<String> url);
}
