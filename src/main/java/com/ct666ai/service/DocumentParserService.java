package com.ct666ai.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class DocumentParserService {

    public String extractText(MultipartFile file)
            throws IOException {

        // TODO 1：判断文件是否为空
        if(file.isEmpty())
            throw new IOException("文件为空");

        // TODO 2：检查文件大小，不超过32 KiB
        if(file.getSize()>32 * 1024)
            throw new IOException("文件过大");

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        fileName = fileName.toLowerCase(Locale.ROOT);

        if (!fileName.endsWith(".txt")
                && !fileName.endsWith(".md")) {
            throw new IllegalArgumentException("仅支持TXT和Markdown文件");
        }

        // TODO 5：读取字节并转换成 String
        byte[] bytes = file.getBytes();

        String text = new String(
                bytes,
                StandardCharsets.UTF_8
        );

        // TODO 6：检查文本是否为空白，并返回文本
        if (text.isBlank()) {
            throw new IllegalArgumentException("文件内容不能为空");
        }
        return text;
    }
}