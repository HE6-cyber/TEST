package com.jd.newnethp.diag.front.center.service.screenTool;

import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.RumorDTO;

import java.util.List;

public interface RobotGenerateContentService {

    /**
     * 生成辟谣的猜你追问
     * 先查缓存，如果有会直接返回；如果不存在则异步生成并返回null
     * @param rumor
     * @return
     */
    List<String> genRumorFollowupQuestion(RumorDTO rumor);

    /**
     * 生成内容（小贴士)猜你追问
     * 先查缓存，如果有会直接返回；如果不存在则异步生成并返回null
     * @param rumor
     * @return
     */
    List<String> genContentFollowupQuestion(ContentDTO contentDTO);
}
