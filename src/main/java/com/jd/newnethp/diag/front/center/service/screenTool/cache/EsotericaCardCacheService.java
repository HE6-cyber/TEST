package com.jd.newnethp.diag.front.center.service.screenTool.cache;


import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EsotericaCardCacheService {


    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    /**
     * 存储query词相关配置
     */
    private final List<JSONObject> queryList = new ArrayList<>();
    /**
     * 存储类目相关配置
     */
    private final List<JSONObject> categoryList = new ArrayList<>();


    private final String pathname = "/home/export/App/newnethp-front.soa.jd.com/WEB-INF/classes/";


    @PostConstruct
    private void reloadMap(){
        this.reloadQueryMap();
        this.reloadCategoryMap();
    }


    public List<JSONObject> getCardInfoByQuery(String query){
        if(CollectionUtil.isEmpty(queryList)){
            Profiler.businessAlarm("CUSTOM_UMP_KYE_EsotericaCardCacheService",System.currentTimeMillis(),"未获取到query词相关QA");
        }
        Map<String, List<JSONObject>> queryMap = queryList.stream().collect(Collectors.groupingBy(item -> item.getString("query")));
        return queryMap.get(query);
    }

    public List<JSONObject> getCardInfoByCategoryId(Long categoryId){
        if(CollectionUtil.isEmpty(categoryList)){
            Profiler.businessAlarm("CUSTOM_UMP_KYE_EsotericaCardCacheService",System.currentTimeMillis(),"未获取到三级类目相关QA");
        }
        Map<Long, List<JSONObject>> categoryMap = categoryList.stream().collect(Collectors.groupingBy(item -> item.getLong("categoryId")));
        return categoryMap.get(categoryId);
    }


    private void reloadQueryMap(){
        try {
            String encoding = "UTF-8";
            File file = new File(pathname+ "esotericaCardQuery");
            if (file.isFile() && file.exists()){
                InputStreamReader read = new InputStreamReader(Files.newInputStream(file.toPath()), encoding);
                BufferedReader bufferedReader = new BufferedReader(read);
                //跳过表头
                bufferedReader.readLine();
                String lineTxt = null;
                int n = 1;
                while ((lineTxt = bufferedReader.readLine()) != null) {
                    n++;
                    try {
                        String[] line = lineTxt.split("\t");
                        String query = line[0];
                        String Q = line[1];
                        String A = line[2];
                        JSONObject qa = new JSONObject();
                        qa.put("query", query);
                        qa.put("q", Q);
                        qa.put("a", A);
                        queryList.add(qa);
                    } catch (Throwable e) {
                        logger.error("EsotericaCardCacheService->reloadQueryMap,n={},error", n, e);
                    }
                }
                logger.info("EsotericaCardCacheService->reloadQueryMap,queryMap={}", JsonUtil.toJSONString(queryList));
                read.close();
            } else {
                logger.error("EsotericaCardCacheService->reloadQueryMap,未找到配置文件");
            }
        } catch (Exception e) {
            logger.error("EsotericaCardCacheService->reloadQueryMap,error");
        }
    }

    private void reloadCategoryMap(){
        try {
            String encoding = "UTF-8";
            File file = new File(pathname+ "esotericaCardCategory");
            if (file.isFile() && file.exists()){
                InputStreamReader read = new InputStreamReader(Files.newInputStream(file.toPath()), encoding);
                BufferedReader bufferedReader = new BufferedReader(read);
                //跳过表头
                bufferedReader.readLine();
                String lineTxt = null;
                int n = 1;
                while ((lineTxt = bufferedReader.readLine()) != null) {
                    n++;
                    try {
                        String[] line = lineTxt.split("\t");
                        Long categoryId = Long.valueOf(line[0]);
                        String Q = line[2];
                        String A = line[3];
                        JSONObject qa = new JSONObject();
                        qa.put("categoryId", categoryId);
                        qa.put("q", Q);
                        qa.put("a", A);
                        categoryList.add(qa);
                    } catch (Throwable e) {
                        logger.error("EsotericaCardCacheService->reloadCategoryMap,n={},error", n, e);
                    }
                }
                logger.info("EsotericaCardCacheService->reloadCategoryMap,queryMap={}", JsonUtil.toJSONString(categoryList));
                read.close();
            } else {
                logger.error("EsotericaCardCacheService->reloadCategoryMap,未找到配置文件");

            }
        } catch (Exception e) {
            logger.error("EsotericaCardCacheService->reloadCategoryMap,error");
        }
    }
}
