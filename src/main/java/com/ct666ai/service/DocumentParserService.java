package com.ct666ai.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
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

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        fileName = fileName.toLowerCase(Locale.ROOT);

        if (!fileName.endsWith(".txt")
                && !fileName.endsWith(".md")
                    && !fileName.endsWith(".pdf")) {
            throw new IllegalArgumentException("仅支持pdf,TXT和Markdown文件");
        }

        String text=null;

        long maxSize = fileName.endsWith(".pdf")
                ? 512 * 1024L
                : 32 * 1024L;

        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件过大");
        }

        byte[] bytes = file.getBytes();

        if(fileName.endsWith(".txt")
                || fileName.endsWith(".md")){



            text = new String(
                    bytes,
                    StandardCharsets.UTF_8
            );

        }else if(fileName.endsWith(".pdf")){
            text=extractPdf(bytes);
            if (text.length() > 12000) {
                throw new IllegalArgumentException(
                        "PDF文本内容过长"
                );
            }
        }


        // TODO 5：读取字节并转换成 String


        // TODO 6：检查文本是否为空白，并返回文本
        if (text.isBlank()) {
            throw new IllegalArgumentException("文件内容不能为空");
        }
        return text;
    }

    private String extractPdf(byte[] bytes)
            throws IOException {

        try (PDDocument document = Loader.loadPDF(bytes)) {

            // TODO 1：检查 PDF 页数，最多允许10页
            if (document.getNumberOfPages()>10) {
                throw new IllegalArgumentException("最多允许10页");
            }
            // TODO 2：创建 PDFTextStripper
            PDFTextStripper stripper = new PDFTextStripper();


            // TODO 3：提取 PDF 文本
            String text = stripper.getText(document);


            // TODO 4：返回文本
            return  text;

        }
    }
}