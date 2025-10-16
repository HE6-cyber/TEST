package com.jd.newnethp.diag.front.center.service.rpc.product.impl;


import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.product.VODServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.param.VideoMarkResultDTO;
import com.jd.ump.profiler.CallerInfo;
import com.jd.vd.api.bean.VideoMark;
import com.jd.vd.api.bean.VideoMarkCPlusResult;
import com.jd.vd.api.bean.VideoMarkResult;
import com.jd.vd.api.service.VODService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author houkaifan.1
 * @description: 视频中台接口
 * @date 2025/09/11 20:50
 */

@Slf4j
@Service
public class VODServiceRpcImpl implements VODServiceRpc {
    @Autowired
    private VODService vodService;

    @Override
    public VideoMarkResultDTO getVideoPlayInfoByTrafficForCPlus(String vid) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.product.impl.VODServiceRpcImpl.getVideoPlayInfoByTrafficForCPlus");
        try {
            Map<String, String> request = new HashMap<>();
            request.put("vid", vid);
            request.put("type", "1");
            request.put("sharpness", "high");
            log.info("VODServiceRpcImpl-->getVideoPlayInfoByTrafficForCPlus-->request:{}", JsonUtil.toJSONString(request));
            VideoMarkCPlusResult result = vodService.getVideoPlayInfoByTrafficForCPlus(request);
            log.info("VODServiceRpcImpl-->getVideoPlayInfoByTrafficForCPlus-->result:{}", JsonUtil.toJSONString(result));
            if (result == null || result.getCode() != 0) {
                throw new RuntimeException("vodService.getVideoPlayInfoByTrafficForCPlus 接口请求异常");
            }
            VideoMarkResultDTO dto = getVideoMarkResultDTO(result);
            return dto;
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            log.error("VODServiceRpcImpl -> getVideoPlayInfoByTrafficForCPlus, vid:{}", JsonUtil.toJSONString(vid), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    public VideoMarkResultDTO getVideoPlayInfoByTraffic(Long vid) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.product.impl.VODServiceRpcImpl.getVideoPlayInfoByTraffic");
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("vid", vid);
            request.put("type", "1");
            request.put("sharpness", "high");
            log.info("VODServiceRpcImpl-->getVideoPlayInfoByTraffic-->request:{}", JsonUtil.toJSONString(request));
            VideoMarkResult result = vodService.getVideoPlayInfoByTraffic(request);
            log.info("VODServiceRpcImpl-->getVideoPlayInfoByTraffic-->result:{}", JsonUtil.toJSONString(result));
            if (result == null || result.getCode() != 0) {
                throw new RuntimeException("vodService.getVideoPlayInfoByTraffic 接口请求异常");
            }
            VideoMarkResultDTO dto = getVideoMarkResultDTO(result);
            return dto;
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            log.error("VODServiceRpcImpl -> getVideoPlayInfoByTraffic, vid:{}", JsonUtil.toJSONString(vid), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    private static @NotNull VideoMarkResultDTO getVideoMarkResultDTO(VideoMarkCPlusResult result) {
        VideoMarkResultDTO dto = new VideoMarkResultDTO();
        dto.setCode(result.getCode());
        dto.setMess(result.getMess());
        dto.setDuration(result.getDuration());
        dto.setImageUrl(result.getImageUrl());
        dto.setPlayUrl(result.getPlayUrl());
        dto.setExtInfo(result.getExtInfo());
        List<VideoMarkResultDTO.VideoMark> videoMarks = Collections.emptyList();
        List<VideoMark> markList = result.getVideoMarkList();
        if (markList != null && !markList.isEmpty()) {
            videoMarks = new ArrayList<>(markList.size());
            for (VideoMark videoMark : markList) {
                VideoMarkResultDTO.VideoMark mark = new VideoMarkResultDTO.VideoMark();
                mark.setStartTime(videoMark.getStartTime());
                mark.setMark(videoMark.getMark());
                videoMarks.add(mark);
            }
        }
        dto.setList(videoMarks);
        return dto;
    }

    private static @NotNull VideoMarkResultDTO getVideoMarkResultDTO(VideoMarkResult result) {
        VideoMarkResultDTO dto = new VideoMarkResultDTO();
        dto.setCode(result.getCode());
        dto.setMess(result.getMess());
        dto.setDuration(result.getDuration());
        dto.setImageUrl(result.getImageUrl());
        dto.setPlayUrl(result.getPlayUrl());
        return dto;
    }

}
