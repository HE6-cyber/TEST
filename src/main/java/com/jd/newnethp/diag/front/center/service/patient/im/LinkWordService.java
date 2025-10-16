package com.jd.newnethp.diag.front.center.service.patient.im;

import com.jd.newnethp.diag.front.center.export.patient.im.dto.WordInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.im.param.SentenceInfoParam;
import com.jd.newnethp.diag.front.center.export.patient.im.param.SentenceParam;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 文字链相关服务
 *
 * @author madekai
 * @date 2020-04-08 18:43
 */
public interface LinkWordService {

    /**
     * 查询语句中的链接词
     *
     * @param sentenceInfoParam 语句
     * @return Map<String, List < WordInfoDTO>>
     */
    Map<String, List<WordInfoDTO>> getLinkWord(SentenceInfoParam sentenceInfoParam);

    /**
     * 获取词库文件
     */
    void getLexiconFiles(String fileId) throws IOException;

}
