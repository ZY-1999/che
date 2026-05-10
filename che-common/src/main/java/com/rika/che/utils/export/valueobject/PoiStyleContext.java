package com.rika.che.utils.export.valueobject;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import lombok.Getter;

@Getter
public class PoiStyleContext {

    public static final short STANDARD_FONT_SIZE = 10;
    private CellStyle timeStyle;
    private CellStyle dateTimeStyle;
    private CellStyle dayStyle;
    private CellStyle rightTitleStyle;
    private CellStyle leftTitleStyle;
    private CellStyle centerTitleStyle;
    private CellStyle priceStyle;
    private CellStyle generalStyle;
    private CellStyle numberStyle;
    private CellStyle percentStyle;
    private CellStyle percentWithSignStyle;
    private CellStyle percent3Style;
    private CellStyle integerPercentStyle;
    private CellStyle percent4Style;
    private CellStyle textPercentStyle;
    private CellStyle decimalStyle;
    private CellStyle decimal3Style;
    private CellStyle decimal4Style;
    private CellStyle decimal5Style;
    private CellStyle decimal16Style;
    private SXSSFWorkbook wb;

    public PoiStyleContext(SXSSFWorkbook wb) {
        this.wb = wb;
        generalStyle = getNormalStyle();
        timeStyle = normalStyle(wb.createDataFormat().getFormat("hh:mm:ss"));
        dateTimeStyle = normalStyle(wb.createDataFormat().getFormat("yyyy/MM/dd hh:mm:ss"));
        dayStyle = normalStyle(wb.createDataFormat().getFormat("yyyy/MM/dd"));
        priceStyle = normalStyle(wb.createDataFormat().getFormat("¥#,##0.00"));
        numberStyle = normalStyle(wb.createDataFormat().getFormat("0"));
        percentStyle = normalStyle(wb.createDataFormat().getFormat("0.00%"));
        percentWithSignStyle = normalStyle(wb.createDataFormat().getFormat("+0.00%;-#.00%;0.00%"));
        percent3Style = normalStyle(wb.createDataFormat().getFormat("0.000%"));
        integerPercentStyle = normalStyle(wb.createDataFormat().getFormat("0%"));
        percent4Style = normalStyle(wb.createDataFormat().getFormat("0.0000%"));
        textPercentStyle = normalStyle(wb.createDataFormat().getFormat("0.00\\%"));
        decimalStyle = normalStyle(wb.createDataFormat().getFormat("0.00"));
        decimal3Style = normalStyle(wb.createDataFormat().getFormat("0.000"));
        decimal4Style = normalStyle(wb.createDataFormat().getFormat("0.0000"));
        decimal5Style = normalStyle(wb.createDataFormat().getFormat("0.00000"));
        decimal16Style = normalStyle(wb.createDataFormat().getFormat("0.0000000000000000"));
        rightTitleStyle = getNormalStyle();
        rightTitleStyle.setAlignment(HorizontalAlignment.RIGHT);
        leftTitleStyle = getNormalStyle();
        leftTitleStyle.setAlignment(HorizontalAlignment.LEFT);
        centerTitleStyle = getNormalStyle();
        centerTitleStyle.setAlignment(HorizontalAlignment.CENTER);
    }

    public CellStyle copyStyleFrom(CellStyle cellStyle) {
        CellStyle generalStyle = getNormalStyle();
        generalStyle.cloneStyleFrom(cellStyle);
        return generalStyle;
    }

    public Font copyFont(Font sourceFont) {
        Font destFont = wb.createFont();
        destFont.setFontName(sourceFont.getFontName());
        destFont.setFontHeightInPoints(sourceFont.getFontHeightInPoints());
        destFont.setBold(sourceFont.getBold());
        return destFont;
    }

    private CellStyle normalStyle(short fmt) {
        CellStyle generalStyle = getNormalStyle();
        generalStyle.setDataFormat(fmt);
        return generalStyle;
    }

    private CellStyle getNormalStyle() {
        CellStyle generalStyle = wb.createCellStyle();
        generalStyle.setAlignment(HorizontalAlignment.RIGHT);
        generalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        Font font = wb.createFont();
        font.setFontHeightInPoints(STANDARD_FONT_SIZE);
        font.setFontName("Arial");
        generalStyle.setFont(font);
        return generalStyle;
    }
}
