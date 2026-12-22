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

import com.proit.modelo.CajaChica;
import com.proit.modelo.auxiliar.CajaChicaExcel;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;

public class ExcelGeneratorCajaChica implements Serializable{
	private static final long serialVersionUID = 1L;
		
	private String excelPathGenerated;
	private String excelPathTemplate;
	
	public ExcelGeneratorCajaChica(RuntimeConfigurationType runtimeConfigurationType) {
		super();
		
		if (runtimeConfigurationType.equals(RuntimeConfigurationType.DEPLOYMENT)){
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_PROD;
			excelPathTemplate = Constantes.EXCEL_PATH_CAJA_CHICA_TEMPLATE_PROD;
		} else {
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_DEV;
			excelPathTemplate = Constantes.EXCEL_PATH_CAJA_CHICA_TEMPLATE_DEV;
		}
	}

	public boolean generarExcel(ArrayList<CajaChica> listaCajaChica, Calendar año, Calendar mes, double totalAnual) {
		ArrayList<CajaChicaExcel> listaCajaChicaExcel = new ArrayList<CajaChicaExcel>();
		for (CajaChica caja : listaCajaChica) {
			CajaChicaExcel cajaChicaExcel = new CajaChicaExcel();
			cajaChicaExcel.convertFromCajaChica(caja);
			listaCajaChicaExcel.add(cajaChicaExcel);
		}

        try (InputStream is = new FileInputStream(excelPathTemplate);
             OutputStream os = new FileOutputStream(excelPathGenerated + getFileName())) {
            Map<String, Object> data = new HashMap<>();
            DateFormat añoDateFormat = new SimpleDateFormat("yyyy");
    		DateFormat mesDateFormat = new SimpleDateFormat("MM");
    		String fecha = añoDateFormat.format(año.getTime());
    		if (mes!=null) {
    			fecha = mesDateFormat.format(mes.getTime()) + "/" + fecha;
    		} else {
    			fecha = "Todo " + fecha;
    		}
            data.put("listado", listaCajaChicaExcel);
            data.put("titulo", "Caja Chica - " + fecha);
            data.put("totalAnual", totalAnual);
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
		return "CajaChica.xls";
	}

}
