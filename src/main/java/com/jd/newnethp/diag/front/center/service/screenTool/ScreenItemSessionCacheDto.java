package com.jd.newnethp.diag.front.center.service.screenTool;

import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * screenItemInfo对应的会话session级别的缓存对象
 */
@Data
public class ScreenItemSessionCacheDto {

    /**
     * 是否发送过欢迎语
     */
    private Boolean greetingFlag;

    /**
     * 会话是否启动
     */
    private Boolean sessionStartFlag;

    /**
     * 用户是否首次进入
     */
    private Boolean userFirstEntryFlag = true;

    /**
     * 用户当日进入首屏推荐物料顺序 1猜你想问-> 2辟谣 -> 3小贴士 -> 4猜你想问 -> 5小贴士
     * 先走123，45循环
     */
    private Integer userTodayRecommendMaterialIndex = 1;

    /**
     * 用户已经展示过的小贴士id
     */
    private List<String> hasExposureContentIds = Collections.emptyList();

    /**
     * step forward index
     */
    public void increaseUserTodayRecommendMaterialIndex(Integer type) {
        if (Objects.isNull(type)) {
            return;
        }
        if (Objects.isNull(this.userTodayRecommendMaterialIndex)) {
            return;
        }
        //如果type==2，只出现猜你想问
        if (Objects.equals(type, 2)) {
            this.userTodayRecommendMaterialIndex = 1;
            return;
        }

        //4，5循环
        if (this.userTodayRecommendMaterialIndex >= 5) {
            this.userTodayRecommendMaterialIndex = 4;
            return;
        }
        //1,2,3,4,5递增
        this.userTodayRecommendMaterialIndex++;
    }

    public List<String> getHasExposureContentIds() {
        if (CollectionUtils.isEmpty(hasExposureContentIds)) {
            hasExposureContentIds = new ArrayList<>();
        }
        return hasExposureContentIds;
    }

    public void addHasExposureContentIds(String contentId) {
        if (CollectionUtils.isEmpty(hasExposureContentIds)) {
            this.hasExposureContentIds = new ArrayList<>();
        }
        this.hasExposureContentIds.add(contentId);
    }
}
