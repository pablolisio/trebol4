package com.proit.utils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import org.apache.wicket.RuntimeConfigurationType;

import com.proit.modelo.auxiliar.ReporteTotalEvento;
import com.proit.modelo.auxiliar.ReporteTotalEventoExcel;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;

public class ExcelGeneratorTotalesPorEvento implements Serializable{
	private static final long serialVersionUID = 1L;
		
	private String excelPathGenerated;
	private String excelPathTemplate;
	
	public ExcelGeneratorTotalesPorEvento(RuntimeConfigurationType runtimeConfigurationType) {
		super();
		
		if (runtimeConfigurationType.equals(RuntimeConfigurationType.DEPLOYMENT)){
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_PROD;
			excelPathTemplate = Constantes.EXCEL_PATH_TOTALES_EVENTO_TEMPLATE_PROD;
		} else {
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_DEV;
			excelPathTemplate = Constantes.EXCEL_PATH_TOTALES_EVENTO_TEMPLATE_DEV;
		}
	}

	public boolean generarExcel(List<ReporteTotalEvento> listadoReporteTotalEvento, String excelName) {
		ArrayList<ReporteTotalEventoExcel> listaReporteTotalEventoExcel = new ArrayList<ReporteTotalEventoExcel>();
		for (ReporteTotalEvento reporteTotalEvento : listadoReporteTotalEvento) {
			ReporteTotalEventoExcel reporteTotalEventoExcel = new ReporteTotalEventoExcel();
			reporteTotalEventoExcel.convertFromReporteTotalEvento(reporteTotalEvento);
			listaReporteTotalEventoExcel.add(reporteTotalEventoExcel);
		}

        try (InputStream is = new FileInputStream(excelPathTemplate);
             OutputStream os = new FileOutputStream(excelPathGenerated + excelName)) {
            Map<String, Object> data = new HashMap<>();
            data.put("eventos", listaReporteTotalEventoExcel);
            JxlsPoiTemplateFillerBuilder.newInstance()
                    .withTemplate(is)
                    .build()
                    .fill(data, () -> os);
	    } catch (IOException e) {
            e.printStackTrace();
			return true;
		}
		return false;
	}	

	public String getFileName() {
		DateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
		String excelName = "TotalesPorEvento" + dateFormat.format(new Date()) + ".xls";
		return excelName;
	}	

}
