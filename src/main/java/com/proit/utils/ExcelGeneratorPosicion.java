package com.proit.utils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import org.apache.wicket.RuntimeConfigurationType;
import org.jxls.transform.poi.JxlsPoiTemplateFillerBuilder;


public class ExcelGeneratorPosicion implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private String excelPathGenerated;
	private String excelPathTemplate;	
	
	public ExcelGeneratorPosicion(RuntimeConfigurationType runtimeConfigurationType) {
		super();
		
		if (runtimeConfigurationType.equals(RuntimeConfigurationType.DEPLOYMENT)){
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_PROD;
			excelPathTemplate = Constantes.EXCEL_PATH_POSICION_TEMPLATE_PROD;
		} else {
			excelPathGenerated = Constantes.EXCEL_PATH_GENERATED_DEV;
			excelPathTemplate = Constantes.EXCEL_PATH_POSICION_TEMPLATE_DEV;
		}
	}

	public boolean generarExcel(String fecha, double totalVentasXCobrarSinIVA,
			double pendientesFacturacionSinIVA, double saldoBancoCitibank,
			double saldoBancoSantander, double saldoBancoCiudad,
			double chequesCartera, double otrosAcreedor,
			double totalCostosAPagarEventosConIVA,
			double solicitudesPagoSinProcesarConIVA,
			double facturasProvPendientesPagoConIVA,
			double chequesEmitidosDiferidos, double tarjetasCredito,
			double sueldosAportesRetirosAdic, double totalCreditosTomados,
			double otrosGastosMensuales, double ivaAPagar, double otrosDeudor) {
		
		
		String excelName = getFileName();
        try (InputStream is = new FileInputStream(excelPathTemplate);
                 OutputStream os = new FileOutputStream(excelPathGenerated + excelName)) {
            Map<String, Object> data = new HashMap<>();
            data.put("fecha", fecha);
            data.put("totalVentasXCobrarSinIVA", totalVentasXCobrarSinIVA);
            data.put("pendientesFacturacionSinIVA", pendientesFacturacionSinIVA);
            data.put("saldoBancoCitibank", saldoBancoCitibank);
            data.put("saldoBancoSantander", saldoBancoSantander);
            data.put("saldoBancoCiudad", saldoBancoCiudad);
            data.put("chequesCartera", chequesCartera);
            data.put("otrosAcreedor", otrosAcreedor);
            data.put("totalCostosAPagarEventosConIVA", totalCostosAPagarEventosConIVA);
            data.put("solicitudesPagoSinProcesarConIVA", solicitudesPagoSinProcesarConIVA);
            data.put("facturasProvPendientesPagoConIVA", facturasProvPendientesPagoConIVA);
            data.put("chequesEmitidosDiferidos", chequesEmitidosDiferidos);
            data.put("tarjetasCredito", tarjetasCredito);
            data.put("sueldosAportesRetirosAdic", sueldosAportesRetirosAdic);
            data.put("totalCreditosTomados", totalCreditosTomados);
            data.put("otrosGastosMensuales", otrosGastosMensuales);
            data.put("ivaAPagar", ivaAPagar);
            data.put("otrosDeudor", otrosDeudor);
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
		return "Posicion.xlsx";
	}
	
}
