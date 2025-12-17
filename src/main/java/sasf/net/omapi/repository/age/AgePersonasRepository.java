package sasf.net.omapi.repository.age;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.age.AgePersonas;
import sasf.net.omapi.model.age.AgePersonasPK;

public interface AgePersonasRepository extends JpaRepository<AgePersonas, AgePersonasPK> {

	public Optional<AgePersonas> findByIdAgeLicencCodigoAndNumeroIdentificacion(Integer codigoLicenciatario,
			String numeroIdentificacion);

	@Query("SELECT a FROM AgePersonas a "
			+ "WHERE (a.estado<>:estadoAnulado) "
			+ "AND (:ageLicencCodigo is  null or a.id.ageLicencCodigo=:ageLicencCodigo)"
			+ "AND (:codigo is  null or a.id.codigo=:codigo)"
			+ "AND (:apellidos is  null or a.apellidos=:apellidos)"
			+ "AND (:nombres is  null or a.nombres=:nombres)"
			+ "AND (:numeroIdentificacion is  null or a.numeroIdentificacion=:numeroIdentificacion)")
	public Page<AgePersonas> buscarPorParametros(
			@Param("ageLicencCodigo") Integer ageLicencCodigo,
			@Param("codigo") Long codigo,
			@Param("apellidos") String apellidos,
			@Param("nombres") String nombres,
			@Param("numeroIdentificacion") String numeroIdentificacion,
			@Param("estadoAnulado") String estadoAnulado, Pageable pageable);

	@Query("SELECT a FROM AgePersonas a "
			+ "WHERE (a.estado <> :estadoAnulado) "
			+ "AND (a.id.ageLicencCodigo = :ageLicencCodigo) "
			+ "AND (CAST(a.id.codigo as string) LIKE %:filtro% "
			+ "OR UPPER(a.apellidos) LIKE %:filtro% "
			+ "OR UPPER(a.nombres) LIKE %:filtro% "
			+ "OR UPPER(a.correoElectronico) LIKE %:filtro% "
			+ "OR UPPER(a.direccionPrincipal) LIKE %:filtro% "
			+ "OR UPPER(a.nombreComercial) LIKE %:filtro% "
			+ "OR UPPER(a.telefonoCelular1) LIKE %:filtro% "
			+ "OR UPPER(a.telefonoPrincipal) LIKE %:filtro% "
			+ "OR UPPER(a.razonSocial) LIKE %:filtro% "
			+ "OR UPPER(a.numeroIdentificacion) LIKE %:filtro% "
			+ "OR (UPPER(a.estadoCivil) = 'S' AND :filtro LIKE 'SOL%' )"
			+ "OR (UPPER(a.estadoCivil) = 'C' AND :filtro LIKE 'CAS%' )"
			+ "OR (UPPER(a.sexo) = 'F' AND :filtro LIKE 'FEM%' )"
			+ "OR (UPPER(a.sexo) = 'M' AND :filtro LIKE 'MAS%'))")
	public Page<AgePersonas> buscarPorParametrosFiltro(
			@Param("ageLicencCodigo") Integer ageLicencCodigo,
			@Param("filtro") String filtro,
			@Param("estadoAnulado") String estadoAnulado,
			Pageable pageable);

}
