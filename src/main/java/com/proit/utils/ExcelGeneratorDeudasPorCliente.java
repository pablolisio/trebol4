package com.proit.utils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import org.apache.wicket.RuntimeConfigurationType;

import com.proit.modelo.auxiliar.ReporteDeudaCliente;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;

public class ExcelGeneratorDeudasPorCliente implements Serializable{
	private static final long serialVersionUID = 1L;
		
	private String excelPathGenerated;
	private String excelPathTemplate;
	
	public ExcelGeneratorDeudasPorCliente(RuntimeConfigurationType runtimeConfigurationType) {
		super();
		
		if (runtimeConfigurationType.equals(RuntimeConfigurationType.DEPLOYMENT)){
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_PROD;
			excelPathTemplate = Constantes.EXCEL_PATH_DEUDAS_CLIENTE_TEMPLATE_PROD;
		} else {
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_DEV;
			excelPathTemplate = Constantes.EXCEL_PATH_DEUDAS_CLIENTE_TEMPLATE_DEV;
		}
	}

	public boolean generarExcel(ArrayList<ReporteDeudaCliente> listaReporteDeudaCliente) {
        try (InputStream is = new FileInputStream(excelPathTemplate);
             OutputStream os = new FileOutputStream(excelPathGenerated + getFileName())) {
            Map<String, Object> data = new HashMap<>();
            Calendar anioAnterior = Calendar.getInstance();
    		anioAnterior.add(Calendar.YEAR, -1);
    		Calendar anioActual = Calendar.getInstance();
    		DateFormat anioDateFormat = new SimpleDateFormat("yyyy");
    		data.put("anioAnterior", anioDateFormat.format(anioAnterior.getTime()));
    		data.put("anioActual", anioDateFormat.format(anioActual.getTime()));
    		
            data.put("listado", listaReporteDeudaCliente);
            data.put("titulo", "Deudas por cliente");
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
		return "DeudasPorCliente.xls";
	}

}
