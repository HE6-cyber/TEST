package com.jd.newnethp.diag.front.center.service.rpc.product.impl;

import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.MapType;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.request.JdRequestBuilder;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.rpc.MapRpc;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.product.MapRpcService;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class MapRpcServiceImpl implements MapRpcService {

    @Value("${com.jd.gms.crs.rpc.ProductRpc.SystemKey}")
    private String MapRpcSystemKey;

    @Autowired
    private MapRpc mapRpc;

    @Override
    public Map<String, String> queryMapInfo(Set<String> skuIds) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.product.impl.MapRpcServiceImpl.queryMapInfo");
        try {
            Request<String> request = JdRequestBuilder.newBuilder(MapRpcSystemKey)
                    .site(Site.JD_COM)         // 根据申请站点配置
                    .language(Language.ZH)     // 根据申请语言配置
                    .terminal(Terminal.PC)    // 根据申请终端配置，主站默认用PC
                    .skuIds(skuIds)
                    // 颜色尺码 MapType.COLOR_SIZE；虚拟组套 MapType.SUITE；一品多商 MapType.SPU
                    .addExtension("MAPPING_TYPE", MapType.COLOR_SIZE)
                    .build();

            log.info("MapRpcServiceImpl-->queryMapInfo-->request:{}", JsonUtil.toJSONString(request));
            CrsResult<String, String> result = mapRpc.queryMapInfo(request);
            log.info("MapRpcServiceImpl-->queryMapInfo-->result:{}", JsonUtil.toJSONString(result));
            if (result == null || !result.isSuccess()) {
                throw new RuntimeException("接口请求异常");
            }
            return result.getResultMap();
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            log.error("MapRpcServiceImpl -> queryMapInfo, skuIds:{}", JsonUtil.toJSONString(skuIds), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
