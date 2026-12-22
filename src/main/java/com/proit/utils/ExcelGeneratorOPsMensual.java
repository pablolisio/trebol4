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

import com.proit.modelo.auxiliar.ReporteOrdenesPagoExcel;
import com.proit.modelo.compras.FacturaCompraOrdenPago;
import com.proit.servicios.compras.OrdenPagoService;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;

public class ExcelGeneratorOPsMensual implements Serializable{
	private static final long serialVersionUID = 1L;
		
	private String excelPathGenerated;
	private String excelPathTemplate;
	
	public ExcelGeneratorOPsMensual(RuntimeConfigurationType runtimeConfigurationType) {
		super();
		
		if (runtimeConfigurationType.equals(RuntimeConfigurationType.DEPLOYMENT)){
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_PROD;
			excelPathTemplate = Constantes.EXCEL_PATH_OPS_MENSUAL_TEMPLATE_PROD;
		} else {
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_DEV;
			excelPathTemplate = Constantes.EXCEL_PATH_OPS_MENSUAL_TEMPLATE_DEV;
		}
	}

	public boolean generarExcel(ArrayList<FacturaCompraOrdenPago> listaOPs, Calendar año, Calendar mes, OrdenPagoService ordenPagoService) {
		ArrayList<ReporteOrdenesPagoExcel> listaOPsExcel = new ArrayList<ReporteOrdenesPagoExcel>();
		for (FacturaCompraOrdenPago op : listaOPs) {
			ReporteOrdenesPagoExcel reporteOrdenesPagoExcel = new ReporteOrdenesPagoExcel();
			reporteOrdenesPagoExcel.convertFromFacturaCompraOrdenPago(op, ordenPagoService);
			listaOPsExcel.add(reporteOrdenesPagoExcel);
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
            data.put("ops", listaOPsExcel);
            data.put("titulo", "Ordenes de Pago - " + fecha);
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
		return "OrdenesDePago.xls";
	}

}
