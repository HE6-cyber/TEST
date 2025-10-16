package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.callable.FrontRunable;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Classname JdqSendUtil
 * @Description jdq消息投递工具
 * @Date 2022/4/13 4:37 PM
 * @Created by xuheng
 */
@Service
public class JdqSendUtil {
    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(JdqSendUtil.class);

    @Resource
    private KafkaProducer jdqProducer;

    /**
     * 前台公共线程池 taskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;


    /**
     * 异步投递jdq
     * @param record  ProducerRecord
     * @return  成功
     */
    public boolean asynchronousSend(ProducerRecord record){
        FrontRunable logIdTtlRunable = FrontRunable.get(() -> synchronizationSend(record));
        threadPoolTaskExecutor.submit(logIdTtlRunable);
        return true;
    }

    /**
     * 同步投递jdq
     * @param record ProducerRecord
     * @return  根据发送情况   返回成功或失败
     */
    public boolean synchronizationSend(ProducerRecord record) {
        boolean res = true;
        try {
            jdqProducer.send(record);
        } catch (Exception e) {
            logger.error("JdqSendUtil.synchronizationSend is error",e);
            res = false;
        }
        return res;
    }
}
