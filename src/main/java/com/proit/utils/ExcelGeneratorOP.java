package com.proit.utils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.apache.wicket.RuntimeConfigurationType;

import com.proit.modelo.auxiliar.ChequeExcel;
import com.proit.modelo.auxiliar.FacturaCompraExcel;
import com.proit.modelo.auxiliar.OrdenPagoExcel;
import com.proit.modelo.auxiliar.TransferenciaExcel;
import com.proit.modelo.compras.OrdenPago;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;

public class ExcelGeneratorOP implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private String excelPathGenerated;
	private String excelPathTemplate;	
	
	public ExcelGeneratorOP(RuntimeConfigurationType runtimeConfigurationType) {
		super();
		
		if (runtimeConfigurationType.equals(RuntimeConfigurationType.DEPLOYMENT)){
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_PROD;
			excelPathTemplate = Constantes.EXCEL_PATH_OP_TEMPLATE_PROD;
		} else {
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_DEV;
			excelPathTemplate = Constantes.EXCEL_PATH_OP_TEMPLATE_DEV;
		}
	}

	public boolean generarExcel(OrdenPago ordenPago, String proveedor, String CBU, String alias, Locale locale) {
		OrdenPagoExcel opExcel = new OrdenPagoExcel();
		opExcel.convertFromOrdenPago(ordenPago, proveedor, CBU, alias, locale);

		String excelName = getFileName(ordenPago);

        try (InputStream is = new FileInputStream(excelPathTemplate);
             OutputStream os = new FileOutputStream(excelPathGenerated + excelName)) {

            Map<String, Object> data = new HashMap<>();
            data.put("op", opExcel);
            fillCheques(opExcel, data);
            fillTransferencias(opExcel, data);
            fillFacturas(opExcel, data);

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
	
	public String getFileName(OrdenPago ordenPago) {
		return "OP-" + ordenPago.getNro().replace("/", "_") + ".xlsx";
	}
	
	private void fillCheques(OrdenPagoExcel opExcel, Map<String, Object> data) {
		ArrayList<ChequeExcel> listadoCheques = opExcel.getListaCheques();
		
		for (int i = 0; i < Constantes.MAX_CANTIDAD_CHEQUES_POR_ORDEN_PERMITIDA; i++) {
			String varName = "cheque" + (i+1) ;
			if ( i < listadoCheques.size() ) {
				data.put(varName, listadoCheques.get(i));
			} else {
				ChequeExcel chequeExcel = new ChequeExcel();
				chequeExcel.setBanco("");
				chequeExcel.setFecha("");
				chequeExcel.setNro("");
				data.put(varName, chequeExcel);
			}
		}		
	}
	
	private void fillTransferencias(OrdenPagoExcel opExcel, Map<String, Object> data) {
		ArrayList<TransferenciaExcel> listadoTransferencias = opExcel.getListaTransferencias();
		
		for (int i = 0; i < Constantes.MAX_CANTIDAD_TRANSFERENCIAS_POR_ORDEN_PERMITIDA; i++) {
			String varName = "transf" + (i+1) ;
			if ( i < listadoTransferencias.size() ) {
				data.put(varName, listadoTransferencias.get(i));
			} else {
				TransferenciaExcel transferenciaExcel = new TransferenciaExcel();
				transferenciaExcel.setCBU("");
				transferenciaExcel.setFecha("");
				data.put(varName, transferenciaExcel);
			}
		}		
	}
	
	private void fillFacturas(OrdenPagoExcel opExcel, Map<String, Object> data) {
		ArrayList<FacturaCompraExcel> listadoFacturas = opExcel.getListaFacturas();
		for (int i = 0; i < Constantes.MAX_CANTIDAD_FACTURAS_POR_ORDEN_PERMITIDA; i++) {
			String varName = "factura" + (i+1) ;
			if ( i < listadoFacturas.size() ) {
				data.put(varName, listadoFacturas.get(i));
			} else {
				FacturaCompraExcel facturaExcel = new FacturaCompraExcel();
				facturaExcel.setEstado("");
				facturaExcel.setFecha("");
				facturaExcel.setNro("");
				facturaExcel.setProveedor("");
				data.put(varName, facturaExcel);
			}
		}		
	}

}
