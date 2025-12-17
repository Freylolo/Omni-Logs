package sasf.net.omapi.repository.has;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasPacientesExternos;
import sasf.net.omapi.model.has.HasPacientesExternosPK;

public interface HasPacientesExternosRepository extends JpaRepository<HasPacientesExternos,HasPacientesExternosPK>{
	@Query("SELECT h From HasPacientesExternos h "
			+ "WHERE (h.estado<>:estadoAnulado) "
			+ "AND (h.id.ageLicencCodigo =:ageLicencCodigo) "
			+ "AND (:codigo is  null or h.id.codigo=:codigo) "
			+ "AND (:parametro is  null or UPPER(h.cedulaCliente) like %:parametro% or UPPER(h.nombre) like %:parametro%) "
			+ "ORDER BY h.id.codigo DESC "
			)
	public List<HasPacientesExternos> buscarPorParametros(
			@Param("ageLicencCodigo") Long ageLicencCodigo,
			@Param("codigo")Long codigo,
			@Param("parametro")String parametro,
			@Param("estadoAnulado")String estadoAnulado);
}
