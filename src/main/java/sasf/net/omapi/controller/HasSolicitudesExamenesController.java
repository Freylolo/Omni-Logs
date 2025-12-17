package sasf.net.omapi.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import javax.activation.DataSource;
import javax.mail.util.ByteArrayDataSource;
import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import sasf.net.omapi.model.has.HasSolicitudesExamenesCab;
import sasf.net.omapi.model.has.HasSolicitudesExamenesDet;
import sasf.net.omapi.model.has.transfer.HasSolicitudesExamenes;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;

@RestController
@RequestMapping("/hasSolicitudesExamenes")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasSolicitudesExamenesController {
	@Autowired
	private FuncionesGenerales fg;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private HasSolicitudesExamenesDetController solExamenDetController;

	@Autowired
	private HasSolicitudesExamenesCabController solExamenCabController;

//	@Autowired
//	private HasSolicitudesExamenesDetRepository detRepository;
	
	@Value("${hag.baseUrl}")
	private String hagBaseUrl;

	@GetMapping(path = "/solicitudPDF/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public @ResponseBody void obtenerSolicitudExamenPDF(@PathVariable(name = "codigoLicenciatario") Integer codigoLicenciatario,
													 	@RequestParam(name = "codigo", required = false) Long codigo,
													 	HttpServletResponse response, HttpServletRequest request) throws IOException {
		try {

			List <HasSolicitudesExamenes> lista=(List<HasSolicitudesExamenes>) this.consultar(codigoLicenciatario.longValue(), codigo, null, null, null, null,null,request);
			JasperPrint jasperPrint = obtenerPdf(lista);
			response.setContentType("application/pdf");
			response.setHeader("Content-disposition", "attachment; filename=\"REPORTE_EXAMEN_"+codigo+".pdf\"");
			final OutputStream outputStream = response.getOutputStream();

			JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);

		} catch (JRException e) {
			e.printStackTrace();
			throw new NoResultException("Hubo un problema con el archivo jrxml\n "+ e.getMessage());
		} catch (IOException e) {
			e.printStackTrace();
			throw new IOException("Hubo un problema al transformar los archivos\n "+ e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			throw new NoResultException("Hubo un problema con el servicio PDF: \n" + e.getMessage());

		}
	}


	@GetMapping(path = "/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public List<?> consultar(@PathVariable Long codigoLicenciatario,
			@RequestParam(name = "codigo", required = false) Long codigo,
			@RequestParam(value = "fechaDesde", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaDesde,
			@RequestParam(value = "fechaHasta", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaHasta,
			@RequestParam(name = "hagColabCodigo", required = false) Long hagColabCodigo,
			@RequestParam(name = "hagPacienCodigo", required = false) Long hagPacienCodigo,
			@RequestParam(name = "estadoSolicitud", required = false) String estadoSolicitud,
			HttpServletRequest request) {
		List<HasSolicitudesExamenes> solicitudes = new ArrayList<>();
		List<HasSolicitudesExamenesCab> cabeceras = (List<HasSolicitudesExamenesCab>) solExamenCabController.consultar(codigoLicenciatario, codigo, fechaDesde
				, fechaHasta,hagColabCodigo,hagPacienCodigo,estadoSolicitud, request);
		for(HasSolicitudesExamenesCab solExaCab : cabeceras) {
			List<HasSolicitudesExamenesDet> detalles = (List<HasSolicitudesExamenesDet>) solExamenDetController.consultar(
					codigoLicenciatario, null, null, solExaCab.getId().getCodigo(), null, null);
			solicitudes.add(new HasSolicitudesExamenes(solExaCab,detalles));
		}
		return solicitudes;
	}

	
	@PostMapping("/enviarCorreoSolicitud/{codigoLicenciatario}")
	public ResponseEntity<?> enviarCorreo(@PathVariable Long codigoLicenciatario, @RequestBody List<Long> codigosSolicitudes, HttpServletRequest request){
		Date fechaCorreo = new Date();
		ListIterator<Long> iter = codigosSolicitudes.listIterator();
		List<DataSource> attachments = new ArrayList<>();
		List <HasSolicitudesExamenes> primer=(List<HasSolicitudesExamenes>) this.consultar(codigoLicenciatario.longValue(), codigosSolicitudes.get(0), null, null, null, null,null,request);
		
		String nombre = "";
		String cedulaPaciente = "XXXXXXXXXX";
		String medico = "XXXXX XXXXX";
		String especialidad = "XXXXX";
		String correoPaciente = "";
		if((primer.get(0).getCabecera().getHagPacienCodigo() != null && primer.get(0).getCabecera().getHagPacienCodigo() > 0 ) && (primer.get(0).getCabecera().getHagPacienAgeLicencCodigo() != null && primer.get(0).getCabecera().getHagPacienAgeLicencCodigo() > 0)) {
			JSONArray pacienteArr = fg.getPacienteJSON(primer.get(0).getCabecera().getHagPacienCodigo(), primer.get(0).getCabecera().getHagPacienAgeLicencCodigo().intValue(), request);
			JSONObject paciente = new JSONObject();
		
			if(pacienteArr.length() >= 1) {
				paciente=pacienteArr.getJSONObject(0);
			}
			if(paciente.has("correoElectronico")) {
				if(!paciente.isNull("correoElectronico")) {
					correoPaciente = paciente.getString("correoElectronico");
				}
			}
			if(paciente.has("numeroIdentificacion")) {
				if(!paciente.isNull("numeroIdentificacion")) {
					cedulaPaciente = paciente.getString("numeroIdentificacion");
				}
			}
			if(paciente.has("primerNombre")) {
				if(!paciente.isNull("primerNombre")) {
					nombre = paciente.getString("primerNombre");
				}
			}
			if(paciente.has("segundoNombre")) {
				if(!paciente.isNull("segundoNombre")) {
					nombre = nombre+" "+ paciente.getString("segundoNombre");
				}
			}
			if(paciente.has("apellidoPaterno")) {
				if(!paciente.isNull("apellidoPaterno")) {
					nombre = nombre+" "+paciente.getString("apellidoPaterno");
				}
			}
			if(paciente.has("apellidoMaterno")) {
				if(!paciente.isNull("apellidoMaterno")) {
					nombre = nombre+" "+paciente.getString("apellidoMaterno");
				}
			}
		}
		else {
			nombre = primer.get(0).getCabecera().getNombre();
			correoPaciente = primer.get(0).getCabecera().getCorreoCliente();
			cedulaPaciente = primer.get(0).getCabecera().getCedulaCliente();
		}
		if((primer.get(0).getCabecera().getHagColabCodigo() != null && primer.get(0).getCabecera().getHagColabCodigo() > 0 ) && (primer.get(0).getCabecera().getHagColabAgeLicencCodigo() != null && primer.get(0).getCabecera().getHagColabAgeLicencCodigo() > 0)) {
			JSONArray colabArr = fg.getColaboradorJSON(primer.get(0).getCabecera().getHagColabCodigo(), primer.get(0).getCabecera().getHagColabAgeLicencCodigo().intValue(), request);
			JSONObject colab = new JSONObject();
		
			if(colabArr.length() >= 1) {
				colab=colabArr.getJSONObject(0);
			}
			if(colab.has("nombres")) {
				if(!colab.isNull("nombres")) {
					medico = colab.getString("nombres");
				}
			}
			if(colab.has("apellidos")) {
				if(!colab.isNull("apellidos")) {
					medico = medico+" "+ colab.getString("apellidos");
				}
			}
			if(colab.has("especialidad")) {
				if(!colab.isNull("especialidad")) {
					especialidad = colab.getString("especialidad");
				}
			}
		}
		
		SimpleDateFormat dateFormatter = new SimpleDateFormat("dd' de 'MMMMM' del 'yyyy");
		SimpleDateFormat hourFormatter = new SimpleDateFormat("HH:mm:ss");
		String asunto=Globales.ASUNTO_SOLICITUD_EXAMENES;
		String mensajeP= "<p style=\"color:black;font-size:18px;\">"+"Estimado/a <b>"+nombre+"</b> con cédula de identidad: <b>"+cedulaPaciente+"</b>, se adjunta órdenes solicitadas por su médico tratante: <b>"+medico+"</b>, especialista en: <b>"+especialidad+"</b>, generado el <b>"+traducir(dateFormatter.format(fechaCorreo))+", a las "+hourFormatter.format(fechaCorreo)+"</b>.</p>";
		mensajeP=mensajeP+"<h2 style=\"color:black;\">OMNILAB:</h2>";
		mensajeP=mensajeP+"<p style=\"color:black;font-size:18px;\">Para más información acerca de los resultados en el área de laboratorio🧪🏡, puede ingresar directamente al siguiente link: <br><a href=\"https://gyeomnilab.omnihospital.com.ec:9081/Account/Login\">https://gyeomnilab.omnihospital.com.ec:9081/Account/Login</a><br>";
		mensajeP=mensajeP+"Luego de ello, siga los siguientes pasos:<br>";
		mensajeP=mensajeP+"<ol style=\"color:black;font-size:18px;\"><li>Coloque en ‘usuario’ su número de cédula.</li><li>Asimismo, coloque en ‘clave’ su número de cédula. En ese instante le solicitará cambio de forma obligatoria.</li></ol></p>";
		mensajeP=mensajeP+"<h2 style=\"color:black;\">OMNI IMÁGENES:</h2>";
		mensajeP=mensajeP+"<p style=\"color:black;font-size:18px;\">Para más información acerca de los resultados en el área de imágenes 🖥️🏥, puede ingresar directamente al siguiente link: <br><a href=\"https://omnihospital.imexhs.com/portal/login\">https://omnihospital.imexhs.com/portal/login</a><br>";
		mensajeP=mensajeP+"Luego de ello, siga los siguientes pasos:<br>";
		mensajeP=mensajeP+"<ol style=\"color:black;font-size:18px;\"><li>Coloque en ‘usuario’ su número de cédula.</li><li>Asimismo, coloque en ‘clave’ su número de cédula.</li></ol></p>";
		mensajeP=mensajeP+"<p style=\"color:black;font-size:18px;\">"+Globales.MENSAJE_OMNI+"</p>";
		
		while(iter.hasNext()) {
			List <HasSolicitudesExamenes> lista=(List<HasSolicitudesExamenes>) this.consultar(codigoLicenciatario.longValue(), iter.next(), null, null, null, null,null,request);
			String tipo;
			String correoAdmin="";
			switch(lista.get(0).getCabecera().getTipo()) {
				case Globales.SOLICITUD_EXAMEN_LABORATORIO:
					tipo = "Laboratorio";
					correoAdmin = fg.obtenerCorreoLaboratorioMedico(lista.get(0).getCabecera().getId().getAgeLicencCodigo(),request);
					break;
				case Globales.SOLICITUD_EXAMEN_RAYOS_X:
					tipo = "Rayos X";
					correoAdmin = fg.obtenerCorreoImagenesMedico(lista.get(0).getCabecera().getId().getAgeLicencCodigo(),request);
					break;
				case Globales.SOLICITUD_EXAMEN_RESONANCIA:
					tipo = "Resonancia";
					correoAdmin = fg.obtenerCorreoImagenesMedico(lista.get(0).getCabecera().getId().getAgeLicencCodigo(),request);
					break;
				case Globales.SOLICITUD_EXAMEN_TOMOGRAFIA:
					tipo = "Tomografía";
					correoAdmin = fg.obtenerCorreoImagenesMedico(lista.get(0).getCabecera().getId().getAgeLicencCodigo(),request);
					break;
				case Globales.SOLICITUD_EXAMEN_GINECOLOGIA:
				case Globales.SOLICITUD_EXAMEN_IMAGENES:
					tipo = "Imágenes";
					correoAdmin = fg.obtenerCorreoImagenesMedico(lista.get(0).getCabecera().getId().getAgeLicencCodigo(),request);
					break;
				default:
					tipo= "";
					break;
			}
			try{
				JasperPrint jasperPrint = obtenerPdf(lista);
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				JasperExportManager.exportReportToPdfStream(jasperPrint, baos);
				ByteArrayDataSource aAttachment = new ByteArrayDataSource(baos.toByteArray(), "application/pdf");
				aAttachment.setName(tipo.toUpperCase()+" "+nombre.toUpperCase()+".pdf");
				attachments.add(aAttachment);
			} catch (JRException e) {
				e.printStackTrace();
				throw new NoResultException("Hubo un problema con el archivo jrxml\n "+ e.getMessage());
			} catch (Exception e) {
				e.printStackTrace();
				throw new NoResultException("Hubo un problema con el servicio PDF: \n" + e.getMessage());
			}
			
			String mensajeA = "<p style=\"color:black;font-size:18px;\">"+"El paciente "+nombre+" ha enviado la solicitud de "+tipo;
			mensajeA=mensajeA+"."+"</p>";
			if(!correoAdmin.equals("")) {
	        	fg.enviarEmail(correoAdmin, mensajeA, asunto,lista.get(0).getCabecera().getTipo(),null);
	        }
		}
	        if(!correoPaciente.equals("")) {
	        	fg.enviarEmail(correoPaciente, mensajeP, asunto,null,attachments);
	        }
        return new ResponseEntity<>("", HttpStatus.OK);
	}
	
	
	@PostMapping
	public ResponseEntity<?> ingresar(@RequestBody HasSolicitudesExamenes transaccion,
			HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				ResponseEntity<?> responseCabecera = solExamenCabController.ingresar(transaccion.getCabecera(), request);
				if (responseCabecera.getStatusCode() != HttpStatus.CREATED) {

					throw new DataIntegrityViolationException("Error: " + responseCabecera.getBody().toString());
				}

				Long idCabecera = ((HasSolicitudesExamenesCab) responseCabecera.getBody()).getId().getCodigo();

				for(HasSolicitudesExamenesDet detalle : transaccion.getDetalles()) {
					detalle.getId().setHasSoCabCodigo(idCabecera);
				}
				solExamenDetController.ingresarVarios(transaccion.getDetalles(), request);
			}
		});
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigoLicenciatario}/{id}")
				.buildAndExpand(transaccion.getCabecera().getId().getAgeLicencCodigo(), transaccion.getCabecera().getId().getCodigo()).toUri();
		return ResponseEntity.created(location).body(transaccion);
	}

	
	private JasperPrint obtenerPdf(List<HasSolicitudesExamenes> lista) throws JRException {

		InputStream jasperStream;
		if(lista.get(0).getCabecera().getTipo().equals(Globales.SOLICITUD_EXAMEN_LABORATORIO)) {
			jasperStream = this.getClass().getResourceAsStream("/reports/reporteLaboratorio.jrxml");
		}else{
			jasperStream = this.getClass().getResourceAsStream("/reports/reporteImagenes.jrxml");
			lista.get(0).sortDetalles();
		}
		JasperDesign design = JRXmlLoader.load(jasperStream);
		JasperReport report = JasperCompileManager.compileReport(design);

		Map<String, Object> parametersMap = new HashMap<>();

		JRDataSource jrDataSource = new JRBeanCollectionDataSource(lista);

		parametersMap.put("DataSource", jrDataSource);
		parametersMap.put("PathToDetails","/reports/reporte_detalles.jasper");
		return JasperFillManager.fillReport(report, parametersMap, jrDataSource);
	}
	
	private String traducir(String fecha) {
		String[] fechaList = fecha.split(" ");
		switch(fechaList[2].toLowerCase()) { 
			case "january":
				fechaList[2] = "enero";
				break;
			case "february":
				fechaList[2] = "febrero";
				break;
			case "march":
				fechaList[2] = "marzo";
				break;
			case "april":
				fechaList[2] = "abril";
				break;
			case "may":
				fechaList[2] = "mayo";
				break;
			case "june":
				fechaList[2] = "junio";
				break;
			case "july":
				fechaList[2] = "julio";
				break;
			case "august":
				fechaList[2] = "agosto";
				break;
			case "september":
				fechaList[2] = "septiembre";
				break;
			case "october":
				fechaList[2] = "octubre";
				break;
			case "november":
				fechaList[2] = "noviembre";
				break;
			case "december":
				fechaList[2] = "diciembre";
				break;	
			default:
				break;
		}
		return String.join(" ", fechaList);
	}
}
