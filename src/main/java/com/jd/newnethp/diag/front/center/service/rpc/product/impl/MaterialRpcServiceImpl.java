package com.jd.newnethp.diag.front.center.service.rpc.product.impl;

import com.google.common.collect.Sets;
import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.model.Image;
import com.jd.gms.crs.request.JdRequestBuilder;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.rpc.MaterialRpc;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.product.MaterialRpcService;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class MaterialRpcServiceImpl implements MaterialRpcService {

    @Value("${com.jd.gms.crs.rpc.ProductRpc.SystemKey}")
    private String MaterialRpcSystemKey;

    @Autowired
    private MaterialRpc materialRpc;

    @Override
    public Map<String, List<Map<String, String>>> queryIntelligentImage(Set<String> skuIds) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.product.impl.MaterialRpcServiceImpl.queryIntelligentImage");
        try {
            Request<String> request = JdRequestBuilder.newBuilder(MaterialRpcSystemKey)
                    .site(Site.JD_COM)         // 根据申请站点配置
                    .language(Language.ZH)     // 根据申请语言配置
                    .terminal(Terminal.PC)    // 根据申请终端配置，主站默认用PC
                    .skuIds(skuIds)
                    //图片类型，目前包含 1（白底图），2（场景图），3（卖点图），4（营销图），7（处方药合规主图），8（透图）需要藏经阁申请权限后方可使用
                    .addExtension("INTELLIGENT_IMAGE_TYPES", Sets.newHashSet("8"))
                    .build();
            log.info("MaterialRpcServiceImpl-->queryIntelligentImage-->request:{}", JsonUtil.toJSONString(request));
            CrsResult<String, List<Map<String, String>>> result = materialRpc.queryIntelligentImage(request);
            log.info("MaterialRpcServiceImpl-->queryIntelligentImage-->result:{}", JsonUtil.toJSONString(result));
            if (result == null || !result.isSuccess()) {
                throw new RuntimeException("接口请求异常");
            }
            return result.getResultMap();
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            log.error("MaterialRpcServiceImpl -> queryIntelligentImage, skuIds:{}", JsonUtil.toJSONString(skuIds), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    public Map<String, List<Image>> queryImage(Set<String> skuIds) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.product.impl.MaterialRpcServiceImpl.queryImage");
        try {
            Request<String> request = JdRequestBuilder.newBuilder(MaterialRpcSystemKey)
                    .site(Site.JD_COM)         // 根据申请站点配置
                    .language(Language.ZH)     // 根据申请语言配置
                    .terminal(Terminal.APP)    // 根据申请终端配置，主站默认用PC
                    //Set类型，写入集合即可，r(长图),a(区域主图),d(方图),hc(健康合规图),per(健康个性化图片),phc(处方药合规图) ppyjhx(拍拍以旧换新)hyj（扶摇合约机定制主图）kzh（星巴克客制化商品图）glass（配镜主图素材）
                    .addExtension("imageTypeSet", Sets.newHashSet("d"))
                    .skuIds(skuIds)
                    .build();
            log.info("MaterialRpcServiceImpl-->queryImage-->request:{}", JsonUtil.toJSONString(request));
            CrsResult<String, List<Image>> result = materialRpc.queryImage(request);
            log.info("MaterialRpcServiceImpl-->queryImage-->result:{}", JsonUtil.toJSONString(result));
            if (result == null || !result.isSuccess()) {
                throw new RuntimeException("接口请求异常");
            }
            return result.getResultMap();
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            log.error("MaterialRpcServiceImpl -> queryImage error, skuIds:{}", JsonUtil.toJSONString(skuIds), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
