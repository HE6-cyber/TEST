package com.jd.newnethp.diag.front.center.service.screenTool.cache;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserTagCacheService {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    /**
     * 存储query词相关配置
     */
    private static Map<String, List<UserTagNewsDTO>> USER_TAG_CODE_MAP = new HashMap<>();

    private final String pathname = "/home/export/App/newnethp-front.soa.jd.com/WEB-INF/classes/user_tag.txt";

    @PostConstruct
    private void reloadMap() {
        try {
            String encoding = "UTF-8";
            File file = new File(pathname);
            if (file.isFile() && file.exists()) {
                InputStreamReader read = new InputStreamReader(Files.newInputStream(file.toPath()), encoding);
                BufferedReader bufferedReader = new BufferedReader(read);
                final String line = bufferedReader.readLine();
                final List<UserTagNewsDTO> userTagNewsDTOS = JSON.parseArray(line, UserTagNewsDTO.class);
                if (CollectionUtil.isNotEmpty(userTagNewsDTOS)) {
                    final Map<String, List<UserTagNewsDTO>> collect = userTagNewsDTOS.stream().collect(Collectors.groupingBy(UserTagNewsDTO::getTagCode));
                    USER_TAG_CODE_MAP.putAll(collect);
                }

                logger.debug("UserTagCacheService->reloadMap,USER_TAG_CODE_MAP={}", JsonUtil.toJSONString(USER_TAG_CODE_MAP));
                read.close();
            } else {
                logger.error("UserTagCacheService->reloadMap,未找到配置文件");
            }
        } catch (Exception e) {
            logger.error("UserTagCacheService->reloadMap,error", e);
        }
    }

    public List<UserTagNewsDTO> getUserTagByTagCode(String tagCode) {
        if (MapUtils.isEmpty(USER_TAG_CODE_MAP)) {
            logger.error("UserTagCacheService -> getUserTagByTagCode | USER_TAG_CODE_MAP is empty");
            return null;
        }
        if (!USER_TAG_CODE_MAP.containsKey(tagCode)) {
            logger.debug("UserTagCacheService -> getUserTagByTagCode | 无此tagCode：{}", tagCode);
            return null;
        }

        return USER_TAG_CODE_MAP.get(tagCode);
    }
}
