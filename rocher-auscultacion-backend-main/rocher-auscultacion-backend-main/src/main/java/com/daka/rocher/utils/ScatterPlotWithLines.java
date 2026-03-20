package com.daka.rocher.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xddf.usermodel.chart.*;
import org.apache.poi.xssf.usermodel.*;
import org.openxmlformats.schemas.drawingml.x2006.chart.*;
import org.openxmlformats.schemas.drawingml.x2006.main.CTLineProperties;
import org.openxmlformats.schemas.drawingml.x2006.main.CTSRgbColor;
import org.openxmlformats.schemas.drawingml.x2006.main.CTShapeProperties;
import org.openxmlformats.schemas.drawingml.x2006.main.CTSolidColorFillProperties;

import java.io.FileOutputStream;
import java.io.IOException;

public class ScatterPlotWithLines {



    public static void configureScatterWithLines(XSSFChart chart) {
        // Access the underlying chart structure
        CTChart ctChart = chart.getCTChart();
        CTPlotArea plotArea = ctChart.getPlotArea();

        // Get the scatter chart
        if (plotArea.getScatterChartArray().length > 0) {
            CTScatterChart scatterChart = plotArea.getScatterChartArray(0);

            // Get the first series
            if (scatterChart.getSerArray().length > 0) {
                CTScatterSer scatterSer = scatterChart.getSerArray(0);

                // Configure line properties
                CTShapeProperties spPr = scatterSer.addNewSpPr();
                CTLineProperties ln = spPr.addNewLn();
                ln.setW(25400); // Line width in EMUs (25400 = 1pt)

                // Set line color to blue
                CTSolidColorFillProperties solidFill = ln.addNewSolidFill();
                CTSRgbColor color = solidFill.addNewSrgbClr();
                color.setVal(new byte[]{0, 0, (byte) 255}); // Blue color

                // Configure marker properties
                CTMarker marker = scatterSer.addNewMarker();
                marker.addNewSymbol().setVal(STMarkerStyle.CIRCLE);
                marker.addNewSize().setVal((short) 8); // Marker size

                // Set marker fill color
                CTShapeProperties markerSpPr = marker.addNewSpPr();
                CTSolidColorFillProperties markerFill = markerSpPr.addNewSolidFill();
                CTSRgbColor markerColor = markerFill.addNewSrgbClr();
                markerColor.setVal(new byte[]{(byte) 255, 0, 0}); // Red markers

                // Optional: Add data labels
                addDataLabels(scatterSer);
            }
        }
    }

    private static void addDataLabels(CTScatterSer scatterSer) {
        CTDLbls dataLabels = scatterSer.addNewDLbls();
        dataLabels.addNewShowVal().setVal(true);
        dataLabels.addNewShowSerName().setVal(false);
        dataLabels.addNewShowCatName().setVal(false);
        dataLabels.addNewShowPercent().setVal(false);

        // Position labels
        dataLabels.addNewDLblPos().setVal(STDLblPos.T); // Top position

        // Optional: Style the labels
        CTShapeProperties labelSpPr = dataLabels.addNewSpPr();
        CTSolidColorFillProperties labelFill = labelSpPr.addNewSolidFill();
        CTSRgbColor labelBgColor = labelFill.addNewSrgbClr();
        labelBgColor.setVal(new byte[]{(byte) 240, (byte) 240, (byte) 240}); // Light grey background
    }
}