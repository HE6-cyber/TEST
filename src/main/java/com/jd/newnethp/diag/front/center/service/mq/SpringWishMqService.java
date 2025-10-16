package com.jd.newnethp.diag.front.center.service.mq;

import com.jd.newnethp.diag.front.center.service.mq.dto.SpringWishParam;

/**
 * 春晚祝福语消息处理
 *
 * @author chenweixu3
 * @date 2022/1/18 1:08 PM
 **/
public interface SpringWishMqService {

    Boolean dealSpringWish(SpringWishParam springWishParam);

}