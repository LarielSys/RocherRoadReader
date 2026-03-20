package com.daka.rocher.utils;

import com.daka.rocher.dto.ProjectDTO;
import com.daka.rocher.dto.WkReportDTO;
import com.daka.rocher.enums.DamageTypes;
import com.daka.rocher.enums.FillDirection;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xddf.usermodel.chart.*;
import org.apache.poi.xssf.usermodel.*;
import org.openxmlformats.schemas.drawingml.x2006.chart.*;
import org.openxmlformats.schemas.drawingml.x2006.main.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.IntStream;

import static com.daka.rocher.utils.ReportColumns.*;

@Slf4j
@Service
public class ReportGeneratorService {

    public ByteArrayOutputStream generateReport(ProjectDTO dto, List<byte[]> images) throws IOException {
        // Parameters to fill
        String empresa = dto.getExecutor();
        String carretera = dto.getHighwayRoad();
        Integer delKm = dto.getKmStart();
        Integer alKm = dto.getKmEnd();
        String sentido = dto.getDirection();
        String carril = dto.getLane();
        String fecha = new SimpleDateFormat("dd-MM-yyyy").format(Date.from(dto.getCalculationDate()
                .atZone(ZoneId.systemDefault()).toInstant()));
        String tipoSuperficie = dto.getInspectionType();
        String contrato = dto.getContract();
        String capaAnalizada = dto.getAnalyzedLayer();
        double anchoCarril = dto.getLaneWidth();
        double anchoAcotamiento = dto.getWidth();

        // Get all sectioning values
        List<Integer> sectioningValues = dto.getSectioning();
        List<WkReportDTO> allRecords = dto.getWkReports();

        return fillExcelFields(empresa, carretera, delKm, alKm,
                sentido, carril, fecha, tipoSuperficie, contrato, capaAnalizada,
                anchoCarril, anchoAcotamiento, FillDirection.ASCENDENTE, sectioningValues,
                delKm, alKm, allRecords, images);
    }

    public ByteArrayOutputStream fillExcelFields(String empresa, String carretera, Integer delKm, Integer alKm,
                                                 String sentido, String carril, String fecha,
                                                 String tipoSuperficie, String contrato, String capaAnalizada,
                                                 double anchoCarril, double anchoAcotamiento,
                                                 FillDirection direction, List<Integer> sectioningValues,
                                                 int kmInicial, int kmFinal, List<WkReportDTO> allRecords,
                                                 List<byte[]> images) {

        try (InputStream fis = getClass().getClassLoader().getResourceAsStream("ROCHER_PLANTILLA_FLEXIBLES.xlsx");
             Workbook workbook = WorkbookFactory.create(Objects.requireNonNull(fis));
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            cleanupWorkbookComments(workbook);


            // Create styles for Report @ N
            CellStyle borderTextStyle = createBorderStyle(workbook, "@");
            CellStyle borderNumberStyle = createBorderStyle(workbook, "0.0");
            CellStyle borderKmStyle = createBorderStyle(workbook, "0+000");
            CellStyle borderPercentageStyle = createBorderStyle(workbook, "0.00%");

            // Process each sectioning value
            for (int sectioning : sectioningValues) {
                // Create a new sheet for this sectioning size
                Sheet sheet = workbook.cloneSheet(0);
                workbook.setSheetName(workbook.getSheetIndex(sheet), "Flexibles @" + sectioning);

                // Get all records for the full range, but sectioned by current sectioning size
                List<WkReportDTO> sectionRecords = new ArrayList<>();
                int currentSectionStart = kmInicial;

                while (currentSectionStart <= kmFinal) {
                    int currentSectionEnd = Math.min(currentSectionStart + sectioning - 1, kmFinal);

                    // Find records for this section
                    int finalCurrentSectionStart = currentSectionStart;
                    List<WkReportDTO> currentSectionRecords = allRecords.stream()
                            .filter(r -> r.getKilometer() >= finalCurrentSectionStart &&
                                    r.getKilometer() <= currentSectionEnd)
                            .toList();

                    if (!currentSectionRecords.isEmpty()) {
                        sectionRecords.addAll(currentSectionRecords);
                    }

                    currentSectionStart = currentSectionEnd + 1;
                }

                // Fill header fields for the full range (same for all sheets)
                fillHeaderFields(workbook, sheet, borderKmStyle,
                        empresa, carretera, kmInicial, kmFinal, sentido, carril,
                        fecha, tipoSuperficie, contrato, capaAnalizada,
                        anchoCarril, anchoAcotamiento);

                // Fill kilometer columns with all records, but they'll be grouped by sectioning size
                fillKilometerColumns(sheet, borderTextStyle, borderNumberStyle, borderKmStyle, borderPercentageStyle,
                        direction, sectioning, kmInicial, kmFinal, sectionRecords);

                // Find the last row with data in the kilometers table (columns A to AS)
                int lastDataRow = 17; // Starting row for data
                while (sheet.getRow(lastDataRow) != null &&
                        sheet.getRow(lastDataRow).getCell(0) != null &&
                        !sheet.getRow(lastDataRow).getCell(0).toString().isEmpty()) {
                    lastDataRow++;
                }
                lastDataRow--; // Go back to last row with data

                // Generate charts if there is data
                if (lastDataRow >= 17) {
                    generatePieChart(sheet, borderTextStyle, borderNumberStyle, borderPercentageStyle, lastDataRow);
                    generateScatterChart((XSSFSheet) sheet, lastDataRow);
                }

                // Set print area from A1 to AS[lastDataRow]
                int asColumnIndex = CellReference.convertColStringToIndex("AS");
                workbook.setPrintArea(
                        workbook.getSheetIndex(sheet),
                        0, // Start column (A)
                        asColumnIndex, // End column (AS)
                        0, // Start row (1)
                        lastDataRow // End row (last data row)
                );
            }

            // Fill photos report
            Sheet sheet = workbook.getSheet("Reporte Fotografico");

            // Create styles for Report Photos
            CellStyle textStyle = createStyle(workbook, "@");
            CellStyle kmStyle = createStyle(workbook, "0+000");

            fillPhotoReport(workbook, sheet, empresa, carretera, delKm, alKm,
                    fecha, tipoSuperficie, contrato, capaAnalizada, textStyle, kmStyle,
                    allRecords, images);

            // Remove the template sheet
            workbook.removeSheetAt(0);

            performFinalCleanup(workbook);

            // Write to byte array
            workbook.write(bos);

            return bos;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void fillPhotoReport(Workbook workbook, Sheet sheet, String empresa, String carretera, Integer delKm, Integer alKm,
                                 String fecha,
                                 String tipoSuperficie, String contrato, String capaAnalizada,
                                 CellStyle textStyle,
                                 CellStyle kmStyle,
                                 List<WkReportDTO> result,
                                 List<byte[]> images) {

        int columnC = CellReference.convertColStringToIndex("C");
        int columnT = CellReference.convertColStringToIndex("T");
        Row row = sheet.getRow(5);

        // Fecha de calculo
        Cell cell = row.createCell(columnT);
        cell.setCellValue(fecha);
        cell.setCellStyle(textStyle);

        row = sheet.getRow(6);

        // Carretera
        cell = row.createCell(columnC);
        cell.setCellValue(carretera);
        cell.setCellStyle(textStyle);

        // Del km
        row = sheet.getRow(7);

        cell = row.createCell(columnC);
        cell.setCellValue(delKm);
        cell.setCellStyle(kmStyle);

        // Al km
        row = sheet.getRow(8);
        cell = row.createCell(columnC);
        cell.setCellValue(alKm);
        cell.setCellStyle(kmStyle);

        // Tipo de superficie
        cell = row.createCell(columnT);
        cell.setCellValue(tipoSuperficie);
        cell.setCellStyle(textStyle);

        // Ejecutora
        row = sheet.getRow(9);
        cell = row.createCell(columnC);
        cell.setCellValue(empresa);
        cell.setCellStyle(textStyle);

        // Contrato
        row = sheet.getRow(10);
        cell = row.createCell(columnC);
        cell.setCellValue(contrato);
        cell.setCellStyle(textStyle);

        // Capa analizada
        cell = row.createCell(columnT);
        cell.setCellValue(capaAnalizada);
        cell.setCellStyle(textStyle);

        // Llenar celdas de imagenes
        // Buscamos todas las celdas que contengan la palabra UBICACIÓN
        String searchTerm = "UBICACIÓN";
        List<PhotoReport> photoReports = findPhotoReportCells(sheet, searchTerm);

        log.info(String.valueOf(photoReports.size()));

        // Fill only as many photo slots as there is source data available.
        int maxItems = Math.min(20, Math.min(images.size(), Math.min(photoReports.size(), result.size())));

        IntStream.range(0, maxItems).forEach(value -> {
            byte[] image = images.get(value);
            PhotoReport excelResult = photoReports.get(value);
            WkReportDTO wkReportDTO = result.get(value);
            DamageTypes damageTypes = DamageTypes.getRandomDamageType();

            // Set UBICACION
            Row reportRow = sheet.getRow(excelResult.getUbicacion().getRow());
            Cell reportCell = reportRow.getCell(excelResult.getUbicacion().getColumn());
            reportCell.setCellValue(wkReportDTO.getKilometer());
            reportCell.setCellStyle(kmStyle);

            // Set DESCRIPCION
            reportRow = sheet.getRow(excelResult.getDescripcion().getRow());
            reportCell = reportRow.getCell(excelResult.getDescripcion().getColumn());
            reportCell.setCellValue(damageTypes.getDescription());
            reportCell.setCellStyle(textStyle);

            // Set LATITUD
            reportRow = sheet.getRow(excelResult.getLatitud().getRow());
            reportCell = reportRow.getCell(excelResult.getLatitud().getColumn());
            reportCell.setCellValue(wkReportDTO.getLatitude());
            reportCell.setCellStyle(textStyle);

            // Set LONGITUD
            reportRow = sheet.getRow(excelResult.getLongitud().getRow());
            reportCell = reportRow.getCell(excelResult.getLongitud().getColumn());
            reportCell.setCellValue(wkReportDTO.getLongitude());
            reportCell.setCellStyle(textStyle);

            // Set IMAGE
            embedImageInCell(sheet, image, excelResult.getFotografia(), Workbook.PICTURE_TYPE_JPEG);
        });

    }

    /**
     * Find all cells containing the search string (case-insensitive)
     */
    public static List<PhotoReport> findPhotoReportCells(Sheet sheet, String searchString) {
        List<PhotoReport> locations = new ArrayList<>();
        String searchLower = searchString.toLowerCase();

        for (Row row : sheet) {
            for (Cell cell : row) {
                String cellValue = getCellValueAsString(cell);
                if (cellValue != null && cellValue.toLowerCase().contains(searchLower)) {

                    locations.add(
                            PhotoReport.builder()
                                    // LADO DERECHO DE UBICACION
                                    .ubicacion(ExcelCell.builder()
                                            .row(row.getRowNum())
                                            .column(cell.getColumnIndex() + 2)
                                            .build())
                                    // DESCRIPCION - DEBAJO Y AL LADO DERECHO
                                    .descripcion(ExcelCell.builder()
                                            .row(row.getRowNum() + 1)
                                            .column(cell.getColumnIndex() + 2)
                                            .build())
                                    // LATITUD - 5 COLUMNAS A LA DERECHA DE UBICACION
                                    .latitud(ExcelCell.builder()
                                            .row(row.getRowNum())
                                            .column(cell.getColumnIndex() + 5).build())
                                    // LONGITUD - 7 COLUMNAS A LA DERECHA DE UBICACION
                                    .longitud(ExcelCell.builder()
                                            .row(row.getRowNum())
                                            .column(cell.getColumnIndex() + 7)
                                            .build())
                                    // IMAGEN - 4 FILAS DEBAJO DE UBICACION
                                    .fotografia(ExcelCell.builder()
                                            .row(row.getRowNum() + 3)
                                            .column(cell.getColumnIndex())
                                            .build())
                                    .build()
                    );
                }
            }
        }
        return locations;
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula(); // or evaluate if needed
            default -> "";
        };
    }


    private void generateScatterChart(XSSFSheet sheet, int lastRow) {
        XSSFDrawing drawing = sheet.createDrawingPatriarch();

        // Anchor parameters: (dx1, dy1, dx2, dy2, col1, row1, col2, row2)
        ClientAnchor anchor = drawing.createAnchor(
                0, 0, 0, 0,    // No pixel offset
                46, 0,          // Start at column AT (45), row 1 (0)
                66, 60          // End at column BK (62), row 18 (17)
        );

        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText("Grafica de severidad de daño");
        chart.setTitleOverlay(false);

        XDDFValueAxis bottomAxis = chart.createValueAxis(AxisPosition.BOTTOM);
        bottomAxis.setTitle("Seccionamiento");

        XDDFValueAxis leftAxis = chart.createValueAxis(AxisPosition.LEFT);
        leftAxis.setTitle("Porcentaje");
        leftAxis.setCrosses(AxisCrosses.AUTO_ZERO);
        leftAxis.setNumberFormat("0%");
        leftAxis.setMinimum(0.0);
        leftAxis.setMaximum(1.0);

        XDDFChartData scatterData = chart.createData(ChartTypes.SCATTER, bottomAxis, leftAxis);

        // Define ranges for our data (using the columns we populated)
        int firstDataRow = 17; // Row 2 in Excel (1-based)
        // Last row with data

        // Your specific data ranges starting from row 17
        XDDFNumericalDataSource<Double> xData = XDDFDataSourcesFactory.fromNumericCellRange(
                sheet, new CellRangeAddress(17, lastRow, 1, 1));

        ReportColumns[] columns = ReportColumns.values();
        int startIndex = Arrays.asList(columns).indexOf(ReportColumns.AGRIETAMIENTO_POR_FATIGA_M2);

        for (int i = startIndex; i < columns.length - 1; i++) {
            int column = columns[i].getColumn() + 1;
            String description = columns[i].getDescription();
            XDDFNumericalDataSource<Double> yData = XDDFDataSourcesFactory.fromNumericCellRange(
                    sheet, new CellRangeAddress(17, lastRow, column, column));

            // Add series to the chart
            XDDFScatterChartData.Series series = (XDDFScatterChartData.Series) scatterData.addSeries(xData, yData);
            series.setTitle(description, null);
        }

        // 5. PLOT THE CHART
        chart.plot(scatterData);

        // 6. CUSTOMIZE LEGEND
        XDDFChartLegend legend = chart.getOrAddLegend();
        legend.setPosition(LegendPosition.RIGHT);
    }

    private void generatePieChart(Sheet sheet, CellStyle textStyle, CellStyle numberStyle,
                                  CellStyle percentageStyle, int lastRow) {
        // Create a cell style with wrap text enabled
        textStyle.setWrapText(true);

        // Locate rows below the last data
        int titleRow = lastRow + 4;
        Row titlesRow = sheet.getRow(titleRow);
        if (titlesRow == null) {
            titlesRow = sheet.createRow(titleRow);
        }

        // Locate at column H
        int titleColumn = CellReference.convertColStringToIndex("H");

        // Start to write the values of the types of failures
        List<String> values = new ArrayList<>();
        values.add("Total");

        // Get all enum values
        ReportColumns[] columns = ReportColumns.values();

        // Find the index of AGRIETAMIENTO_POR_FATIGA_M2
        int startIndex = Arrays.asList(columns).indexOf(ReportColumns.AGRIETAMIENTO_POR_FATIGA_M2);

        // Add all descriptions from that point forward
        for (int i = startIndex; i < columns.length; i++) {
            values.add(columns[i].getDescription());
        }

        // Convert to unmodifiable list if needed
        values = List.copyOf(values);

        int currentColumn = titleColumn;

        for (int i = 0; i < values.size(); i++) {
            // Set titles
            String value = values.get(i);
            Cell cell = titlesRow.getCell(currentColumn);
            if (cell == null) {
                cell = titlesRow.createCell(titleColumn); // Create cell if it doesn't exist
            }

            XSSFRichTextString richString = new XSSFRichTextString(value);

            // Find the position of "M2" or "m2"
            int m2Position = value.toUpperCase().indexOf("M2");
            if (m2Position >= 0) {
                XSSFFont superscriptFont = ((XSSFWorkbook) sheet.getWorkbook()).createFont();
                superscriptFont.setTypeOffset(Font.SS_SUPER);

                // Apply superscript to the "2" character
                richString.applyFont(m2Position + 1, m2Position + 2, superscriptFont);
            }
            cell.setCellValue(richString);
            cell.setCellStyle(textStyle);

            // Set formula
            int formulaRowNumber = titleRow + 1;
            Row formulaRow = sheet.getRow(formulaRowNumber) != null ? sheet.getRow(formulaRowNumber) : sheet.createRow(formulaRowNumber);
            String formula;
            if (i == 0) {
                formula = "COUNT(A18:A" + (lastRow + 1) + ")";
            } else {
                int column = ReportColumns.getColumnByDescription(value);
                String columnLetter = CellReference.convertNumToColString(column);
                formula = String.format("COUNTIFS(%s$18:%s$%s,\">0\")", columnLetter, columnLetter, lastRow + 1);
            }
            cell = formulaRow.getCell(currentColumn) != null ? formulaRow.getCell(currentColumn) : formulaRow.createCell(currentColumn);
            cell.setCellFormula(formula);
            cell.setCellStyle(numberStyle);

            // Set percentage
            int percentageRowNumber = titleRow + 2;
            Row percentageRow = sheet.getRow(percentageRowNumber) != null ? sheet.getRow(percentageRowNumber) : sheet.createRow(percentageRowNumber);
            cell = percentageRow.getCell(currentColumn) != null ? percentageRow.getCell(currentColumn) : percentageRow.createCell(currentColumn);
            String percentage;

            if (i == 0) {
                percentage = "%";
                cell.setCellValue(percentage);
                cell.setCellStyle(textStyle);
            } else {
                String totalColumnLetter = CellReference.convertNumToColString(titleColumn);
                String columnLetter = CellReference.convertNumToColString(currentColumn);
                percentage = columnLetter + (formulaRowNumber + 1) + "/$" + totalColumnLetter + "$" + (formulaRowNumber + 1);
                cell.setCellFormula(percentage);
                cell.setCellStyle(percentageStyle);
            }
            currentColumn++;
        }
        titlesRow.setHeight((short) -1);  // Reset to default height
        sheet.autoSizeColumn(0);   // Auto-size column width

        // Locate the chart
        XSSFDrawing drawing = (XSSFDrawing) sheet.createDrawingPatriarch();
        ClientAnchor anchor = drawing.createAnchor(
                0, 0, 0, 0,  // dx1, dy1, dx2, dy2 (no pixel offset)
                titleColumn, lastRow + 10,        // col1, row1 (start at D1)
                titleColumn + 20, lastRow + 50        // col2, row2 (end at J16)
        );
        XSSFChart chart = drawing.createChart(anchor);

        // 7. Define data sources
        XDDFDataSource<String> categories = XDDFDataSourcesFactory.fromStringCellRange(
                (XSSFSheet) sheet, new CellRangeAddress(titleRow, titleRow, titleColumn, titleColumn + (values.size() - 1)));
        XDDFNumericalDataSource<Double> percentages = XDDFDataSourcesFactory.fromNumericCellRange(
                (XSSFSheet) sheet, new CellRangeAddress(titleRow + 2, titleRow + 2, titleColumn, titleColumn + (values.size() - 1)));

        // 8. Create pie chart data
        XDDFChartData dataChart = chart.createData(ChartTypes.PIE, null, null);

        // 9. Add series to the chart
        XDDFChartData.Series series = dataChart.addSeries(categories, percentages);
        series.setTitle("Porcentajes de daño", null);

        // 10. Plot the chart
        chart.plot(dataChart);

        // 11. Enable data labels - Add this after plotting
        CTChart ctChart = chart.getCTChart();
        CTPlotArea plotArea = ctChart.getPlotArea();

        // Get the pie chart (first one if multiple charts)
        if (plotArea.getPieChartArray().length > 0) {
            CTPieChart pieChart = plotArea.getPieChartArray(0);

            // Get the first series
            if (pieChart.getSerArray().length > 0) {
                CTPieSer pieSeries = pieChart.getSerArray(0);

                // Add data labels
                CTDLbls dataLabels = pieSeries.addNewDLbls();
                dataLabels.addNewShowVal().setVal(true);        // Show values
                dataLabels.addNewShowCatName().setVal(true);    // Show category names
                dataLabels.addNewShowPercent().setVal(true);    // Show percentages
                dataLabels.addNewShowSerName().setVal(false);   // Hide series name
                dataLabels.addNewShowLeaderLines().setVal(true); // Show leader lines if needed

                // Add grey background to labels
                CTShapeProperties shapeProps = dataLabels.addNewSpPr();

                // Set fill to solid grey
                CTSolidColorFillProperties solidFill = shapeProps.addNewSolidFill();
                CTSRgbColor greyColor = solidFill.addNewSrgbClr();
                greyColor.setVal(new byte[]{(byte) 192, (byte) 192, (byte) 192}); // Light grey (RGB: 192,192,192)

                // Optional: Add a border
                CTLineProperties outline = shapeProps.addNewLn();
                outline.setW(9525); // Line width (in EMUs, 9525 = 0.75pt)
                CTSolidColorFillProperties outlineFill = outline.addNewSolidFill();
                CTSRgbColor borderColor = outlineFill.addNewSrgbClr();
                borderColor.setVal(new byte[]{(byte) 128, (byte) 128, (byte) 128}); // Darker grey border

                // Optional: Set text properties for better contrast
                CTTextBody textBody = dataLabels.addNewTxPr();
                CTTextBodyProperties bodyPr = textBody.addNewBodyPr();
                bodyPr.setAnchor(org.openxmlformats.schemas.drawingml.x2006.main.STTextAnchoringType.CTR);

                // Set text color to black for better readability
                CTTextParagraph paragraph = textBody.addNewP();
                CTTextParagraphProperties paragraphProps = paragraph.addNewPPr();
                CTTextCharacterProperties runProps = paragraphProps.addNewDefRPr();
                CTSolidColorFillProperties textFill = runProps.addNewSolidFill();
                CTSRgbColor textColor = textFill.addNewSrgbClr();
                textColor.setVal(new byte[]{0, 0, 0}); // Black text

                // Optional: Set label position (you can try different positions)
                dataLabels.addNewDLblPos().setVal(STDLblPos.OUT_END);
            }
        }
    }

    private static CellStyle createBorderStyle(Workbook workbook, String format) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setDataFormat(workbook.createDataFormat().getFormat(format));
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private static CellStyle createStyle(Workbook workbook, String format) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setDataFormat(workbook.createDataFormat().getFormat(format));

        Font font = workbook.createFont();
        font.setFontName("Arial Narrow");
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);

        return style;
    }

    private static void fillHeaderFields(Workbook workbook, Sheet sheet, CellStyle kmStyle,
                                         String empresa, String carretera, Integer delKm, Integer alKm,
                                         String sentido, String carril, String fecha,
                                         String tipoSuperficie, String contrato, String capaAnalizada,
                                         double anchoCarril, double anchoAcotamiento) {


        // Create a style with centered text and all borders for text fields
        CellStyle borderTextStyle = workbook.createCellStyle();
        borderTextStyle.setAlignment(HorizontalAlignment.CENTER);
        borderTextStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        borderTextStyle.setDataFormat(workbook.createDataFormat().getFormat("@")); // Text format

        // Set all borders
        borderTextStyle.setBorderTop(BorderStyle.THIN);
        borderTextStyle.setBorderBottom(BorderStyle.THIN);
        borderTextStyle.setBorderLeft(BorderStyle.THIN);
        borderTextStyle.setBorderRight(BorderStyle.THIN);

        // Create a style for number fields with borders
        CellStyle borderNumberStyle = workbook.createCellStyle();
        borderNumberStyle.setAlignment(HorizontalAlignment.CENTER);
        borderNumberStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        borderNumberStyle.setDataFormat(workbook.createDataFormat().getFormat("0.0")); // Number format

        // Set all borders
        borderNumberStyle.setBorderTop(BorderStyle.THIN);
        borderNumberStyle.setBorderBottom(BorderStyle.THIN);
        borderNumberStyle.setBorderLeft(BorderStyle.THIN);
        borderNumberStyle.setBorderRight(BorderStyle.THIN);

        // Fill the fields with corrected column indexes
        // Row 8 (0-based index 8) - Empresa (Column P = 15)
        Row row8 = sheet.getRow(8);
        if (row8 == null) row8 = sheet.createRow(8);
        Cell empresaCell = row8.createCell(15);
        empresaCell.setCellValue(empresa);
        empresaCell.setCellStyle(borderTextStyle);

        // Row 9 - Carretera (Column P = 15)
        Row row9 = sheet.getRow(9);
        if (row9 == null) row9 = sheet.createRow(9);
        Cell carreteraCell = row9.createCell(15);
        carreteraCell.setCellValue(carretera);
        carreteraCell.setCellStyle(borderTextStyle);

        // Row 10 - Del km (Column P = 15)
        Row row10 = sheet.getRow(10);
        if (row10 == null) row10 = sheet.createRow(10);
        Cell delKmCell = row10.createCell(15);
        delKmCell.setCellValue(delKm);
        delKmCell.setCellStyle(kmStyle);

        // Sentido (Column V = 21)
        Cell sentidoCell = row10.createCell(21);
        sentidoCell.setCellValue(sentido);
        sentidoCell.setCellStyle(borderTextStyle);

        // Row 11 - Al km (Column P = 15)
        Row row11 = sheet.getRow(11);
        if (row11 == null) row11 = sheet.createRow(11);
        Cell alKmCell = row11.createCell(15);
        alKmCell.setCellValue(alKm);
        alKmCell.setCellStyle(kmStyle);

        // Carril (Column V = 21)
        Cell carrilCell = row11.createCell(21);
        carrilCell.setCellValue(carril);
        carrilCell.setCellStyle(borderTextStyle);

        // Row 8 - Fecha (Column Z = 25)
        Cell fechaCell = row8.createCell(25);
        fechaCell.setCellValue(fecha);
        fechaCell.setCellStyle(borderTextStyle);

        // Row 9 - Tipo de superficie (Column Z = 25)
        Cell tipoSuperficieCell = row9.createCell(25);
        tipoSuperficieCell.setCellValue(tipoSuperficie);
        tipoSuperficieCell.setCellStyle(borderTextStyle);

        // Row 10 - Contrato (Column Z = 25)
        Cell contratoCell = row10.createCell(25);
        contratoCell.setCellValue(contrato);
        contratoCell.setCellStyle(borderTextStyle);

        // Row 11 - Capa Analizada (Column Z = 25)
        Cell capaAnalizadaCell = row11.createCell(25);
        capaAnalizadaCell.setCellValue(capaAnalizada);
        capaAnalizadaCell.setCellStyle(borderTextStyle);

        // Row 8 - Ancho carril (Column AG = 32) - Number format
        Cell anchoCarrilCell = row8.createCell(32);
        anchoCarrilCell.setCellValue(anchoCarril);
        anchoCarrilCell.setCellStyle(borderNumberStyle);

        // Row 10 - Ancho acotamiento (Column AG = 32) - Number format
        Cell anchoAcotamientoCell = row10.createCell(32);
        anchoAcotamientoCell.setCellValue(anchoAcotamiento);
        anchoAcotamientoCell.setCellStyle(borderNumberStyle);
    }

    private static void fillKilometerColumns(Sheet sheet,
                                             CellStyle textStyle,
                                             CellStyle numberStyle,
                                             CellStyle kmStyle,
                                             CellStyle percentageStyle,
                                             FillDirection direction, int seccionamiento,
                                             int kmInicial, int kmFinal, List<WkReportDTO> records) {
        int startRow = 17; // Starting at row 18 (0-based index 17)
        int currentKm = (direction == FillDirection.ASCENDENTE) ? kmInicial : kmFinal;

        while ((direction == FillDirection.ASCENDENTE && currentKm <= kmFinal) ||
                (direction == FillDirection.DESCENDENTE && currentKm >= kmInicial)) {

            Row row = sheet.getRow(startRow);
            if (row == null) {
                row = sheet.createRow(startRow);
            }

            // Calculate km final
            int nextKm;
            if (direction == FillDirection.ASCENDENTE) {
                nextKm = currentKm + seccionamiento;
                if (nextKm >= kmFinal) nextKm = kmFinal;
            } else {
                nextKm = currentKm - seccionamiento;
                if (nextKm <= kmInicial) nextKm = kmInicial;
            }

            // Get the data record
            int finalCurrentKm = currentKm + 1 - kmInicial;
            int finalNextKm = nextKm - kmInicial;

            log.info("processing {} km - {} km", finalCurrentKm, finalNextKm);

            Optional<WkReportDTO> currentKmRecord = records.stream()
                    .filter(dataRecord ->
                            dataRecord.getKilometer() == (finalCurrentKm)).findFirst();
            Optional<WkReportDTO> nextKmRecord = records.stream()
                    .filter(dataRecord ->
                            dataRecord.getKilometer() == (finalNextKm)).findFirst();

            log.info("current kilometer: {} - found: {} ", finalCurrentKm, currentKmRecord.isPresent());
            log.info("final kilometer: {} - found: {} ", finalNextKm, nextKmRecord.isPresent());

            if (currentKmRecord.isPresent() && nextKmRecord.isPresent()) {
                // Set km inicial (column A = 0)
                Cell kmInicialCell = row.createCell(KM_INICIAL.getColumn());
                kmInicialCell.setCellValue(currentKm);
                kmInicialCell.setCellStyle(kmStyle);

                // Set km final (column B = 1)
                Cell kmFinalCell = row.createCell(KM_FINAL.getColumn());
                kmFinalCell.setCellValue(nextKm);
                kmFinalCell.setCellStyle(kmStyle);

                // Set initial latitude and longitude
                Cell latitudInicialCell = row.createCell(LATITUD_INICIAL.getColumn());
                latitudInicialCell.setCellValue(currentKmRecord.get().getLatitude());
                latitudInicialCell.setCellStyle(textStyle);

                Cell longitudInicialCell = row.createCell(LONGITUD_INICIAL.getColumn());
                longitudInicialCell.setCellValue(currentKmRecord.get().getLongitude());
                longitudInicialCell.setCellStyle(textStyle);

                // Set initial latitude and longitude
                Cell latitudFinalCell = row.createCell(LATITUD_FINAL.getColumn());
                latitudFinalCell.setCellValue(nextKmRecord.get().getLatitude());
                latitudFinalCell.setCellStyle(textStyle);

                Cell longitudFinalCell = row.createCell(LONGITUD_FINAL.getColumn());
                longitudFinalCell.setCellValue(nextKmRecord.get().getLongitude());
                longitudFinalCell.setCellStyle(textStyle);

                Row finalRow = row;
                int finalStartRow = startRow + 1;
                Arrays.stream(values())
                        .filter(col -> col.getColumn() >= 6 && col.getColumn() <= 42)
                        .forEach(col -> {
                            WkReportDTO record = currentKmRecord.get();
                            Double value = 0.0;
                            String formula = "";
                            switch (col) {
                                // 1. Agrietamiento por fatiga (m2)
                                case AGRIETAMIENTO_POR_FATIGA_M2 -> {
                                    value = record.getAgrietamientoPorFatigaM2();
                                    formula = "G" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                } // 2. Agrietamiento en bloque (m2)
                                case AGRIETAMIENTO_POR_BLOQUE_M2 -> {
                                    value = record.getAgrietamientoPorBloqueM2();
                                    formula = "I" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                } // 3. Grietas aisladas (m)
                                case GRIETAS_AISLADAS_M -> {
                                    value = record.getGrietasAisladasM();
                                    formula = "K" + finalStartRow + "/10";
                                }
                                //	4. Grieta de borde (m)
                                case GRIETA_DE_BORDE_M -> {
                                    value = record.getGrietaDeBordeM();
                                    formula = "M" + finalStartRow + "/10";
                                }
                                //	5. Grieta de reflexión de junta de losas de concreto hidráulico (m)
                                case GRIETA_REFLEXION_JUNTA_LOSAS_M -> {
                                    value = record.getGrietaDeReflexionM();
                                    formula = "O" + finalStartRow + "/10";
                                }
                                //	6. Grietas parabólicas por deslizamiento (m2)
                                case GRIETAS_PARABOLICAS_DESLIZAMIENTO_M2 -> {
                                    value = record.getGrietasParabolicasM2();
                                    formula = "Q" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	7. Exudación (m2)
                                case EXUDACION_M2 -> {
                                    value = record.getExudacionM2();
                                    formula = "S" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	8. Pulimento de agregados (m2)
                                case PULIMENTO_AGREGADOS_M2 -> {
                                    value = record.getPulimetroDeAgregadosM2();
                                    formula = "U" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	9. Desprendimiento de agregados e identación (m2)
                                case DESPRENDIMIENTO_AGREGADOS_IDENTACION_M2 -> {
                                    value = record.getDesprendimientoDeAgregadosM2();
                                    formula = "W" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	10. Intemperismo (m2)
                                case INTEMPERISMO_M2 -> {
                                    value = record.getIntemperismoM2();
                                    formula = "Y" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	11. Asentamientos (m2)
                                case ASENTAMIENTOS_M2 -> {
                                    value = record.getAsentamientosM2();
                                    formula = "AA" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	12. Hundimiento transversal (m2)
                                case HUNDIMIENTO_TRANSVERSAL_M2 -> {
                                    value = record.getHundimientoTransversalM2();
                                    formula = "AC" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	13. Ondulación (m2)
                                case ONDULACION_M2 -> {
                                    value = record.getOndulacionM2();
                                    formula = "AE" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	14. Desplazamiento (m2)
                                case DESPLAZAMIENTO_M2 -> {
                                    value = record.getDesplazamientoM2();
                                    formula = "AG" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	15. Abultamientos (m2)
                                case ABULTAMIENTOS_M2 -> {
                                    value = record.getAbultamientosM2();
                                    formula = "AI" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	16. Roderas (m2)
                                case RODERAS_M2 -> {
                                    value = record.getRoderasM2();
                                    formula = "AK" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	17. Baches (m2)
                                case BACHES_M2 -> {
                                    value = record.getBachesM2();
                                    formula = "AM" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	18. Baches reparados (m2)
                                case BACHES_REPARADOS_M2 -> {
                                    value = record.getBachesReparadosM2();
                                    formula = "AO" + finalStartRow + "/(" + seccionamiento + "*($AG$9+$AG$11))";
                                }
                                //	19. Desnivel entre carril y acotamiento (m)
                                case DESNIVEL_CARRIL_ACOTAMIENTO_M -> {
                                    value = record.getDesnivelCarrilAcotamientoM();
                                    formula = "AQ" + finalStartRow + "/10";
                                }
                            }
                            Cell cellValue = finalRow.createCell(col.getColumn());
                            cellValue.setCellValue(value);
                            cellValue.setCellStyle(numberStyle);

                            Cell cellFormula = finalRow.createCell(col.getColumn() + 1);
                            cellFormula.setCellFormula(formula);
                            cellFormula.setCellStyle(percentageStyle);
                        });
                // Set severidad
                Cell severidadCell = row.createCell(SEVERIDAD.getColumn());
                severidadCell.setCellValue(currentKmRecord.get().getSeveridad().getDescription());
                severidadCell.setCellStyle(textStyle);

                // Prepare for next iteration
                currentKm = nextKm;
                startRow++;

                // Stop if we've processed the final segment
                if ((direction == FillDirection.ASCENDENTE && nextKm > kmFinal) ||
                        (direction == FillDirection.DESCENDENTE && nextKm < kmInicial)) {
                    break;
                }
            } else {
                break;
            }
        }
    }

    /**
     * Clean up all comments in the workbook to prevent corruption issues
     */
    private void cleanupWorkbookComments(Workbook workbook) {
        try {
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                if (sheet instanceof XSSFSheet xssfSheet) {

                    // Remove all comments from the sheet
                    if (xssfSheet.getCellComments() != null) {
                        // Clear the comments table
                        xssfSheet.getCellComments().clear();

                        // Also clear any comment references in cells
                        for (Row row : sheet) {
                            for (Cell cell : row) {
                                if (cell instanceof XSSFCell) {
                                    XSSFCell xssfCell = (XSSFCell) cell;
                                    if (xssfCell.getCellComment() != null) {
                                        xssfCell.removeCellComment();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Log warning but don't fail the entire process
            System.out.println("Warning: Could not clean up comments: " + e.getMessage());
        }
    }

    /**
     * Perform final cleanup before writing the workbook
     */
    private void performFinalCleanup(Workbook workbook) {
        try {
            // Remove any remaining comment references
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                if (sheet instanceof XSSFSheet xssfSheet) {

                    // Force recalculation of formulas
                    xssfSheet.setForceFormulaRecalculation(true);

                    // Clean up any orphaned comments
                    if (xssfSheet.getCellComments() != null) {
                        xssfSheet.getCellComments().clear();
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Warning: Could not perform final cleanup: " + e.getMessage());
        }
    }

    /**
     * Embed a single image in a specific cell with image type
     */
    public static void embedImageInCell(Sheet sheet, byte[] imageData, ExcelCell cell, int imageType) {
        try {
            Workbook workbook = sheet.getWorkbook();

            // Add the image to the workbook
            int pictureIdx = workbook.addPicture(imageData, imageType);

            // Create the drawing patriarch
            Drawing<?> drawing = sheet.createDrawingPatriarch();

            // Create an anchor for the image
            CreationHelper helper = workbook.getCreationHelper();
            ClientAnchor anchor = helper.createClientAnchor();

            // Set the anchor to the specific cell
            anchor.setCol1(cell.getColumn());
            anchor.setRow1(cell.getRow());
            anchor.setCol2(cell.getColumn() + 10);
            anchor.setRow2(cell.getRow() + 19);

            // Create the picture and attach it to the anchor
            drawing.createPicture(anchor, pictureIdx);

        } catch (Exception e) {
            throw new RuntimeException("Error embedding image in cell: " + e.getMessage(), e);
        }
    }
}