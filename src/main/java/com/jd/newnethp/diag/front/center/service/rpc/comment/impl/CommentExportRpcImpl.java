package com.jd.newnethp.diag.front.center.service.rpc.comment.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.ugc.comment.api.CommentService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Classname CommentExportRpcImpl
 * @Description 主站sku获取评价统计数
 * @Date 2023/10/24 6:07 下午
 * @Created by xuheng
 */
@Slf4j
@Service
public class CommentExportRpcImpl implements CommentExportRpc {

    @Autowired
    private CommentService commentService;

    /**
     * 获取评价统计数
     * https://cf.jd.com/pages/viewpage.action?pageId=677463360
     */
    @Override
    @JProfiler(jKey = "rpc.comment.impl.CommentExportRpcImpl.getCommentSummarys", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, Map> getCommentSummarys(List<Long> skuList){
        if (CollectionUtil.isEmpty(skuList)){
            return null;
        }
        JSONObject jsonObject  = new JSONObject();
        String s = "{\"buid\":301,\"lang\":\"zh\",\"clientCode\":\"CN\"}";//主站
        JSONObject jsonObject1 = JsonUtil.parseObject(s);
        jsonObject.put("site",jsonObject1);//站点配置项 ，必填
        jsonObject.put("aggr",0);//是否聚合 0 不聚合 1聚合 （不聚合：按sku下发评价数，聚合：按spu下发评价数）主站必填，无默认值；
        jsonObject.put("fuzzy",1);//1 模糊 ，如果 一定要精确的 需要 单独进行登记
        jsonObject.put("type",1);//默认是 1 返回评价数 可以不传 type字段 ， 2 返回五芒星，3 门店维度（只支持宜宾）
        /**
         * 评价对象编号，不是分组格式，多个用逗号分隔，最多100个.
         * （主站普通商品传参格式：商品skuId；京东到家商品传参格式：商品sku_所属id_所属类型，京东到家商品需传门店id，所属类型：0：普通商品、1：京东到家商品).
         * 支持普通商品和到家商品混合传参；必填 eg: "123,234,345,456"
         */
        List<String> collect = skuList.stream().map(Object::toString).collect(Collectors.toList());
        String collect1 = collect.stream().collect(Collectors.joining(",", "", ""));
        jsonObject.put("objectIds",collect1);

        try {
            String string = JsonUtil.toJSONString(jsonObject);
            log.info("CommentExportRpcImpl#getCommentSummarys param={}",string);
            String commentSummarys = commentService.getCommentSummarys(string);
            log.info("CommentExportRpcImpl#getCommentSummarys result={}",commentSummarys);
            if (StringUtil.isNotBlank(commentSummarys)){
                JSONObject jsonObject2 = JsonUtil.parseObject(commentSummarys);
                Boolean success = jsonObject2.getBoolean("success");
                Object result = jsonObject2.get("result");
                if (BooleanUtils.isTrue(success) && Objects.nonNull(result)){
                    Object summaries = JsonUtil.parseObject(JsonUtil.toJSONString(result)).get("summaries");
                    if (Objects.nonNull(summaries)){
                        // map中k、v结构  详见：https://cf.jd.com/pages/viewpage.action?pageId=677461416
                        List<Map> mapList = JsonUtil.parseArray(JsonUtil.toJSONString(summaries), Map.class);
                        Map<Long, Map> map = mapList.stream().collect(Collectors.toMap(a -> Long.valueOf(a.get("skuId").toString()), a -> a));
                        return map;
                    }
                }
            }
        } catch (Throwable e) {
            log.error("CommentExportRpcImpl#getCommentSummarys -> is error", e);
        }
        return null;
    }

    @Override
    public Map<Long, Map> getCommentSummarysByParam(JSONObject param) {
        try {
            String string = JsonUtil.toJSONString(param);
            log.info("CommentExportRpcImpl#getCommentSummarysByParam param={}",string);
            String commentSummarys = commentService.getCommentSummarys(string);
            log.info("CommentExportRpcImpl#getCommentSummarysByParam result={}",commentSummarys);
            if (StringUtil.isNotBlank(commentSummarys)){
                JSONObject jsonObject2 = JsonUtil.parseObject(commentSummarys);
                Boolean success = jsonObject2.getBoolean("success");
                Object result = jsonObject2.get("result");
                if (BooleanUtils.isTrue(success) && Objects.nonNull(result)){
                    Object summaries = JsonUtil.parseObject(JsonUtil.toJSONString(result)).get("summaries");
                    if (Objects.nonNull(summaries)){
                        // map中k、v结构  详见：https://cf.jd.com/pages/viewpage.action?pageId=677461416
                        List<Map> mapList = JsonUtil.parseArray(JsonUtil.toJSONString(summaries), Map.class);
                        Map<Long, Map> map = mapList.stream().collect(Collectors.toMap(a -> Long.valueOf(a.get("skuId").toString()), a -> a));
                        return map;
                    }
                }
            }
        } catch (Throwable e) {
            log.error("CommentExportRpcImpl#getCommentSummarysByParam -> is error", e);
        }
        return null;
    }
}
