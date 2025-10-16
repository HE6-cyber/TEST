package com.jd.newnethp.diag.front.center.service.rpc.product.impl;

import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.model.VideoCollect;
import com.jd.gms.crs.request.JdRequestBuilder;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.rpc.AssemblyRpc;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.product.AssemblyRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.product.param.ProductBigFieldDTO;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class AssemblyRpcServiceImpl implements AssemblyRpcService {

    @Value("${com.jd.gms.crs.rpc.ProductRpc.SystemKey}")
    private String AssemblyRpcSystemKey;

    @Autowired
    private AssemblyRpc assemblyRpc;

    @Override
    public List<ProductBigFieldDTO> queryProductBigFieldBySku(Set<String> skuIds) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.product.impl.AssemblyRpcServiceImpl.queryProductBigFieldBySku");
        try {
            Request<String> request = JdRequestBuilder.newBuilder("health_med-config-tools")
                    .site(Site.JD_COM)         // 根据申请站点配置
                    .language(Language.ZH)     // 根据申请语言配置
                    .terminal(Terminal.APP)    // 根据申请终端配置，主站默认用PC
                    .skuIds(skuIds)
                    .build();
            log.info("AssemblyRpcServiceImpl-->queryProductBigFieldBySku-->request:{}", JsonUtil.toJSONString(request));
            CrsResult<String, Map<String, String>> result = assemblyRpc.queryProductBigFieldBySku(request);
            log.info("AssemblyRpcServiceImpl-->queryProductBigFieldBySku-->result:{}", JsonUtil.toJSONString(result));
            if (result == null || !result.isSuccess()) {
                throw new RuntimeException("接口请求异常");
            }
            List<ProductBigFieldDTO> resultList = new ArrayList<>();
            for (String skuId : skuIds) {
                Map<String, String> valueMap = result.getValue(skuId);
                if (MapUtils.isNotEmpty(valueMap)) {
                    ProductBigFieldDTO dto = new ProductBigFieldDTO();
                    dto.setSkuId(skuId);
                    dto.setPcWdis(valueMap.get("pcWdis"));
                    dto.setJxDesc(valueMap.get("jxDesc"));
                    dto.setService(valueMap.get("service"));
                    dto.setJxDescTitle(valueMap.get("jxDescTitle"));
                    dto.setWReadMe(valueMap.get("wReadMe"));
                    dto.setWareQD(valueMap.get("wareQD"));
                    dto.setMWdis(valueMap.get("mWdis"));
                    resultList.add(dto);
                }
            }
            return resultList;
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            log.error("AssemblyRpcServiceImpl -> queryProductBigFieldBySku, skuIds:{}", JsonUtil.toJSONString(skuIds), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }


    @Override
    public Map<String, List<VideoCollect>> queryVideos(Set<String> skuIds) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.product.impl.AssemblyRpcServiceImpl.queryVideos");
        try {
            Request<String> request = JdRequestBuilder.newBuilder(AssemblyRpcSystemKey)
                    .site(Site.JD_COM)         // 根据申请站点配置
                    .language(Language.ZH)     // 根据申请语言配置
                    .terminal(Terminal.APP)    // 根据申请终端配置，主站默认用PC
                    .addExtension("tenantId", "1024")   //全渠道融合该参数必传
                    .skuIds(skuIds)
                    .build();
            log.info("AssemblyRpcServiceImpl-->queryVideos-->request:{}", JsonUtil.toJSONString(request));
            CrsResult<String, List<VideoCollect>> result = assemblyRpc.queryVideos(request);
            log.info("AssemblyRpcServiceImpl-->queryVideos-->result:{}", JsonUtil.toJSONString(result));
            if (result == null || !result.isSuccess()) {
                throw new RuntimeException("接口请求异常");
            }
            return result.getResultMap();
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            log.error("AssemblyRpcServiceImpl -> queryVideos, skuIds:{}", JsonUtil.toJSONString(skuIds), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

}
