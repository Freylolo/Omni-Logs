package sasf.net.omapi.controller;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;
import java.util.stream.Collectors;

import javax.activation.DataSource;
import javax.mail.util.ByteArrayDataSource;
import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javassist.NotFoundException;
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
import sasf.net.omapi.model.has.HasAgendas;
import sasf.net.omapi.model.has.HasAgendasPK;
import sasf.net.omapi.model.has.HasPagos;
import sasf.net.omapi.model.has.HasPagosPK;
import sasf.net.omapi.model.has.ReportePago;
import sasf.net.omapi.repository.has.HasAgendasRepository;
import sasf.net.omapi.repository.has.HasPagosRepository;
import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;
import sasf.net.omapi.utils.ManejadorExcepciones;

@RestController
@RequestMapping("/hasPagos")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasPagosController {

	@Autowired
	private FuncionesGenerales fg;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private HasPagosRepository repository;

	@Autowired
	private HasAgendasRepository agendaRepository;

//	@Autowired
//	private HasSolicitudesMedicasRepository solMedRepository;
	
	@Autowired
	private HasAgendasController agendaController;
	
	
	
	@GetMapping(path = "/{codigoLicenciatario}/{codigo}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<?> consultarPorId(@PathVariable Integer codigoLicenciatario, @PathVariable Long codigo,HttpServletRequest request)
			throws NotFoundException {

		Optional<HasPagos> pago = repository.findById(new HasPagosPK(codigo, codigoLicenciatario));
		if (!pago.isPresent() || pago.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
			throw new NoResultException("Pago con código " + codigo +" y licenciatario "+codigoLicenciatario+ " no existe");
		}
		pago.get().setHasAgendas(agendaRepository.findById(new HasAgendasPK(pago.get().getHasAgendaCodigo(),pago.get().getHasAgendaLicencCodigo())).orElse(null));
		if(pago.get().getHasAgendas() != null) {
			pago.get().getHasAgendas().setHagEquMe(fg.getHagEquMedJSON(pago.get().getHasAgendas(), request).toList());
			JSONArray joArr=fg.getPacienteJSON(pago.get().getHasAgendas().getHagPacienCodigo(), pago.get().getHasAgendas().getHagPacienLicencCodigo(), request);
			if(joArr.length()==1) {
				JSONObject jo=joArr.getJSONObject(0);
				String nombre="";
				if(jo.has("primerNombre")) {
					if(!jo.isNull("primerNombre")) {
						nombre =nombre+jo.getString("primerNombre")+" ";
					}
				}
				if(jo.has("apellidoPaterno")) {
					if(!jo.isNull("apellidoPaterno")) {
						nombre =nombre+jo.getString("apellidoPaterno");
					}
				}
				pago.get().getHasAgendas().setNombrePaciente(nombre);
				if(jo.has("numeroIdentificacion")) {
					if(!jo.isNull("numeroIdentificacion")) {
						pago.get().getHasAgendas().setCedulaPaciente(jo.getString("numeroIdentificacion")) ;
					}
				}
			}
		}
		return new ResponseEntity<>(pago.get(), HttpStatus.OK);
	}
	
	//@ApiOperation(value = "", authorizations = { @Authorization(value = "Autorización token módulo has") })
	@PostMapping
	public ResponseEntity<?> ingresar(@RequestBody HasPagos transaccion,
			HttpServletRequest request) {

		fg.validar(transaccion, HasPagos.PagoCreation.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
		transaccion.setUbicacionIngreso(request.getRemoteAddr());

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {

				HasAgendas agenda=agendaRepository.findById(new HasAgendasPK(transaccion.getHasAgendaCodigo(), transaccion.getHasAgendaLicencCodigo())).orElse(null);

//				if(!agenda.isPresent() || agenda.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
//					throw new NoResultException("Agenda con código " + transaccion.getHasAgendaCodigo() +" y licenciatario "+transaccion.getHasAgendaLicencCodigo()+ " no existe");
//				}

				Long id = fg.obtenerSecuenciaHas(transaccion.getId().getAgeLicencCodigo(), Globales.CODIGO_APLICACION_HAS,
						Globales.CODIGO_SECUENCIA_PAGO);
				if (id == 0) {
					throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_PAGO
							+" con licenciatario "+transaccion.getId().getAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION_HAS + " no existe");
				}
				transaccion.getId().setCodigo(id);
				if(repository.existsById(transaccion.getId())){
					throw new DataIntegrityViolationException(
							"Pago con código " + id +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
				}
				repository.save(transaccion);

				if(agenda != null && transaccion.getEstadoPago().equals(Globales.ESTADO_PAGO_PENDIENTE)) {
					//agenda.get().setFecha(null);
					agenda.setUsuarioModificacion(transaccion.getUsuarioIngreso());
					agenda.setEstadoAgenda(Globales.ESTADO_AGENDA_PROGRAMADA);
					agenda.setFechaEstado(transaccion.getFechaEstado());
					agenda.setFechaModificacion(transaccion.getFechaIngreso());
					ResponseEntity<?> responseAgenda=agendaController.actualizar(agenda, request);
					if(!responseAgenda.getStatusCode().equals(HttpStatus.OK)) {
						throw new DataIntegrityViolationException("No se pudo actualizar estado agenda");
					}
				}

			}
		});

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigoLicenciatario}/{id}")
				.buildAndExpand(transaccion.getId().getAgeLicencCodigo(), transaccion.getId().getCodigo()).toUri();
		return ResponseEntity.created(location).body(transaccion);
	}

	@PostMapping("/varios")
	public ResponseEntity<?> ingresarVarios(@RequestBody List<HasPagos> transacciones,
			HttpServletRequest request) {

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasPagos transaccion : transacciones) {
					fg.validar(transaccion, HasPagos.PagoCreation.class);
					fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
					transaccion.setUbicacionIngreso(request.getRemoteAddr());

					HasAgendas agenda=agendaRepository.findById(new HasAgendasPK(transaccion.getHasAgendaCodigo(), transaccion.getHasAgendaLicencCodigo())).orElse(null);

//					if(!agenda.isPresent() || agenda.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
//						throw new NoResultException("Agenda con código " + transaccion.getHasAgendaCodigo() +" y licenciatario "+transaccion.getHasAgendaLicencCodigo()+ " no existe");
//					}


					Long id = fg.obtenerSecuencia(transaccion.getId().getAgeLicencCodigo(), Globales.CODIGO_APLICACION,
							Globales.CODIGO_SECUENCIA_PAGO);
					if (id == 0) {
						throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_PAGO
								+" con licenciatario "+transaccion.getId().getAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION + " no existe");
					}
					transaccion.getId().setCodigo(id);
					if(repository.existsById(transaccion.getId())){
						throw new DataIntegrityViolationException(
								"Pago con código " + id +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
					}
					repository.save(transaccion);

					if(agenda != null && transaccion.getEstadoPago().equals(Globales.ESTADO_PAGO_PENDIENTE)) {
						agenda.setUsuarioModificacion(transaccion.getUsuarioIngreso());
						agenda.setEstadoAgenda(Globales.ESTADO_AGENDA_PENDIENTE);
						agenda.setFechaEstado(transaccion.getFechaEstado());
						agenda.setFechaModificacion(transaccion.getFechaIngreso());
						ResponseEntity<?> responseAgenda=agendaController.actualizar(agenda, request);
						if(!responseAgenda.getStatusCode().equals(HttpStatus.OK)) {
							throw new DataIntegrityViolationException("No se pudo actualizar estado agenda");
						}
					}
				}
			}
		});

		return new ResponseEntity<>(transacciones, HttpStatus.CREATED);
	}
	
	public void actualizarSinAgenda(@RequestBody HasPagos transaccion, HttpServletRequest request) {
		fg.validar(transaccion, HasPagos.PagoUpdate.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
		transaccion.setUbicacionModificacion(request.getRemoteAddr());

		if (repository.findById(transaccion.getId()).get().getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
			throw new DataIntegrityViolationException("No se puede modificar una agenda pagada");
		}
		else {
			if (!repository.existsById(
					new HasPagosPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
				throw new NoResultException("Pago con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
			}
			validacionesPut(transaccion,request);
			repository.save(transaccion);
		}
	}

	void validacionesPut(HasPagos transaccion,HttpServletRequest request) {

		Optional<HasPagos> pago=repository.findById(transaccion.getId());



		if(transaccion.getFechaPago()==null) {
			transaccion.setFechaPago(pago.get().getFechaPago());
		}
		if(transaccion.getHagPacienCodigo()==null) {
			transaccion.setHagPacienCodigo(pago.get().getHagPacienCodigo());
		}
		if(transaccion.getHagPacienLicencCodigo()==null) {
			transaccion.setHagPacienLicencCodigo(pago.get().getHagPacienLicencCodigo());
		}

		if(transaccion.getHasAgendaCodigo()==null) {
			transaccion.setHasAgendaCodigo(pago.get().getHasAgendaCodigo());
		}
		if(transaccion.getHasAgendaLicencCodigo()==null) {
			transaccion.setHasAgendaLicencCodigo(pago.get().getHasAgendaLicencCodigo());
		}

		HasAgendas agenda=agendaRepository.findById(new HasAgendasPK(transaccion.getHasAgendaCodigo(), transaccion.getHasAgendaLicencCodigo())).orElse(null);

//		if(!agenda.isPresent() || agenda.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
//			throw new NoResultException("Agenda con código " + transaccion.getHasAgendaCodigo() +" y licenciatario "+transaccion.getHasAgendaLicencCodigo()+ " no existe");
//		}

		if(transaccion.getEstadoPago()==null) {
			transaccion.setEstadoPago(pago.get().getEstadoPago());
		}else {
			if(transaccion.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
				if(!transaccion.getEstadoPago().equals(pago.get().getEstado()) && agenda !=null) {

					agenda.setUsuarioModificacion(transaccion.getUsuarioModificacion());
					agenda.setEstadoAgenda(Globales.ESTADO_AGENDA_PROGRAMADA);
					agenda.setFechaEstado(transaccion.getFechaEstado());
					agenda.setFechaModificacion(transaccion.getFechaIngreso());
					ResponseEntity<?> responseAgenda=agendaController.actualizar(agenda, request);
					if(!responseAgenda.getStatusCode().equals(HttpStatus.OK)) {
						throw new DataIntegrityViolationException("No se pudo actualizar estado agenda");
					}
				}
			}
		}

		if(transaccion.getObservacion()==null) {
			transaccion.setObservacion(pago.get().getObservacion());
		}
		if(transaccion.getReferencia()==null) {
			transaccion.setReferencia(pago.get().getReferencia());
		}
		if(transaccion.getUrlPago()==null) {
			transaccion.setUrlPago(pago.get().getUrlPago());
		}

		if(transaccion.getAgeFormasPagosCodigo()==null) {
			transaccion.setAgeFormasPagosCodigo(pago.get().getAgeFormasPagosCodigo());
		}
		if(transaccion.getAgeFormasPagosLicencCodigo()==null) {
			transaccion.setAgeFormasPagosLicencCodigo(pago.get().getAgeFormasPagosLicencCodigo());
		}

	}

	@PutMapping
	public ResponseEntity<?> actualizar(@RequestBody HasPagos transaccion, HttpServletRequest request) {
		fg.validar(transaccion, HasPagos.PagoUpdate.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
		transaccion.setUbicacionModificacion(request.getRemoteAddr());

		if (repository.findById(transaccion.getId()).get().getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
			throw new DataIntegrityViolationException("No se puede modificar una agenda pagada");
		}
		else {
			if(transaccion.getHasAgendaCodigo() != null && transaccion.getHasAgendaLicencCodigo() != null && transaccion.getEstado().equals(Globales.ESTADO_ANULADO)) {
				HasAgendas agenda = agendaRepository.findById(new HasAgendasPK(transaccion.getHasAgendaCodigo(),transaccion.getHasAgendaLicencCodigo())).orElse(null);
				
				if (agenda != null) {
					agenda.setEstadoAgenda(Globales.ESTADO_AGENDA_INGRESADA);
					agendaController.actualizar(agenda, request);
				}
			}
			if (!repository.existsById(
					new HasPagosPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
				return ManejadorExcepciones.error(HttpStatus.NOT_FOUND, null,
						"Pago con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
			}
			validacionesPut(transaccion,request);
			repository.save(transaccion);
			if(transaccion.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
				enviarCorreoPago(transaccion,request);
			}
		}
		
		return new ResponseEntity<>("", HttpStatus.OK);
	}
	
	
	@PutMapping("/actualizar")
	public ResponseEntity<?> actualizar1(@RequestBody HasPagos transaccion, HttpServletRequest request) {
		fg.validar(transaccion, HasPagos.PagoUpdate.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
		transaccion.setUbicacionModificacion(request.getRemoteAddr());

		if (repository.findById(transaccion.getId()).get().getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
			throw new DataIntegrityViolationException("No se puede modificar una agenda pagada");
		}
		else {
			if(transaccion.getHasAgendaCodigo() != null && transaccion.getHasAgendaLicencCodigo() != null && transaccion.getEstado().equals(Globales.ESTADO_ANULADO)) {
				HasAgendas agenda = agendaRepository.findById(new HasAgendasPK(transaccion.getHasAgendaCodigo(),transaccion.getHasAgendaLicencCodigo())).orElse(null);
				
				if (agenda != null) {
					agenda.setEstadoAgenda(Globales.ESTADO_AGENDA_INGRESADA);
					agendaController.actualizarNoToken(agenda, request);
				}
			}
			if (!repository.existsById(
					new HasPagosPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
				return ManejadorExcepciones.error(HttpStatus.NOT_FOUND, null,
						"Pago con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
			}
			validacionesPut(transaccion,request);
			repository.save(transaccion);
			if(transaccion.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
				enviarCorreoPago(transaccion,request);
			}
		}

		return new ResponseEntity<>("", HttpStatus.OK);
	}
	
	@PutMapping("/varios")
	public ResponseEntity<?> actualizarVarios(@RequestBody List<HasPagos> transacciones,
			HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasPagos transaccion : transacciones) {
					fg.validar(transaccion, HasPagos.PagoUpdate.class);
					fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
					
					if (repository.findById(transaccion.getId()).get().getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
						throw new DataIntegrityViolationException("No se puede modificar una agenda pagada");
					}
					else {
						if(transaccion.getHasAgendaCodigo() != null && transaccion.getHasAgendaLicencCodigo() != null && transaccion.getEstado().equals(Globales.ESTADO_ANULADO)) {
							HasAgendas agenda = agendaRepository.findById(new HasAgendasPK(transaccion.getHasAgendaCodigo(),transaccion.getHasAgendaLicencCodigo())).orElse(null);
							
							if (agenda != null) {
								agenda.setEstadoAgenda(Globales.ESTADO_AGENDA_INGRESADA);
								agendaController.actualizar(agenda, request);
							}
						}
						if (!repository.existsById(
								new HasPagosPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
							throw new NoResultException("Pago con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
						}
						validacionesPut(transaccion,request);
						repository.save(transaccion);
						if(transaccion.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
							enviarCorreoPago(transaccion,request);
						}
					}
				}
			}
		});
		return new ResponseEntity<>(transacciones, HttpStatus.CREATED);
	}
	
	@GetMapping(path = "pago/{codigoLicenciatario}/{codigoPago}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public List<?> consultar(@PathVariable Integer codigoLicenciatario,
			@PathVariable Long codigoPago,
			HttpServletRequest request) {
		Date fd=null;
		Date fh=null;

		return repository.buscarPorParametros(codigoLicenciatario, codigoPago,null,null
				,null
				,null,null
				,null,null
				,fd,fh, Globales.ESTADO_ANULADO).stream().map(t -> {
					t.setHasAgendas(agendaRepository.findById(new HasAgendasPK(t.getHasAgendaCodigo(),t.getHasAgendaLicencCodigo())).orElse(null));
					if(t.getHasAgendas() != null) {
						t.getHasAgendas().setHagEquMe(fg.getHagEquMedJSON(t.getHasAgendas(), request).toList());
	
						JSONArray joArr=fg.getPacienteJSON(t.getHasAgendas().getHagPacienCodigo(), t.getHasAgendas().getHagPacienLicencCodigo(), request);
						if(joArr.length()==1) {
							JSONObject jo=joArr.getJSONObject(0);
							String nombre="";
							if(jo.has("primerNombre")) {
								if(!jo.isNull("primerNombre")) {
									nombre =nombre+jo.getString("primerNombre")+" ";
								}
							}
							if(jo.has("apellidoPaterno")) {
								if(!jo.isNull("apellidoPaterno")) {
									nombre =nombre+jo.getString("apellidoPaterno");
								}
							}
							t.getHasAgendas().setNombrePaciente(nombre);
							if(jo.has("numeroIdentificacion")) {
								if(!jo.isNull("numeroIdentificacion")) {
									t.getHasAgendas().setCedulaPaciente(jo.getString("numeroIdentificacion")) ;
								}
							}
						}
					}
					return t;
				}).collect(Collectors.toList());

	}
	
	
		//@ApiOperation(value = "", authorizations = { @Authorization(value = "Autorización token módulo has") })
	@GetMapping(path = "/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public Page<?>  consultar(@PathVariable Integer codigoLicenciatario,
			@RequestParam(name = "codigo", required = false) Long codigo,
			@RequestParam(name = "observacion", required = false) String observacion,
			@RequestParam(name = "referencia", required = false) String referencia,
			@RequestParam(name = "estadoPago", required = false) String estadoPago,
			@RequestParam(name = "hagPacienCodigo", required = false) Long hagPacienCodigo,
			@RequestParam(name = "hasAgendaCodigo", required = false) Long hasAgendaCodigo,
			@RequestParam(value = "fechaDesde", required = false) @DateTimeFormat(pattern = "yyyy-MM-d") LocalDate fechaDesde,
			@RequestParam(value = "fechaHasta", required = false) @DateTimeFormat(pattern = "yyyy-MM-d") LocalDate fechaHasta,
        	@PageableDefault(page = 0, size = Globales.CANTIDAD_ELEMENTOS_PAGINA) Pageable pageable,
			HttpServletRequest request) {
		ZoneId defaultZoneId = ZoneId.systemDefault();
		Date fd=null;
		Date fh=null;
		if(fechaDesde!=null) {
		fd = Date.from(fechaDesde.atStartOfDay(defaultZoneId).toInstant());
		}

		if(fechaHasta!=null) {
			fh = Date.from(fechaHasta.atStartOfDay(defaultZoneId).toInstant());
			Calendar c = Calendar.getInstance(TimeZone.getTimeZone("America/Guayaquil"));
			c.setTime(fh);
			c.add(Calendar.DATE, 1);
			fh = c.getTime();
		}

		System.out.println("fechaDesde:"+fd);
		System.out.println("fechaHasta:"+fh);

		Page<HasPagos> pagos = repository.buscarPorParametrosPage(codigoLicenciatario, codigo,(observacion== null )? null:observacion.toUpperCase(),(referencia== null )? null:referencia.toUpperCase()
				,estadoPago
				,hagPacienCodigo,(hagPacienCodigo==null)?null:codigoLicenciatario
				,hasAgendaCodigo,(hasAgendaCodigo==null)?null:codigoLicenciatario
				,fd,fh, Globales.ESTADO_ANULADO,pageable);
		pagos.getContent().stream().map(t -> {
					t.setHasAgendas(agendaRepository.findById(new HasAgendasPK(t.getHasAgendaCodigo(),t.getHasAgendaLicencCodigo())).orElse(null));
					if(t.getHasAgendas() != null) {
						t.getHasAgendas().setHagEquMe(fg.getHagEquMedJSON(t.getHasAgendas(), request).toList());
	
						JSONArray joArr=fg.getPacienteJSON(t.getHasAgendas().getHagPacienCodigo(), t.getHasAgendas().getHagPacienLicencCodigo(), request);
						if(joArr.length()==1) {
							JSONObject jo=joArr.getJSONObject(0);
							String nombre="";
							if(jo.has("primerNombre")) {
								if(!jo.isNull("primerNombre")) {
									nombre =nombre+jo.getString("primerNombre")+" ";
								}
							}
							if(jo.has("apellidoPaterno")) {
								if(!jo.isNull("apellidoPaterno")) {
									nombre =nombre+jo.getString("apellidoPaterno");
								}
							}
							t.getHasAgendas().setNombrePaciente(nombre);
							if(jo.has("numeroIdentificacion")) {
								if(!jo.isNull("numeroIdentificacion")) {
									t.getHasAgendas().setCedulaPaciente(jo.getString("numeroIdentificacion")) ;
								}
							}
						}
					}
					return t;
				}).collect(Collectors.toList());
        return new PageImpl<>(pagos.getContent(), pageable, pagos.getTotalElements());

	}
	
	private void enviarCorreoPago(HasPagos transaccion, HttpServletRequest request) {
		if (transaccion.getEstadoPago().equals(Globales.ESTADO_PAGO_PAGADO)) {
			String nombre = "";
			String cedulaPaciente = "";
			String correoPaciente = "";
			String celular = "";
			String direccion = "";
			String equipoDesc = "";
			JSONArray pacienteArr = fg.getPacienteJSON(transaccion.getHagPacienCodigo(),
					transaccion.getHagPacienLicencCodigo().intValue(), request);
			JSONObject paciente = new JSONObject();
			JSONArray equipoArr = fg.getHagEquMedJSON(transaccion.getHasAgendas(), request);
			JSONObject equipo = new JSONObject();
			if (equipoArr.length() >= 1) {
				equipo = equipoArr.getJSONObject(0);
			}
			if (equipo.has("descripcion")) {
				if (!equipo.isNull("descripcion")) {
					equipoDesc = equipo.getString("descripcion");
				}
			}
			if (pacienteArr.length() >= 1) {
				paciente = pacienteArr.getJSONObject(0);
			}
			if (paciente.has("correoElectronico")) {
				if (!paciente.isNull("correoElectronico")) {
					correoPaciente = paciente.getString("correoElectronico");
				}
			}
			if (paciente.has("numeroIdentificacion")) {
				if (!paciente.isNull("numeroIdentificacion")) {
					cedulaPaciente = paciente.getString("numeroIdentificacion");
				}
			}
			if (paciente.has("primerNombre")) {
				if (!paciente.isNull("primerNombre")) {
					nombre = paciente.getString("primerNombre");
				}
			}
			if (paciente.has("segundoNombre")) {
				if (!paciente.isNull("segundoNombre")) {
					nombre = nombre + " " + paciente.getString("segundoNombre");
				}
			}
			if (paciente.has("apellidoPaterno")) {
				if (!paciente.isNull("apellidoPaterno")) {
					nombre = nombre + " " + paciente.getString("apellidoPaterno");
				}
			}
			if (paciente.has("apellidoMaterno")) {
				if (!paciente.isNull("apellidoMaterno")) {
					nombre = nombre + " " + paciente.getString("apellidoMaterno");
				}
			}
			if (paciente.has("celular")) {
				if (!paciente.isNull("celular")) {
					celular = paciente.getString("celular");
				}
			}
			if (paciente.has("direccionPrincipal")) {
				if (!paciente.isNull("direccionPrincipal")) {
					direccion = paciente.getString("direccionPrincipal");
				}
			}
			SimpleDateFormat dateFormatter = new SimpleDateFormat("dd' de 'MMMMM' del 'yyyy");
			SimpleDateFormat hourFormatter = new SimpleDateFormat("HH:mm:ss");
			ReportePago reporte = new ReportePago(nombre, cedulaPaciente, direccion, celular, transaccion.getUrlPago(),equipoDesc);
			List<ReportePago> listReporte = new LinkedList<ReportePago>();
			listReporte.add(reporte);
			try {
				InputStream jasperStream;
//				HasAgendas agendas = agendaRepository.findById(
//						new HasAgendasPK(transaccion.getHasAgendaCodigo(), transaccion.getHasAgendaLicencCodigo()))
//						.orElse(new HasAgendas());
//				HasSolicitudesMedicas solicitudes = solMedRepository.findById(
//						new HasSolicitudesMedicasPK(agendas.getHasSolMeCodigo(), agendas.getHasSolMeAgeLicencCodigo()))
//						.orElse(new HasSolicitudesMedicas());
//				if (solicitudes.getTipo() != null) {
//					if (solicitudes.getTipo().equals(Globales.SOLICITUD_MEDICA_LABORATORIO)) {
//						jasperStream = this.getClass().getResourceAsStream("/reports/detallePagoLaboratorio.jrxml");
//					} else if (solicitudes.getTipo().equals(Globales.SOLICITUD_MEDICA_IMAGENES)) {
//						jasperStream = this.getClass().getResourceAsStream("/reports/detallePagoImagenes.jrxml");
//					} else{
//						throw new DataIntegrityViolationException("No se puede efectuar un pago de historia clínica\n");
//					}
//				}else {
					jasperStream = this.getClass().getResourceAsStream("/reports/detallePago.jrxml");
//				}
				JasperDesign design = JRXmlLoader.load(jasperStream);
				JasperReport report = JasperCompileManager.compileReport(design);

				Map<String, Object> parametersMap = new HashMap<>();

				JRDataSource jrDataSource = new JRBeanCollectionDataSource(listReporte);

				parametersMap.put("DataSource", jrDataSource);
				JasperPrint jasperPrint = JasperFillManager.fillReport(report, parametersMap, jrDataSource);
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				JasperExportManager.exportReportToPdfStream(jasperPrint, baos);
				DataSource aAttachment = new ByteArrayDataSource(baos.toByteArray(), "application/pdf");
				String asunto = Globales.ASUNTO_PAGO_PAYPHONE;
				//				String mensajeA = "<p style=\"color:black;font-size:18px;\">"+"El paciente "+nombre+" ha enviado la solicitud de ";
				String mensajeP = "<p style=\"color:black;font-size:18px;\">" + "Estimado/a <b>" + nombre
						+ "</b>, con número de identificación: <b>" + cedulaPaciente + "</b></p>";

				mensajeP = mensajeP
						+ "<p style=\"color:black;font-size:18px;\">Confirmamos que el pago realizado a través de Omni Hospital App de <b>$"+transaccion.getUrlPago()+"</b>, ejecutado el <b>"+traducir(dateFormatter.format(transaccion.getFechaPago()))+"</b>, a las <b>"+hourFormatter.format(transaccion.getFechaPago())+"</b>, fue procesado con éxito. </p>";
				mensajeP = mensajeP
						+ "<p style=\"color:black;font-size:18px;\">Recuerde que puede realizar sus pagos mediante transferencias bancarias, debito automático, Payphone y tarjetas de crédito (Visa y Mastercard).</p>";
				mensajeP = mensajeP + "<p style=\"color:black;font-size:18px;\">" + Globales.MENSAJE_OMNI + "</p>";

				if (!correoPaciente.equals("")) {
					fg.enviarEmailPago(correoPaciente, mensajeP, asunto, aAttachment);
				}
				
			} catch (JRException e) {
				e.printStackTrace();
				throw new NoResultException("Hubo un problema con el archivo jrxml\n " + e.getMessage());
			} catch (Exception e) {
				e.printStackTrace();
				throw new NoResultException("Hubo un problema con el servicio PDF: \n" + e.getMessage());

			}
		}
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
/*
    private static List<HasPagos> fromEntityToDaoList(Page<HasPagos> responseList) {
        List<AgeUsuariosDao> responseListDao = new ArrayList<>();
        for (int i = 0; i < responseList.getNumberOfElements(); i++) {
            responseListDao.add(fromEntityToDao(responseList.getContent().get(i)));
        }
        return responseListDao;
    }

    private static AgeUsuariosDao fromEntityToDao(AgeUsuarios response) {
        AgeUsuariosDao responseDao = new AgeUsuariosDao();
        AgeUsuariosPKDao pkDao = new AgeUsuariosPKDao(response.getId().getCodigo(), response.getId().getAgeLicencCodigo());
        responseDao.setEstado(response.getEstado());
        responseDao.setId(pkDao);
        responseDao.setAgePersonAgeLicencCodigo(response.getAgePersonAgeLicencCodigo());
        responseDao.setAgePersonCodigo(response.getAgePersonCodigo());
        responseDao.setAgeSucursAgeLicencCodigo(response.getAgeSucursAgeLicencCodigo());
        responseDao.setAgeSucursCodigo(response.getAgeSucursCodigo());
        responseDao.setAgeTipIdCodigo(response.getAgeTipIdCodigo());
        responseDao.setApellidos(response.getApellidos());
        responseDao.setArchivoFoto(response.getArchivoFoto());
        responseDao.setClave(response.getClave());
        responseDao.setCodigoExterno(response.getCodigoExterno());
        responseDao.setMailPrincipal(response.getMailPrincipal());
        responseDao.setNombres(response.getNombres());
        responseDao.setNumeroIdentificacion(response.getNumeroIdentificacion());
        responseDao.setPrimerIngreso(response.getPrimerIngreso());
        responseDao.setTelefonoCelular(response.getTelefonoCelular());
        responseDao.setTipoUsuario(response.getTipoUsuario());
        responseDao.setTipoRegistro(response.getTipoRegistro());
        responseDao.setDireccion(response.getDireccion());
        responseDao.setEspecialidadOmniMedico(response.getEspecialidadOmniMedico());
        responseDao.setAgeLocaliCodigo(response.getAgeLocaliCodigo());
        responseDao.setAgeLocaliAgeTipLoCodigo(response.getAgeLocaliAgeTipLoCodigo());
        responseDao.setAgeAgeTipLoAgePaisCodigo(response.getAgeAgeTipLoAgePaisCodigo());
        responseDao.setTokenFirebase(response.getTokenFirebase());
        responseDao.setCliTIpClCodigo(response.getCliTIpClCodigo());
        responseDao.setCliTipClAgeLicencCodigo(response.getCliTipClAgeLicencCodigo());
        responseDao.setAgeClaCoCodigo(response.getAgeClaCoCodigo());
        responseDao.setApellidoMaterno(response.getApellidoMaterno());
        responseDao.setApellidoPaterno(response.getApellidoPaterno());
        responseDao.setPrimerNombre(response.getPrimerNombre());
        responseDao.setSegundoNombre(response.getSegundoNombre());
        responseDao.setEstadoCivil(response.getEstadoCivil());
        responseDao.setFechaNacimiento(response.getFechaNacimiento());
        responseDao.setHcu(response.getHcu());
        responseDao.setNacionalidad(response.getNacionalidad());
        responseDao.setGenero(response.getGenero());
        responseDao.setVerificado(response.getVerificado());
        responseDao.setTipoUsuarioOmni(response.getTipoUsuarioOmni());
        responseDao.setAgePerfilList(response.getAgePerfilList());
        return responseDao;
    }*/
}
