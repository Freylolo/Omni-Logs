package sasf.net.omapi.repository.age;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.age.AgeUsuariosPK;
import sasf.net.omapi.model.age.AgeUsuariosPerfiles;
import sasf.net.omapi.model.age.AgeUsuariosPerfilesPK;

public interface AgeUsuariosPerfilesRepository extends JpaRepository<AgeUsuariosPerfiles, AgeUsuariosPerfilesPK>{

	public Page<AgeUsuariosPerfiles> findByIdAgeUsuariAgeLicencCodigoAndEstadoOrEstadoOrderByIdCodigo(Integer codigoLicenciatario, String estado, String estado2, Pageable pageable);
	
	@Query("select u from AgeUsuariosPerfiles u where u.ageUsuarios.id = ?1 and u.estado = ?2 and fechaDesde < ?3 and (fechaHasta is null or fechaHasta > ?3)")
	Optional<List<AgeUsuariosPerfiles>> findByUsuario(
			AgeUsuariosPK ageUsuariosPK, String estado, Date fecha);
	
	@Query("SELECT a From AgeUsuariosPerfiles a "
			+ "WHERE (a.estado<>:estadoAnulado) "
			+ "AND (a.id.ageUsuariAgeLicencCodigo =:ageUsuariAgeLicencCodigo) "
			+ "AND (:ageUsuariCodigo is  null or a.id.ageUsuariCodigo=:ageUsuariCodigo) "
			+ "AND (:codigo is  null or a.id.codigo=:codigo) "
			+ "AND (:codigo is  null or a.id.codigo=:codigo) "
			+ "AND (:agePerfilAgeLicencCodigo is  null or a.agePerfilAgeLicencCodigo=:agePerfilAgeLicencCodigo) "
			+ "AND (:agePerfilCodigo is  null or a.agePerfilCodigo=:agePerfilCodigo) "
			+ "ORDER BY a.id.codigo DESC "
			)
	public List<AgeUsuariosPerfiles> buscarPorParametros(
			@Param("ageUsuariAgeLicencCodigo")Integer ageUsuariAgeLicencCodigo,
			@Param("ageUsuariCodigo")Long ageUsuariCodigo,
			@Param("codigo")Integer codigo,
			@Param("agePerfilAgeLicencCodigo")Integer agePerfilAgeLicencCodigo,
			@Param("agePerfilCodigo")Long agePerfilCodigo,
			@Param("estadoAnulado") String estadoAnulado			
			);

}
