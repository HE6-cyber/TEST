package com.jd.newnethp.diag.front.center.service.messageframe.filter;

import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.filter.AbstractMessageSendFilter;
import com.jdh.nethp.message.frame.filter.MsgRequest;
import com.jdh.nethp.message.frame.filter.MsgResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Map;

/**
 * ump切量统计工具，因为 消息框架 ，排序越考前，最终 调用越靠后
 * 这个ump保证最后调用
 * @author liujiangshan1
 */
@Component
@Order(value= Ordered.HIGHEST_PRECEDENCE)
public class UmpSendFilter extends AbstractMessageSendFilter {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public MsgResponse invoke(MsgRequest msgRequest) throws Exception {
        if(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.MESSAGE_FILTER_UMP_OPEN, true)){
            String msgType="default";
            Map<String, Object> stringObjectMap = msgRequest.getStringObjectMap();
            if(!CollectionUtils.isEmpty(stringObjectMap)){
                msgType = stringObjectMap.get("msgType")==null?"default":stringObjectMap.get("msgType").toString().trim();
            }
            CallerInfo allCountCaller = UmpUtil.getInstance().start(UmpKeyConstant.MSG_SEND_COUNT);
            CallerInfo itemCountCaller = UmpUtil.getInstance().start(UmpKeyConstant.MSG_SEND_COUNT_ITEM+msgType);
            try{
                return getNext().invoke(msgRequest);
            }catch (Exception e){
                UmpUtil.getInstance().error(allCountCaller);
                UmpUtil.getInstance().error(itemCountCaller);
                throw e;
            }finally {
                UmpUtil.getInstance().end(allCountCaller);
                UmpUtil.getInstance().end(itemCountCaller);
            }
        }
        return getNext().invoke(msgRequest);
    }



}