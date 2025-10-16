package com.jd.newnethp.diag.front.center.script;

import com.jd.jim.cli.Cluster;
import com.jd.jim.cli.ReloadableJimClientFactory;
import com.jd.jim.cli.config.ConfigClient;
import com.jd.jim.cli.config.ConfigLongPollingClientFactory;
import com.jd.newnethp.diag.front.center.common.callable.FrontRunable;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * 测试jimdb性能
 * @author liuxiaoye9
 * @date 2024-07-31 15:53
 */
public class TestJimdbVegaPennant extends SingletonScript {

    private static final String jimUrl = "jim://2684872282638730653/27111";

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    public Cluster initCluster(){
        //测试环境拉取客户端配置和集群拓扑信息的元数据服务域名
        ConfigLongPollingClientFactory configClientFactory = new ConfigLongPollingClientFactory(
                "http://cfs.jim.jd.local");
        ConfigClient configClient = configClientFactory.create();

        ReloadableJimClientFactory jimClientFactory = new ReloadableJimClientFactory();
        //JIMDB根据元数据服务地址、JimUrl两个参数来确定唯一的集群，所以这两个参数是静态参数、不可以修改。
        jimClientFactory.setConfigClient(configClient);
        jimClientFactory.setJimUrl(jimUrl);
        //使用ID为0的这个客户端配置
        jimClientFactory.setConfigId("0");
        // netty IO线程池数量，一般情况下设置为4效果最佳，针对吞吐要求高的情况，可以根据不同的客户端CPU配置和集群规模建议测试后进行调整
        jimClientFactory.setIoThreadPoolSize(6);
        //流量控制，该队列由请求和响应两部组成，当队列瞬时达到50000，此时会提示超出队列长度，可以根据业务的流量进行调整，特别针对异步和pipeline调用
        jimClientFactory.setRequestQueueSize(5000000);
        logger.info("TestJimdbVegaPennant.jimClientFactory初始化完成");
        return jimClientFactory.getClient();
    }

    /**
     * @function 执行大量的set操作，并记录每次操作的信息
     * @param binding 传入的Groovy绑定上下文对象，用于方法间共享变量
     * @returns 返回完成set操作的总次数
     */
    @Override
    public Object run(Binding binding){
        Cluster jimcli = initCluster();
        threadPoolTaskExecutor.execute(FrontRunable.get(new Runnable() {
            @Override
            public void run() {
                jimWriteConut1(1,jimcli);
            }
        }));
        threadPoolTaskExecutor.execute(FrontRunable.get(new Runnable() {
            @Override
            public void run() {
                jimWriteConut2(2,jimcli);
            }
        }));
        threadPoolTaskExecutor.execute(FrontRunable.get(new Runnable() {
            @Override
            public void run() {
                jimWriteConut3(3,jimcli);
            }
        }));
//        threadPoolTaskExecutor.execute(FrontRunable.get(new Runnable() {
//            @Override
//            public void run() {
//                jimWriteConut4(4,jimcli);
//            }
//        }));
//        threadPoolTaskExecutor.execute(FrontRunable.get(new Runnable() {
//            @Override
//            public void run() {
//                jimWriteConut5(5,jimcli);
//            }
//        }));

        return null;
    }

    private void jimWriteConut1(int flag,Cluster jimcli) {
        logger.info("TestJimdbVegaPennant.run-flag={}",flag);
//        Cluster jimcli = initCluster();
//        String key ="2024-07-29_jdtestpinno";
        try {
            long value1 = 228173272222222L;
            int z = 1;
            for (int i = 1; i < 542; i++) {
                for (int y = 1; y < 10000; y++) {
                    z++;
                    int length = (int) (Math.log10(Math.abs(z)) + 1);
                    String key = "2024-05-23_jd_4fa79dc4a0506";
                    key = key.substring(0, key.length() - length) + z;
                    value1 += z;
                    jimcli.setEx(key, String.valueOf(value1), 2, TimeUnit.DAYS);
//                logger.info("第"+flag+"个线程的第"+z+"次set，key:{} value:{}",key,jimcli.get(key));
                    try {
                        // 休眠100毫秒
                        Thread.sleep(3);
                    } catch (InterruptedException e) {
                    }
                }
            }
            logger.info("FrontFassPennant.run,第" + flag + "个线程完成一共={}次", z);
        } catch (Exception e) {
            logger.info("FrontFassPennant.run,error1.e", e);
        }
    }
    private void jimWriteConut2(int flag,Cluster jimcli) {
        logger.info("TestJimdbVegaPennant.run-flag={}",flag);
//        Cluster jimcli = initCluster();
//        String key ="2024-07-29_jdtestpinno";
        try{
        long value2 =228173271111111L;
        int id2 =1;
        for (int i=1;i<542;i++){
            for (int y=1;y<10000;y++){
                id2++;
                int length = (int)(Math.log10(Math.abs(id2)) + 1);
                String key ="2024-05-24_jd_4fa79dc4a0506";
                key = key.substring(0, key.length() - length) + id2;
                value2+=id2;
                jimcli.setEx(key, String.valueOf(value2),2, TimeUnit.DAYS);
//                logger.info("第"+flag+"个线程的第"+id2+"次set，key:{} value:{}",key,jimcli.get(key));
                try {
                    // 休眠100毫秒
                    Thread.sleep(3);
                } catch (InterruptedException e) {
                }
            }
        }
        logger.info("FrontFassPennant.run,第"+flag+"个线程完成一共={}次",id2);
        } catch (Exception e) {
            logger.info("FrontFassPennant.run,error2.e", e);
        }
    }
    private void jimWriteConut3(int flag,Cluster jimcli) {
        logger.info("TestJimdbVegaPennant.run-flag={}",flag);
//        Cluster jimcli = initCluster();
//        String key ="2024-07-29_jdtestpinno";
        try{
        long value3 =228173270000000L;
        int id3 =1;
        for (int i=1;i<542;i++){
            for (int y=1;y<10000;y++){
                id3++;
                int length = (int)(Math.log10(Math.abs(id3)) + 1);
                String key ="2024-05-25_jd_4fa79dc4a0506";
                key = key.substring(0, key.length() - length) + id3;
                value3+=id3;
                jimcli.setEx(key, String.valueOf(value3),2, TimeUnit.DAYS);
                logger.info("第"+flag+"个线程的第"+id3+"次set，key:{} value:{}",key,jimcli.get(key));
                try {
                    // 休眠100毫秒
                    Thread.sleep(3);
                } catch (InterruptedException e) {
                }
            }
        }
        logger.info("FrontFassPennant.run,第"+flag+"个线程完成一共={}次",id3);
        } catch (Exception e) {
            logger.info("FrontFassPennant.run,error3.e", e);
        }
    }
    private void jimWriteConut4(int flag,Cluster jimcli) {
        logger.info("TestJimdbVegaPennant.run-flag={}",flag);
//        Cluster jimcli = initCluster();
//        String key ="2024-07-29_jdtestpinno";
        long value4 =228173275657500L;
        int id4 =1;
        for (int i=1;i<600;i++){
            for (int y=1;y<10000;y++){
                id4++;
                int length = (int)(Math.log10(Math.abs(id4)) + 1);
                String key ="2024-07-26_jd_4fa79dc4a0506";
                key = key.substring(0, key.length() - length) + id4;
                value4+=id4;
                jimcli.setEx(key, String.valueOf(value4),1, TimeUnit.MINUTES);
                try {
                    // 休眠100毫秒
                    Thread.sleep(2);
                } catch (InterruptedException e) {
                }
            }
        }
        logger.info("FrontFassPennant.run,第"+flag+"个线程完成一共={}次",id4);
    }
    private void jimWriteConut5(int flag,Cluster jimcli) {
        logger.info("TestJimdbVegaPennant.run-flag={}",flag);
//        Cluster jimcli = initCluster();
//        String key ="2024-07-29_jdtestpinno";
        long value5 =228173275657500L;
        int id5 =1;
        for (int i=1;i<600;i++){
            for (int y=1;y<10000;y++){
                id5++;
                int length = (int)(Math.log10(Math.abs(id5)) + 1);
                String key ="2024-07-27_jd_4fa79dc4a0506";
                key = key.substring(0, key.length() - length) + id5;
                value5+=id5;
                jimcli.setEx(key, String.valueOf(value5),1, TimeUnit.MINUTES);
            }
        }
        logger.info("FrontFassPennant.run,第"+flag+"个线程完成一共={}次",id5);
    }


}
