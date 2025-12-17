package sasf.net.omapi.repository.has;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasListaExamenes;

public interface HasListaExamenesRepository extends JpaRepository<HasListaExamenes, Long>{
	@Query("SELECT h From HasListaExamenes h "
			+ "WHERE (h.estado<>:estadoAnulado) "
			+ "AND (:id is  null or h.id=:id) "
			+ "AND (:tipo is null or h.tipo = :tipo) "
			+ "AND (:itemId is null or h.itemId = :itemId) "
			+ "AND (:padreId is  null or h.padreId=:padreId) "
			+ "AND (:nivel is  null or h.nivel = :nivel) "
			+ "AND (:orden is  null or h.orden=:orden) "
			+ "AND (:lado is  null or h.lado=:lado) "
			+ "AND (:eleccion is  null or h.eleccion=:eleccion) "
			+ "ORDER BY h.id DESC "
			)
	public List<HasListaExamenes> buscarPorParametros(
			@Param("id")Long id,
			@Param("tipo")Integer tipo,
			@Param("itemId")Integer itemId,
			@Param("padreId")Integer padreId,
			@Param("nivel")Integer nivel,
			@Param("orden")Integer orden,
			@Param("lado")Integer lado,
			@Param("eleccion")Integer eleccion,
			@Param("estadoAnulado") String estadoAnulado
			);
}
