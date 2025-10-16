package com.jd.newnethp.diag.front.center.service.patient.ant.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.EncodeUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.http.client.SimpleHttpClient;
import com.jd.newnethp.diag.front.center.service.patient.ant.JdXkService;
import com.jd.newnethp.diag.front.center.service.patient.ant.enums.FacilitatorEnum;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.AntRequestVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.JdXkResponsVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.JdXkSkuUrlVo;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * @author wangmeng247
 * @date 2019/12/16 10:21:31
 */
@Service
public class JdXkServiceImpl implements JdXkService {
    private Logger logger = LogUtil.getLogger(getClass());
    /**
     * 微信手q基础地址
     */
    private static final String wqsUrl = "https://wqitem.jd.com/item/view?sku=";
    /**
     * 微信手q基础地址
     */
    private static final String wqsUrlSuffix = "&utm_source=kong&utm_medium=&utm_campaign=t_1002505289_01";
    /**
     * 线上：http://jdxk.500jia.vip/outside/queryCpsUrl?
     * 测试：http://jdxiaokang.500jia.vip/outside/queryCpsUrl?
     */
    @Value("${ant.jdxk.skuUrl}")
    private String jdxk;

    /**
     * map类型
     */
    private static final TypeReference<JdXkResponsVo<JdXkSkuUrlVo>> JdXkRespons_TYPE = new TypeReference<JdXkResponsVo<JdXkSkuUrlVo>>() {};

    /**
     * 商家信息缓存，最多1万条
     */
    private static Cache<String, String> cache = CacheBuilder
            .newBuilder()
            .maximumSize(10000)
            .expireAfterWrite(2, TimeUnit.HOURS)
            .build();

    /**
     * 获取推广链接
     *
     * @param antRequestVo
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.JdXkServiceImpl.getSkuClickUrl", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public String getSkuClickUrl(AntRequestVo antRequestVo) {
        try {
            StringBuffer keyBf = new StringBuffer("skuUrl_");
            keyBf = keyBf.append(antRequestVo.getFacilitatorId()).append("|").append(antRequestVo.getSubUnionId())
                    .append("|").append(antRequestVo.getSkuId());


            Map<String,Object> map = new HashMap<>();
            map.put("facilitatorId",antRequestVo.getFacilitatorId());
            map.put("materialId",wqsUrl+antRequestVo.getSkuId());
            map.put("subUnionId",antRequestVo.getSubUnionId());
            //转链类型，1：长链， 2 ：短链 ，3： 长链+短链，默认短链
            map.put("chainType",3);
            String strContent = JsonUtil.toJSONString(map);
            Integer facilitatorId = Integer.valueOf(antRequestVo.getFacilitatorId().toString());
            String secret = FacilitatorEnum.fromFacilitatorId(facilitatorId).getSecret();
            String strSign = EncodeUtil.encodeMD5Hex(strContent+secret);
            try {
                strContent =URLEncoder.encode( strContent, "UTF-8" );
            }catch (Exception e){
                logger.error("JdXkServiceImpl-->getSkuClickUrl-->EncodeUrlError!",e);
            }
            String url = jdxk+"strContent="+strContent+"&strSign="+strSign;
            logger.info("JdXkServiceImpl-->getSkuClickUrl-->url:{}",url);
            String  result = SimpleHttpClient.simpleGet(url);
            logger.info("JdXkServiceImpl-->getSkuClickUrl-->result:{}",result);

            JdXkResponsVo<JdXkSkuUrlVo> jdXkResponsVo = JsonUtil.parseObject(result,JdXkRespons_TYPE);
            if (jdXkResponsVo!=null && Integer.valueOf(1).equals(jdXkResponsVo.getCode()) && jdXkResponsVo.getResult() && jdXkResponsVo.getData()!=null){
                return jdXkResponsVo.getData().getClickURL();
            }else{
                return wqsUrl+antRequestVo.getSkuId();
            }

        } catch (Exception e) {
            logger.error("JdXkServiceImpl-->getSkuClickUrl ExecutionException error!!", e);
            e.printStackTrace();
        }
        return null;
    }

}
