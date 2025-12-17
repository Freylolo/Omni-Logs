package sasf.net.omapi.repository.age;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.age.AgeUsuarios;
import sasf.net.omapi.model.age.AgeUsuariosPK;

public interface AgeUsuariosRepository extends JpaRepository<AgeUsuarios, AgeUsuariosPK> {


	public boolean existsByNumeroIdentificacionAndEstado(String numeroIdentificacion, String estado);

	@Query("SELECT a FROM AgeUsuarios a "
		     + "INNER JOIN AgeUsuariosPerfiles p ON p.ageUsuariCodigo = a.id.codigo "
		     + "WHERE ( (:perfiles) IS NULL OR p.agePerfilCodigo IN (:perfiles)) "
		     + "AND ( (:noperfiles) IS NULL OR p.agePerfilCodigo NOT IN (:noperfiles)) "
		     + "AND a.estado <> :estadoAnulado "
		     + "AND p.estado <> :estadoAnulado "
		     + "AND a.id.ageLicencCodigo = :ageLicencCodigo "
		     + "AND (UPPER(a.codigoExterno) LIKE %:filtro% "
		     + "OR UPPER(a.apellidos) LIKE %:filtro% "
		     + "OR UPPER(a.nombres) LIKE %:filtro% "
		     + "OR UPPER(a.mailPrincipal) LIKE %:filtro% "
		     + "OR UPPER(a.telefonoCelular) LIKE %:filtro% "
		     + "OR UPPER(a.numeroIdentificacion) LIKE %:filtro%)")
	public Page<AgeUsuarios> buscarPorParametrosFiltro(@Param("ageLicencCodigo") Integer ageLicencCodigo,
																@Param("filtro") String filtro,
																@Param("perfiles") List<Long> perfiles,
																@Param("noperfiles") List<Long> noperfiles,
																@Param("estadoAnulado") String estadoAnulado, 
																Pageable pageable);
	@Query(" SELECT a FROM AgeUsuarios a "
			+ "WHERE a.codigoExterno=:codigoExterno "
			+ "AND a.estado <> :estadoAnulado")
	public AgeUsuarios buscarPorCodigoExternoSinLicenciatario(@Param("codigoExterno") String CodigoExterno,@Param("estadoAnulado") String estadoAnulado);
		@Query(" SELECT a FROM AgeUsuarios a "
			+ "WHERE a.codigoExterno=:codigoExterno ")
	public List<AgeUsuarios> buscarPorCodigoExternoSinLicenciatario(@Param("codigoExterno") String CodigoExterno);

}
