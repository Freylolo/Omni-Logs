package sasf.net.omapi.controller;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.activation.DataSource;
import javax.mail.util.ByteArrayDataSource;
import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import sasf.net.omapi.model.has.HasAgendas;
import sasf.net.omapi.model.has.HasAgendasPK;
import sasf.net.omapi.model.has.HasDetalleCita;
import sasf.net.omapi.model.has.HasDetalleCitaPK;
import sasf.net.omapi.model.has.HasEspecialidades;
import sasf.net.omapi.model.has.HasPagos;
import sasf.net.omapi.model.has.HasPagosPK;
import sasf.net.omapi.model.has.HasSucursales;
import sasf.net.omapi.model.has.ReportePago;
import sasf.net.omapi.model.has.dao.ActualizarCitaPorCodigo;
import sasf.net.omapi.model.has.dao.CancelarCita;
import sasf.net.omapi.model.has.dao.CancelarCitaPorCodigo;
import sasf.net.omapi.model.has.dao.CancelarOmni;
import sasf.net.omapi.model.has.transfer.IngresoCita;
import sasf.net.omapi.repository.has.HasAgendasRepository;
import sasf.net.omapi.repository.has.HasDetalleCitaRepository;
import sasf.net.omapi.repository.has.HasEspecialidadesRepository;
import sasf.net.omapi.repository.has.HasPagosRepository;
import sasf.net.omapi.repository.has.HasSegurosRepository;
import sasf.net.omapi.repository.has.HasSucursalesRepository;
import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;



@RestController
@RequestMapping("/hasAgendas")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasAgendasController {
	@Autowired
	private FuncionesGenerales fg;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private HasAgendasRepository repository;
	@Autowired
	private HasDetalleCitaController hasDetalleCitaController;
	@Autowired
	private HasPagosRepository pagosRepository;
	@Autowired
	private HasPagosController pagosController;
	@Autowired
	private HasDetalleCitaRepository hasDetalleCitaRepository;
	@Autowired
	private HasEspecialidadesRepository hasEspecialidadesRepository;
	@Autowired
	private HasSegurosRepository hasSegurosRepository;
	@Autowired
	private HasSucursalesRepository hasSucursalesRepository;

	@Value("${omni.responsable.devolucion}")
	private String responsableDevolucionPagos;

	//@ApiOperation(value = "", authorizations = { @Authorization(value = "Autorización token módulo has") })
	@PostMapping
	public ResponseEntity<?> ingresar(@RequestBody HasAgendas transaccion,
			HttpServletRequest request) {

		fg.validar(transaccion, HasAgendas.AgendaCreation.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
		transaccion.setUbicacionIngreso(request.getRemoteAddr());

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				Long id = fg.obtenerSecuenciaHas(transaccion.getId().getAgeLicencCodigo(), Globales.CODIGO_APLICACION_HAS,
						Globales.CODIGO_SECUENCIA_AGENDA);
				if (id == 0) {
					throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_AGENDA
							+" con licenciatario "+transaccion.getId().getAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION_HAS + " no existe");
				}
				transaccion.getId().setCodigo(id);
				Date fd = transaccion.getFecha();
				fd.setTime(transaccion.getHora().getTime());
				Date fh = Date.from(fd.toInstant());
				fh.setTime(fh.getTime()+(transaccion.getDuracion()*60000));
				/*if(!repository.buscarColisionFechas(transaccion.getId().getAgeLicencCodigo(),transaccion.getHagEquMeCodigo(),(transaccion.getHagEquMeCodigo()==null)? null:transaccion.getId().getAgeLicencCodigo() ,fd,fh,Globales.ESTADO_ANULADO,Globales.ESTADO_AGENDA_CANCELADA).isEmpty()) {
					throw new DataIntegrityViolationException(
							"Existen agendas en el horario seleccionado");
				}*/
				if(repository.existsById(transaccion.getId())){
					throw new DataIntegrityViolationException(
							"Agenda con código " + id +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
				}
				
				repository.save(transaccion);
			}
		});

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigoLicenciatario}/{id}")
				.buildAndExpand(transaccion.getId().getAgeLicencCodigo(), transaccion.getId().getCodigo()).toUri();
		return ResponseEntity.created(location).body(transaccion);
	}
	
	@PutMapping(path="/citaMedica/cancelar")
	public ResponseEntity<?> postMethodName(@RequestBody CancelarCita transaccion,HttpServletRequest request) {
		

        Optional<HasDetalleCita> detalleCitaOp = hasDetalleCitaRepository.findById(new HasDetalleCitaPK(transaccion.getHasDetalleCitaCodigo(),transaccion.getAgeLicencCodigo()));

		if(detalleCitaOp.isPresent()){
			HasDetalleCita detalleCita = detalleCitaOp.get();
			Optional<HasAgendas> agendaOp = repository.findById(new HasAgendasPK(detalleCita.getHasAgendasCodigo(),detalleCita.getHasAgendasLicencCodigo()));
			if(agendaOp.isPresent()){
				HasAgendas agenda = agendaOp.get();
				agenda.setEstadoAgenda(Globales.ESTADO_AGENDA_CANCELADA);
				actualizar(agenda,request);
				Optional<HasEspecialidades> especialidadOP = this.hasEspecialidadesRepository.findById(detalleCita.getHasEspecialidadId());
				String especialidad = especialidadOP.get().getNombre();
				String mensaje = String.format(
					"<p style=\"color:black;font-size:18px;\">Estimado(a), %s %s %s</p>"
					+ "<p style=\"color:black;font-size:18px;\">Le informamos que su cita médica programada para el día %s a las %s "
					+ "en el Centro Médico %s con el Dr(a). %s en el área %s ha sido cancelada.</p>"
					+ "<p style=\"color:black;font-size:18px;\">Si desea reprogramar su cita o necesita más información, "
					+ "puede contactarse con nuestros ejecutivos al 0959620617.</p>"
					+ "<p style=\"color:black;font-size:18px;\">Lamentamos los inconvenientes que esto pueda ocasionar y agradecemos su comprensión.</p>"
					+ "<p style=\"color:black;font-size:18px;\">Saludos cordiales,<br>OMNIHOSPITAL</p>"
					+ "<p style=\"color:black;font-size:14px;\">Este correo ha sido generado automáticamente, por favor no responda al mismo.</p>",
					transaccion.getPrimerNombre(),
					transaccion.getSegundoNombre()!=null?transaccion.getSegundoNombre():"",
					transaccion.getPrimerApellido(),
					agenda.getFechaF(),
					agenda.getHoraF(),
					detalleCita.getSucursal(),
					detalleCita.getMedico(),
					especialidad
				);
			    //fg.enviarEmail(transaccion.getCorreo(), mensaje, Globales.ASUNTO_CANCELACION_CITA);
				//revisar si la agenda ya fue pagada para emitir un correo de devolucion
				List<HasPagos> pagos = pagosRepository.buscarPorParametros(
						agenda.getId().getAgeLicencCodigo(),
						null, null, null, null, null, null,
						agenda.getId().getCodigo(),
						agenda.getId().getAgeLicencCodigo(),
						null, null,
						Globales.ESTADO_ANULADO
				);

				for (HasPagos pago : pagos) {
					if (pago.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
						System.out.println("Enviando correo de devolucion a " + transaccion.getCorreo());
						
						String fecha = agenda.getFechaF();
						String hora = agenda.getHoraF();
						String duracion = agenda.getDuracion().toString();
						String sucursal = detalleCita.getSucursal();
						String medico = detalleCita.getMedico();
						
						enviarCorreoDevolucion(agenda, pago,transaccion.getCorreo(),transaccion.getPrimerNombre(),
								transaccion.getPrimerApellido(),transaccion.getSegundoApellido(), fecha, hora, duracion, sucursal, medico, request);
					}
				}

				detalleCita.setEstado(Globales.ESTADO_ANULADO);
				hasDetalleCitaRepository.save(detalleCita);
			}
		}
		return new ResponseEntity<>("", HttpStatus.OK);
	}
	@PostMapping(path="/citaMedica/cancelarPorCodigo")
	public ResponseEntity<?> cancelarPorCodigo(@RequestBody CancelarCitaPorCodigo transaccion,HttpServletRequest request) {
		try{

			Long codigo=Long.parseLong(transaccion.getCodigo());
			List<HasDetalleCita> citas = hasDetalleCitaRepository.findByCodigoOmni(codigo);

			for(int i = 0;i<citas.size();i++){
				HasDetalleCita detalleCita = citas.get(i);
				Optional<HasAgendas> agendaOp = repository.findById(new HasAgendasPK(detalleCita.getHasAgendasCodigo(),detalleCita.getHasAgendasLicencCodigo()));
				if(agendaOp.isPresent()){
					HasAgendas agenda = agendaOp.get();
					agenda.setEstadoAgenda(Globales.ESTADO_AGENDA_CANCELADA);
					actualizar(agenda,request);
				}
				detalleCita.setEstado(Globales.ESTADO_ANULADO);
				hasDetalleCitaRepository.save(detalleCita);

			}
			return new ResponseEntity<>(new CancelarOmni("OK", null,null ), HttpStatus.OK);

		}catch (Exception e){

			return new ResponseEntity<>(new CancelarOmni("ERROR", null, e.getMessage()), HttpStatus.OK);
		}
	}
	
	@PostMapping(path="/citaMedica/actualizarPorCodigo")
	public ResponseEntity<?> actualizarPorCodigo(@RequestBody ActualizarCitaPorCodigo transaccion,HttpServletRequest request) {
		try{
			if(!(transaccion.getEstado().equals(Globales.ESTADO_AGENDA_CANCELADA) ||
				transaccion.getEstado().equals(Globales.ESTADO_AGENDA_FINALIZADA) ||
				transaccion.getEstado().equals(Globales.ESTADO_AGENDA_PENDIENTE) ||
				transaccion.getEstado().equals(Globales.ESTADO_AGENDA_PROGRAMADA) ||
				transaccion.getEstado().equals(Globales.ESTADO_AGENDA_INGRESADA))){
				return new ResponseEntity<>(new CancelarOmni("ERROR", null, "Los estados de la cita son: "+
					Globales.ESTADO_AGENDA_CANCELADA+ " (Cancelada),"+
					Globales.ESTADO_AGENDA_FINALIZADA + " (Finalizada),"+
					Globales.ESTADO_AGENDA_PENDIENTE + " (Pendiente),"+
					Globales.ESTADO_AGENDA_PROGRAMADA + " (Programada),"+
					Globales.ESTADO_AGENDA_INGRESADA + " (Ingresada)"
					), HttpStatus.OK);
					
			}

			Long codigo=Long.parseLong(transaccion.getCodigo());
			List<HasDetalleCita> citas = hasDetalleCitaRepository.findByCodigoOmni(codigo);

			for(int i = 0;i<citas.size();i++){
				HasDetalleCita detalleCita = citas.get(i);
				Optional<HasAgendas> agendaOp = repository.findById(new HasAgendasPK(detalleCita.getHasAgendasCodigo(),detalleCita.getHasAgendasLicencCodigo()));
				if(agendaOp.isPresent()){
					HasAgendas agenda = agendaOp.get();
					agenda.setEstadoAgenda(transaccion.getEstado());
					actualizar(agenda,request);
				}
				if(transaccion.getEstado().equals(Globales.ESTADO_AGENDA_CANCELADA)){
					detalleCita.setEstado(Globales.ESTADO_ANULADO);
				}else{
					detalleCita.setEstado(Globales.ESTADO_ACTIVO);
				}
				hasDetalleCitaRepository.save(detalleCita);

			}
			return new ResponseEntity<>(new CancelarOmni("OK", null,null ), HttpStatus.OK);

		}catch (Exception e){

			return new ResponseEntity<>(new CancelarOmni("ERROR", null, e.getMessage()), HttpStatus.OK);
		}
	}
	
	@PostMapping(path = "/citaMedica", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<?> agendar(@RequestBody IngresoCita transaccion,
			HttpServletRequest request) {

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				HasAgendas transaccionAgendas = new HasAgendas(new HasAgendasPK(-1L, transaccion.getId().getAgeLicencCodigo()),"",transaccion.getFecha(),
					transaccion.getHora(), null, null,transaccion.getDuracion(),null,
					transaccion.getHagPacienCodigo(), transaccion.getHagPacienLicencCodigo(), Globales.ESTADO_AGENDA_PROGRAMADA,
					null, null, transaccion.getLatActual(), transaccion.getLngActual(),
					null, null, null, null, null, transaccion.getUsuarioIngreso(), transaccion.getFechaIngreso(),null,null, transaccion.getEstadoAgenda());
				
				
					
				ingresar(transaccionAgendas, request);//ingresar agenda

				transaccion.setHasAgendasLicencCodigo(transaccion.getId().getAgeLicencCodigo());
				transaccion.setHasAgendasCodigo(transaccionAgendas.getId().getCodigo());

				hasDetalleCitaController.ingresar(new HasDetalleCita(transaccion), request);//ingresar detalle cita

				HasPagos transaccionPagos = new HasPagos(new HasPagosPK(-1L,transaccion.getId().getAgeLicencCodigo() ), null, transaccion.getValor(), null,new Date(), Globales.ESTADO_PAGO_PENDIENTE, 
				transaccion.getHagPacienLicencCodigo(), transaccion.getHagPacienCodigo(), transaccionAgendas.getId().getCodigo(), transaccionAgendas.getId().getAgeLicencCodigo(), transaccion.getUsuarioIngreso(),transaccion.getFechaIngreso(), "A");
				transaccionPagos.setAgeFormasPagosCodigo(Globales.CODIGO_FORMA_DE_PAGO);
				transaccionPagos.setAgeFormasPagosLicencCodigo(Globales.CODIGO_LICEN_FORMA_DE_PAGO);
				pagosController.ingresar(transaccionPagos,request);//ingresar pago
			}

		});
		
		HasSucursales sucursal = this.hasSucursalesRepository.buscarPorCodigoOmni(transaccion.getCodigoSucursalOmni()).get(0);
		String mensaje = generarCorreoPaciente(transaccion, sucursal.getEmailBody() );
		fg.enviarEmail(transaccion.getEmail(), mensaje, Globales.ASUNTO_CREACION_CITA_PACIENTE);
		String seguro = null;
		if(transaccion.getOtroSeguro()!=null && 
			!transaccion.getOtroSeguro().trim().isEmpty()){
				seguro = transaccion.getOtroSeguro();
		}else if(transaccion.getHasSegurosId()!=null ){
			seguro = this.hasSegurosRepository.getOne(transaccion.getHasSegurosId()).getNombre();	
		}
		
		mensaje = "<p style=\"color:black;font-size:18px;\">Estimado equipo de OMNI Hospital,</p>";
			mensaje += "<p style=\"color:black;font-size:18px;\">Se ha agendado una nueva cita con los siguientes detalles:</p>";
			mensaje += "<ul style=\"color:black;font-size:18px;\">";
			mensaje += "<li><b>Nombre del paciente:</b> " + transaccion.getPrimerNombre() + " " + (transaccion.getSegundoNombre()!=null? transaccion.getSegundoNombre()+" ":"") + transaccion.getPrimerApellido()+ " "+ (transaccion.getSegundoApellido()!=null? transaccion.getSegundoApellido():"") + "</li>";
			mensaje += "<li><b>Cédula de identidad:</b> " + transaccion.getCedula() + "</li>";
			mensaje += "<li><b>Fecha de la cita:</b> " + transaccion.getFechaF() + "</li>";
			mensaje += "<li><b>Hora de la cita:</b> " + transaccion.getHoraF() + "</li>";
			mensaje += "<li><b>Médico asignado:</b> " + transaccion.getMedico() + "</li>";
			mensaje += "<li><b>Sucursal:</b> " + transaccion.getSucursal() + "</li>";
			mensaje += "<li><b>Dirección:</b> " + transaccion.getDireccion() + "</li>";
			mensaje += "<li><b>Código de la cita:</b> " + transaccion.getCodigoCita() + "</li>";
			if(seguro!=null) mensaje += "<li><b>Seguro:</b> " + seguro+ "</li>";
			mensaje += "</ul>";
			mensaje += "<p style=\"color:black;font-size:18px;\">Por favor, asegúrese de coordinar los preparativos necesarios para esta cita.</p>";

		fg.enviarEmail(sucursal.getEmail(), mensaje, Globales.ASUNTO_CREACION_CITA);

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigoLicenciatario}/{id}")
				.buildAndExpand(transaccion.getId().getAgeLicencCodigo(), transaccion.getId().getCodigo()).toUri();
		return ResponseEntity.created(location).body(transaccion);
	}

	@PutMapping(path = "/citaMedica", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<?> reagendar(@RequestBody IngresoCita transaccion,
			HttpServletRequest request) {

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				HasAgendas transaccionAgendas = new HasAgendas(new HasAgendasPK(transaccion.getHasAgendasCodigo(), transaccion.getHasAgendasLicencCodigo()),".",transaccion.getFecha(),
					transaccion.getHora(), null, null,transaccion.getDuracion(),null,
					transaccion.getHagPacienCodigo(), transaccion.getHagPacienLicencCodigo(), transaccion.getEstadoAgenda(),
					null, null, transaccion.getLatActual(), transaccion.getLngActual(),
					null, null, null, null, null, null,null, transaccion.getUsuarioIngreso(), transaccion.getFechaIngreso(), transaccion.getEstado());
				
				List<HasPagos> pagos = pagosRepository.buscarPorParametros(transaccion.getId().getAgeLicencCodigo(), null, null, null, null, null, null, transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo(), null, null, Globales.ESTADO_ANULADO);
				
				for (HasPagos pago: pagos) {
					if (Double.parseDouble(pago.getUrlPago()) <  Double.parseDouble(transaccion.getValor())) {
						throw new DataIntegrityViolationException("El nuevo valor del pago es mayor al anterior.");
					}
				}
				
				actualizar(transaccionAgendas, request);//ingresar agenda

				hasDetalleCitaController.actualizar(new HasDetalleCita(transaccion), request);//ingresar detalle cita

				
				/*
				HasPagos transaccionPagos = pagosRepository.buscarPorParametros(null, null, null, null, null, null, null, transaccion.getHasAgendasCodigo(), transaccion.getHasAgendasLicencCodigo(), null, null, null).get(0); 				transaccionPagos.setAgeFormasPagosCodigo(Globales.CODIGO_FORMA_DE_PAGO);
				transaccionPagos.setAgeFormasPagosLicencCodigo(Globales.CODIGO_LICEN_FORMA_DE_PAGO);
				pagosController.ingresar(transaccionPagos,request);//ingresar pago*/
			}

		});

		HasSucursales sucursal = this.hasSucursalesRepository.buscarPorCodigoOmni(transaccion.getCodigoSucursalOmni()).get(0);
		String mensaje = generarCorreoPaciente(transaccion, sucursal.getEmailBody());
		fg.enviarEmail(transaccion.getEmail(), mensaje, Globales.ASUNTO_CREACION_CITA_PACIENTE);

		String seguro = null;
		if(transaccion.getOtroSeguro()!=null && 
			!transaccion.getOtroSeguro().trim().isEmpty()){
				seguro = transaccion.getOtroSeguro();
		}else if(transaccion.getHasSegurosId()!=null ){
			seguro = this.hasSegurosRepository.getOne(transaccion.getHasSegurosId()).getNombre();	
		}
		mensaje = "<p style=\"color:black;font-size:18px;\">Estimado equipo de OMNI Hospital,</p>";
			mensaje += "<p style=\"color:black;font-size:18px;\">Se ha agendado una nueva cita con los siguientes detalles:</p>";
			mensaje += "<ul style=\"color:black;font-size:18px;\">";
			mensaje += "<li><b>Nombre del paciente:</b> " + transaccion.getPrimerNombre() + " " + (transaccion.getSegundoNombre()!=null? transaccion.getSegundoNombre()+" ":"") + transaccion.getPrimerApellido()+ " "+ (transaccion.getSegundoApellido()!=null? transaccion.getSegundoApellido():"") + "</li>";
			mensaje += "<li><b>Cédula de identidad:</b> " + transaccion.getCedula() + "</li>";
			mensaje += "<li><b>Fecha de la cita:</b> " + transaccion.getFechaF() + "</li>";
			mensaje += "<li><b>Hora de la cita:</b> " + transaccion.getHoraF() + "</li>";
			mensaje += "<li><b>Médico asignado:</b> " + transaccion.getMedico() + "</li>";
			mensaje += "<li><b>Sucursal:</b> " + transaccion.getSucursal() + "</li>";
			mensaje += "<li><b>Dirección:</b> " + transaccion.getDireccion() + "</li>";
			mensaje += "<li><b>Código de la cita:</b> " + transaccion.getCodigoCita() + "</li>";
			if(seguro!=null) mensaje += "<li><b>Seguro:</b> " + seguro+ "</li>";
			mensaje += "</ul>";
			mensaje += "<p style=\"color:black;font-size:18px;\">Por favor, asegúrese de coordinar los preparativos necesarios para esta cita.</p>";

		fg.enviarEmail(sucursal.getEmail(), mensaje, Globales.ASUNTO_CREACION_CITA);

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigoLicenciatario}/{id}")
				.buildAndExpand(transaccion.getId().getAgeLicencCodigo(), transaccion.getId().getCodigo()).toUri();
		return ResponseEntity.created(location).body(transaccion);
	}

	@PutMapping
	public ResponseEntity<?> actualizar(@RequestBody HasAgendas transaccion, HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				fg.validar(transaccion, HasAgendas.AgendaUpdate.class);
				fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
				transaccion.setUbicacionModificacion(request.getRemoteAddr());
				
		
				if (!repository.existsById(
						new HasAgendasPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
					throw new NoResultException("Agenda con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
				}
				if(transaccion.getEstadoAgenda().equals(Globales.ESTADO_AGENDA_CANCELADA)) {
					List<HasPagos> pagos = pagosRepository.buscarPorParametros(transaccion.getId().getAgeLicencCodigo(), null, null, null, null, null, null, transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo(), null, null, Globales.ESTADO_ANULADO);
					for(HasPagos pago : pagos) {
						if(!pago.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
							pago.setEstado(Globales.ESTADO_ANULADO);
							pago.setUsuarioModificacion(transaccion.getUsuarioModificacion());
							pagosController.actualizarSinAgenda(pago, request);
						}
					}
				}
				
				validacionesPut(transaccion);
				repository.save(transaccion);
			}
		});


		return new ResponseEntity<>("", HttpStatus.OK);
	}
	
	
	@PutMapping("/actualizarNoToken")
	public ResponseEntity<?> actualizarNoToken(@RequestBody HasAgendas transaccion, HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				fg.validar(transaccion, HasAgendas.AgendaUpdate.class);
				fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
				transaccion.setUbicacionModificacion(request.getRemoteAddr());
				
		
				if (!repository.existsById(
						new HasAgendasPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
					throw new NoResultException("Agenda con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
				}
				if(transaccion.getEstadoAgenda().equals(Globales.ESTADO_AGENDA_CANCELADA)) {
					List<HasPagos> pagos = pagosRepository.buscarPorParametros(transaccion.getId().getAgeLicencCodigo(), null, null, null, null, null, null, transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo(), null, null, Globales.ESTADO_ANULADO);
					for(HasPagos pago : pagos) {
						if(!pago.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
							pago.setEstado(Globales.ESTADO_ANULADO);
							pago.setUsuarioModificacion(transaccion.getUsuarioModificacion());
							pagosController.actualizarSinAgenda(pago, request);
						}
					}
				}
				validacionesPut2(transaccion);
				repository.save(transaccion);
			}
		});
		return new ResponseEntity<>("", HttpStatus.OK);
	}
	
	/*
	@PutMapping
	public ResponseEntity<?> actualizar(@RequestBody HasAgendas transaccion, HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				fg.validar(transaccion, HasAgendas.AgendaUpdate.class);
				fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
				transaccion.setUbicacionModificacion(request.getRemoteAddr());
				
		
				if (!repository.existsById(
						new HasAgendasPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
					throw new NoResultException("Agenda con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
				}
				if(transaccion.getEstadoAgenda().equals(Globales.ESTADO_AGENDA_CANCELADA)) {
					List<HasPagos> pagos = pagosRepository.buscarPorParametros(transaccion.getId().getAgeLicencCodigo(), null, null, null, null, null, null, transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo(), null, null, Globales.ESTADO_ANULADO);
					for(HasPagos pago : pagos) {
						if(!pago.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
							pago.setEstado(Globales.ESTADO_ANULADO);
							pago.setUsuarioModificacion(transaccion.getUsuarioModificacion());
							pagosController.actualizarSinAgenda(pago, request);
						}
					}
				}
				validacionesPut(transaccion);
				repository.save(transaccion);
			}
		});

		return new ResponseEntity<>("", HttpStatus.OK);
	}*/
	void validacionesPut(HasAgendas transaccion) {
		Date fd = null, fh = null;
		Optional<HasAgendas> agenda=repository.findById(transaccion.getId());

		if(transaccion.getDiagnostico()==null) {
			transaccion.setDiagnostico(agenda.get().getDiagnostico());
		}

		if(transaccion.getDuracion()==null) {
			transaccion.setDuracion(agenda.get().getDuracion());
		}
		if(transaccion.getEstadoAgenda()==null) {
			transaccion.setEstadoAgenda(agenda.get().getEstadoAgenda());
		}
		if(transaccion.getFechaAnterior()==null) {
			transaccion.setFechaAnterior(agenda.get().getFechaAnterior());
		}
		if(transaccion.getHora()==null) {
			transaccion.setHora(agenda.get().getHora());
		}else {
			if(!transaccion.getHora().equals(agenda.get().getHora())) {
				transaccion.setHoraAnterior(agenda.get().getHora());
			}
		}
		if(transaccion.getFecha()==null) {
			transaccion.setFecha(agenda.get().getFecha());
			fd = transaccion.getFecha();
			fd.setTime(transaccion.getHora().getTime());
			fh = Date.from(fd.toInstant());
			fh.setTime(fh.getTime()+(transaccion.getDuracion()*60000));
		}
		else {
			fd = transaccion.getFecha();
			fd.setTime(transaccion.getHora().getTime());
			fh = Date.from(fd.toInstant());
			fh.setTime(fh.getTime()+(transaccion.getDuracion()*60000));
			if(!transaccion.getFecha().equals(agenda.get().getFecha())) {
				transaccion.setFechaAnterior(agenda.get().getFecha());
			}
		}
		if(transaccion.getHagPacienCodigo()==null) {
			transaccion.setHagPacienCodigo(agenda.get().getHagPacienCodigo());
		}
		if(transaccion.getHagPacienLicencCodigo()==null) {
			transaccion.setHagPacienLicencCodigo(agenda.get().getHagPacienLicencCodigo());
		}
		if(transaccion.getHoraAnterior()==null) {
			transaccion.setHoraAnterior(agenda.get().getHoraAnterior());
		}

		if(transaccion.getObservacion()==null) {
			transaccion.setObservacion(agenda.get().getObservacion());
		}

	}

	void validacionesPut2(HasAgendas transaccion) {
		Date fd = null, fh = null;
		Optional<HasAgendas> agenda=repository.findById(transaccion.getId());

		if(transaccion.getDiagnostico()==null) {
			transaccion.setDiagnostico(agenda.get().getDiagnostico());
		}

		if(transaccion.getDuracion()==null) {
			transaccion.setDuracion(agenda.get().getDuracion());
		}
		if(transaccion.getEstadoAgenda()==null) {
			transaccion.setEstadoAgenda(agenda.get().getEstadoAgenda());
		}
		if(transaccion.getFechaAnterior()==null) {
			transaccion.setFechaAnterior(agenda.get().getFechaAnterior());
		}
		if(transaccion.getHora()==null) {
			transaccion.setHora(agenda.get().getHora());
		}else {
			if(!transaccion.getHora().equals(agenda.get().getHora())) {
				transaccion.setHoraAnterior(agenda.get().getHora());
			}
		}
		if(transaccion.getFecha()==null) {
			transaccion.setFecha(agenda.get().getFecha());
			fd = transaccion.getFecha();
			fd.setTime(transaccion.getHora().getTime());
			fh = Date.from(fd.toInstant());
			fh.setTime(fh.getTime()+(transaccion.getDuracion()*60000));
		}
		else {
			fd = transaccion.getFecha();
			fd.setTime(transaccion.getHora().getTime());
			fh = Date.from(fd.toInstant());
			fh.setTime(fh.getTime()+(transaccion.getDuracion()*60000));
			if(fd.before(new Date())) {
				throw new DataIntegrityViolationException(
						"No se puede agendar una cita antes de la fecha actual");
			}
			if(!transaccion.getFecha().equals(agenda.get().getFecha())) {
				transaccion.setFechaAnterior(agenda.get().getFecha());
			}
		}
		if(transaccion.getHagEquMeCodigo()==null) {
			transaccion.setHagEquMeCodigo(agenda.get().getHagEquMeCodigo());
		}
		if(transaccion.getHagEquMeLicencCodigo()==null) {
			transaccion.setHagEquMeLicencCodigo(agenda.get().getHagEquMeLicencCodigo());
		}
		if(transaccion.getHagPacienCodigo()==null) {
			transaccion.setHagPacienCodigo(agenda.get().getHagPacienCodigo());
		}
		if(transaccion.getHagPacienLicencCodigo()==null) {
			transaccion.setHagPacienLicencCodigo(agenda.get().getHagPacienLicencCodigo());
		}
		if(transaccion.getHoraAnterior()==null) {
			transaccion.setHoraAnterior(agenda.get().getHoraAnterior());
		}
		

		if(transaccion.getObservacion()==null) {
			transaccion.setObservacion(agenda.get().getObservacion());
		}
		

		List<HasAgendas> lista;
		
		if (transaccion.getHagEquMeCodigo() != null && transaccion.getHagEquMeLicencCodigo() != null) {
			lista = repository.buscarColisionFechasEquMed(transaccion.getId().getAgeLicencCodigo(),transaccion.getHagEquMeCodigo(),(transaccion.getHagEquMeCodigo()==null)? null:transaccion.getId().getAgeLicencCodigo() ,fd,fh,Globales.ESTADO_ANULADO,Globales.ESTADO_AGENDA_CANCELADA);
			
		}else {
			lista = repository.buscarColisionFechas(transaccion.getId().getAgeLicencCodigo(),fd,fh,Globales.ESTADO_ANULADO,Globales.ESTADO_AGENDA_CANCELADA);
			
		}
		int contador = 0;
		for (HasAgendas hasAgendas : lista) {
			if (!hasAgendas.getId().getCodigo().equals(transaccion.getId().getCodigo())) {
				contador += 1;
			}
		}
		if (contador > 0)
		{
			throw new DataIntegrityViolationException(
					"Existen agendas en el horario seleccionado");
		}
		/*if(!repository.buscarColisionFechas(transaccion.getId().getAgeLicencCodigo(),transaccion.getHagEquMeCodigo(),(transaccion.getHagEquMeCodigo()==null)? null:transaccion.getId().getAgeLicencCodigo() ,fd,fh,Globales.ESTADO_ANULADO).isEmpty()) {
			
		}*/

	}
	
	
	String generarCorreoPaciente(IngresoCita transaccion, String plantillaMensaje) {
		Optional<HasEspecialidades> especialidadOP = this.hasEspecialidadesRepository.findById(transaccion.getHasEspecialidadId());
		String especialidad = especialidadOP.get().getNombre();
		 String mensaje = String.format(plantillaMensaje,
			transaccion.getPrimerNombre(),
			transaccion.getSegundoNombre()!=null?transaccion.getSegundoNombre():"",
			transaccion.getPrimerApellido(),
			transaccion.getFechaF(),
			transaccion.getHoraF(),
			transaccion.getMedico(),
			especialidad
		);
		return mensaje;
	}

	private void enviarCorreoDevolucion(HasAgendas transaccion,HasPagos pago,String correo,String primerNombre,
										String primerApellido, String segundoApellido, String fecha, String hora, String duracion,
										String sucursal, String medico,
										HttpServletRequest request) {
		try {
			DataSource attachment = generarReportePago(pago, transaccion,request);

			String asunto = Globales.ASUNTO_DEVOLUCION_PAGO_CANCELAMIENTO_AGENDA;
			String responsableDevolucion = responsableDevolucionPagos;
			
			
			String mensaje = "<p style=\"color:black;font-size:18px;\">Estimado(a) <b>"+primerNombre+" "+primerApellido+" " +
					segundoApellido+ "</b>,</p>"
					+ "<p style=\"color:black;font-size:18px;\">Se ha generado el proceso de devolución del pago correspondiente "
					+ "a su cita agendada el día " + fecha + " a la hora " + hora + " con una duración de "  + duracion  + " minutos en "
							+ "la sucursal " + sucursal + " con el médico " + medico  + " y con código <b>"
					+ transaccion.getId().getCodigo() + "</b>.</p>"
					+ "<p style=\"color:black;font-size:18px;\">Comunicarse con <b>"
					+ responsableDevolucion + "</b> para gestionar el proceso de devolución.</p>"
					+ "<p style=\"color:black;font-size:18px;\">Saludos cordiales,<br>OMNIHOSPITAL</p>"
					+ "<p style=\"color:black;font-size:14px;\">Este correo ha sido generado automáticamente, por favor no responda al mismo.</p>";

			if (!correo.isEmpty()) {
				fg.enviarEmailConPagoAdjunto(correo, mensaje, asunto,attachment);
			}

		} catch (Exception e) {
			e.printStackTrace();
			throw new NoResultException("Error al enviar correo de devolución: " + e.getMessage());
		}
	}
	private DataSource generarReportePago(HasPagos pago, HasAgendas transaccion, HttpServletRequest request) {
		try {
			String nombre = "";
			String cedulaPaciente = "";
			String correoPaciente = "";
			String celular = "";
			String direccion = "";
			String equipoDesc = "";

			// Paciente
			JSONArray pacienteArr = fg.getPacienteJSON(
					transaccion.getHagPacienCodigo(),
					transaccion.getHagPacienLicencCodigo().intValue(),
					request
			);
			JSONObject paciente = pacienteArr.length() > 0 ? pacienteArr.getJSONObject(0) : new JSONObject();

			if (paciente.has("correoElectronico") && !paciente.isNull("correoElectronico")) {
				correoPaciente = paciente.getString("correoElectronico");
			}
			if (paciente.has("numeroIdentificacion") && !paciente.isNull("numeroIdentificacion")) {
				cedulaPaciente = paciente.getString("numeroIdentificacion");
			}
			if (paciente.has("primerNombre") && !paciente.isNull("primerNombre")) {
				nombre = paciente.getString("primerNombre");
			}
			if (paciente.has("segundoNombre") && !paciente.isNull("segundoNombre")) {
				nombre += " " + paciente.getString("segundoNombre");
			}
			if (paciente.has("apellidoPaterno") && !paciente.isNull("apellidoPaterno")) {
				nombre += " " + paciente.getString("apellidoPaterno");
			}
			if (paciente.has("apellidoMaterno") && !paciente.isNull("apellidoMaterno")) {
				nombre += " " + paciente.getString("apellidoMaterno");
			}
			if (paciente.has("celular") && !paciente.isNull("celular")) {
				celular = paciente.getString("celular");
			}
			if (paciente.has("direccionPrincipal") && !paciente.isNull("direccionPrincipal")) {
				direccion = paciente.getString("direccionPrincipal");
			}

//			// Equipo
//			JSONArray equipoArr = fg.getHagEquMedJSON(transaccion, request);
//			JSONObject equipo = equipoArr.length() > 0 ? equipoArr.getJSONObject(0) : new JSONObject();
//			if (equipo.has("descripcion") && !equipo.isNull("descripcion")) {
//				equipoDesc = equipo.getString("descripcion");
//			}

			// Crear bean del reporte
			ReportePago reporte = new ReportePago(
					nombre,
					cedulaPaciente,
					direccion,
					celular,
					pago.getUrlPago(),
					equipoDesc
			);

			List<ReportePago> listReporte = new LinkedList<>();
			listReporte.add(reporte);

			InputStream jasperStream = this.getClass().getResourceAsStream("/reports/detallePago.jrxml");
			//InputStream jasperStream = Files.newInputStream(Paths.get("/reports/detallePago.jrxml"));
			JasperDesign design = JRXmlLoader.load(jasperStream);
			JasperReport report = JasperCompileManager.compileReport(design);

			JRDataSource jrDataSource = new JRBeanCollectionDataSource(listReporte);
			Map<String, Object> parametersMap = new HashMap<>();
			parametersMap.put("DataSource", jrDataSource);

			InputStream logoStream = this.getClass().getResourceAsStream("/reports/logoomni.png");
			parametersMap.put("LOGO", logoStream);

			InputStream pieStream = this.getClass().getResourceAsStream("/reports/pieReporteExamenes.jpg");
			parametersMap.put("PIE", pieStream);

			JasperPrint jasperPrint = JasperFillManager.fillReport(report, parametersMap, jrDataSource);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, baos);

			return new ByteArrayDataSource(baos.toByteArray(), "application/pdf");

		} catch (Exception e) {
			e.printStackTrace();
			throw new NoResultException("Error al generar el PDF de pago: " + e.getMessage());
		}
	}
}
