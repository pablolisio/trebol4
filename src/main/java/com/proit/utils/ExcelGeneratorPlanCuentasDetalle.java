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

import com.proit.modelo.auxiliar.OrdenPagoExcel2;
import com.proit.modelo.auxiliar.ReportePlanCuenta;
import com.proit.modelo.compras.FacturaCompraOrdenPago;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;

public class ExcelGeneratorPlanCuentasDetalle implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private String excelPathGenerated;
	private String excelPathTemplate;
	private String fileName;
	
	public ExcelGeneratorPlanCuentasDetalle(RuntimeConfigurationType runtimeConfigurationType, String nombrePlanCuenta) {
		super();
		
		if (runtimeConfigurationType.equals(RuntimeConfigurationType.DEPLOYMENT)){
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_PROD;
			excelPathTemplate = Constantes.EXCEL_PATH_DETALLE_PLAN_CUENTAS_TEMPLATE_PROD;
		} else {
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_DEV;
			excelPathTemplate = Constantes.EXCEL_PATH_DETALLE_PLAN_CUENTAS_TEMPLATE_DEV;
		}
		
		fileName = nombrePlanCuenta.replaceAll("/", "") +" - Detalle.xls";
	}
	
	public boolean generarExcel(ArrayList<FacturaCompraOrdenPago> listaFacturasCompraOrdenPago, ReportePlanCuenta reportePlanCuenta, Calendar mes) {
		ArrayList<OrdenPagoExcel2> listaOPExcel = new ArrayList<OrdenPagoExcel2>();
		for (FacturaCompraOrdenPago facturaCompraOrdenPago : listaFacturasCompraOrdenPago) {
			OrdenPagoExcel2 ordenPagoExcel2 = new OrdenPagoExcel2();
			ordenPagoExcel2.convertFromOrdenPago(facturaCompraOrdenPago.getOrdenPago());
			listaOPExcel.add(ordenPagoExcel2);
		}

        try (InputStream is = new FileInputStream(excelPathTemplate);
             OutputStream os = new FileOutputStream(excelPathGenerated + fileName)) {
            Map<String, Object> data = new HashMap<>();
            DateFormat dateFormat = new SimpleDateFormat("MM/yyyy");
            data.put("plan", reportePlanCuenta.getNombrePlanCuenta());
            data.put("mes", dateFormat.format(mes.getTime()));
            data.put("totalMensual", reportePlanCuenta.getTotal().doubleValue());
            data.put("ops", listaOPExcel);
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
		return fileName;
	}

}
