package com.jd.newnethp.diag.front.center.service.rpc.product.param;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author houkaifan.1
 * @description: VODSercice返回值dto
 * @date 2025/09/11 20:51
 */
@Data
public class VideoMarkResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 结果代码 0：成功 1：失败 2：转码未完成
     */
    private Integer code;

    /**
     * 结果说明，成功返回success，失败返回失败原因
     */
    private String mess;

    /**
     * 打点信息对象集合
     */
    private List<VideoMark> list;

    /**
     * 视频时长（单位：秒）
     */
    private Integer duration;

    /**
     * 视频封面图片地址
     */
    private String imageUrl;

    /**
     * 播放地址
     */
    private String playUrl;

    /**
     * 其他相关信息
     * key 说明：
     * trailerPlayUrl（片尾播放地址）
     * trailerDuration（片尾时长）
     * trailerImgUrl（片尾封面图地址）
     * vwidth 宽
     * vheight 高
     */
    private Map<String, String> extInfo;

    @Data
    public static class VideoMark implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 打点时间（精确到秒）
         */
        private Integer startTime;

        /**
         * 标识内容
         */
        private String mark;
    }
}
