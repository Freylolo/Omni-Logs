package sasf.net.omapi.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import sasf.net.omapi.model.has.HasAgendas;
import sasf.net.omapi.model.has.HasAgendasPK;
import sasf.net.omapi.model.has.HasDetalleCita;
import sasf.net.omapi.model.has.HasDetalleCitaPK;
import sasf.net.omapi.model.has.HasEspecialidades;
import sasf.net.omapi.model.has.HasSeguros;
import sasf.net.omapi.model.has.dao.HasDetalleCitaDao;
import sasf.net.omapi.repository.has.HasAgendasRepository;
import sasf.net.omapi.repository.has.HasDetalleCitaRepository;
import sasf.net.omapi.repository.has.HasEspecialidadesRepository;
import sasf.net.omapi.repository.has.HasSegurosRepository;
import sasf.net.omapi.utils.EntidadCamposGeneralesNew;
import sasf.net.omapi.utils.ExceptionAdvice;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;

@RestController
@RequestMapping("/hasDetalleCita")
@CrossOrigin(origins = "*", allowedHeaders = "*")
@Tag(name = "HasDetalleCita", description = "Operaciones relacionadas con los detalles de cita")
public class HasDetalleCitaController {
    
    @Autowired
    private HasDetalleCitaRepository hasDetalleCitaRepository;
    
	@Autowired
    private HasAgendasRepository hasAgendasRepository;
	
	@Autowired
    private HasSegurosRepository hasSegurosRepository;
	
	@Autowired
    private HasEspecialidadesRepository hasEspecialidadesRepository;

    @Autowired
	private TransactionTemplate transactionTemplate;

    @Autowired
	private FuncionesGenerales fg;

    @Operation(summary = "Consultar lista de Seguros", description = "Permite consultar la lista de seguros")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", 
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = HasSeguros.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping(path = "", produces = { MediaType.APPLICATION_JSON_VALUE })
    public List<HasDetalleCita> consultarLista(
        @Parameter(hidden = true) HttpServletRequest request
    ){
        return hasDetalleCitaRepository.findAll();
    }
    
	@GetMapping(path = "/porAgenda/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
    public List<HasDetalleCita> consultarPorAgendas(
        @Parameter(hidden = true) HttpServletRequest request,
		@PathVariable(name = "codigoLicenciatario") Integer codigoLicenciatario,
		@RequestParam(name = "agendaId") List<Long> agendaList
    ){
        return hasDetalleCitaRepository.findByAgendas(codigoLicenciatario,agendaList);
    }

	@GetMapping(path = "/{codigoLicenciatario}/{codigo}", produces = { MediaType.APPLICATION_JSON_VALUE })
    public Optional<HasDetalleCitaDao> consultarPorId(
        @Parameter(hidden = true) HttpServletRequest request,
		@PathVariable(name = "codigoLicenciatario") Integer codigoLicenciatario,
		@PathVariable(name = "codigo") Long codigo
    ){
		
		Optional<HasDetalleCitaDao> detalleCitaDao = Optional.empty();
        Optional<HasDetalleCita> detalleCitaOp = hasDetalleCitaRepository.findById(new HasDetalleCitaPK(codigo,codigoLicenciatario));
		if(detalleCitaOp.isPresent()){
			HasDetalleCita detalleCita = detalleCitaOp.get();
			Optional<HasEspecialidades> especialidad = hasEspecialidadesRepository.findById(detalleCita.getHasEspecialidadId()); 
			Optional<HasAgendas> agendaOp = hasAgendasRepository.findById(new HasAgendasPK(detalleCita.getHasAgendasCodigo(),detalleCita.getHasAgendasLicencCodigo()));
			HasAgendas agenda=agendaOp.isPresent()?agendaOp.get():new HasAgendas(); 
			String seguroNombre="";
			if(detalleCita.getHasSegurosId()!=null){
				Optional<HasSeguros> seguro = hasSegurosRepository.findById(detalleCita.getHasSegurosId()); 
				seguroNombre = seguro.isPresent()? seguro.get().getNombre():"";
			}
			String especialidadNombre = especialidad.isPresent()? especialidad.get().getNombre():"";

			detalleCitaDao=Optional.of(new HasDetalleCitaDao(detalleCita, seguroNombre,	especialidadNombre,	agenda));	

		}
		return detalleCitaDao;
    }

    @PostMapping
	public ResponseEntity<?> ingresar(@RequestBody HasDetalleCita transaccion,
			HttpServletRequest request) {
		
		fg.validar(transaccion, HasDetalleCita.DetalleCitaCreation.class);
		fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesCreation.class);
		
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				Long id = fg.obtenerSecuenciaHas(transaccion.getId().getAgeLicencCodigo(), Globales.CODIGO_APLICACION_HAS,Globales.CODIGO_SECUENCIA_DETALLE_CITA);
				if (id == 0) {
					throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_DETALLE_CITA
							+ " con licenciatario " + transaccion.getId().getAgeLicencCodigo() + " para la aplicación "
							+ Globales.CODIGO_APLICACION_HAS + " no existe");
				}
				transaccion.getId().setCodigo(id);
				
				if(hasDetalleCitaRepository.existsById(transaccion.getId())){
					throw new DataIntegrityViolationException(
							"Detalle cita con código " + id + " ya existe");
				}
				
				hasDetalleCitaRepository.save(transaccion);
			}
		});

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(transaccion.getId(), transaccion.getId()).toUri();
		return ResponseEntity.created(location).build();
	}
    @PostMapping("/varios")
	public ResponseEntity<?> ingresarVarios(@RequestBody List<HasDetalleCita> transacciones, HttpServletRequest request) {
		
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasDetalleCita transaccion : transacciones) {
					fg.validar(transaccion, HasDetalleCita.DetalleCitaCreation.class);
					fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesCreation.class);
					Long id = fg.obtenerSecuenciaHas(transaccion.getId().getAgeLicencCodigo(), Globales.CODIGO_APLICACION_HAS,Globales.CODIGO_SECUENCIA_DETALLE_CITA);
					if (id == 0) {
						throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_DETALLE_CITA
								+ " con licenciatario " + transaccion.getId().getAgeLicencCodigo() + " para la aplicación "
								+ Globales.CODIGO_APLICACION_HAS + " no existe");
					}
					transaccion.getId().setCodigo(id);
					
					if(hasDetalleCitaRepository.existsById(transaccion.getId())){
						throw new DataIntegrityViolationException(
								"Detalle cita con código " + id + " ya existe");
					}
					
					hasDetalleCitaRepository.save(transaccion);
				}
				
			}
		});

		return new ResponseEntity<List<HasDetalleCita>>(transacciones, HttpStatus.CREATED);
	}

    @PutMapping
	public ResponseEntity<?> actualizar(@RequestBody HasDetalleCita transaccion,
			HttpServletRequest request) {
		
		fg.validar(transaccion, HasDetalleCita.DetalleCitaUpdate.class);
		fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesUpdate.class);
		if(!hasDetalleCitaRepository.existsById(transaccion.getId())) {
			return ExceptionAdvice.error(HttpStatus.NOT_FOUND, null, "Detalle cita con código " 
					+ transaccion.getId() 
					+ " no encontrado");
		}
		
		hasDetalleCitaRepository.save(transaccion);
		
		return new ResponseEntity<String>("", HttpStatus.OK);
	}
	
	//@ApiOperation(value = "", authorizations = {@Authorization(value="Autorización token módulo age")})
	@PutMapping("/varios")
	public ResponseEntity<?> actualizarVarios(@RequestBody List<HasDetalleCita> transacciones,
			HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasDetalleCita transaccion : transacciones) {
					fg.validar(transaccion, HasSeguros.SeguroUpdate.class);
					fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesUpdate.class);
					if (!hasDetalleCitaRepository.existsById(transaccion.getId())) {
						throw new NoResultException("Aplicación con código " + transaccion.getId() + " no encontrado");
					} 
					hasDetalleCitaRepository.save(transaccion);
				}
			}
		});
		return new ResponseEntity<List<HasDetalleCita>>(transacciones, HttpStatus.CREATED);
	}

}
