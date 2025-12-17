package sasf.net.omapi.controller;

import java.net.URI;
import java.util.List;

import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
import sasf.net.omapi.model.has.HasEspecialidades;
import sasf.net.omapi.repository.has.HasEspecialidadesRepository;
import sasf.net.omapi.utils.EntidadCamposGeneralesNew;
import sasf.net.omapi.utils.ExceptionAdvice;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;

@RestController
@RequestMapping("/hasEspecialidades")
@CrossOrigin(origins = "*", allowedHeaders = "*")
@Tag(name = "HasEspecialidades", description = "Operaciones relacionadas con las especialidades")
public class HasEspecialidadesController {
    
    @Autowired
    private HasEspecialidadesRepository hasEspecialidadesRepository;

    @Autowired
	private TransactionTemplate transactionTemplate;

    @Autowired
	private FuncionesGenerales fg;

    @Operation(summary = "Consultar lista de especialidades", description = "Permite consultar la lista de especialides")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", 
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = HasEspecialidades.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping(path = "", produces = { MediaType.APPLICATION_JSON_VALUE })
    public List<HasEspecialidades> consultarLista(
        @Parameter(hidden = true) HttpServletRequest request
    ){
        return hasEspecialidadesRepository.findAll();
    }

    @PostMapping
	public ResponseEntity<?> ingresar(@RequestBody HasEspecialidades transaccion,
			HttpServletRequest request) {
		
		fg.validar(transaccion, HasEspecialidades.EspecialidadCreation.class);
		fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesCreation.class);
		
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				Integer id = fg.obtenerSecuenciaPrimaria(Globales.CODIGO_SECUENCIA_ESPECIALIDADES);
				if (id == 0) {
					throw new DataIntegrityViolationException("Secuencia primaria " 
							+ Globales.CODIGO_SECUENCIA_ESPECIALIDADES
							+ " no existe");
				}
				
				if(hasEspecialidadesRepository.existsById(id)){
					throw new DataIntegrityViolationException(
							"Especialidad con código " + id + " ya existe");
				}
				
				transaccion.setId(id);
				hasEspecialidadesRepository.save(transaccion);
			}
		});

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(transaccion.getId(), transaccion.getId()).toUri();
		return ResponseEntity.created(location).build();
	}
    @PostMapping("/varios")
	public ResponseEntity<?> ingresarVarios(@RequestBody List<HasEspecialidades> transacciones, HttpServletRequest request) {
		
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasEspecialidades transaccion : transacciones) {
					fg.validar(transaccion, HasEspecialidades.EspecialidadCreation.class);
					fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesCreation.class);
					Integer id = fg.obtenerSecuenciaPrimaria(Globales.CODIGO_SECUENCIA_ESPECIALIDADES);
					if (id == 0) {
						throw new DataIntegrityViolationException("Secuencia primaria " 
								+ Globales.CODIGO_SECUENCIA_ESPECIALIDADES
								+ " no existe");
					}
					if(hasEspecialidadesRepository.existsById(id)){
						throw new DataIntegrityViolationException(
								"Especialidad con código " + id + " ya existe");
					}
					transaccion.setId(id);
					hasEspecialidadesRepository.save(transaccion);
				}
				
			}
		});

		return new ResponseEntity<List<HasEspecialidades>>(transacciones, HttpStatus.CREATED);
	}

    @PutMapping
	public ResponseEntity<?> actualizar(@RequestBody HasEspecialidades transaccion,
			HttpServletRequest request) {
		
		fg.validar(transaccion, HasEspecialidades.EspecialidadUpdate.class);
		fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesUpdate.class);
		if(!hasEspecialidadesRepository.existsById(transaccion.getId())) {
			return ExceptionAdvice.error(HttpStatus.NOT_FOUND, null, "Especialidad con código " 
					+ transaccion.getId() 
					+ " no encontrado");
		}
		
		hasEspecialidadesRepository.save(transaccion);
		
		return new ResponseEntity<String>("", HttpStatus.OK);
	}
	
	//@ApiOperation(value = "", authorizations = {@Authorization(value="Autorización token módulo age")})
	@PutMapping("/varios")
	public ResponseEntity<?> actualizarVarios(@RequestBody List<HasEspecialidades> transacciones,
			HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasEspecialidades transaccion : transacciones) {
					fg.validar(transaccion, HasEspecialidades.EspecialidadUpdate.class);
					fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesUpdate.class);
					if (!hasEspecialidadesRepository.existsById(transaccion.getId())) {
						throw new NoResultException("Especialidad con código " + transaccion.getId() + " no encontrado");
					} 
					hasEspecialidadesRepository.save(transaccion);
				}
			}
		});
		return new ResponseEntity<List<HasEspecialidades>>(transacciones, HttpStatus.CREATED);
	}

}
