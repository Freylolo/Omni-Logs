package sasf.net.omapi.controller;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sasf.net.omapi.model.age.AgeCamposGenerales;
import sasf.net.omapi.model.age.AgePersonas;
import sasf.net.omapi.model.age.AgePersonasPK;
import sasf.net.omapi.repository.age.AgePersonasRepository;
import sasf.net.omapi.utils.ExceptionAdvice;
import sasf.net.omapi.utils.FuncionesGenerales;

@RestController
@RequestMapping("/agePersonas")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AgePersonasController {

	@Autowired
	private AgePersonasRepository agePersonasRepository;
	
	
	@Autowired
	private FuncionesGenerales fg;
	
	//@ApiOperation(value = "", authorizations = {@Authorization(value="Autorización token módulo age")})
	@PutMapping
	public ResponseEntity<?> actualizar(/* @Validated(AgePerfiles.PerfilUpdate.class) */
		@RequestBody AgePersonas transaccion, HttpServletRequest request) {
		fg.validar(transaccion, AgePersonas.PersonaUpdate.class);
		fg.validar(transaccion, AgeCamposGenerales.CamposGeneralesUpdate.class);
		transaccion.setUbicacionModificacion(request.getRemoteAddr());
		if (!agePersonasRepository.existsById(
				new AgePersonasPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
			return ExceptionAdvice.error(HttpStatus.NOT_FOUND, null,
					"Persona con código " + transaccion.getId().getCodigo() + " no encontrado");
		}
		Optional<AgePersonas> persona=agePersonasRepository.findById(transaccion.getId());
		
		if(transaccion.getAgeTipIdCodigo()==null) {
			transaccion.setAgeTipIdCodigo(persona.get().getAgeTipIdCodigo());
		}
		if(transaccion.getAgeLocaliCodigo()==null) {
			transaccion.setAgeLocaliCodigo(persona.get().getAgeLocaliCodigo());
		}
		if(transaccion.getAgeLocaliAgeTipLoCodigo()==null) {
			transaccion.setAgeLocaliAgeTipLoCodigo(persona.get().getAgeLocaliAgeTipLoCodigo());
		}
		if(transaccion.getAgeAgeTipLoAgePaisCodigo()==null) {
			transaccion.setAgeAgeTipLoAgePaisCodigo(persona.get().getAgeAgeTipLoAgePaisCodigo());
		}
		
		if(transaccion.getApellidos()==null) {
			transaccion.setApellidos(persona.get().getApellidos());
		}
		
		if(transaccion.getDireccionPrincipal()==null) {
			transaccion.setDireccionPrincipal(persona.get().getDireccionPrincipal());
		}
		if(transaccion.getCorreoElectronico()==null) {
			transaccion.setCorreoElectronico(persona.get().getCorreoElectronico());
		}
		if(transaccion.getEstadoCivil()==null) {
			transaccion.setEstadoCivil(persona.get().getEstadoCivil());
		}
		if(transaccion.getNombreComercial()==null) {
			transaccion.setNombreComercial(persona.get().getNombreComercial());
		}
		if(transaccion.getNombres()==null) {
			transaccion.setNombres(persona.get().getNombres());
		}
		if(transaccion.getNumeroIdentificacion()==null) {
			transaccion.setNumeroIdentificacion(persona.get().getNumeroIdentificacion());
		}
		
		if(transaccion.getRazonSocial()==null) {
			transaccion.setRazonSocial(persona.get().getRazonSocial());
		}
		if(transaccion.getSexo()==null) {
			transaccion.setSexo(persona.get().getSexo());
		}
		if(transaccion.getTelefonoCelular1()==null) {
			transaccion.setTelefonoCelular1(persona.get().getTelefonoCelular1());
		}
		if(transaccion.getTelefonoCelular2()==null) {
			transaccion.setTelefonoCelular2(persona.get().getTelefonoCelular2());
		}
		if(transaccion.getTelefonoPrincipal()==null) {
			transaccion.setTelefonoPrincipal(persona.get().getTelefonoPrincipal());
		}
		
		
		
		agePersonasRepository.save(transaccion);

		return new ResponseEntity<String>("", HttpStatus.OK);
	}
	
}