package sasf.net.omapi.controller;

import java.net.URI;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import java.util.stream.Collectors;

import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javassist.NotFoundException;
import sasf.net.omapi.model.has.HasSolicitudesExamenesCab;
import sasf.net.omapi.model.has.HasSolicitudesExamenesCabPK;
import sasf.net.omapi.repository.has.HasSolicitudesExamenesCabRepository;
import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;
import sasf.net.omapi.utils.ManejadorExcepciones;

@RestController
@RequestMapping("/hasSolicitudesExamenesCab")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasSolicitudesExamenesCabController {
	@Autowired
	private FuncionesGenerales fg;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private HasSolicitudesExamenesCabRepository repository;


	@GetMapping(path = "/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public List<?> consultar(@PathVariable Long codigoLicenciatario,
			@RequestParam(name = "codigo", required = false) Long codigo,
			@RequestParam(value = "fechaDesde", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaDesde,
			@RequestParam(value = "fechaHasta", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaHasta,
			@RequestParam(name = "hagColabCodigo", required = false) Long hagColabCodigo,
			@RequestParam(name = "hagPacienCodigo", required = false) Long hagPacienCodigo,
			@RequestParam(name = "estadoSolicitud", required = false) String estadoSolicitud,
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

		List<HasSolicitudesExamenesCab> resultado = repository.buscarPorParametros(codigoLicenciatario, codigo,fd,fh,
				hagColabCodigo,(hagColabCodigo==null)?null:codigoLicenciatario,
				hagPacienCodigo,(hagPacienCodigo==null)?null:codigoLicenciatario,
				estadoSolicitud,Globales.ESTADO_ANULADO).stream().map(t -> {
					JSONArray joArrPacien = new JSONArray();
					if((t.getHagPacienCodigo() != null && t.getHagPacienCodigo() > 0) && (t.getHagPacienAgeLicencCodigo() != null && t.getHagPacienAgeLicencCodigo() > 0)) {
						joArrPacien=fg.getPacienteJSON(t.getHagPacienCodigo(), t.getHagPacienAgeLicencCodigo().intValue(), request);
					}
					if(joArrPacien.length()==1) {
						JSONObject joPacien=joArrPacien.getJSONObject(0);
						String nombre="";
						if(joPacien.has("apellidoPaterno")) {
							if(!joPacien.isNull("apellidoPaterno")) {
								nombre =nombre+joPacien.getString("apellidoPaterno")+" ";
							}
						}
						if(joPacien.has("apellidoMaterno")) {
							if(!joPacien.isNull("apellidoMaterno")) {
								nombre =nombre+joPacien.getString("apellidoMaterno")+" ";
							}
						}
						if(joPacien.has("primerNombre")) {
							if(!joPacien.isNull("primerNombre")) {
								nombre =nombre+joPacien.getString("primerNombre");
							}
						}
						if(joPacien.has("segundoNombre")) {
							if(!joPacien.isNull("segundoNombre")) {
								nombre =nombre+" "+joPacien.getString("segundoNombre");
							}
						}
						t.setNombrePaciente(nombre);
						if(joPacien.has("numeroIdentificacion")) {
							if(!joPacien.isNull("numeroIdentificacion")) {
								t.setCedulaPaciente(joPacien.getString("numeroIdentificacion")) ;
							}
						}
						if(joPacien.has("hcu")) {
							if(!joPacien.isNull("hcu")) {
								t.setHcuPaciente(joPacien.getString("hcu")) ;
							}
						}
						if(joPacien.has("genero")) {
							if(!joPacien.isNull("genero")) {
								if(joPacien.getString("genero").equals("F")) {
									t.setGeneroPaciente("Femenino");
								}
								if(joPacien.getString("genero").equals("M")) {
									t.setGeneroPaciente("Masculino");
								}
							}
						}
						if(joPacien.has("fechaNacimiento")) {
							if(!joPacien.isNull("fechaNacimiento")) {
								SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.sssXXX");
								try {
									Date fechaNac = formatter.parse(joPacien.getString("fechaNacimiento"));
									long ageInMillis = new Date().getTime() - fechaNac.getTime();

								    Date age = new Date(ageInMillis);

								    t.setEdadPaciente(age.getYear()-70);
								} catch (JSONException | ParseException e) {
									e.printStackTrace();
								}
							}
						}
					}
					else {
						t.setNombrePaciente(t.getNombre());
						t.setCedulaPaciente(t.getCedulaCliente());
						if(t.getGenero()!=null) {
							t.setGeneroPaciente((t.getGenero().equals(Globales.GENERO_FEMENINO))?"Femenino":"Masculino");
						}
						if(t.getFechaNacimiento()!=null) {
							SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.sssXXX");
							long ageInMillis = new Date().getTime() - t.getFechaNacimiento().getTime();
						    Date age = new Date(ageInMillis);
						    t.setEdadPaciente(age.getYear()-70);
						}
						else {
							t.setEdadPaciente(t.getEdad());
						}
					}
					t.setDiagnosticoPaciente(t.getDiagnostico());
					JSONArray joArrMed=fg.getColaboradorJSON(t.getHagColabCodigo(), t.getHagColabAgeLicencCodigo().intValue(), request);
					if(joArrMed.length()==1) {
						JSONObject joMed=joArrMed.getJSONObject(0);
						String nombre="";
						if(joMed.has("nombres")) {
							if(!joMed.isNull("nombres")) {
								nombre =nombre+joMed.getString("nombres")+" ";
							}
						}
						if(joMed.has("firmaDigital")) {
							if(!joMed.isNull("firmaDigital")) {
								t.setFirmaMedico(joMed.getString("firmaDigital"));
							}
						}
						if(joMed.has("apellidos")) {
							if(!joMed.isNull("apellidos")) {
								nombre =nombre+joMed.getString("apellidos");
							}
						}
						if(joMed.has("especialidad")) {
							if(!joMed.isNull("especialidad")) {
								t.setEspecialidad(joMed.getString("especialidad"));
							}
						}
						t.setNombreMedico(nombre);
					}
					return t;
				}).collect(Collectors.toList());

		return resultado;
	}


	@GetMapping(path = "/{codigoLicenciatario}/{codigo}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<?> consultarPorId(@PathVariable Long codigoLicenciatario, @PathVariable Long codigo)
			throws NotFoundException {

		Optional<HasSolicitudesExamenesCab> solicitudExamenCab = repository.findById(new HasSolicitudesExamenesCabPK(codigo, codigoLicenciatario));
		if (!solicitudExamenCab.isPresent() || solicitudExamenCab.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
			throw new NoResultException("Cabecera de solicitud de examen con código " + codigo +" y licenciatario "+codigoLicenciatario+ " no existe");
		}

		return new ResponseEntity<>(solicitudExamenCab.get(), HttpStatus.OK);
	}


	@PostMapping
	public ResponseEntity<?> ingresar(@RequestBody HasSolicitudesExamenesCab transaccion,
			HttpServletRequest request) {

		fg.validar(transaccion, HasSolicitudesExamenesCab.SolicitudExamenCabCreation.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
		transaccion.setUbicacionIngreso(request.getRemoteAddr());

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {

			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				Long id = fg.obtenerSecuenciaHas(transaccion.getId().getAgeLicencCodigo().intValue(), Globales.CODIGO_APLICACION,
						Globales.CODIGO_SECUENCIA_SOLICITUD_EXAMEN_CAB);
				if (id == 0) {
					throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_SOLICITUD_EXAMEN_CAB
							+" con licenciatario "+transaccion.getId().getAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION + " no existe");
				}
				transaccion.getId().setCodigo(id);
				if(repository.existsById(transaccion.getId())){
					throw new DataIntegrityViolationException(
							"Cabecera de solicitud de examen con código " + id +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
				}
				repository.save(transaccion);
			}
		});

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigoLicenciatario}/{id}")
				.buildAndExpand(transaccion.getId().getAgeLicencCodigo(), transaccion.getId().getCodigo()).toUri();
		return ResponseEntity.created(location).body(transaccion);
	}

//	@PostMapping("/varios")
//	public ResponseEntity<?> ingresarVarios(@RequestBody List<HasSolicitudesExamenesCab> transacciones,
//			HttpServletRequest request) {
//
//		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
//			@Override
//			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
//				for (HasSolicitudesExamenesCab transaccion : transacciones) {
//					fg.validar(transaccion, HasSolicitudesExamenesCab.SolicitudExamenCabCreation.class);
//					fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
//					transaccion.setUbicacionIngreso(request.getRemoteAddr());
//
//
//
//					Long id = fg.obtenerSecuencia(transaccion.getId().getAgeLicencCodigo().intValue(), Globales.CODIGO_APLICACION,
//							Globales.CODIGO_SECUENCIA_SOLICITUD_EXAMEN_CAB);
//					if (id == 0) {
//						throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_SOLICITUD_EXAMEN_CAB
//								+" con licenciatario "+transaccion.getId().getAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION + " no existe");
//					}
//					transaccion.getId().setCodigo(id);
//					if(repository.existsById(transaccion.getId())){
//						throw new DataIntegrityViolationException(
//								"Cabecera de solicitud de examen con código " + id +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
//					}
//					repository.save(transaccion);
//				}
//			}
//		});
//
//		return new ResponseEntity<>(transacciones, HttpStatus.CREATED);
//	}

	@PutMapping
	public ResponseEntity<?> actualizar(@RequestBody HasSolicitudesExamenesCab transaccion, HttpServletRequest request) {
		fg.validar(transaccion, HasSolicitudesExamenesCab.SolicitudExamenCabUpdate.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
		transaccion.setUbicacionModificacion(request.getRemoteAddr());


		if (!repository.existsById(
				new HasSolicitudesExamenesCabPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
			return ManejadorExcepciones.error(HttpStatus.NOT_FOUND, null,
					"Cabecera de solicitud de examen con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
		}
		validacionesPut(transaccion);
		repository.save(transaccion);

		return new ResponseEntity<>("", HttpStatus.OK);
	}

	@PutMapping("/varios")
	public ResponseEntity<?> actualizarVarios(@RequestBody List<HasSolicitudesExamenesCab> transacciones,
			HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasSolicitudesExamenesCab transaccion : transacciones) {
					fg.validar(transaccion, HasSolicitudesExamenesCab.SolicitudExamenCabUpdate.class);
					fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);

					if (!repository.existsById(transaccion.getId())) {
						throw new NoResultException("Cabecera de solicitud de examen con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
					}
					transaccion.setUbicacionModificacion(request.getRemoteAddr());
					validacionesPut(transaccion);
					repository.save(transaccion);
				}
			}
		});
		return new ResponseEntity<>(transacciones, HttpStatus.OK);
	}

	void validacionesPut(HasSolicitudesExamenesCab transaccion) {

		Optional<HasSolicitudesExamenesCab> solicitudExamenCab=repository.findById(transaccion.getId());

		if(transaccion.getFechaSolicitud()==null) {
			transaccion.setFechaSolicitud(solicitudExamenCab.get().getFechaSolicitud());
		}
		if(transaccion.getHagPacienCodigo()==null) {
			transaccion.setHagPacienCodigo(solicitudExamenCab.get().getHagPacienCodigo());
		}
		if(transaccion.getHagPacienAgeLicencCodigo()==null) {
			transaccion.setHagPacienAgeLicencCodigo(solicitudExamenCab.get().getHagPacienAgeLicencCodigo());
		}
		if(transaccion.getEstadoSolicitud()==null) {
			transaccion.setEstadoSolicitud(solicitudExamenCab.get().getEstadoSolicitud());
		}
		if(transaccion.getHagColabCodigo()==null) {
			transaccion.setHagColabCodigo(solicitudExamenCab.get().getHagColabCodigo());
		}
		if(transaccion.getHagColabAgeLicencCodigo()==null) {
			transaccion.setHagColabAgeLicencCodigo(solicitudExamenCab.get().getHagColabAgeLicencCodigo());
		}
	}
}
