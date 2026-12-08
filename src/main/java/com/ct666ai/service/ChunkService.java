package com.ct666ai.service;

import com.ct666ai.dto.TextChunk;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChunkService {




    public List<TextChunk> splitText(
            String text,
            int chunkSize,
            int overlap) throws IllegalAccessException {

        // TODO 1：校验 text 不为空
        if(text==null||text.isBlank()){
            throw new IllegalAccessException("文本不能为空");
        }

        // TODO 2：校验 chunkSize 和 overlap 合法
        if(overlap <= 0 || chunkSize <= overlap){
            throw new IllegalAccessException("chunkSize和overlap非法");
        }


        List<TextChunk> chunks = new ArrayList<>();

        int start = 0;
        int index = 0;
        int end=0;

        while (start < text.length()) {

            // TODO 3：计算当前片段的结束位置

            int startAndEnd=Math.min((start+chunkSize),text.length());

            // TODO 4：使用 substring 截取文本
            String content=text.substring(start,startAndEnd);

            end=startAndEnd;

            // TODO 5：创建 TextChunk 并加入集合
            TextChunk textChunk = new TextChunk(index, start, end, content);

            index++;

            chunks.add(textChunk);

            // TODO 6：如果已经到达文本末尾，结束循环


            // TODO 7：计算下一个片段的起始位置
            start+=chunkSize-overlap;


            if (startAndEnd>=text.length()){
                break;
            }


        }

        return chunks;
    }
}