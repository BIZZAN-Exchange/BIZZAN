package com.bizzan.bitrade.util;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import com.bizzan.bitrade.service.LocaleMessageSourceService;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.List;

public class FileUtil<E> {
    @Autowired
    private LocaleMessageSourceService msService;

    public  MessageResult exportExcel(HttpServletRequest request, HttpServletResponse response, List<E> list, String name) throws Exception{
        if(list.isEmpty()){
            return  MessageResult.error(-1,msService.getMessage(msService.getMessage("NO_DATA")));
        }
        String physicalPath = request.getSession().getServletContext().getRealPath("/")+"excel/";
        String fileName = physicalPath+name+".xlsx";
        File savefile = new File(physicalPath);
        if (!savefile.exists()) {
            savefile.mkdirs();
        }
        Workbook workbook = ExcelExportUtil.exportExcel(new ExportParams(), list.get(0).getClass(), list);
        FileOutputStream fos = new FileOutputStream(fileName);
        workbook.write(fos);
        fos.close();
        response.setContentType("multipart/form-data");
        response.setHeader("Content-Disposition", "attachment;filename="+name+".xlsx");
        response.setContentType("application/vnd.ms-excel;charset=utf-8");
        OutputStream out = response.getOutputStream();
        File file = new File(fileName);
        InputStream in = new FileInputStream(file);
        int data=in.read();
        while(data!=-1){
            out.write(data);
            data=in.read();
        }
        in.close();
        out.close();
        file.delete();
        return  MessageResult.success();
    }

    /**
     * MultipartFile 转 File
     *
     * @param file
     * @throws Exception
     */
    public static File multipartFileToFile(MultipartFile file) throws Exception {

        File toFile = null;
        if (file.equals("") || file.getSize() <= 0) {
            file = null;
        } else {
            InputStream ins = null;
            ins = file.getInputStream();
            // 使用安全的临时文件名，防止路径遍历
            String safeFileName = new File(file.getOriginalFilename()).getName();
            toFile = new File(System.getProperty("java.io.tmpdir"), safeFileName);
            inputStreamToFile(ins, toFile);
            ins.close();
        }
        return toFile;
    }

    //获取流文件
    private static void inputStreamToFile(InputStream ins, File file) {
        try {
            OutputStream os = new FileOutputStream(file);
            int bytesRead = 0;
            byte[] buffer = new byte[8192];
            while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.close();
            ins.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 删除本地临时文件
     * @param file
     */
    public static void deleteTempFile(File file) {
        if (file != null) {
            File del = new File(file.toURI());
            del.delete();
        }
    }

    /**
     * 获取文件头信息（魔数检查）
     * 用于验证文件的真实类型，防止文件扩展名伪造
     *
     * @param inputStream 文件输入流
     * @return 文件类型标识，如 "image/jpeg", "image/png" 等，失败返回 null
     * @throws Exception 读取失败时抛出异常
     */
    public static String getFileHeader(InputStream inputStream) throws Exception {
        if (inputStream == null) {
            return null;
        }
        
        byte[] header = new byte[16];
        int bytesRead = inputStream.read(header, 0, 16);
        
        if (bytesRead < 4) {
            return null;
        }
        
        // 转换为十六进制字符串
        StringBuilder hexString = new StringBuilder();
        for (int i = 0; i < bytesRead; i++) {
            String hex = Integer.toHexString(0xFF & header[i]);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        
        String magicNumber = hexString.toString().toUpperCase();
        
        // 常见图片格式的文件头魔数
        // JPEG: FF D8 FF
        if (magicNumber.startsWith("FFD8FF")) {
            return "image/jpeg";
        }
        // PNG: 89 50 4E 47
        else if (magicNumber.startsWith("89504E47")) {
            return "image/png";
        }
        // GIF: 47 49 46 38
        else if (magicNumber.startsWith("47494638")) {
            return "image/gif";
        }
        // BMP: 42 4D
        else if (magicNumber.startsWith("424D")) {
            return "image/bmp";
        }
        // ICO: 00 00 01 00
        else if (magicNumber.startsWith("00000100")) {
            return "image/x-icon";
        }
        // WEBP: 52 49 46 46 ... 57 45 42 50
        else if (magicNumber.startsWith("52494646") && magicNumber.length() > 16) {
            return "image/webp";
        }
        
        // 不是已知的图片格式
        return "unknown";
    }

}
