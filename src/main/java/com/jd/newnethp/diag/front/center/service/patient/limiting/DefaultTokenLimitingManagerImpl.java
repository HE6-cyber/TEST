package com.jd.newnethp.diag.front.center.service.patient.limiting;

import com.google.common.util.concurrent.RateLimiter;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PropertyListener;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.ump.profiler.CallerInfo;
import lombok.Data;
import lombok.Setter;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.PriorityQueue;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * token 限流管理实现
 *
 * @author yangqijie
 * @date 2022/1/18 3:54 下午
 **/
@Component
public class DefaultTokenLimitingManagerImpl implements TokenLimitingManager, InitializingBean, DisposableBean {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(DefaultTokenLimitingManagerImpl.class);

    /**
     * 限流配置
     */
    private static final String TOKEN_LIMITING_KEY = "token_limiting_config";

    /**
     * 默认token有效时间
     */
    private static final long DEFAULT_TOKEN_TTL_SECONDS = 100;

    /**
     * 配置keyspace
     */
    private static final String CONFIG_KEYSPACE = "CoreSystem";

    /**
     * ducc的配置管理
     */
    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;

    /**
     * 限流
     */
    @Setter
    private RateLimiter rateLimiter;

    /**
     * tokne池子
     */
    @Setter
    private TokenCache tokenCache;

    /**
     * 配置
     */
    @Setter
    private AtomicReference<Config> configAtomicReference = new AtomicReference<>();

    /**
     * token 过期线程池
     */
    @Setter
    private ScheduledExecutorService tokenExpireExecutor;

    /**
     * 全流量线
     */
    private static final int FULL_FLOW_LINE = 100_000;

    @Override
    public TokenResult applyToken(String pin) {
        Config config = configAtomicReference.get();
        //未开启,则不限制
        if (config == null || !config.isOpen()) {
            TokenResult result = this.makeToken();
            logger.info("DefaultTokenLimitingManagerImpl->applyToken|配置未开启,当前不限制流量");
            return result;
        }

        //如果是未登录用户
//        if(StringUtils.isBlank(pin)){
////            //开启了匿名分流 并且 不在范围
////            if(config.getAnonymousProportion() <= 0 ||
////                    (config.getAnonymousProportion() < FULL_FLOW_LINE && RandomUtils.nextInt(1, FULL_FLOW_LINE) > config.getAnonymousProportion())){
////                return null;
////            }
//            throw BusinessException.asBusinessException(AppBusinessErrorCode.GUIDE_ERROR);
//        }

        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOKEN_LIMITING_APPLY_TOKEN + ".success");
        try {
            if (!rateLimiter.tryAcquire()) {
                logger.info("DefaultTokenLimitingManagerImpl->applyToken|获取token失败,pin:{}", pin);
                callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOKEN_LIMITING_APPLY_TOKEN + ".ratelimit");
                return null;
            }
            TokenResult result = this.makeToken();
            boolean addSuccessful = tokenCache.add(result);
            if (!addSuccessful) {
                logger.info("DefaultTokenLimitingManagerImpl->applyToken|添加失败,流量池已满");
                callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOKEN_LIMITING_APPLY_TOKEN + ".cachelimit");
                return null;
            }
            logger.info("DefaultTokenLimitingManagerImpl->applyToken|返回token,pin:{},result:{}", pin, result);
            return result;
        } catch (Exception e) {
            logger.info("DefaultTokenLimitingManagerImpl->applyToken|发生异常", e);
            throw e;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    /**
     * 构造 token
     *
     * @return
     */
    private TokenResult makeToken() {
        Config config = configAtomicReference.get();
        long tokenTtlSeconds = config == null ? DEFAULT_TOKEN_TTL_SECONDS : config.getTokenTtlSeconds();

        long currentTimeMillis = System.currentTimeMillis();
        long expirationTime = currentTimeMillis + TimeUnit.SECONDS.toMillis(tokenTtlSeconds);
        TokenResult result = new TokenResult(Objects.toString(expirationTime), expirationTime);
        return result;
    }

    @Override
    public void releaseToken() {
        try {
            tokenCache.remove();
        } catch (Exception e) {
            logger.info("DefaultTokenLimitingManagerImpl->releaseToken|remove error", e);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        rateLimiter = RateLimiter.create(1);
        tokenCache = new TokenCache();

        tokenExpireExecutor = new ScheduledThreadPoolExecutor(1, new ThreadFactoryBuilder()
                .setNameFormat("DefaultTokenLimitingManagerImpl-tokenExpireExecutor-%d").build());
        tokenExpireExecutor.scheduleAtFixedRate(new TokenCacheClear(), 100, 100, TimeUnit.MILLISECONDS);

        Property property = configuratorManager.getProperty(CONFIG_KEYSPACE, TOKEN_LIMITING_KEY);
        String configStr = (String) property.getValue();
        this.configProcess(configStr);

        configuratorManager.addListener(new PropertyListener.CustomPropertyListener(CONFIG_KEYSPACE, TOKEN_LIMITING_KEY) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                logger.info("DefaultTokenLimitingManagerImpl->onUpdate|获得value:{},key:{}", value, TOKEN_LIMITING_KEY);
                if (value == null) {
                    logger.error("DefaultTokenLimitingManagerImpl->onUpdate|value不能为空");
                    return;
                }

                configProcess(value.toString());
                logger.info("DefaultTokenLimitingManagerImpl->onUpdate|配置变更完成,config:{}", value);
            }
        });
        logger.info("DefaultTokenLimitingManagerImpl->afterPropertiesSet|启动完成");
    }

    @Override
    public void destroy() throws Exception {
        if (tokenExpireExecutor != null) {
            tokenExpireExecutor.shutdown();
        }
    }


    /**
     * 配置处理
     *
     * @param configStr
     */
    private void configProcess(String configStr) {
        Config config = JsonUtil.parseObject(configStr, Config.class);
        if (config == null) {
            logger.error("DefaultTokenLimitingManagerImpl->onUpdate|发生异常");
            return;
        }
        Integer permitsPerSecond = config.getPermitsPerSecond();
        Integer cacheMaxSize = config.getCacheMaxSize();

        rateLimiter.setRate(permitsPerSecond);
        tokenCache.setMaxsize(cacheMaxSize);
        configAtomicReference.set(config);

        logger.info("DefaultTokenLimitingManagerImpl->configProcess|配置加载完成,{}", configStr);
    }


    /**
     * token存量池
     */
    static class TokenCache {
        /**
         * 优先队列,过期时间小的排最前面
         */
        private final PriorityBlockingQueue<TokenResult> queue = new PriorityBlockingQueue<>(10000, (o1, o2) -> NumberUtils.compare(o1.getExpirationTime(), o2.getExpirationTime()));

        private volatile int maxsize = Integer.MAX_VALUE;

        public void setMaxsize(int maxsize) {
            this.maxsize = maxsize;
        }

        public boolean add(TokenResult tokenResult) {
            if (queue.size() >= maxsize) {
                return false;
            }

            queue.add(tokenResult);
            return true;
        }


        public void removeExpireToken() {
            long startTime = System.currentTimeMillis();
            while (true) {
                TokenResult first = queue.poll();
                if (first == null) {
                    break;
                }
                if (first.getExpirationTime() > System.currentTimeMillis()) {
                    //时间没有到,就放回去
                    queue.add(first);
                    break;
                }
            }
            logger.debug("TokenCache->removeExpireToken|删除过期token完成,当前大小{},耗时:{}", queue.size(), System.currentTimeMillis() - startTime);
        }

        public void remove() {
            queue.poll();
        }

        public int size() {
            return queue.size();
        }
    }

    /**
     * token池清理
     */
    class TokenCacheClear implements Runnable {

        @Override
        public void run() {
            try {
                if (tokenCache == null) {
                    return;
                }
                tokenCache.removeExpireToken();
            } catch (Exception e) {
                logger.info("TokenCacheClear->run|发生异常", e);
            }
        }
    }


    @Data
    public static class Config {
        /**
         * 是否开启
         */
        private boolean open;

        /**
         * 匿名可获取token比例
         */
        private int anonymousProportion;

        /**
         * 每秒流量
         */
        private int permitsPerSecond;

        /**
         * 池的最大个数
         */
        private int cacheMaxSize;

        /**
         * token 存活时间(秒)
         */
        private int tokenTtlSeconds;

    }
}
