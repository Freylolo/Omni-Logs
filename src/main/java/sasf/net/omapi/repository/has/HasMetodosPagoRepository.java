package sasf.net.omapi.repository.has;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasMetodosPago;
import sasf.net.omapi.model.has.HasMetodosPagosPK;

public interface HasMetodosPagoRepository extends JpaRepository<HasMetodosPago, HasMetodosPagosPK>{

	@Query("SELECT h From HasMetodosPago h "
			+ "WHERE (h.estado<>:estadoAnulado) "
			+ "AND (h.id.ageLicencCodigo =:ageLicencCodigo) "
			+ "AND (:descripcion is  null or UPPER(h.descripcion) like %:descripcion%) "
			+ "AND (:codigoOmni is  null or UPPER(h.codigoOmni) like %:codigoOmni%) "
			+ "ORDER BY h.id.codigo ASC "
			)
	public List<HasMetodosPago> buscarPorParametros(
			@Param("ageLicencCodigo") Integer ageLicencCodigo,
			@Param("codigoOmni")String codigoOmni,
			@Param("descripcion")String descripcion,
			@Param("estadoAnulado")String estadoAnulado);
	
	public Optional<HasMetodosPago> findByCodigoOmniAndEstadoAndIdAgeLicencCodigo(String codigoOmni, String estado, Integer codigoLicenciatario);
	
}
