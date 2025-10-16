package com.jd.newnethp.diag.front.center.service.patient.im.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.FileService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.cps.center.export.dto.textLink.KeywordEntryDTO;
import com.jd.newnethp.cps.center.export.dto.textLink.WordInfoDto;
import com.jd.newnethp.cps.center.export.service.textlink.WordLinkExportService;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.im.dto.WordInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.im.param.SentenceInfoParam;
import com.jd.newnethp.diag.front.center.export.patient.im.param.SentenceParam;
import com.jd.newnethp.diag.front.center.service.patient.im.LinkWordService;
import com.jd.newnethp.diag.man.center.export.WordLinkExport;
import com.jd.newnethp.in.diag.export.im.ThesaurusExport;
import org.lionsoul.jcseg.IWord;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文字链相关服务
 *
 * @author madekai
 * @date 2020-04-08 19:03
 */
@Service
public class LinkWordServiceImpl implements LinkWordService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private ThesaurusExport thesaurusExport;

    @Resource
    private FileService fileService;

    @Resource
    private WordLinkExport wordLinkExport;

    @Resource
    private WordLinkExportService wordLinkExportService;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Map<String, List<WordInfoDTO>> getLinkWord(SentenceInfoParam sentenceInfoParam) {
        logger.info("LinkWordServiceImpl-->getLinkWord sentenceList:{}", JsonUtil.toJSONString(sentenceInfoParam));
        Result<Map<String, List<WordInfoDto>>> linkWord = wordLinkExportService.getLinkWord(coverCpsSentenceInfoParam(sentenceInfoParam));
        logger.info("LinkWordServiceImpl-->getLinkWord result:{}", JsonUtil.toJSONString(linkWord));
        if (linkWord == null || !BusinessErrorCode.SUCCESS.getCode().equals(linkWord.getCode()) || null == linkWord.getData()) {
            return null;
        }
        Map<String, List<WordInfoDTO>> resultMap = new HashMap<>();
        List<WordInfoDTO> list = null;
        WordInfoDTO wordInfoDTO = null;
        for (Map.Entry<String, List<WordInfoDto>> map :linkWord.getData().entrySet()){
            list = new ArrayList<>();
            if (!CollectionUtils.isEmpty(map.getValue())){
                for (WordInfoDto dto : map.getValue()) {
                    wordInfoDTO = new WordInfoDTO();
                    BeanUtil.copyProperties(dto,wordInfoDTO);
                    list.add(wordInfoDTO);
                }
            }
            resultMap.put(map.getKey(),list);
        }
        return resultMap;

        //sentenceList转Map，用于分词
       /* Map<String, String> sentenceMap = sentenceListToMap(sentenceInfoParam.getSentenceParams());
        logger.info("LinkWordServiceImpl-->getLinkWord sentenceMap:{}", JsonUtil.toJSONString(sentenceMap));
        Map<String, List<IWord>> sentenceWordMap = JcSegHelper.tokenizerSegs(sentenceMap);
        logger.info("LinkWordServiceImpl-->getLinkWord sentenceWordMap:{}", JsonUtil.toJSONString(sentenceWordMap));
        if(sentenceWordMap == null || sentenceWordMap.isEmpty()){
            return null;
        }

        //sentenceWordMap转list,用于查询词的详细信息
        List<String> wordList = sentenceWordMapToList(sentenceWordMap);
        logger.info("LinkWordServiceImpl-->queryKeyWordEntryByWords wordList:{}", JsonUtil.toJSONString(wordList));
        //Result<List<KeywordEntryDTO>> result = wordLinkExport.queryKeyWordEntryByWords(wordList);
        KeyWordEntryParam keyWordEntryParam = new KeyWordEntryParam();
        keyWordEntryParam.setWordList(wordList);
        keyWordEntryParam.setClientType(sentenceInfoParam.getClientType());
        Result<List<KeywordEntryDTO>> result = wordLinkExportService.queryKeyWordEntryByWords(keyWordEntryParam);
        logger.info("LinkWordServiceImpl-->queryKeyWordEntryByWords result:{}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) || CollectionUtil.isEmpty(result.getData())) {
            return null;
        }
        //wordInfoList转Map，用于构建返回结果
        Map<String, WordInfoDTO> wordInfoMap = wordInfoListToMap(result.getData());
        //构建返回结果
        return buildResultMap(sentenceWordMap, wordInfoMap);*/
    }


    private com.jd.newnethp.cps.center.export.dto.wordLink.SentenceInfoParam coverCpsSentenceInfoParam(SentenceInfoParam sentenceInfoParam){
        com.jd.newnethp.cps.center.export.dto.wordLink.SentenceInfoParam param = new com.jd.newnethp.cps.center.export.dto.wordLink.SentenceInfoParam();
        BeanUtil.copyProperties(sentenceInfoParam,param);
        List<com.jd.newnethp.cps.center.export.dto.wordLink.SentenceParam> list = new ArrayList<>();
        com.jd.newnethp.cps.center.export.dto.wordLink.SentenceParam paramTemp = null;
        for (SentenceParam sentenceParam : sentenceInfoParam.getSentenceParams()){
            paramTemp = new com.jd.newnethp.cps.center.export.dto.wordLink.SentenceParam();
            BeanUtil.copyProperties(sentenceParam,paramTemp);
            list.add(paramTemp);
        }
        param.setSentenceParams(list);
        return param;
    }

    @Override
    public void getLexiconFiles(String fileId) throws IOException {
        logger.info("LinkWordServiceImpl-->downloadLexiconFile fileId:{}", fileId);
        ClassPathResource classPathResource = new ClassPathResource("lexicon/lex-linkword.lex");
        File file = classPathResource.getFile();
        logger.info("LinkWordServiceImpl-->downloadLexiconFile ---->start");
        fileService.downFile(fileId, file);
        logger.info("LinkWordServiceImpl-->downloadLexiconFile ---->end");
    }

    private WordInfoDTO convertWordInfoDTO(KeywordEntryDTO dto){
        WordInfoDTO result = new WordInfoDTO();
        if(null != dto){
            result.setId(dto.getId());
            result.setWord(dto.getWord());
            result.setWordType(dto.getEntryAttr());
            //result.setExtendData(JsonUtil.toJSONString(dto));
            result.setActivityUrl(dto.getActivityUrl());
        }
        return result;
    }
    private Map<String, String> sentenceListToMap(List<SentenceParam> sentenceList) {
        Map<String, String> sentenceMap = new HashMap<>(sentenceList.size());
        for (SentenceParam sentenceParam : sentenceList) {
            if (StringUtil.hasBlank(sentenceParam.getMsgId(), sentenceParam.getSentence())) {
                continue;
            }
            //判断过滤词
            String wordExclusion = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,"wordExclusion");
            if (StringUtil.isNotEmpty(wordExclusion)){
                String[] exclusions = wordExclusion.split(",");
                Boolean isContinue = false;
                for (String exclusion : exclusions){
                    if (sentenceParam.getSentence().contains(exclusion)){
                        isContinue = true;
                        break;
                    }
                }
                if (isContinue){
                    continue;
                }
            }
            //判断否定词
            /*if (sentenceParam.getSentence().contains("不") || sentenceParam.getSentence().contains("没") || sentenceParam.getSentence().contains("无")) {
                continue;
            }*/
            sentenceMap.put(sentenceParam.getMsgId(), sentenceParam.getSentence());
        }
        return sentenceMap;
    }

    private List<String> sentenceWordMapToList(Map<String, List<IWord>> sentenceWordMap) {
        List<String> wordList = new ArrayList<>();
        for (Map.Entry<String, List<IWord>> wordEntry : sentenceWordMap.entrySet()) {
            for (IWord word : wordEntry.getValue()) {
                if (!wordList.contains(word.getValue())) {
                    wordList.add(word.getValue());
                }
            }
        }
        return wordList;
    }

    private Map<String, WordInfoDTO> wordInfoListToMap(List<KeywordEntryDTO> wordInfoList) {
        Map<String, WordInfoDTO> wordInfoMap = new HashMap<>(wordInfoList.size());
        for (KeywordEntryDTO keywordEntryDTO : wordInfoList) {
            WordInfoDTO wordInfoDTO = convertWordInfoDTO(keywordEntryDTO);
            wordInfoMap.put(keywordEntryDTO.getWord(), wordInfoDTO);
        }
        return wordInfoMap;
    }

    private Map<String, List<WordInfoDTO>> buildResultMap(Map<String, List<IWord>> sentenceWordMap, Map<String, WordInfoDTO> wordInfoMap) {
        Map<String, List<WordInfoDTO>> resultMap = new HashMap<>(sentenceWordMap.size());
        for (Map.Entry<String, List<IWord>> sentenceWordEntry : sentenceWordMap.entrySet()) {
            List<WordInfoDTO> sentenceWordList = new ArrayList<>();
            for (IWord word : sentenceWordEntry.getValue()) {
                WordInfoDTO wordInfoDTO = wordInfoMap.get(word.getValue());
                if(wordInfoDTO != null){
                    sentenceWordList.add(wordInfoDTO);
                }
            }
            if(CollectionUtil.isNotEmpty(sentenceWordList)){
                resultMap.put(sentenceWordEntry.getKey(), sentenceWordList);
            }
        }
        return resultMap;
    }

    public static void main(String[] args) {
        SentenceInfoParam sentenceInfoParam = new SentenceInfoParam();
        List<SentenceParam> list = new ArrayList<>();
        SentenceParam param = new SentenceParam();
        param.setMsgId("leoslfie");
        list.add(param);
        sentenceInfoParam.setSentenceParams(list);

        com.jd.newnethp.cps.center.export.dto.wordLink.SentenceInfoParam infoParam = new com.jd.newnethp.cps.center.export.dto.wordLink.SentenceInfoParam();
        BeanUtil.copyProperties(sentenceInfoParam,infoParam);
        System.out.println(JsonUtil.toJSONString(infoParam));
    }
}
