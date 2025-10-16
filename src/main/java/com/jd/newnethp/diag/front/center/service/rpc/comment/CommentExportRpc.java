package com.jd.newnethp.diag.front.center.service.rpc.comment;

import com.alibaba.fastjson.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * @Classname CommentExportRpc
 * @Description 主站sku获取评价统计数
 * @Date 2023/10/24 3:39 下午
 * @Created by xuheng
 */
public interface CommentExportRpc {

    /**
     * 获取评价统计数
     *
     * commentCountStr  全部评价数模糊展示，显示 10+，100+，1100+，10万+ 字符串
     * goodRateShow  好评率展示属性，0<= x <=100    x为整数
     * @param skuList
     * @return map中k、v结构  详见：https://cf.jd.com/pages/viewpage.action?pageId=677461416
     */
    Map<Long, Map> getCommentSummarys(List<Long> skuList);

    /**
     * 获取评价统计数
     * 将入参构建拿到接口外部
     * @param param
     * @return map中k、v结构  详见：https://cf.jd.com/pages/viewpage.action?pageId=677461416
     * commentCountStr  全部评价数模糊展示，显示 10+，100+，1100+，10万+ 字符串
     * goodRateShow  好评率展示属性，0<= x <=100    x为整数
     */
    Map<Long, Map> getCommentSummarysByParam(JSONObject param);

}
