package sasf.net.omapi.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import sasf.net.omapi.model.age.AgeCamposGenerales;
import sasf.net.omapi.model.age.AgePerfiles;
import sasf.net.omapi.model.age.AgePerfilesPK;
import sasf.net.omapi.model.age.AgePersonas;
import sasf.net.omapi.model.age.AgePersonasPK;
import sasf.net.omapi.model.age.AgeUsuarios;
import sasf.net.omapi.model.age.AgeUsuariosPK;
import sasf.net.omapi.model.age.AgeUsuariosPerfiles;
import sasf.net.omapi.model.age.dao.AgeUsuariosDao;
import sasf.net.omapi.model.age.dao.AgeUsuariosPKDao;
import sasf.net.omapi.repository.age.AgePerfilesRepository;
import sasf.net.omapi.repository.age.AgePersonasRepository;
import sasf.net.omapi.repository.age.AgeUsuariosPerfilesRepository;
import sasf.net.omapi.repository.age.AgeUsuariosRepository;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;

@RestController
@RequestMapping("/ageUsuarios")
@CrossOrigin(origins = "*", allowedHeaders = "*")
@Tag(name = "AgeUsuarios", description = "Operaciones relacionadas con los usuarios")
public class AgeUsuariosController {

    @Autowired
    private AgeUsuariosRepository ageUsuariosRepository;
    
    @Autowired
    private AgeUsuariosPerfilesRepository ageUsuariosPerfilesRepository;

    @Autowired
    private AgePerfilesRepository agePerfilRepository;

    @Autowired
    private AgePersonasRepository agePersonasRepository;
    @Autowired
	private AgePersonasController agePersonasController;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private FuncionesGenerales fg;
	
	@Value("${hag.baseUrl}")
	private String hagBaseUrl;
	@Value("${hag.Pacientes}")
	private String hagPacientesUrl;
	@Value("${app.codigoPerfilPaciente}")
	private Long codigoPerfilPaciente;
	
	
	
	public ResponseEntity<String> getTipIdByUser(Long codigoUsuario, Integer ageLicencCodigo) {
		
		return null;
	}
	

    @Operation(summary = "Consultar lista filtrada de usuarios", description = "Permite consultar la lista de usuarios filtrados por varios parámetros.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", 
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = AgeUsuariosDao.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping(path = "filtro/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
    public Page<AgeUsuariosDao> consultarListaFiltro(
        @Parameter(description = "Código del licenciatario", required = true) 
        @PathVariable(name = "codigoLicenciatario") Integer codigoLicenciatario,
        
        @Parameter(description = "Lista de perfiles a filtrar") 
        @RequestParam(name = "perfil", required = false) List<Long> perfilParams,
        
        @Parameter(description = "Lista de perfiles a excluir") 
        @RequestParam(name = "noPerfil", required = false) List<Long> noPerfilParams,
        
        @Parameter(description = "Filtro de búsqueda") 
        @RequestParam(name = "filtro", required = false) String filtro,
        
        @Parameter(hidden = true) HttpServletRequest request,
        
        @PageableDefault(page = 0, size = Globales.CANTIDAD_ELEMENTOS_PAGINA) Pageable pageable) {

        Page<AgeUsuarios> pagina = ageUsuariosRepository.buscarPorParametrosFiltro(
            codigoLicenciatario, 
            filtro != null ? filtro.toUpperCase() : "", 
            perfilParams, 
            noPerfilParams, 
            Globales.ESTADO_ANULADO, 
            pageable);

        List<AgeUsuarios> usuarios = pagina.getContent().stream().map(t -> {

            AgePersonas persona = agePersonasRepository.findById(new AgePersonasPK(
                (t.getAgePersonCodigo() != null) ? t.getAgePersonCodigo() : 1,
                t.getAgePersonAgeLicencCodigo())).get();

            t.setDireccion(persona.getDireccionPrincipal());
            t.setAgeLocaliCodigo(persona.getAgeLocaliCodigo());
            t.setAgeLocaliAgeTipLoCodigo(persona.getAgeLocaliAgeTipLoCodigo());
            t.setAgeAgeTipLoAgePaisCodigo(persona.getAgeAgeTipLoAgePaisCodigo());

            List<AgePerfiles> perfiles = new ArrayList<>();
            List<AgeUsuariosPerfiles> userPerfiles = ageUsuariosPerfilesRepository.buscarPorParametros(
                t.getId().getAgeLicencCodigo(), 
                t.getId().getCodigo(), 
                null, 
                null, 
                null, 
                Globales.ESTADO_ANULADO);
            
            for (AgeUsuariosPerfiles userperfil : userPerfiles) {
                Optional<AgePerfiles> perfil = agePerfilRepository.findById(new AgePerfilesPK(
                    userperfil.getAgePerfilCodigo(), 
                    userperfil.getAgePerfilAgeLicencCodigo()));

                if (perfil.isPresent() && !perfil.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
                    perfiles.add(perfil.get());
                }
            }
            t.setAgePerfilList(perfiles);
            return t;
        }).distinct().collect(Collectors.toList());

        return new PageImpl<>(fromEntityToDaoList(new PageImpl<>(usuarios)), pageable, pagina.getTotalElements());
    }
    
    
	@PostMapping(path = "/resetOmni", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<?> resetOmni(@RequestBody AgeUsuarios transaccion, HttpServletRequest request) {
		//final AgeUsuarios ageUsuarios;
		System.out.println(transaccion.getNumeroIdentificacion());
		
		if (transaccion.getNumeroIdentificacion() == null || transaccion.getNumeroIdentificacion().equals("")) {
			return new ResponseEntity<String>("Debe ingresar el usuario o el correo", HttpStatus.BAD_REQUEST);
		}
		
		
		

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				
				AgeUsuarios ageUsuarios = ageUsuariosRepository.buscarPorCodigoExternoSinLicenciatario(transaccion.getCodigoExterno(),Globales.ESTADO_ANULADO);
				
				
				
				if(ageUsuarios==null) {
					throw new DataIntegrityViolationException("Usuario no encontrado");
				}
				if(ageUsuarios.getTipoRegistro()!=null) {
					if(ageUsuarios.getTipoRegistro().equals(Globales.USUARIO_TIPO_REGISTRO_FACEBOOK) || ageUsuarios.getTipoRegistro().equals(Globales.USUARIO_TIPO_REGISTRO_GMAIL)) {
						throw new DataIntegrityViolationException(
								"Usuario registrado con sistemas externos, no es posible actualizar.");
					}
				}
				
				JSONArray joArrPaciente=getPacienteJSON(ageUsuarios, request);
				JSONArray joArrColab=getColaboradorJSON(ageUsuarios, request);
				if(joArrPaciente.length()==0 && joArrColab.length()==0) {
					throw new DataIntegrityViolationException("No se encuentra asociado a ningun paciente o colaborador");
				}else if(joArrPaciente.length()==1 && joArrColab.length()==1) {
					System.out.println("Usuario se encuentra asociado a un paciente y colaborador");
					//throw new DataIntegrityViolationException();
				}
				if(joArrPaciente.length()==1) {
					JSONObject jo=joArrPaciente.getJSONObject(0);
					if(jo.has("verificado")){
						if(jo.getString("verificado").equals(Globales.NO)) {
							throw new DataIntegrityViolationException("Paciente no ha verificado su correo");
						}
					}
					
				}
				
				
				String clave = generarClavesTemporales(5);
				String claveCifrada=new BCryptPasswordEncoder(12).encode(clave);
				ageUsuarios.setClave(claveCifrada);
				try {
					AgeUsuarios user=new AgeUsuarios();
					user.setId(new AgeUsuariosPK(ageUsuarios.getId().getCodigo(), ageUsuarios.getId().getAgeLicencCodigo()));
					user.setEstado(ageUsuarios.getEstado());
					user.setUsuarioModificacion(ageUsuarios.getUsuarioIngreso());
					user.setClave(claveCifrada);
					user.setPrimerIngreso("N");
				ResponseEntity<String> respUsuario = actualizar(user, request);
				if (respUsuario.getStatusCode() != HttpStatus.OK) {
					throw new DataIntegrityViolationException("Error al actualizar la contraseña");
				}
				}
				catch(Exception e) {
					e.printStackTrace();
					throw new DataIntegrityViolationException("Problema con el servicio de actualización");
				}
								
				String mensaje = "<p style=\"color:black;font-size:18px;\">Estimado/a <b>" +ageUsuarios.getNombres()+" "+ageUsuarios.getApellidos()+ "</b>, con cédula de identidad: <b>" +ageUsuarios.getNumeroIdentificacion()+"</b></p>";
				mensaje = mensaje+"<p style=\"color:black;font-size:18px;\"><b>¡Ha logrado restablecer su contraseña!</b>"  + " Por favor ingrese nuevamente a OMNI HOSPITAL APP, con su clave temporal: <b>"+ clave+"</b></p>";
				mensaje = mensaje+"<p style=\"color:black;font-size:18px;\">Luego, podrá restaurar su usuario sin incoveniente.</p>";
				mensaje = mensaje+"<p style=\"color:black;font-size:18px;\">"+Globales.MENSAJE_OMNI+"</p>";
				fg.enviarEmail(ageUsuarios.getMailPrincipal(), mensaje, Globales.NTF_ASUNTO_RESET_CORREO);
				
			}
		});
		JSONObject jo=new JSONObject();
		jo.put("timestamp", new Date());
		jo.put("mensaje",Globales.MENSAJE_RESET_EXITOSO);
		return new ResponseEntity<String>(jo.toString(),HttpStatus.OK);
	}

	@PutMapping(path="/primerIngreso")
	public ResponseEntity<?> primerIngreso(@RequestBody AgeUsuarios transaccion, HttpServletRequest request){
			if(transaccion.getCodigoExterno()==null) {
				throw new DataIntegrityViolationException("Codigo externo no puede ser nulo");
			}
			if(transaccion.getClave()==null) {
				throw new DataIntegrityViolationException("Clave no puede ser nulo");
			}
			
			AgeUsuarios usuario= ageUsuariosRepository.buscarPorCodigoExternoSinLicenciatario(transaccion.getCodigoExterno(),Globales.ESTADO_ANULADO);
			if(usuario==null) {
				return new ResponseEntity<>("Usuario "+ transaccion.getCodigoExterno()+ " no existe", HttpStatus.NOT_FOUND);
						
				
			}
			else if(usuario.getEstado().equals(Globales.ESTADO_ANULADO)) {
				return new ResponseEntity<>("Usuario "+ transaccion.getCodigoExterno()+ " no encontrado", HttpStatus.BAD_REQUEST);
						
			}
						
			if(usuario.getTipoRegistro()!=null) {
				if(usuario.getTipoRegistro().equals(Globales.USUARIO_TIPO_REGISTRO_FACEBOOK) || usuario.getTipoRegistro().equals(Globales.USUARIO_TIPO_REGISTRO_GMAIL)) {
					throw new DataIntegrityViolationException(
							"Usuario registrado con sistemas externos, no es posible actualizar.");
				}
			}
			
			transactionTemplate.execute(new TransactionCallbackWithoutResult() {
				@Override
				public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
					
					usuario.setClave(new BCryptPasswordEncoder(12).encode(transaccion.getClave()));
					usuario.setUbicacionModificacion(request.getRemoteAddr());
					
					usuario.setObservacionEstado("Cambio de contraseña");
					usuario.setPrimerIngreso("S");
					if(transaccion.getUsuarioModificacion()!=null) {
						usuario.setUsuarioModificacion(transaccion.getUsuarioModificacion());
					}else if(usuario.getUsuarioModificacion()==null) {
						usuario.setUsuarioModificacion(usuario.getUsuarioIngreso());
					}
					
					ageUsuariosRepository.save(usuario);
				}
			});
			
		return new ResponseEntity<String>("",HttpStatus.ACCEPTED);
	}
	
	// @ApiOperation(value = "", authorizations = { @Authorization(value =
	// "Autorización token módulo age") })
	@PutMapping
	public ResponseEntity<String> actualizar(@RequestBody AgeUsuarios transaccion, HttpServletRequest request) {

		fg.validar(transaccion, AgeUsuarios.UsuarioUpdate.class);
		fg.validar(transaccion, AgeCamposGenerales.CamposGeneralesUpdate.class);
		transaccion.setUbicacionModificacion(request.getRemoteAddr());
//		if (!ageUsuariosRepository.existsById(
//				new AgeUsuariosPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
		boolean anular = false;
		if (!ageUsuariosRepository.existsById(transaccion.getId())) {
			//return ExceptionAdvice.error(HttpStatus.NOT_FOUND, null,
			throw new DataIntegrityViolationException(
					"Usuario con código " + transaccion.getId().getCodigo() + " no encontrado");
		}
		Optional<AgeUsuarios> usuario=ageUsuariosRepository.findById(transaccion.getId());
		
		
		
		if(transaccion.getCodigoExterno()==null) {
			transaccion.setCodigoExterno(usuario.get().getCodigoExterno());
		}
		if(transaccion.getClave()==null) {
			transaccion.setClave(usuario.get().getClave());
		}
		if(transaccion.getAgePersonAgeLicencCodigo()==null) {
			
			transaccion.setAgePersonAgeLicencCodigo(usuario.get().getAgePersonAgeLicencCodigo());
		}
		
		if(transaccion.getAgePersonCodigo()==null) {
			transaccion.setAgePersonCodigo(usuario.get().getAgePersonCodigo());
		}
		if(transaccion.getAgeAgeTipLoAgePaisCodigo()==null) {
			transaccion.setAgeAgeTipLoAgePaisCodigo(usuario.get().getAgeAgeTipLoAgePaisCodigo());
		}
		if(transaccion.getAgeLocaliAgeTipLoCodigo()==null) {
			transaccion.setAgeLocaliAgeTipLoCodigo(usuario.get().getAgeLocaliAgeTipLoCodigo());
		}
		if(transaccion.getAgeLocaliCodigo()==null) {
			transaccion.setAgeLocaliCodigo(usuario.get().getAgeLocaliCodigo());
		}
		if(transaccion.getAgeSucursAgeLicencCodigo()==null) {
			transaccion.setAgeSucursAgeLicencCodigo(usuario.get().getAgeSucursAgeLicencCodigo());
		}
		if(transaccion.getAgeSucursCodigo()==null) {
			transaccion.setAgeSucursCodigo(usuario.get().getAgeSucursCodigo());
		}
		if(transaccion.getAgeTipIdCodigo()==null) {
			transaccion.setAgeTipIdCodigo(usuario.get().getAgeTipIdCodigo());
		}
		if(transaccion.getAgeTipIdCodigo()==null) {
			transaccion.setAgeSucursCodigo(usuario.get().getAgeSucursCodigo());
		}
		if(transaccion.getApellidos()==null) {
			transaccion.setApellidos(usuario.get().getApellidos());
		}
		if(transaccion.getArchivoFoto()==null) {
			transaccion.setArchivoFoto(usuario.get().getArchivoFoto());
		}
		if(transaccion.getDireccion()==null) {
			transaccion.setDireccion(usuario.get().getDireccion());
		}
		if(transaccion.getMailPrincipal()==null) {
			transaccion.setMailPrincipal(usuario.get().getMailPrincipal());
		}
		if(transaccion.getNombres()==null) {
			transaccion.setNombres(usuario.get().getNombres());
		}
		if(transaccion.getNumeroIdentificacion()==null) {
			transaccion.setNumeroIdentificacion(usuario.get().getNumeroIdentificacion());
		}
		
		if(transaccion.getPrimerIngreso()==null) {
			transaccion.setPrimerIngreso(usuario.get().getPrimerIngreso());
		}
		if(transaccion.getTelefonoCelular()==null) {
			transaccion.setTelefonoCelular(usuario.get().getTelefonoCelular());
		}
		if(transaccion.getTipoUsuario()==null) {
			transaccion.setTipoUsuario(usuario.get().getTipoUsuario());
		}
		
		if(transaccion.getTokenFirebase()==null) {
			transaccion.setTokenFirebase(usuario.get().getTokenFirebase());
		}
		
		if (transaccion.getAgePersonCodigo() != null && transaccion.getAgePersonAgeLicencCodigo() != null) {
			actualizarPersona(transaccion, request);
		}
		
		if(transaccion.getTipoRegistro()==null) {
			transaccion.setTipoRegistro(usuario.get().getTipoRegistro());
		}
		if(transaccion.getEstado().equals(Globales.ESTADO_ANULADO)) {
			if(ageUsuariosPerfilesRepository.buscarPorParametros(transaccion.getId().getAgeLicencCodigo(), transaccion.getId().getCodigo(), null, null, null, Globales.ESTADO_ANULADO).size()>1) {
				transaccion.setEstado(usuario.get().getEstado());
			}
			anular = true;
			
		}
		transaccion.setUbicacionModificacion(request.getRemoteAddr());
		ageUsuariosRepository.save(transaccion);
		if(transaccion.getTipoUsuarioOmni()!=null) {
			if(anular) {
				transaccion.setEstado(Globales.ESTADO_ANULADO);
			}
			if(transaccion.getTipoUsuarioOmni().equals("P")) {
				actPaciente(transaccion,request);
			}else if(transaccion.getTipoUsuarioOmni().equals("C")) {
				actColaborador(transaccion,request);
			}
			actPerfil(transaccion,request);
			
		}
		return new ResponseEntity<String>("", HttpStatus.OK);
	}
	
	private void actualizarPersona(AgeUsuarios transaccion, HttpServletRequest request) {

		if (transaccion.getAgePersonCodigo() == null || transaccion.getAgePersonAgeLicencCodigo() == null) {
			throw new NoResultException("Se debe ingresar los identificadores de persona");
		}

		Optional<AgePersonas> agePersonasOpt = agePersonasRepository.findById(
				new AgePersonasPK(transaccion.getAgePersonCodigo(), transaccion.getAgePersonAgeLicencCodigo()));
		if (!agePersonasOpt.isPresent() || agePersonasOpt.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
			throw new NoResultException("Persona con código " + transaccion.getAgePersonCodigo() + " y licenciatario"
					+ transaccion.getAgePersonAgeLicencCodigo() + " no encontrado");
		}

		agePersonasOpt.get().setUsuarioModificacion(transaccion.getUsuarioModificacion());

		if (transaccion.getAgeLocaliCodigo() != null) {
			agePersonasOpt.get().setAgeLocaliCodigo(transaccion.getAgeLocaliCodigo());
		}
		if (transaccion.getAgeLocaliAgeTipLoCodigo() != null) {
			agePersonasOpt.get().setAgeLocaliAgeTipLoCodigo(transaccion.getAgeLocaliAgeTipLoCodigo());
		}
		if (transaccion.getAgeAgeTipLoAgePaisCodigo() != null ) {
			agePersonasOpt.get().setAgeAgeTipLoAgePaisCodigo(transaccion.getAgeAgeTipLoAgePaisCodigo());
		}
		if(transaccion.getDireccion()!=null) {
			agePersonasOpt.get().setDireccionPrincipal(transaccion.getDireccion());
		}
		try {
			ResponseEntity<?> responsePersona = agePersonasController.actualizar(agePersonasOpt.get(), request);
			if (responsePersona.getStatusCode() != HttpStatus.OK) {
				throw new DataIntegrityViolationException("Problemas al actualizar localidad de persona");
			}
		} catch (HttpStatusCodeException e) {
			System.out.print(e.getResponseBodyAsString());

			throw new NoResultException(
					"Error al actualizar la localidad de persona : " + e.getMessage() + " Llamar a sistemas");

		}
	}

	private void actPaciente(AgeUsuarios usuario,HttpServletRequest request) {
		
		JSONArray joArr=getPacienteJSON(usuario, request);
		JSONObject jo=null;
		if(joArr.length()>0) {
			jo=new JSONObject(joArr.getJSONObject(0).toString());
			System.out.println(new JSONObject(jo.get("id").toString()).get("codigo") );
			System.out.println(new JSONObject(jo.get("id").toString()).get("ageLicencCodigo") );
		}else {
			throw new DataIntegrityViolationException("No existe paciente por actualizar");
		}
			
			JSONObject joPaciente=new JSONObject();
			if(usuario.getAgeLocaliAgeTipLoCodigo() !=null) {joPaciente.put("ageLocaliAgeTipLoCodigo",usuario.getAgeLocaliAgeTipLoCodigo());}
			else {joPaciente.put("ageLocaliAgeTipLoCodigo",JSONObject.NULL);}
			
			if(usuario.getAgeAgeTipLoAgePaisCodigo()!=null) {joPaciente.put("ageLocaliAgeTipPaisCodigo", usuario.getAgeAgeTipLoAgePaisCodigo());}
			else {joPaciente.put("ageLocaliAgeTipPaisCodigo", JSONObject.NULL);}
			
			if(usuario.getAgeLocaliCodigo()!=null) {joPaciente.put("ageLocaliCodigo",usuario.getAgeLocaliCodigo() );}
			else {joPaciente.put("ageLocaliCodigo",usuario.getAgeLocaliCodigo() );}
			
			if( usuario.getId().getCodigo()!=null) {joPaciente.put("ageUsuariCodigo", usuario.getId().getCodigo());}
			else {joPaciente.put("ageUsuariCodigo", JSONObject.NULL);}
			
			if( usuario.getId().getCodigo()!=null) {joPaciente.put("ageUsuariCodigo", usuario.getId().getCodigo());}
			joPaciente.put("ageUsuariLicencCodigo",usuario.getId().getAgeLicencCodigo());
			
			if(usuario.getApellidoMaterno()!=null) {joPaciente.put("apellidoMaterno", usuario.getApellidoMaterno());}
			else {joPaciente.put("apellidoMaterno", JSONObject.NULL);}
			
			if(usuario.getApellidoPaterno()!=null) {joPaciente.put("apellidoPaterno", usuario.getApellidoPaterno());}
			else {joPaciente.put("apellidoPaterno", JSONObject.NULL);}
			
			if(usuario.getTelefonoCelular()!=null) {joPaciente.put("celular", usuario.getTelefonoCelular());}
			else {joPaciente.put("celular", JSONObject.NULL);}
			
			if(usuario.getMailPrincipal()!=null) {joPaciente.put("correoElectronico",usuario.getMailPrincipal() );}
			else {joPaciente.put("correoElectronico",JSONObject.NULL );}
			
			if(usuario.getDireccion()!=null) {joPaciente.put("direccionPrincipal",usuario.getDireccion());}
			else {joPaciente.put("direccionPrincipal",JSONObject.NULL);}
			
			joPaciente.put("estado", usuario.getEstado());
			
			if(usuario.getGenero()!=null) {joPaciente.put("genero", usuario.getGenero());}
			else {joPaciente.put("genero", JSONObject.NULL);}
			
			if( usuario.getEstadoCivil()!=null) {joPaciente.put("estadoCivil", usuario.getEstadoCivil());}
			else {joPaciente.put("estadoCivil", JSONObject.NULL);}
			
			if(usuario.getFechaNacimiento()!=null) {joPaciente.put("fechaNacimiento", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(usuario.getFechaNacimiento()));}
			else {joPaciente.put("fechaNacimiento",JSONObject.NULL);}
			
			if(usuario.getHcu()!=null) {joPaciente.put("hcu", usuario.getHcu());}
			else {joPaciente.put("hcu",JSONObject.NULL);}
			
			if(usuario.getNacionalidad()!=null) {joPaciente.put("nacionalidad", usuario.getNacionalidad());}
			else {joPaciente.put("nacionalidad",JSONObject.NULL);}
			
			joPaciente.put("numeroIdentificacion", usuario.getNumeroIdentificacion());
			joPaciente.put("observacionEstado",JSONObject.NULL);
			
			if(usuario.getPrimerNombre()!=null) {joPaciente.put("primerNombre", usuario.getPrimerNombre());}
			else {joPaciente.put("primerNombre",JSONObject.NULL);}
			
			if(usuario.getVerificado()!=null) {joPaciente.put("verificado", usuario.getVerificado());}
			else {joPaciente.put("verificado",JSONObject.NULL);}
			
			if(usuario.getSegundoNombre()!=null) {joPaciente.put("segundoNombre", usuario.getSegundoNombre());}
			else {joPaciente.put("segundoNombre",JSONObject.NULL);}
			
			joPaciente.put("usuarioModificacion", usuario.getUsuarioModificacion());
			JSONObject joId=new JSONObject();
			joId.put("ageLicencCodigo", new JSONObject(jo.get("id").toString()).get("ageLicencCodigo"));
			joId.put("codigo",new JSONObject(jo.get("id").toString()).get("codigo"));
			joPaciente.put("id", joId);
			
			
			
			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			headers.set("Authorization", request.getHeader("Authorization"));

			HttpEntity<String> entity = new HttpEntity<String>(joPaciente.toString(), headers);
			HttpEntity<String> response = null;
			try {
				response = restTemplate.exchange(hagPacientesUrl, HttpMethod.PUT, entity, String.class);

			} catch (HttpClientErrorException k1) {
				JSONObject mensaje=new JSONObject( k1.getResponseBodyAsString());
				
				throw new DataIntegrityViolationException(
			            mensaje.get("message").toString().replace("Error, problemas de integridad de datos.", ""));
			    } catch (RestClientException k) {
			    	throw new DataIntegrityViolationException( "El servidor hag no responde: " + k.getMessage());
			    }
			catch (Exception e) {
				e.printStackTrace();

				throw new DataIntegrityViolationException("Hubo un problema al actualizar paciente: " + e.toString() + " => "
						+ e.getMessage() + " " + e.getCause());
			}
			
		}
	private void actColaborador(AgeUsuarios usuario,HttpServletRequest request) {
		
		JSONArray joArr=getColaboradorJSON(usuario, request);
		JSONObject jo=null;
		if(joArr.length()>0) {
			jo=new JSONObject(joArr.getJSONObject(0).toString());
			System.out.println(new JSONObject(jo.get("id").toString()).get("codigo") );
			System.out.println(new JSONObject(jo.get("id").toString()).get("ageLicencCodigo") );
		}else {
			throw new DataIntegrityViolationException("No existe colaborador por actualizar");
		}
			
		JSONObject joColaborador=new JSONObject();
		
		
		joColaborador.put("ageUsuariCodigo", JSONObject.NULL);
		
		joColaborador.put("ageUsuariLicencCodigo",JSONObject.NULL);
		
		if(usuario.getApellidos() !=null) {joColaborador.put("apellidos",usuario.getApellidos());}
		else {joColaborador.put("apellidos",JSONObject.NULL);}
		
		if(usuario.getTelefonoCelular()!=null) {joColaborador.put("celular", usuario.getTelefonoCelular());}
		else {joColaborador.put("celular", JSONObject.NULL);}
		
		if(usuario.getMailPrincipal()!=null) {joColaborador.put("correoElectronico",usuario.getMailPrincipal() );}
		else {joColaborador.put("correoElectronico",JSONObject.NULL );}
		
		joColaborador.put("estado", usuario.getEstado());
		
		if(usuario.getNombres() !=null) {joColaborador.put("nombres",usuario.getNombres());}
		else {joColaborador.put("nombres",JSONObject.NULL);}
		
		if(usuario.getNumeroIdentificacion() !=null) {joColaborador.put("numeroIdentificacion", usuario.getNumeroIdentificacion());}
		else{joColaborador.put("numeroIdentificacion", JSONObject.NULL);}
		
		if(usuario.getEspecialidadOmniMedico() !=null) {	joColaborador.put("especialidad",usuario.getEspecialidadOmniMedico());}
		else {joColaborador.put("especialidad",JSONObject.NULL);}
		
		if(usuario.getObservacionEstado() !=null) {	joColaborador.put("observacionEstado",usuario.getObservacionEstado());}
		else {joColaborador.put("observacionEstado",JSONObject.NULL);}

		joColaborador.put("usuarioModificacion", usuario.getUsuarioModificacion());
		
	JSONObject joId=new JSONObject();
	joId.put("ageLicencCodigo", new JSONObject(jo.get("id").toString()).get("ageLicencCodigo"));
	joId.put("codigo",new JSONObject(jo.get("id").toString()).get("codigo"));
	joColaborador.put("id", joId);
	
	
	
	RestTemplate restTemplate = new RestTemplate();
	HttpHeaders headers = new HttpHeaders();
	headers.setContentType(MediaType.APPLICATION_JSON);
	headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
	headers.set("Authorization", request.getHeader("Authorization"));

	HttpEntity<String> entity = new HttpEntity<String>(joColaborador.toString(), headers);
	HttpEntity<String> response = null;
	try {
		String url=hagBaseUrl+"/hagColaboradores";
		response = restTemplate.exchange(url, HttpMethod.PUT, entity, String.class);

	} catch (HttpClientErrorException k1) {
		JSONObject mensaje=new JSONObject( k1.getResponseBodyAsString());
		
		throw new DataIntegrityViolationException(
	            mensaje.get("message").toString().replace("Error, problemas de integridad de datos.", ""));
	    } catch (RestClientException k) {
	    	throw new DataIntegrityViolationException( "El servidor hag no responde: " + k.getMessage());
	    }
	catch (Exception e) {
		e.printStackTrace();

		throw new DataIntegrityViolationException("Hubo un problema al actualizar paciente: " + e.toString() + " => "
				+ e.getMessage() + " " + e.getCause());
	}
	
}

	private void actPerfil(AgeUsuarios usuario,HttpServletRequest request) {
		List<AgeUsuariosPerfiles> perfiles = ageUsuariosPerfilesRepository.buscarPorParametros(usuario.getId().getAgeLicencCodigo(), usuario.getId().getCodigo(), null, null, null, Globales.ESTADO_ANULADO);
		for(AgeUsuariosPerfiles perfil : perfiles) {
			if(usuario.getTipoUsuarioOmni().equals("C") && perfil.getAgePerfilCodigo()!=codigoPerfilPaciente) {
				perfil.setEstado(Globales.ESTADO_ANULADO);
			}
			if(usuario.getTipoUsuarioOmni().equals("P") && perfil.getAgePerfilCodigo()==codigoPerfilPaciente) {
				perfil.setEstado(Globales.ESTADO_ANULADO);
			}
			ageUsuariosPerfilesRepository.save(perfil);
		}
	}
	
	public JSONArray getPacienteJSON(AgeUsuarios usuario, HttpServletRequest request) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(hagBaseUrl+"/hagPacientes/"+usuario.getId().getAgeLicencCodigo())
					.queryParam("ageUsuariCodigo", usuario.getId().getCodigo());

			HttpEntity<String> result = restTemplate.exchange(builder.toUriString(), HttpMethod.GET,
					asignacionHeaderHttp(request), String.class);
			JSONArray joArr = new JSONArray(result.getBody());
			if (joArr.length() > 1) {
				throw new DataIntegrityViolationException(
						"Paciente con código  " + usuario.getId().getCodigo()+" con licenciatario "+usuario.getId().getAgeLicencCodigo()+" tiene mas de un registro.");
			}
			if (joArr.length() == 0) {
				return new JSONArray();
			}
			
			return joArr;
		} catch (Exception e) {
			e.printStackTrace();
			return new JSONArray();
		}
	}


	public JSONArray getColaboradorJSON(AgeUsuarios usuario, HttpServletRequest request) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(hagBaseUrl+"/hagColaboradores/"+usuario.getId().getAgeLicencCodigo())
					.queryParam("ageUsuariCodigo", usuario.getId().getCodigo());

			HttpEntity<String> result = restTemplate.exchange(builder.toUriString(), HttpMethod.GET,
					asignacionHeaderHttp(request), String.class);
			JSONArray joArr = new JSONArray(result.getBody());
			if (joArr.length() > 1) {
				throw new DataIntegrityViolationException(
						"Paciente con código  " + usuario.getId().getCodigo()+" con licenciatario "+usuario.getId().getAgeLicencCodigo()+" tiene mas de un registro.");
			}
			if (joArr.length() == 0) {
				return new JSONArray();
			}
			
			return joArr;
		} catch (Exception e) {
			e.printStackTrace();
			return new JSONArray();
		}
	}

	public HttpEntity<String> asignacionHeaderHttp(HttpServletRequest request) {
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", request.getHeader("Authorization"));
		return new HttpEntity<String>("parameters", headers);
	}
    private static List<AgeUsuariosDao> fromEntityToDaoList(Page<AgeUsuarios> responseList) {
        List<AgeUsuariosDao> responseListDao = new ArrayList<>();
        for (int i = 0; i < responseList.getNumberOfElements(); i++) {
            responseListDao.add(fromEntityToDao(responseList.getContent().get(i)));
        }
        return responseListDao;
    }
    
	public static String generarClavesTemporales(int numeroL) {
		String clave = "";
		int numeroLetras = numeroL, i = 0;
		String[] abecedario = { "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q",
				"R", "S", "T", "U", "V", "W", "X", "Y", "Z", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0" };
		while (i <= numeroLetras) {
			int numRandon = (int) Math.round(Math.random() * 35);
			clave = clave + abecedario[numRandon];
			i++;

		}
//        System.out.println("clave " + clave);
		return clave;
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
        responseDao.setFechaIngreso(response.getFechaIngreso());
        return responseDao;
    }
}
