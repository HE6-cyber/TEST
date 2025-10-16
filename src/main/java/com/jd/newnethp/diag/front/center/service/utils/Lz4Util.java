package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.util.EncodeUtil;
import net.jpountz.lz4.LZ4Compressor;
import net.jpountz.lz4.LZ4Factory;
import net.jpountz.lz4.LZ4FastDecompressor;

/**
 * lz4压缩工具
 *
 * @author zhangyafeng1
 * @date 2025-06-30 20:25
 */
public class Lz4Util {

    private static final LZ4Compressor COMPRESSOR_HIGH = LZ4Factory.fastestInstance().highCompressor(35);
    private static final LZ4FastDecompressor DECOMPRESSOR = LZ4Factory.fastestInstance().fastDecompressor();

    /**
     * 压缩
     *
     * @param input
     * @return
     */
    public static String compressHigh(String input) {
        byte[] src = EncodeUtil.decodeHex(input);
        int maxCompressedLength = COMPRESSOR_HIGH.maxCompressedLength(src.length);
        byte[] compressed = new byte[maxCompressedLength];
        COMPRESSOR_HIGH.compress(src, 0, src.length, compressed, 0);
        return EncodeUtil.encodeBase64(compressed) + "_" + src.length;
    }

    /**
     * 解压
     *
     * @param input
     * @return
     */
    public static String decompress(String input) {
        String[] arr = input.split("_");
        // 将Base64编码的字符串解码为字节数组
        byte[] compressed = EncodeUtil.decodeBase64(arr[0]);
        byte[] restored = new byte[Integer.parseInt(arr[1])];
        DECOMPRESSOR.decompress(compressed, restored);
        return EncodeUtil.encodeHex(restored);
    }
}
