package cn.iocoder.yudao.module.env.service.agent;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 智能助手的附件文本解析器
 * 作用：把上传的 Word(.docx) / Excel(.xlsx/.xls) / csv / txt 转成纯文本，交模型分析
 * 约束：Excel 每个工作表最多取前 200 行、30 列；最终文本截断到 MAX_FILE_CHARS 字，避免撑爆上下文
 */
@Slf4j
@Component
public class EnvAgentFileParser {

    /** 供模型分析的文本最大字符数（超出部分截断） */
    public static final int MAX_FILE_CHARS = 12000;
    /** Excel 单个工作表最多解析行数 */
    private static final int MAX_EXCEL_ROWS = 200;
    /** Excel 每行最多解析列数 */
    private static final int MAX_EXCEL_COLS = 30;
    /** Word 表格最多解析行数 */
    private static final int MAX_DOC_TABLE_ROWS = 100;

    /**
     * 解析结果：截断后的文本、原始字符数、是否发生截断
     */
    public record ParsedFile(String content, int charCount, boolean truncated) {
    }

    /**
     * 作用：按文件类型解析为文本
     *
     * @param fileType 小写扩展名：docx / xlsx / xls / csv / txt
     * @param bytes    文件字节
     * @return 解析结果；格式不支持或内容为空时抛 IllegalArgumentException（消息可直接给用户看）
     */
    public ParsedFile parse(String fileType, byte[] bytes) {
        try {
            return switch (fileType) {
                case "docx" -> buildResult(parseDocx(bytes));
                case "xlsx", "xls" -> buildResult(parseExcel(bytes));
                case "csv", "txt" -> buildResult(decodeText(bytes));
                default -> throw new IllegalArgumentException("不支持的文件类型：" + fileType);
            };
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            // 文件损坏、加密、非真实格式等统一转为可读提示
            log.warn("[parse][文件解析失败，类型={}]", fileType, e);
            throw new IllegalArgumentException("文件解析失败，请确认文件未损坏且格式为 ." + fileType);
        }
    }

    /** 作用：解析 .docx，按文档顺序拼接段落与表格文本 */
    private static String parseDocx(byte[] bytes) throws Exception {
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            StringBuilder sb = new StringBuilder();
            for (IBodyElement element : doc.getBodyElements()) {
                if (element instanceof XWPFParagraph paragraph) {
                    String text = paragraph.getText();
                    if (StrUtil.isNotBlank(text)) {
                        sb.append(text).append('\n');
                    }
                } else if (element instanceof XWPFTable table) {
                    // 表格按行转成 "单元格 | 单元格" 文本，便于模型理解列结构
                    List<XWPFTableRow> rows = table.getRows();
                    int limit = Math.min(rows.size(), MAX_DOC_TABLE_ROWS);
                    for (int r = 0; r < limit; r++) {
                        List<String> cells = new ArrayList<>();
                        for (XWPFTableCell cell : rows.get(r).getTableCells()) {
                            cells.add(StrUtil.trimToEmpty(cell.getText()).replaceAll("\\s+", " "));
                        }
                        sb.append(String.join(" | ", cells)).append('\n');
                    }
                    if (rows.size() > MAX_DOC_TABLE_ROWS) {
                        sb.append("（该表格超过 ").append(MAX_DOC_TABLE_ROWS).append(" 行，仅解析前 ")
                                .append(MAX_DOC_TABLE_ROWS).append(" 行）\n");
                    }
                }
            }
            return sb.toString();
        }
    }

    /** 作用：解析 .xlsx/.xls，把每个工作表转成 "列1 | 列2" 的逐行文本 */
    private static String parseExcel(byte[] bytes) throws Exception {
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
            DataFormatter formatter = new DataFormatter();
            StringBuilder sb = new StringBuilder("以下为 Excel 表格文本，每行用 | 分隔各列，首行通常是表头：\n");
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                sb.append("【工作表：").append(sheet.getSheetName()).append("】\n");
                int lastRow = sheet.getLastRowNum();
                int rowLimit = Math.min(lastRow, MAX_EXCEL_ROWS - 1);
                for (int r = 0; r <= rowLimit; r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) {
                        continue;
                    }
                    List<String> cells = new ArrayList<>();
                    int lastCell = Math.min(row.getLastCellNum(), MAX_EXCEL_COLS);
                    for (int c = 0; c < lastCell; c++) {
                        cells.add(StrUtil.trimToEmpty(formatter.formatCellValue(row.getCell(c))).replaceAll("\\s+", " "));
                    }
                    sb.append(String.join(" | ", cells)).append('\n');
                }
                if (lastRow + 1 > MAX_EXCEL_ROWS) {
                    sb.append("（该工作表共 ").append(lastRow + 1).append(" 行，仅解析前 ")
                            .append(MAX_EXCEL_ROWS).append(" 行）\n");
                }
            }
            return sb.toString();
        }
    }

    /** 作用：解码 csv/txt 文本，UTF-8 乱码时回退 GBK，并去掉 BOM */
    private static String decodeText(byte[] bytes) {
        String text = new String(bytes, StandardCharsets.UTF_8);
        if (text.indexOf('\uFFFD') >= 0) {
            text = new String(bytes, Charset.forName("GBK"));
        }
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        return text;
    }

    /** 作用：统一收口——空内容报错、超长截断到 MAX_FILE_CHARS */
    private static ParsedFile buildResult(String rawText) {
        String text = rawText.strip();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("文件内容为空或无法解析");
        }
        int charCount = text.length();
        boolean truncated = charCount > MAX_FILE_CHARS;
        return new ParsedFile(truncated ? text.substring(0, MAX_FILE_CHARS) : text, charCount, truncated);
    }

}
