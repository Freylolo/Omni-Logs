package sasf.net.omapi.repository.age;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.age.AgePerfiles;
import sasf.net.omapi.model.age.AgePerfilesPK;

public interface AgePerfilesRepository extends JpaRepository<AgePerfiles, AgePerfilesPK> {

	// public Page<AgePerfiles>
	// findByIdAgeLicencCodigoAndEstadoOrEstadoOrderByIdCodigo(Integer
	// codigoLicenciatario, String estado, String estado2, Pageable pageable);

	@Query("SELECT c From AgePerfiles c "
			+ "WHERE (c.estado <> :estadoAnulado) "
			+ "AND (c.id.ageLicencCodigo = :ageLicencCodigo) "
			+ "AND (:codigo is null or c.id.codigo = :codigo) "
			+ "AND (:descripcion is null or c.descripcion = :descripcion) ")
	public Page<AgePerfiles> buscarPorParametros(
			@Param("ageLicencCodigo") Integer ageLicencCodigo,
			@Param("codigo") Long codigo,
			@Param("descripcion") String descripcion,
			@Param("estadoAnulado") String estadoAnulado, Pageable pageable);

			@Query("SELECT c From AgePerfiles c "
			+ "WHERE (c.estado <> :estadoAnulado) "
			+ "AND (c.id.ageLicencCodigo = :ageLicencCodigo) "
			+ "AND (:codigo is null or c.id.codigo = :codigo) "
			+ "AND (:descripcion is null or c.descripcion = :descripcion) "
			+ "ORDER BY c.id.codigo DESC, c.id.ageLicencCodigo DESC")
	public Page<AgePerfiles> buscarPorParametrosOrdenCodigo(
			@Param("ageLicencCodigo") Integer ageLicencCodigo,
			@Param("codigo") Long codigo,
			@Param("descripcion") String descripcion,
			@Param("estadoAnulado") String estadoAnulado, Pageable pageable);

	@Query("SELECT a FROM AgePerfiles a "
			+ "WHERE (a.estado<>:estadoAnulado) "
			+ "AND (a.id.ageLicencCodigo=:ageLicencCodigo) "
			+ "AND (CAST(a.id.codigo as string) like %:filtro% "
			+ "OR UPPER(a.descripcion) like %:filtro% ) ")
	public Page<AgePerfiles> buscarPorParametrosFiltro(@Param("ageLicencCodigo") Integer ageLicencCodigo,
			@Param("filtro") String filtro,
			@Param("estadoAnulado") String estadoAnulado, Pageable pageable);

			@Query("SELECT CASE WHEN COUNT(c) > 0 THEN TRUE ELSE FALSE END " +
			"FROM AgePerfiles c " +
			"WHERE (c.estado <> :estadoAnulado) " +
			"AND (c.id.ageLicencCodigo = :ageLicencCodigo) " +
			"AND (:descripcion is null or c.descripcion = :descripcion)")
	 boolean existsByAgeLicencCodigoAndDescripcion(
			 @Param("ageLicencCodigo") Integer ageLicencCodigo,
			 @Param("descripcion") String descripcion,
			 @Param("estadoAnulado") String estadoAnulado);
	 
}
