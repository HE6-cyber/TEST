package com.jd.newnethp.diag.front.center.script.screen;

import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @Classname ScreenMiddlePageVega
 * @Description 检测工具-中间页脚
 * @author gaoyanguo3
 * @date
 */
public class ScreenMiddlePageVega extends SingletonScript {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;


    /**
     * 角色姓名map
     */
    private final static Map<Integer, String> roleNameMap = new HashMap(5);
    /**
     * 角色描述map
     */
    private final static Map<Integer, String>  roleDescInfo = new HashMap(5);

    /**
     * 描述
     */
    private final static List<Map<String, String>> functionInfo = new ArrayList<>(3);


    private final static String   buttonText = "开启聊天";

    private final static String   title = "AI心理陪伴";

    private final static String   immersionTitle = "\u200E";


    /**
     * 整体背景图
     */
    private final static String   backGroundUrl="https://img13.360buyimg.com/imagetools/jfs/t1/159084/25/43212/187039/65f3ecdcFe9fcb28f/0bb69efd6493570d.png";
    /**
     * 机器人背景
     */
    private final static String   botGroundUrl="https://img10.360buyimg.com/imagetools/jfs/t1/200432/4/40951/15200/65f41140Faf1bb4f7/29e221940fc55236.png";
    /**
     * title背景
     */
    private final static String   titleGroundUrl="https://img11.360buyimg.com/imagetools/jfs/t1/133581/26/42471/4282/65f3f2a0F2b74c159/ca20b34d8bf37dc7.png";

    /**
     * 角色和卡片的map
     */
    private final static Map<Integer, String> roleCardMinImgMap = new HashMap(5);



    private final static String choseRoleText= "选择你心仪的聊愈师，开启聊天吧～";

    /**
     * 角色和卡片的map
     */
    private final static Map<Integer, Boolean> roleDefaultMap = new HashMap(5);

    /**
     * 角色和卡片的map
     */
    private final static Map<Integer, String> roleCardBigImgMap = new HashMap(5);

    /**
     * 角色和卡片的map
     */
    private final static Map<Integer, String> roleIconMap = new HashMap(5);

    /**
     * 角色和卡片的map
     */
    private final static Map<Integer, String> roleTextMap = new HashMap(5);
    /**
     * 展示的评价信息
     */
    private final static List<Map<String,Object>>  evaInfoMapList = new ArrayList<>(5);

    /**
     * 评价+icon
     */
    private final static Map<Integer, String> evaIconMap = new HashMap(5);
    /**
     * 评价+描述
     */
    private final static Map<Integer, String> evaDescMap = new HashMap(5);

    static {
        roleNameMap.put(1, "悦悦");
        roleNameMap.put(2, "晓可");
        roleNameMap.put(3, "Joyee");
        roleNameMap.put(4, "江涛");
        roleNameMap.put(5, "和君");
    }

    static {
        roleIconMap.put(1, "https://img12.360buyimg.com/imagetools/jfs/t1/186072/14/42634/1121/65f3f2a0Fbe64495e/b7c2b6d7ddd0a2f2.png");
        roleIconMap.put(2, "https://img12.360buyimg.com/imagetools/jfs/t1/186072/14/42634/1121/65f3f2a0Fbe64495e/b7c2b6d7ddd0a2f2.png");
        roleIconMap.put(3, "https://img12.360buyimg.com/imagetools/jfs/t1/186072/14/42634/1121/65f3f2a0Fbe64495e/b7c2b6d7ddd0a2f2.png");
        roleIconMap.put(4, "https://img12.360buyimg.com/imagetools/jfs/t1/186072/14/42634/1121/65f3f2a0Fbe64495e/b7c2b6d7ddd0a2f2.png");
        roleIconMap.put(5, "https://img12.360buyimg.com/imagetools/jfs/t1/186072/14/42634/1121/65f3f2a0Fbe64495e/b7c2b6d7ddd0a2f2.png");
    }

    static {
        roleTextMap.put(1, "hi,我是悦悦");
        roleTextMap.put(2, "hi,我是晓可");
        roleTextMap.put(3, "hi,我是Joyee");
        roleTextMap.put(4, "hi,我是江涛");
        roleTextMap.put(5, "hi,我是和君");
    }

    static {
        roleCardMinImgMap.put(1, "https://img13.360buyimg.com/imagetools/jfs/t1/179705/25/43216/5268/65f3ecddF3816188b/f93aeec7ba3a807a.png");
        roleCardMinImgMap.put(2, "https://img14.360buyimg.com/imagetools/jfs/t1/195537/17/42953/5326/65f3ecdcF96403a4d/8512e4cbaef5ad38.png");
        roleCardMinImgMap.put(3, "https://img11.360buyimg.com/imagetools/jfs/t1/171981/15/43215/7782/65f3ecdcFd4c138af/4b074912914ec936.png");
        roleCardMinImgMap.put(4, "https://img10.360buyimg.com/imagetools/jfs/t1/224139/1/14888/4237/65f3ecddFcfb7c078/d6bbf745d146efd2.png");
        roleCardMinImgMap.put(5, "https://img13.360buyimg.com/imagetools/jfs/t1/91494/18/43665/4324/65f3ecdcF1563b5b7/0398d797d58cbefa.png");
    }

    static {
        roleCardBigImgMap.put(1, "https://img12.360buyimg.com/imagetools/jfs/t1/110218/20/26847/79920/65f3edceFbc5a2b3f/8af0ace873e3cad2.png");
        roleCardBigImgMap.put(2, "https://img14.360buyimg.com/imagetools/jfs/t1/155755/15/42085/83522/65f3edceF0125ee5a/fd67f448d3b71334.png");
        roleCardBigImgMap.put(3, "https://img13.360buyimg.com/imagetools/jfs/t1/240661/21/5763/71724/65f3edceF4be9535e/a7a586c22aafbebf.png");
        roleCardBigImgMap.put(4, "https://img12.360buyimg.com/imagetools/jfs/t1/228076/35/14838/67504/65f3edceFc7b34cd1/d87c7ce2fbb6e68f.png");
        roleCardBigImgMap.put(5, "https://img11.360buyimg.com/imagetools/jfs/t1/213355/30/38110/63712/65f3edceF8cef63fe/e11ff3deb5ff29ed.png");
    }


    static {
        roleDescInfo.put(1, "您的所有心事都可以跟我分享哦～");
        roleDescInfo.put(2, "您的所有心事都可以跟我分享哦～");
        roleDescInfo.put(3, "您的所有心事都可以跟我分享哦～");
        roleDescInfo.put(4, "您的所有心事都可以跟我分享哦～");
        roleDescInfo.put(5, "您的所有心事都可以跟我分享哦～");
    }

    static {
        roleDefaultMap.put(1, false);
        roleDefaultMap.put(2, false);
        roleDefaultMap.put(3, true);
        roleDefaultMap.put(4, false);
        roleDefaultMap.put(5, false);
    }



    static {
        Map<String,String> map1 =new HashMap<>();
        map1.put( "icon","https://img14.360buyimg.com/imagetools/jfs/t1/234181/35/13442/575/65f3ee2aF94421271/a6008d26599aaf82.png" );
        map1.put( "desc","陪伴/倾诉/治愈" );
        functionInfo.add( map1 );
        Map<String,String> map2 =new HashMap<>();
        map2.put( "icon","https://img14.360buyimg.com/imagetools/jfs/t1/234181/35/13442/575/65f3ee2aF94421271/a6008d26599aaf82.png" );
        map2.put( "desc","每天三次免费" );
        functionInfo.add( map2 );
        Map<String,String> map3 =new HashMap<>();
        map3.put( "icon","https://img14.360buyimg.com/imagetools/jfs/t1/234181/35/13442/575/65f3ee2aF94421271/a6008d26599aaf82.png" );
        map3.put( "desc","全程隐私保护" );
        functionInfo.add( map3 );
    }

    static {
        evaIconMap.put( 1,"https://img11.360buyimg.com/imagetools/jfs/t1/223612/38/28983/14299/65f3f2a2F18bbf53d/e20cc906eb47c0df.jpg" );
        evaIconMap.put( 2,"https://img14.360buyimg.com/imagetools/jfs/t1/188642/17/42522/32132/65f3f2a1Ff76c9944/b2207b06c6dc3ea3.jpg" );
        evaIconMap.put( 3,"https://img13.360buyimg.com/imagetools/jfs/t1/159918/4/43228/26374/65f3f2a1Fa96cb96b/e679e4fcf50b6b0e.jpg" );
        evaIconMap.put( 4,"https://img10.360buyimg.com/imagetools/jfs/t1/163437/18/42153/22408/65f3f2a1Fb87682d7/5318a8cc67cfa6a0.jpg" );
        evaIconMap.put( 5,"https://img14.360buyimg.com/imagetools/jfs/t1/233776/37/13282/28064/65f3f2a1Fc2d10d47/644a1e1b1f548ab7.jpg" );
        evaIconMap.put( 6,"https://img14.360buyimg.com/imagetools/jfs/t1/200174/35/40469/45679/65f3f2a1F19024175/5dbf8973ca3883aa.jpg" );
        evaIconMap.put( 7,"https://img11.360buyimg.com/imagetools/jfs/t1/99612/1/48764/29253/65f3f2a0F31faa25a/945c31051374338c.jpg" );
        evaIconMap.put( 8,"https://img13.360buyimg.com/imagetools/jfs/t1/225033/40/14492/28055/65f3f2a0F79f30bc5/c1d0ad80ec2fe302.jpg" );
    }

    static {
        evaDescMap.put( 1,"没想到ta像我朋友一样" );
        evaDescMap.put( 2,"能理解我的焦虑，给我出乎意料的建议指导" );
        evaDescMap.put( 3,"非常满意，解决了我的困扰" );
        evaDescMap.put( 4,"站在我的角度，我应关注自己，我是最重要的" );
        evaDescMap.put( 5,"最近在准备期末考试，压力很大，和天天聊完感觉好多了" );
        evaDescMap.put( 6,"刚分手太难过了，感谢天天的陪伴，给了我很多支持" );
        evaDescMap.put( 7,"ta给了我很多指导，感觉她是最了解我的人！" );
        evaDescMap.put( 8,"非常人性化，每次都感觉被治愈了！" );
    }

    static {
        evaDescMap.forEach( (k,v)->{
            Map<String,Object> map =new HashMap<>();
            map.put( "icon",evaIconMap.get( k ) );
            map.put( "desc",evaDescMap.get( k ) );
            evaInfoMapList.add( map );
        } );
    }




    @Override
    public Object run(Binding binding) {
        logger.info("ScreenMiddlePageVega-->start execute");
        try {
            String  userPin = (String) binding.getVariable("userPin");
            Long  screenItemId = (Long) binding.getVariable("screenItemId");
            Map<String,Object> resultMap = new HashMap<>(32);
            resultMap.put( "evaInfoList",evaInfoMapList );
            resultMap.put( "functionInfo",functionInfo );
            List<Map<String,Object>> roleCardList = new ArrayList<>();
            roleNameMap.forEach( (k,v)->{
                Map<String,Object> map =new HashMap<>();
                map.put( "role",k );
                map.put( "roleName",v );
                map.put( "roleMinImg", roleCardMinImgMap.get( k ));
                map.put( "roleBigImg", roleCardBigImgMap.get( k ));
                map.put( "defaultSelect", roleDefaultMap.get( k ));
                map.put( "choseRoleText", choseRoleText);
                map.put( "icon", roleIconMap.get( k ));
                map.put( "roleText", roleTextMap.get( k ));
                map.put( "roleDesc",roleDescInfo.get(k) );
                roleCardList.add( map );
            } );
            resultMap.put( "roleCardList",roleCardList );
            resultMap.put( "buttonText",buttonText );
            resultMap.put( "backGroundUrl",backGroundUrl );
            resultMap.put( "botGroundUrl",botGroundUrl );
            resultMap.put( "titleGroundUrl",titleGroundUrl );

            resultMap.put( "title",title );

            resultMap.put( "immersionTitle",immersionTitle );


            // 查询历史记录
            ScreenRecordPageParam param2 = new ScreenRecordPageParam();
            param2.setUserPin(userPin);
            param2.setScreenItemIds( Lists.newArrayList(screenItemId));
            param2.setIndex(1);
            param2.setPageSize(1);
            Pagination<ScreenRecordDTO> screenRecordDTOPagination = this.screenToolExportRpc.pageListScreenRecord( param2 );
            if (Objects.isNull(screenRecordDTOPagination) || CollectionUtil.isEmpty( screenRecordDTOPagination.getData() )){
                resultMap.put( "stay",true );
            }else {
                resultMap.put( "stay",false );
            }
            return resultMap;
        } catch (Exception e) {
            logger.error("ScreenMiddlePageVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENDETAILTITLEVEGA_ERROR, String.format("ScreenMiddlePageVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }





}
