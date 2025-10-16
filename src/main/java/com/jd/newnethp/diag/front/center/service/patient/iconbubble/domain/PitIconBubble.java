package com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhuping32
 * @version 1.0.0
 * @Description 坑位icon汽泡
 * @createTime 2022年05月11日 15:28:00
 */
public class PitIconBubble implements Serializable {

    /**
     * 坑位id
     */
    private Integer pitId;

    /**
     * icon数组
     */
    private List<IconBubbleInfo> icons;

    public Integer getPitId() {
        return pitId;
    }

    public void setPitId(Integer pitId) {
        this.pitId = pitId;
    }

    public List<IconBubbleInfo> getIcons() {
        return icons;
    }

    public void setIcons(List<IconBubbleInfo> icons) {
        this.icons = icons;
    }
}
